package ru.tweak.implement.features.modules.misc;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.goals.GoalBlock;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import ru.tweak.api.event.EventHandler;
import ru.tweak.api.feature.module.Module;
import ru.tweak.api.feature.module.ModuleCategory;
import ru.tweak.common.util.color.ColorUtil;
import ru.tweak.common.util.entity.PlayerIntersectionUtil;
import ru.tweak.common.util.entity.PlayerInventoryUtil;
import ru.tweak.common.util.other.StopWatch;
import ru.tweak.common.util.task.TaskPriority;
import ru.tweak.implement.events.player.TickEvent;
import ru.tweak.implement.features.draggables.Notifications;
import ru.tweak.implement.features.modules.combat.killaura.rotation.Angle;
import ru.tweak.implement.features.modules.combat.killaura.rotation.AngleUtil;
import ru.tweak.implement.features.modules.combat.killaura.rotation.RotationConfig;
import ru.tweak.implement.features.modules.combat.killaura.rotation.RotationController;
import setting.ActionSetting;
import setting.GroupSetting;
import setting.TextSetting;

public class AutoWardenLoot extends Module {
   private enum State {
      SEARCHING,
      APPROACHING,
      WAITING,
      LOOTING
   }

   private static final String MINUTE_KEYWORDS = "(?:мин(?:ут(?:ы|у|я)?)?|m|min|minutes?)";
   private static final String SECOND_KEYWORDS = "(?:сек(?:унд(?:ы|у|я)?)?|s|sec|seconds?)";
   private static final Pattern TIMER_MMSS = Pattern.compile("(\\d{1,2})\\s*[:.]\\s*(\\d{1,2})");
   private static final Pattern TIMER_MINUTE_SECOND =
      Pattern.compile("(\\d{1,2})\\s*" + MINUTE_KEYWORDS + "\\s*(\\d{1,2})\\s*" + SECOND_KEYWORDS, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
   private static final Pattern TIMER_MINUTE_UNIT = Pattern.compile("(\\d{1,2})\\s*" + MINUTE_KEYWORDS, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
   private static final Pattern TIMER_SECOND_UNIT = Pattern.compile("(\\d{1,3})\\s*" + SECOND_KEYWORDS, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
   private static final Pattern TIMER_NUMBER = Pattern.compile("(\\d{1,3})");
   private static final Set<BlockEntityType<?>> LOOT_BLOCK_TYPES =
      Set.of(BlockEntityType.CHEST, BlockEntityType.TRAPPED_CHEST, BlockEntityType.BARREL, BlockEntityType.SHULKER_BOX);
   private static final int SEARCH_RADIUS = 2;
   private static final double APPROACH_DISTANCE = 1.5;
   private static final int MAX_INITIAL_TIMER_SECONDS = 60;
   private static final int OPEN_THRESHOLD_SECONDS = 0;
   private static final int DEFAULT_LOOT_ANKA = 101;
   private static final int DEFAULT_DROP_ANKA = 102;

   private final TextSetting lootAnkaInput =
      new TextSetting("Loot Anka", "Manual anka number used before /home", String.valueOf(DEFAULT_LOOT_ANKA), "101", true, 101.0, 999.0);
   private final TextSetting dropAnkaInput =
      new TextSetting("Drop Anka", "Manual anka number used after looting", String.valueOf(DEFAULT_DROP_ANKA), "102", true, 101.0, 999.0);
   private final GroupSetting guideGroup = new GroupSetting("Guide", "How the module works and what it needs", true);
   private final ActionSetting showGuideButton = new ActionSetting("Show Guide In Chat", "Print AutoWardenLoot guide in chat");
   private final StopWatch lootTick = new StopWatch();
   private final StopWatch lootFinish = new StopWatch();
   private final StopWatch homeDelay = new StopWatch();
   private final StopWatch approachStuck = new StopWatch();
   private final StopWatch roamGoalTimer = new StopWatch();
   private final Random roamRandom = new Random();
   private State state = State.SEARCHING;
   private boolean homeCommandSent;
   private HologramTarget target;
   private BlockPos baritoneGoal;
   private Vec3d lastApproachPos;
   private double lastApproachDistance = Double.MAX_VALUE;
   private BlockPos roamGoal;

   public AutoWardenLoot() {
      super(
         "AutoWardenLoot",
         "Goes /home, finds a timed loot chest near holograms, waits for open time, loots it, drops inventory and repeats.",
         ModuleCategory.MISC
      );
      this.showGuideButton.setCallback(this::sendGuideToChat);
      this.guideGroup.addSetting(this.showGuideButton);
      this.setup(this.lootAnkaInput, this.dropAnkaInput, this.guideGroup);
   }

   @Override
   public void activate() {
      this.state = State.SEARCHING;
      this.homeCommandSent = false;
      this.target = null;
      this.lootTick.reset();
      this.lootFinish.reset();
      this.homeDelay.reset();
      this.approachStuck.reset();
      this.roamGoalTimer.reset();
      this.lastApproachPos = null;
      this.lastApproachDistance = Double.MAX_VALUE;
      this.baritoneGoal = null;
      this.roamGoal = null;
      this.notifyShortStatus();
      super.activate();
   }

   @Override
   public void deactivate() {
      this.resetTarget();
      super.deactivate();
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (PlayerIntersectionUtil.nullCheck()) {
         return;
      }

      if (!this.homeCommandSent) {
         this.sendHomeCommand();
         return;
      }

      if (!this.homeDelay.finished(10000)) {
         return;
      }

      switch (this.state) {
         case SEARCHING -> this.handleSearching();
         case APPROACHING -> this.handleApproach();
         case WAITING -> this.handleWaiting();
         case LOOTING -> this.handleLooting();
      }
   }

   private void notifyShortStatus() {
      int lootAnka = this.readAnkaValue(this.lootAnkaInput, DEFAULT_LOOT_ANKA);
      int dropAnka = this.readAnkaValue(this.dropAnkaInput, DEFAULT_DROP_ANKA);
      Notifications.getInstance().addList("AutoWardenLoot ready: /an" + lootAnka + " -> /home -> loot -> /an" + dropAnka, 2500);
   }

   private void sendGuideToChat() {
      if (mc.player == null) {
         return;
      }

      int lootAnka = this.readAnkaValue(this.lootAnkaInput, DEFAULT_LOOT_ANKA);
      int dropAnka = this.readAnkaValue(this.dropAnkaInput, DEFAULT_DROP_ANKA);
      this.sendGuideLine("AutoWardenLoot:");
      this.sendGuideLine("1. On enable it sends /an" + lootAnka + " and then /home.");
      this.sendGuideLine("2. It looks for armor-stand holograms with a timer and a chest/barrel/shulker nearby.");
      this.sendGuideLine("3. It walks to the container, waits until the timer reaches 00:00, then opens it.");
      this.sendGuideLine("4. It quick-moves all loot, sends /an" + dropAnka + ", throws inventory items, closes the screen and starts again.");
      this.sendGuideLine("Needs: working /home, correct anka numbers, timed hologram loot, and enough free inventory space.");
   }

   private void sendGuideLine(String line) {
      if (mc.player != null) {
         mc.player.sendMessage(Text.literal(line), false);
      }
   }

   private void sendHomeCommand() {
      if (mc.player != null && mc.player.networkHandler != null) {
         this.sendLootAnkaCommand();
         mc.player.networkHandler.sendChatMessage("/home");
         Notifications.getInstance().addList("AutoWardenLoot - /home sent", 1500);
         this.homeCommandSent = true;
         this.homeDelay.reset();
      }
   }

   private void sendLootAnkaCommand() {
      this.sendAnkaCommand(this.lootAnkaInput, DEFAULT_LOOT_ANKA);
   }

   private void sendDropAnkaCommand() {
      this.sendAnkaCommand(this.dropAnkaInput, DEFAULT_DROP_ANKA);
   }

   private void sendAnkaCommand(TextSetting setting, int fallbackValue) {
      if (mc.player == null || mc.player.networkHandler == null || setting == null) {
         return;
      }

      int number = this.readAnkaValue(setting, fallbackValue);
      mc.player.networkHandler.sendChatMessage("/an" + number);
      Notifications.getInstance().addList("AutoWardenLoot - /an" + number + " sent", 1000);
   }

   private int readAnkaValue(TextSetting setting, int fallbackValue) {
      if (setting == null || setting.isEmpty() || !setting.isValidNumber()) {
         return fallbackValue;
      }

      return MathHelper.clamp(setting.getIntValue(), 101, 999);
   }

   private void handleSearching() {
      Optional<HologramTarget> optional = this.findTarget();
      if (optional.isPresent()) {
         this.target = optional.get();
         this.state = State.APPROACHING;
         Notifications.getInstance().addList("AutoWardenLoot - target found " + formatTimer(this.target.initialTimer), 2000);
         this.resetApproachTracker();
         this.stopRoam();
         return;
      }

      this.roamBehavior();
   }

   private void handleApproach() {
      if (!this.isTargetValid()) {
         this.resetTarget();
         return;
      }

      Vec3d chestCenter = this.target.getChestCenter();
      double currentDistance = mc.player.getPos().distanceTo(chestCenter);
      this.checkApproachStuck(chestCenter, currentDistance);
      if (currentDistance <= APPROACH_DISTANCE) {
         this.stopBaritone();
         this.stopMovement();
         this.state = State.WAITING;
         return;
      }

      IBaritone baritone = this.getBaritone();
      if (baritone != null) {
         this.ensureBaritonePath(baritone, this.target.chestPos);
         return;
      }

      this.moveTowards(chestCenter);
   }

   private void handleWaiting() {
      if (!this.isTargetValid()) {
         this.resetTarget();
         return;
      }

      int currentTimer = this.parseTimer(this.target.hologram);
      if (currentTimer < 0 || currentTimer > MAX_INITIAL_TIMER_SECONDS) {
         this.resetTarget();
         return;
      }

      if (currentTimer <= OPEN_THRESHOLD_SECONDS) {
         this.openTargetChest();
      }
   }

   private void handleLooting() {
      if (mc.player.currentScreenHandler == null) {
         if (this.lootFinish.finished(1500)) {
            this.resetTarget();
         }

         return;
      }

      if (!(mc.player.currentScreenHandler instanceof GenericContainerScreenHandler handler)) {
         return;
      }

      if (!this.lootTick.every(120)) {
         return;
      }

      boolean moved = this.collectChestItems(handler);
      if (moved) {
         this.lootFinish.reset();
         return;
      }

      if (this.lootFinish.finished(500)) {
         this.sendDropAnkaCommand();
         this.dropInventoryContents();
         PlayerInventoryUtil.closeScreen(true);
         this.resetTarget();
      }
   }

   private boolean collectChestItems(GenericContainerScreenHandler handler) {
      boolean moved = false;

      for (Slot slot : handler.slots) {
         if (slot.inventory.equals(mc.player.getInventory()) || !slot.hasStack()) {
            continue;
         }

         PlayerInventoryUtil.clickSlot(slot, 0, SlotActionType.QUICK_MOVE, true);
         moved = true;
      }

      return moved;
   }

   private void dropInventoryContents() {
      if (mc.player == null || mc.player.currentScreenHandler == null || mc.interactionManager == null) {
         return;
      }

      int syncId = mc.player.currentScreenHandler.syncId;

      for (Slot slot : mc.player.currentScreenHandler.slots) {
         if (!slot.inventory.equals(mc.player.getInventory()) || !slot.hasStack()) {
            continue;
         }

         if (slot.id < 0 || slot.id > 35) {
            continue;
         }

         mc.interactionManager.clickSlot(syncId, slot.id, 1, SlotActionType.THROW, mc.player);
      }
   }

   private void openTargetChest() {
      if (this.target == null || mc.player == null || mc.interactionManager == null) {
         return;
      }

      BlockHitResult hit = new BlockHitResult(this.target.getChestCenter(), Direction.UP, this.target.chestPos, false);
      mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
      this.state = State.LOOTING;
      this.lootTick.reset();
      this.lootFinish.reset();
   }

   private void moveTowards(Vec3d targetPos) {
      Vec3d playerPos = mc.player.getPos();
      Vec3d delta = targetPos.subtract(playerPos);
      if (delta.length() == 0.0) {
         this.stopMovement();
         return;
      }

      Angle targetAngle = AngleUtil.calculateAngle(targetPos);
      RotationController.INSTANCE.rotateTo(targetAngle, RotationConfig.DEFAULT, TaskPriority.HIGH_IMPORTANCE_1, this);
      float deltaYaw = MathHelper.wrapDegrees(targetAngle.getYaw() - mc.player.getYaw());
      mc.player.input.movementForward = Math.abs(deltaYaw) > 45.0F ? 0.0F : 1.0F;
      mc.player.input.movementSideways = 0.0F;
      if (targetPos.getY() > mc.player.getY() + 0.5 && mc.player.isOnGround()) {
         mc.player.jump();
      }
   }

   private void checkApproachStuck(Vec3d chestCenter, double currentDistance) {
      if (mc.player == null) {
         return;
      }

      Vec3d playerPos = mc.player.getPos();
      boolean movedRecently =
         this.lastApproachPos == null || playerPos.distanceTo(this.lastApproachPos) > 0.15 || Math.abs(currentDistance - this.lastApproachDistance) > 0.05;
      if (movedRecently) {
         this.lastApproachPos = playerPos;
         this.lastApproachDistance = currentDistance;
         this.approachStuck.reset();
         return;
      }

      if (!this.approachStuck.finished(1500)) {
         return;
      }

      this.lastApproachPos = playerPos;
      this.lastApproachDistance = currentDistance;
      this.approachStuck.reset();
      this.stopBaritone();
      IBaritone baritone = this.getBaritone();
      if (baritone != null) {
         this.ensureBaritonePath(baritone, this.target.chestPos);
      }
   }

   private boolean isTargetValid() {
      return this.target != null && this.target.hologram.isAlive() && mc.world != null && this.isChestPresent(this.target.chestPos);
   }

   private boolean isChestPresent(BlockPos pos) {
      if (mc.world == null) {
         return false;
      }

      BlockEntity entity = mc.world.getBlockEntity(pos);
      return entity != null && LOOT_BLOCK_TYPES.contains(entity.getType());
   }

   private void resetTarget() {
      this.target = null;
      this.state = State.SEARCHING;
      this.stopBaritone();
      this.stopMovement();
      this.resetApproachTracker();
      this.stopRoam();
   }

   private void stopMovement() {
      if (mc.player == null) {
         return;
      }

      mc.player.input.movementForward = 0.0F;
      mc.player.input.movementSideways = 0.0F;
   }

   private void stopRoam() {
      this.roamGoal = null;
      this.roamGoalTimer.reset();
   }

   private void resetApproachTracker() {
      this.lastApproachPos = null;
      this.lastApproachDistance = Double.MAX_VALUE;
      this.approachStuck.reset();
   }

   private IBaritone getBaritone() {
      try {
         return BaritoneAPI.getProvider().getPrimaryBaritone();
      } catch (Throwable ignored) {
         return null;
      }
   }

   private void ensureBaritonePath(IBaritone baritone, BlockPos chestPos) {
      if (baritone == null || chestPos == null) {
         return;
      }

      if (this.baritoneGoal != null && this.baritoneGoal.equals(chestPos) && baritone.getCustomGoalProcess().isActive()) {
         return;
      }

      try {
         baritone.getPathingBehavior().cancelEverything();
         baritone.getCustomGoalProcess().setGoalAndPath(new GoalBlock(chestPos.getX(), chestPos.getY(), chestPos.getZ()));
         this.baritoneGoal = chestPos;
      } catch (Throwable ignored) {
      }
   }

   private void stopBaritone() {
      this.baritoneGoal = null;
      IBaritone baritone = this.getBaritone();
      if (baritone == null) {
         return;
      }

      try {
         baritone.getPathingBehavior().cancelEverything();
      } catch (Throwable ignored) {
      }
   }

   private void roamBehavior() {
      IBaritone baritone = this.getBaritone();
      if (baritone == null || mc.player == null || mc.world == null) {
         return;
      }

      if (this.roamGoal != null && !this.roamGoalTimer.finished(5000) && baritone.getCustomGoalProcess().isActive()) {
         return;
      }

      BlockPos newGoal = this.randomRoamGoal(mc.player.getBlockPos());
      if (newGoal == null) {
         return;
      }

      this.roamGoal = newGoal;
      this.roamGoalTimer.reset();

      try {
         baritone.getPathingBehavior().cancelEverything();
         baritone.getCustomGoalProcess().setGoalAndPath(new GoalBlock(newGoal.getX(), newGoal.getY(), newGoal.getZ()));
      } catch (Throwable ignored) {
      }
   }

   private BlockPos randomRoamGoal(BlockPos base) {
      if (base == null || mc.world == null) {
         return null;
      }

      int radius = 25;
      int dx = this.roamRandom.nextInt(radius * 2 + 1) - radius;
      int dz = this.roamRandom.nextInt(radius * 2 + 1) - radius;
      if (dx == 0 && dz == 0) {
         dx = radius;
      }

      return base.add(dx, 0, dz);
   }

   private Optional<HologramTarget> findTarget() {
      Vec3d playerPos = mc.player.getPos();
      return PlayerIntersectionUtil.streamEntities()
         .filter(this::isHologramEntity)
         .filter(Entity::isCustomNameVisible)
         .map(this::buildTarget)
         .filter(Optional::isPresent)
         .map(Optional::get)
         .filter(candidate -> candidate.initialTimer <= MAX_INITIAL_TIMER_SECONDS)
         .min(Comparator.<HologramTarget>comparingInt(t -> t.initialTimer).thenComparingDouble(t -> playerPos.distanceTo(t.getChestCenter())));
   }

   private Optional<HologramTarget> buildTarget(Entity entity) {
      int timer = this.parseTimer(entity);
      if (timer < 0) {
         return Optional.empty();
      }

      BlockPos chest = this.findChestNear(entity.getBlockPos());
      if (chest == null) {
         return Optional.empty();
      }

      return Optional.of(new HologramTarget(entity, chest, timer));
   }

   private boolean isHologramEntity(Entity entity) {
      return entity instanceof ArmorStandEntity;
   }

   private BlockPos findChestNear(BlockPos center) {
      if (mc.world == null || center == null) {
         return null;
      }

      for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
         for (int y = -2; y <= 1; y++) {
            for (int z = -SEARCH_RADIUS; z <= SEARCH_RADIUS; z++) {
               BlockPos pos = center.add(x, y, z);
               BlockEntity entity = mc.world.getBlockEntity(pos);
               if (entity != null && LOOT_BLOCK_TYPES.contains(entity.getType())) {
                  return pos;
               }
            }
         }
      }

      return null;
   }

   private int parseTimer(Entity entity) {
      Text customName = entity.getCustomName();
      if (customName == null) {
         return -1;
      }

      String text = this.flattenText(customName);
      return text.isEmpty() ? -1 : this.parseTimerFromText(text);
   }

   private String flattenText(Text text) {
      if (text == null) {
         return "";
      }

      StringBuilder collector = new StringBuilder();
      this.collectText(text, collector);
      return collector.toString().trim();
   }

   private void collectText(Text text, StringBuilder collector) {
      if (text == null) {
         return;
      }

      if (collector.length() > 0) {
         collector.append(' ');
      }

      collector.append(text.getString());
      for (Text sibling : text.getSiblings()) {
         this.collectText(sibling, collector);
      }
   }

   private int parseTimerFromText(String raw) {
      String sanitized = this.sanitizeTimerText(raw);
      if (sanitized.isEmpty()) {
         return -1;
      }

      Matcher matcher = TIMER_MMSS.matcher(sanitized);
      if (matcher.find()) {
         return this.parseMinutesSeconds(matcher.group(1), matcher.group(2));
      }

      matcher = TIMER_MINUTE_SECOND.matcher(sanitized);
      if (matcher.find()) {
         return this.parseMinutesSeconds(matcher.group(1), matcher.group(2));
      }

      matcher = TIMER_MINUTE_UNIT.matcher(sanitized);
      if (matcher.find()) {
         return this.clampInteger(matcher.group(1), 0, 99) * 60;
      }

      matcher = TIMER_SECOND_UNIT.matcher(sanitized);
      if (matcher.find()) {
         return this.clampInteger(matcher.group(1), 0, 599);
      }

      matcher = TIMER_NUMBER.matcher(sanitized);
      return matcher.find() ? this.clampInteger(matcher.group(1), 0, 999) : -1;
   }

   private int parseMinutesSeconds(String minutesRaw, String secondsRaw) {
      int minutes = this.clampInteger(minutesRaw, 0, 99);
      int seconds = this.clampInteger(secondsRaw, 0, 59);
      return minutes * 60 + seconds;
   }

   private String sanitizeTimerText(String raw) {
      if (raw == null) {
         return "";
      }

      String cleaned = ColorUtil.removeFormatting(raw);
      if (cleaned == null) {
         return "";
      }

      return cleaned.replace('\r', ' ').replace('\n', ' ').replaceAll("[^\\p{L}\\p{N}:\\.]+", " ").trim().toLowerCase(Locale.ROOT);
   }

   private int clampInteger(String raw, int min, int max) {
      try {
         return MathHelper.clamp(Integer.parseInt(raw), min, max);
      } catch (NumberFormatException ignored) {
         return min;
      }
   }

   private static String formatTimer(int seconds) {
      int minutes = seconds / 60;
      int secs = seconds % 60;
      return String.format("%02d:%02d", minutes, secs);
   }

   private static class HologramTarget {
      private final Entity hologram;
      private final BlockPos chestPos;
      private final int initialTimer;

      private HologramTarget(Entity hologram, BlockPos chestPos, int initialTimer) {
         this.hologram = hologram;
         this.chestPos = chestPos;
         this.initialTimer = initialTimer;
      }

      private Vec3d getChestCenter() {
         return this.chestPos.toCenterPos();
      }
   }
}
