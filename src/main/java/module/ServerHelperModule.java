package module;

import enums.Category;
import enums.PacketDirection;
import event.MovementEvent;
import event.PacketEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import moscow.rockstar.mixin.minecraft.client.input.InputAccessor;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import setting.ActionKeySetting;
import setting.BooleanSetting;
import setting.ListSetting;
import setting.SliderSetting;

public class ServerHelperModule extends Module {
   private static final Pattern GPS_PATTERN = Pattern.compile("(-?\\d{1,6})\\s+(-?\\d{1,6})\\s+(-?\\d{1,6})");
   private final ListSetting modeSetting = new ListSetting("Server Type", "Select server helper mode", List.of("ReallyWorld", "HolyWorld", "FunTime"), List.of("FunTime"), false);
   private final BooleanSetting autoPointSetting = new BooleanSetting("Auto Point", "Reads event messages and shows GPS", true);
   private final BooleanSetting useStatusSetting = new BooleanSetting("Use Status", "Shows short success/fail messages", true);
   private final SliderSetting useDelaySetting = new SliderSetting("Use Delay", "Delay between swap, use and return in ticks", 1.0, 0.0, 5.0, 1.0);
   private final List<KeyUse> keyUses = new ArrayList<>();
   private PendingUse pendingUse;

   public ServerHelperModule() {
      super("ServerHelper", "Server helper ported from Rich Client", Category.PLAYER);
      this.addRichKeyUse(Items.FIREWORK_STAR, null, "Anti Flight", "Use anti-flight item", "ReallyWorld", 0);
      this.addRichKeyUse(Items.FLOWER_BANNER_PATTERN, null, "Experience Scroll", "Use experience scroll", "ReallyWorld", 0);
      this.addRichKeyUse(Items.SNOWBALL, null, "Snowball", "Use snowball", "ReallyWorld", 0);
      this.addRichKeyUse(Items.PRISMARINE_SHARD, null, "Explosive Trapka", "Use explosive trapka", "HolyWorld", 5);
      this.addRichKeyUse(Items.POPPED_CHORUS_FRUIT, null, "Regular Trapka", "Use regular trapka", "HolyWorld", 0);
      this.addRichKeyUse(Items.NETHER_STAR, null, "Stun", "Use stun item", "HolyWorld", 30);
      this.addRichKeyUse(Items.FIRE_CHARGE, null, "Explosive Item", "Use explosive item", "HolyWorld", 0);
      this.addRichKeyUse(Items.SNOWBALL, null, "Snowball", "Use snowball", "HolyWorld", 0);
      this.addRichKeyUse(Items.SNOWBALL, null, "Freeze Snowball", "Use freeze snowball", "HolyWorld", 0);
      this.addRichKeyUse(Items.JACK_O_LANTERN, null, "Jack Lantern", "Use Jack lantern", "HolyWorld", 0);
      this.addRichKeyUse(Items.EXPERIENCE_BOTTLE, null, "Exp Bottle", "Use exp bottle", "HolyWorld", 0);
      this.addRichKeyUse(Items.PINK_SHULKER_BOX, "рюкзак (i уровень)", "Backpack I", "Use backpack I", "HolyWorld", 0);
      this.addRichKeyUse(Items.BLUE_SHULKER_BOX, "рюкзак (ii уровень)", "Backpack II", "Use backpack II", "HolyWorld", 0);
      this.addRichKeyUse(Items.RED_SHULKER_BOX, "рюкзак (iii уровень)", "Backpack III", "Use backpack III", "HolyWorld", 0);
      this.addRichKeyUse(Items.PINK_SHULKER_BOX, "рюкзак (iv уровень)", "Backpack IV", "Use backpack IV", "HolyWorld", 0);
      this.addRichKeyUse(Items.SNOWBALL, null, "Snowball", "Use snowball", "FunTime", 0);
      this.addRichKeyUse(Items.SNOWBALL, "ком снега", "Snowball Com", "Use named snowball", "FunTime", 0);
      this.addRichKeyUse(Items.SNOWBALL, null, "Freeze Snowball", "Use freeze snowball", "FunTime", 0);
      this.addRichKeyUse(Items.PHANTOM_MEMBRANE, null, "God Aura", "Use god aura", "FunTime", 0);
      this.addRichKeyUse(Items.NETHERITE_SCRAP, null, "Trapka", "Use trapka", "FunTime", 0);
      this.addRichKeyUse(Items.DRIED_KELP, null, "Plast", "Use plast", "FunTime", 0);
      this.addRichKeyUse(Items.SUGAR, "явная", "Clear Dust", "Use clear dust", "FunTime", 10);
      this.addRichKeyUse(Items.FIRE_CHARGE, "огненный смерч", "Fire Swirl", "Use fire swirl", "FunTime", 10);
      this.addRichKeyUse(Items.ENDER_EYE, null, "Disorientation", "Use disorientation", "FunTime", 10);
      this.addRichKeyUse(Items.SPLASH_POTION, "отрыжки", "Potion Belch", "Use belch potion", "FunTime", 0);
      this.addRichKeyUse(Items.SPLASH_POTION, "серная", "Potion Sulfur", "Use sulfur potion", "FunTime", 0);
      this.addRichKeyUse(Items.SPLASH_POTION, "вспышка", "Potion Flash", "Use flash potion", "FunTime", 0);
      this.addRichKeyUse(Items.SPLASH_POTION, "моча флеша", "Potion Flash Urine", "Use flash urine potion", "FunTime", 0);
      this.addRichKeyUse(Items.SPLASH_POTION, "победителя", "Potion Winner", "Use winner potion", "FunTime", 0);
      this.addRichKeyUse(Items.SPLASH_POTION, "агента", "Potion Agent", "Use agent potion", "FunTime", 0);
      this.addRichKeyUse(Items.SPLASH_POTION, "медика", "Potion Medic", "Use medic potion", "FunTime", 0);
      this.addRichKeyUse(Items.SPLASH_POTION, "киллера", "Potion Killer", "Use killer potion", "FunTime", 0);
      this.addSettings(this.modeSetting, this.autoPointSetting, this.useStatusSetting, this.useDelaySetting);

      for (KeyUse keyUse : this.keyUses) {
         this.addSetting(keyUse.setting);
      }
   }

   private void addRichKeyUse(Item item, String searchName, String name, String description, String serverMode, int cooldownTicks) {
      ActionKeySetting setting = new ActionKeySetting(name, description, -1);
      setting.setVisibilitySupplier(() -> this.modeSetting.isSelected(serverMode));
      this.keyUses.add(new KeyUse(item, normalize(searchName), setting, cooldownTicks));
   }

   @Override
   public void onEnable() {
      this.resetKeys();
   }

   @Override
   public void onDisable() {
      this.resetKeys();
   }

   @Override
   public void onEndTick() {
      if (this.isNotInWorld()) {
         this.resetKeys();
         return;
      }

      if (this.pendingUse != null) {
         this.tickPendingUse();
         return;
      }

      for (KeyUse keyUse : this.keyUses) {
         if (keyUse.cooldown > 0) {
            keyUse.cooldown--;
         }

         boolean pressed = keyUse.setting.isPressed();
         if (pressed && !keyUse.wasPressed && keyUse.cooldown <= 0 && this.getScreen() == null) {
            if (this.queueUseItem(keyUse)) {
               keyUse.cooldown = keyUse.cooldownTicks;
            }
         }
         keyUse.wasPressed = pressed;
      }
   }

   @Override
   public void onPacket(PacketEvent event) {
      if (event.getType() == PacketDirection.SEND && this.pendingUse != null && this.shouldBlockPacket(event.getPacket())) {
         event.setCancelled(true);
         return;
      }

      if (event.getType() != PacketDirection.RECEIVE || !this.autoPointSetting.getValue()) {
         return;
      }
      if (event.getPacket() instanceof GameMessageS2CPacket packet) {
         this.tryHandleGps(packet.content());
      }
   }

   @Override
   public void onMovement(MovementEvent event) {
      if (this.pendingUse != null) {
         this.pendingUse.pauseMovement(this);
         event.getMutableVector().x = 0.0;
         event.getMutableVector().y = 0.0;
         event.getMutableVector().z = 0.0;
         if (this.getPlayer() != null) {
            this.getPlayer().setSprinting(false);
         }
      }
   }

   @Override
   public void onInput(moscow.rockstar.systems.event.impl.player.InputEvent event) {
      if (this.pendingUse == null) {
         return;
      }

      this.pendingUse.pauseMovement(this);
      event.setForward(0.0F);
      event.setStrafe(0.0F);
      event.setJump(false);
      event.setSneak(false);
      event.setSprint(false);
   }

   private boolean shouldBlockPacket(Packet<?> packet) {
      if (packet instanceof ClickSlotC2SPacket || packet instanceof UpdateSelectedSlotC2SPacket) {
         return false;
      }
      if (packet instanceof CloseHandledScreenC2SPacket) {
         return false;
      }
      if (this.pendingUse.allowWorldInteraction() && (packet instanceof PlayerInteractItemC2SPacket || packet instanceof HandSwingC2SPacket)) {
         return false;
      }
      return true;
   }

   @Override
   public void onUseItem(event.UseItemEvent event) {
      if (this.pendingUse != null && !this.pendingUse.allowWorldInteraction()) {
         event.setCancelled(true);
      }
   }

   @Override
   public ActionResult onUseBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
      return this.pendingUse != null && !this.pendingUse.allowWorldInteraction() ? ActionResult.FAIL : ActionResult.PASS;
   }

   @Override
   public ActionResult onUseEntity(PlayerEntity player, World world, Hand hand, Entity entity, EntityHitResult hitResult) {
      return this.pendingUse != null && !this.pendingUse.allowWorldInteraction() ? ActionResult.FAIL : ActionResult.PASS;
   }

   private void tryHandleGps(Text text) {
      String raw = text == null ? "" : normalize(text.getString());
      if (raw.isBlank()) {
         return;
      }
      Matcher matcher = GPS_PATTERN.matcher(raw);
      while (matcher.find()) {
         String x = matcher.group(1);
         String y = matcher.group(2);
         String z = matcher.group(3);
         if (looksLikeCoordinates(x, y, z)) {
            this.sendChatMessage("Assist: event GPS -> " + x + " " + y + " " + z);
            return;
         }
      }
   }

   private boolean looksLikeCoordinates(String x, String y, String z) {
      try {
         int ix = Integer.parseInt(x);
         int iy = Integer.parseInt(y);
         int iz = Integer.parseInt(z);
         return Math.abs(ix) <= 30000000 && Math.abs(iy) <= 512 && Math.abs(iz) <= 30000000;
      } catch (NumberFormatException exception) {
         return false;
      }
   }

   private boolean queueUseItem(KeyUse keyUse) {
      int slot = this.findItemSlot(keyUse.item, keyUse.searchName);
      if (slot == -1 || this.getInteractionManager() == null || this.getPlayer() == null) {
         this.showStatus(false, keyUse.setting.getName());
         return false;
      }
      if (this.isItemCoolingDown(slot)) {
         return false;
      }

      this.pendingUse = new PendingUse(keyUse, slot, this.getInventory().selectedSlot, Math.max(0L, this.useDelaySetting.getIntValue()));
      this.pendingUse.stage = PendingUse.MOVE_TO_ACTIVE_SLOT;
      this.pendingUse.captureMovement(this);
      this.pendingUse.pauseMovement(this);
      return true;
   }

   private void tickPendingUse() {
      PendingUse use = this.pendingUse;
      if (use == null) {
         return;
      }
      if (this.isNotInWorld() || this.getInteractionManager() == null || this.getPlayer() == null || this.getInventory() == null) {
         this.cancelPendingUse(use, false);
         return;
      }

      use.pauseMovement(this);
      if (use.delay > 0) {
         use.delay--;
         return;
      }

      switch (use.stage) {
         case PendingUse.MOVE_TO_ACTIVE_SLOT:
            this.movePendingItemToActiveSlot(use);
            this.nextPendingStage(use);
            return;
         case PendingUse.CLOSE_FOR_USE:
            this.closeInventoryScreen();
            this.nextPendingStage(use);
            return;
         case PendingUse.USE_ITEM:
            if (!this.usePendingItem(use)) {
               this.retryOrCancel(use);
               return;
            }
            use.retries = 0;
            this.nextPendingStage(use);
            return;
         case PendingUse.VERIFY_USED:
            if (!this.wasItemUsed(use)) {
               use.stage = PendingUse.USE_ITEM;
               this.retryOrCancel(use);
               return;
            }
            use.retries = 0;
            this.nextPendingStage(use);
            return;
         case PendingUse.OPEN_RESTORE:
            this.closeInventoryScreen();
            this.nextPendingStage(use);
            return;
         case PendingUse.RESTORE_ITEM:
            this.restorePendingItem(use);
            this.nextPendingStage(use);
            return;
         case PendingUse.CLOSE_DONE:
            this.closeInventoryScreen();
            this.cancelPendingUse(use, true);
      }
   }

   private boolean usePendingItem(PendingUse use) {
      this.selectSlot(use.activeHotbarSlot());
      if (!this.isPendingItemReady(use)) {
         return false;
      }
      Hand hand = Hand.MAIN_HAND;
      ItemStack stack = this.getPlayer().getMainHandStack();
      if (this.getPlayer().getItemCooldownManager().isCoolingDown(stack)) {
         this.cancelPendingUse(use, false);
         return false;
      }

      use.beforeUseStack = stack.copy();
      use.used = false;
      ActionResult result = this.getInteractionManager().interactItem(this.getPlayer(), hand);
      use.used = result != ActionResult.FAIL && result != ActionResult.PASS;
      this.getPlayer().swingHand(hand);
      return true;
   }

   private boolean wasItemUsed(PendingUse use) {
      if (use.used) {
         return true;
      }
      ItemStack current = this.getPlayer().getMainHandStack();
      if (!ItemStack.areItemsAndComponentsEqual(current, use.beforeUseStack) || current.getCount() < use.beforeUseStack.getCount()) {
         return true;
      }
      return !current.isEmpty() && this.getPlayer().getItemCooldownManager().isCoolingDown(current);
   }

   private void retryOrCancel(PendingUse use) {
      if (++use.retries > 8) {
         this.cancelPendingUse(use, false);
      } else {
         use.delay = Math.max(1, this.useDelaySetting.getIntValue());
      }
   }

   private void nextPendingStage(PendingUse use) {
      use.stage++;
      use.delay = Math.max(1, this.useDelaySetting.getIntValue());
   }

   private void movePendingItemToActiveSlot(PendingUse use) {
      this.selectSlot(use.selectedSlot);
      if (use.slot != use.selectedSlot + 36) {
         this.swapToHotbar(use.slot, use.selectedSlot);
      }
   }

   private void restorePendingItem(PendingUse use) {
      this.selectSlot(use.selectedSlot);
      if (use.slot != use.selectedSlot + 36) {
         this.swapToHotbar(use.slot, use.selectedSlot);
      }
   }

   private void swapToHotbar(int slot, int hotbarSlot) {
      if (this.getInteractionManager() != null && this.getPlayer() != null && hotbarSlot >= 0 && hotbarSlot <= 8) {
         int syncId = this.getPlayer().currentScreenHandler.syncId;
         this.getInteractionManager().clickSlot(syncId, slot, hotbarSlot, SlotActionType.SWAP, this.getPlayer());
      }
   }

   private boolean isPendingItemReady(PendingUse use) {
      if (this.getPlayer() == null || this.getInventory() == null) {
         return false;
      }
      if (this.getInventory().selectedSlot != use.activeHotbarSlot()) {
         return false;
      }
      ItemStack stack = this.getPlayer().getMainHandStack();
      return stack.isOf(use.keyUse.item) && this.matchesSearch(stack, use.keyUse.searchName);
   }

   private boolean isItemCoolingDown(int slot) {
      if (this.getPlayer() == null || slot < 0 || slot >= this.getPlayer().currentScreenHandler.slots.size()) {
         return false;
      }
      ItemStack stack = this.getPlayer().currentScreenHandler.getSlot(slot).getStack();
      return !stack.isEmpty() && this.getPlayer().getItemCooldownManager().isCoolingDown(stack);
   }

   private void openInventoryScreen() {
      if (!(this.getScreen() instanceof InventoryScreen) && this.getPlayer() != null) {
         this.getClient().setScreen(new InventoryScreen(this.getPlayer()));
      }
   }

   private void closeInventoryScreen() {
      if (this.getNetworkHandler() != null && this.getPlayer() != null) {
         this.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(this.getPlayer().currentScreenHandler.syncId));
      }
      if (this.getScreen() instanceof InventoryScreen) {
         this.getClient().setScreen(null);
      }
   }

   private void cancelPendingUse(PendingUse use, boolean success) {
      if (use != null) {
         if (this.getOptions() != null) {
            this.getOptions().useKey.setPressed(false);
         }
         use.restoreMovement(this);
         this.showStatus(success, use.keyUse.setting.getName());
      }
      this.pendingUse = null;
   }

   private void showStatus(boolean success, String name) {
      if (!this.useStatusSetting.getValue()) {
         return;
      }
      this.sendChatMessage(success ? "Assist: used " + name : "Assist: failed " + name);
   }

   private void selectSlot(int hotbarSlot) {
      if (this.getInventory() == null || this.getNetworkHandler() == null) {
         return;
      }
      int clamped = Math.max(0, Math.min(8, hotbarSlot));
      this.getInventory().selectedSlot = clamped;
      this.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(clamped));
   }

   private int findItemSlot(Item item, String searchName) {
      if (this.getPlayer() == null) {
         return -1;
      }
      for (Slot slot : this.getPlayer().currentScreenHandler.slots) {
         if (slot.id >= 36 && slot.id <= 44 && this.matchesStack(slot.getStack(), item, searchName)) {
            return slot.id;
         }
      }
      for (Slot slot : this.getPlayer().currentScreenHandler.slots) {
         if (slot.id >= 9 && slot.id <= 35 && this.matchesStack(slot.getStack(), item, searchName)) {
            return slot.id;
         }
      }
      for (Slot slot : this.getPlayer().currentScreenHandler.slots) {
         if (slot.id == 45 && this.matchesStack(slot.getStack(), item, searchName)) {
            return slot.id;
         }
      }
      return -1;
   }

   private boolean matchesStack(ItemStack stack, Item item, String searchName) {
      return !stack.isEmpty() && stack.getItem() == item && this.matchesSearch(stack, searchName);
   }

   private boolean matchesSearch(ItemStack stack, String searchName) {
      if (searchName == null || searchName.isBlank()) {
         return true;
      }
      String name = normalize(stack.getName().getString());
      return name.contains(searchName);
   }

   private static String normalize(String text) {
      return text == null ? "" : text.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
   }

   private void resetKeys() {
      if (this.pendingUse != null) {
         this.pendingUse.restoreMovement(this);
      }
      this.pendingUse = null;
      for (KeyUse keyUse : this.keyUses) {
         keyUse.wasPressed = false;
         keyUse.cooldown = 0;
      }
   }

   public List<KeyUse> getKeyUses() {
      return this.keyUses;
   }

   public boolean isBusy() {
      return this.pendingUse != null;
   }

   public static final class KeyUse {
      private final Item item;
      private final String searchName;
      private final ActionKeySetting setting;
      private final int cooldownTicks;
      private boolean wasPressed;
      private int cooldown;

      private KeyUse(Item item, String searchName, ActionKeySetting setting, int cooldownTicks) {
         this.item = item;
         this.searchName = searchName;
         this.setting = setting;
         this.cooldownTicks = cooldownTicks;
      }

      public Item getItem() {
         return this.item;
      }

      public String getSearchName() {
         return this.searchName;
      }

      public ActionKeySetting getSetting() {
         return this.setting;
      }

      public int getCooldownTicks() {
         return this.cooldownTicks;
      }
   }

   private static final class PendingUse {
      private static final int OPEN_INVENTORY = 1;
      private static final int MOVE_TO_ACTIVE_SLOT = 2;
      private static final int CLOSE_FOR_USE = 3;
      private static final int USE_ITEM = 4;
      private static final int VERIFY_USED = 5;
      private static final int OPEN_RESTORE = 6;
      private static final int RESTORE_ITEM = 7;
      private static final int CLOSE_DONE = 8;
      private final KeyUse keyUse;
      private int slot;
      private final int selectedSlot;
      private final long delayMs;
      private final boolean fromOffhand;
      private final boolean fromHotbar;
      private long nextActionAt;
      private int stage;
      private int delay;
      private boolean forward;
      private boolean back;
      private boolean left;
      private boolean right;
      private boolean jump;
      private boolean sprint;
      private boolean sneak;
      private boolean attack;
      private boolean usePressed;
      private boolean inventory;
      private boolean swapHands;
      private boolean drop;
      private boolean pickItem;
      private boolean playerSprinting;
      private ItemStack originalSelectedStack = ItemStack.EMPTY;
      private ItemStack beforeUseStack = ItemStack.EMPTY;
      private boolean movementCaptured;
      private boolean inventoryWasOpen;
      private boolean used;
      private int retries;
      private int returnRetries;

      private PendingUse(KeyUse keyUse, int slot, int selectedSlot, long delayMs) {
         this.keyUse = keyUse;
         this.slot = slot;
         this.selectedSlot = selectedSlot;
         this.delayMs = delayMs;
         this.fromOffhand = slot == 45;
         this.fromHotbar = slot >= 36 && slot <= 44;
      }

      private int activeHotbarSlot() {
         return this.selectedSlot;
      }

      private boolean ready() {
         return System.currentTimeMillis() >= this.nextActionAt;
      }

      private void waitDelay() {
         this.nextActionAt = System.currentTimeMillis() + this.delayMs;
      }

      private void clearDelay() {
         this.nextActionAt = 0L;
      }

      private void captureMovement(ServerHelperModule module) {
         if (module.getOptions() == null || module.getPlayer() == null || module.getInventory() == null) {
            return;
         }
         this.forward = module.getOptions().forwardKey.isPressed();
         this.back = module.getOptions().backKey.isPressed();
         this.left = module.getOptions().leftKey.isPressed();
         this.right = module.getOptions().rightKey.isPressed();
         this.jump = module.getOptions().jumpKey.isPressed();
         this.sprint = module.getOptions().sprintKey.isPressed();
         this.sneak = module.getOptions().sneakKey.isPressed();
         this.attack = module.getOptions().attackKey.isPressed();
         this.usePressed = module.getOptions().useKey.isPressed();
         this.inventory = module.getOptions().inventoryKey.isPressed();
         this.swapHands = module.getOptions().swapHandsKey.isPressed();
         this.drop = module.getOptions().dropKey.isPressed();
         this.pickItem = module.getOptions().pickItemKey.isPressed();
         this.playerSprinting = module.getPlayer().isSprinting();
         this.inventoryWasOpen = module.getScreen() instanceof InventoryScreen;
         this.originalSelectedStack = module.getInventory().getStack(this.selectedSlot).copy();
         this.movementCaptured = true;
      }

      private void pauseMovement(ServerHelperModule module) {
         if (module.getOptions() == null || module.getPlayer() == null) {
            return;
         }
         module.getOptions().forwardKey.setPressed(false);
         module.getOptions().backKey.setPressed(false);
         module.getOptions().leftKey.setPressed(false);
         module.getOptions().rightKey.setPressed(false);
         module.getOptions().jumpKey.setPressed(false);
         module.getOptions().sprintKey.setPressed(false);
         module.getOptions().sneakKey.setPressed(false);
         module.getOptions().attackKey.setPressed(false);
         module.getOptions().useKey.setPressed(false);
         module.getOptions().inventoryKey.setPressed(false);
         module.getOptions().swapHandsKey.setPressed(false);
         module.getOptions().dropKey.setPressed(false);
         module.getOptions().pickItemKey.setPressed(false);
         module.getPlayer().setSprinting(false);
         module.getPlayer().setSneaking(false);
         module.getPlayer().sidewaysSpeed = 0.0F;
         module.getPlayer().forwardSpeed = 0.0F;
         module.getPlayer().upwardSpeed = 0.0F;
         if (module.getClientPlayer() != null) {
            module.getClientPlayer().input.movementForward = 0.0F;
            module.getClientPlayer().input.movementSideways = 0.0F;
            try {
               InputAccessor accessor = (InputAccessor)module.getClientPlayer().input;
               accessor.setInput(new PlayerInput(false, false, false, false, false, false, false));
            } catch (Throwable ignored) {
            }
         }
         Vec3d velocity = module.getPlayer().getVelocity();
         module.getPlayer().setVelocity(0.0, velocity.y, 0.0);
      }

      private void restoreMovement(ServerHelperModule module) {
         if (!this.movementCaptured || module.getOptions() == null || module.getPlayer() == null) {
            return;
         }
         module.getOptions().forwardKey.setPressed(this.forward);
         module.getOptions().backKey.setPressed(this.back);
         module.getOptions().leftKey.setPressed(this.left);
         module.getOptions().rightKey.setPressed(this.right);
         module.getOptions().jumpKey.setPressed(this.jump);
         module.getOptions().sprintKey.setPressed(this.sprint);
         module.getOptions().sneakKey.setPressed(this.sneak);
         module.getOptions().attackKey.setPressed(this.attack);
         module.getOptions().useKey.setPressed(this.usePressed);
         module.getOptions().inventoryKey.setPressed(this.inventory);
         module.getOptions().swapHandsKey.setPressed(this.swapHands);
         module.getOptions().dropKey.setPressed(this.drop);
         module.getOptions().pickItemKey.setPressed(this.pickItem);
         module.getPlayer().setSprinting(this.playerSprinting || this.sprint);
         this.movementCaptured = false;
      }

      private boolean allowWorldInteraction() {
         return this.stage == USE_ITEM;
      }
   }
}
