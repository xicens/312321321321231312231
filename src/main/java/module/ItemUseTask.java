package module;

import enums.PacketDirection;
import event.MovementEvent;
import event.PacketEvent;
import moscow.rockstar.systems.event.impl.player.InputEvent;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

final class ItemUseTask {
   private final Module module;
   private Pending pending;

   ItemUseTask(Module module) {
      this.module = module;
   }

   boolean queue(Item item, int delayTicks, Runnable afterUse) {
      return this.queue(item, delayTicks, null, afterUse);
   }

   boolean queue(Item item, int delayTicks, UseRotation rotation, Runnable afterUse) {
      if (this.pending != null || this.module.isNotInWorld() || this.module.getScreen() != null) {
         return false;
      }
      int slot = this.findItemSlot(item);
      if (slot == -1 || this.module.getInteractionManager() == null || this.module.getInventory() == null) {
         return false;
      }
      if (this.isItemCoolingDown(slot)) {
         return false;
      }

      this.pending = new Pending(item, slot, this.module.getInventory().selectedSlot, Math.max(0, delayTicks), rotation, afterUse);
      this.pending.capture(this.module);
      return true;
   }

   void tick() {
      Pending use = this.pending;
      if (use == null) {
         return;
      }
      if (this.module.isNotInWorld() || this.module.getInteractionManager() == null || this.module.getPlayer() == null || this.module.getInventory() == null) {
         this.finish(false);
         return;
      }

      use.pause(this.module);
      if (use.delay > 0) {
         use.delay--;
         return;
      }

      if (use.fromOffhand) {
         this.tickOffhand(use);
      } else if (use.fromHotbar) {
         this.tickHotbar(use);
      } else {
         this.tickInventory(use);
      }
   }

   private void tickOffhand(Pending use) {
      switch (use.stage) {
         case 1:
            if (!this.useItem(use)) {
               this.retryOrFail(use);
               return;
            }
            this.next(use);
            return;
         case 2:
            this.finish(true);
      }
   }

   void cancel() {
      this.finish(false);
   }

   boolean isRunning() {
      return this.pending != null;
   }

   void onPacket(PacketEvent event) {
      if (event.getType() == PacketDirection.SEND && this.pending != null && this.shouldBlockPacket(event.getPacket())) {
         event.setCancelled(true);
      }
   }

   void onMovement(MovementEvent event) {
      if (this.pending != null) {
         event.getMutableVector().x = 0.0;
         event.getMutableVector().y = 0.0;
         event.getMutableVector().z = 0.0;
         if (this.module.getPlayer() != null) {
            this.module.getPlayer().setSprinting(false);
         }
      }
   }

   void onInput(InputEvent event) {
      if (this.pending == null) {
         return;
      }
      this.pending.pause(this.module);
      event.setForward(0.0F);
      event.setStrafe(0.0F);
      event.setJump(false);
      event.setSneak(false);
      event.setSprint(false);
   }

   boolean shouldCancelWorldUse() {
      return this.pending != null && !this.pending.allowWorldInteraction();
   }

   private void tickHotbar(Pending use) {
      switch (use.stage) {
         case 1:
            this.selectSlot(use.activeHotbarSlot());
            this.next(use);
            return;
         case 2:
            if (!this.useItem(use)) {
               this.retryOrFail(use);
               return;
            }
            this.next(use);
            return;
         case 3:
            this.selectSlot(use.selectedSlot);
            this.finish(true);
      }
   }

   private void tickInventory(Pending use) {
      switch (use.stage) {
         case 1:
            this.swapToHotbar(use.slot, use.selectedSlot);
            this.selectSlot(use.selectedSlot);
            this.closeHandledScreen();
            this.next(use);
            return;
         case 2:
            if (!this.useItem(use)) {
               this.retryOrFail(use);
               return;
            }
            this.next(use);
            return;
         case 3:
            this.swapToHotbar(use.slot, use.selectedSlot);
            this.selectSlot(use.selectedSlot);
            this.closeHandledScreen();
            this.finish(true);
      }
   }

   private boolean useItem(Pending use) {
      if (!use.fromOffhand) {
         this.selectSlot(use.activeHotbarSlot());
      }
      if (!this.isPendingItemReady(use)) {
         return false;
      }
      Hand hand = use.fromOffhand ? Hand.OFF_HAND : Hand.MAIN_HAND;
      ItemStack stack = hand == Hand.OFF_HAND ? this.module.getPlayer().getOffHandStack() : this.module.getPlayer().getMainHandStack();
      if (this.module.getPlayer().getItemCooldownManager().isCoolingDown(stack)) {
         return false;
      }

      UseRotation rotation = use.rotation;
      float yaw = rotation == null ? this.module.getPlayer().getYaw() : rotation.yaw(this.module);
      float pitch = rotation == null ? this.module.getPlayer().getPitch() : rotation.pitch(this.module);
      this.module.getInteractionManager().sendSequencedPacket(
         this.module.getClientWorld(), sequence -> new PlayerInteractItemC2SPacket(hand, sequence, yaw, pitch)
      );
      this.module.getPlayer().swingHand(hand);
      return true;
   }

   private void retryOrFail(Pending use) {
      if (++use.retries > 8) {
         this.finish(false);
      } else {
         use.delay = use.delayTicks;
      }
   }

   private void next(Pending use) {
      use.stage++;
      use.delay = use.delayTicks;
      use.retries = 0;
   }

   private void finish(boolean success) {
      Pending use = this.pending;
      if (use != null) {
         if (this.module.getOptions() != null) {
            this.module.getOptions().useKey.setPressed(false);
         }
         use.restore(this.module);
         Runnable afterUse = use.afterUse;
         this.pending = null;
         if (success && afterUse != null) {
            afterUse.run();
         }
         return;
      }
      this.pending = null;
   }

   private boolean shouldBlockPacket(Packet<?> packet) {
      if (packet instanceof ClickSlotC2SPacket || packet instanceof UpdateSelectedSlotC2SPacket) {
         return false;
      }
      if (packet instanceof CloseHandledScreenC2SPacket) {
         return false;
      }
      if (this.pending.allowWorldInteraction() && (packet instanceof PlayerInteractItemC2SPacket || packet instanceof HandSwingC2SPacket)) {
         return false;
      }
      return true;
   }

   private boolean isPendingItemReady(Pending use) {
      if (this.module.getPlayer() == null || this.module.getInventory() == null) {
         return false;
      }
      if (use.fromOffhand) {
         return this.module.getPlayer().getOffHandStack().isOf(use.item);
      }
      if (this.module.getInventory().selectedSlot != use.activeHotbarSlot()) {
         return false;
      }
      ItemStack stack = this.module.getPlayer().getMainHandStack();
      return stack.isOf(use.item);
   }

   private boolean isItemCoolingDown(int slot) {
      if (this.module.getPlayer() == null || slot < 0 || slot >= this.module.getPlayer().currentScreenHandler.slots.size()) {
         return false;
      }
      ItemStack stack = this.module.getPlayer().currentScreenHandler.getSlot(slot).getStack();
      return !stack.isEmpty() && this.module.getPlayer().getItemCooldownManager().isCoolingDown(stack);
   }

   private int findItemSlot(Item item) {
      if (this.module.getPlayer() == null) {
         return -1;
      }
      for (Slot slot : this.module.getPlayer().currentScreenHandler.slots) {
         if (slot.id == 45 && slot.getStack().isOf(item)) {
            return slot.id;
         }
      }
      for (Slot slot : this.module.getPlayer().currentScreenHandler.slots) {
         if (slot.id >= 36 && slot.id <= 44 && slot.getStack().isOf(item)) {
            return slot.id;
         }
      }
      for (Slot slot : this.module.getPlayer().currentScreenHandler.slots) {
         if (slot.id >= 9 && slot.id <= 35 && slot.getStack().isOf(item)) {
            return slot.id;
         }
      }
      return -1;
   }

   private void selectSlot(int hotbarSlot) {
      if (this.module.getInventory() == null || this.module.getNetworkHandler() == null) {
         return;
      }
      int clamped = Math.max(0, Math.min(8, hotbarSlot));
      this.module.getInventory().selectedSlot = clamped;
      this.module.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(clamped));
   }

   private void swapToHotbar(int slot, int hotbarSlot) {
      if (this.module.getInteractionManager() != null && this.module.getPlayer() != null && hotbarSlot >= 0 && hotbarSlot <= 8) {
         this.module.getInteractionManager().clickSlot(this.module.getPlayer().currentScreenHandler.syncId, slot, hotbarSlot, SlotActionType.SWAP, this.module.getPlayer());
      }
   }

   private void closeHandledScreen() {
      if (this.module.getNetworkHandler() != null && this.module.getPlayer() != null) {
         this.module.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(this.module.getPlayer().currentScreenHandler.syncId));
      }
      if (this.module.getScreen() instanceof InventoryScreen) {
         this.module.getClient().setScreen(null);
      }
   }

   static ActionResult cancelResult(boolean cancel) {
      return cancel ? ActionResult.FAIL : ActionResult.PASS;
   }

   interface UseRotation {
      float yaw(Module module);

      float pitch(Module module);
   }

   private static final class Pending {
      private final Item item;
      private final int slot;
      private final int selectedSlot;
      private final boolean fromOffhand;
      private final boolean fromHotbar;
      private final int delayTicks;
      private final UseRotation rotation;
      private final Runnable afterUse;
      private int stage = 1;
      private int delay;
      private int retries;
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
      private boolean movementCaptured;

      private Pending(Item item, int slot, int selectedSlot, int delayTicks, UseRotation rotation, Runnable afterUse) {
         this.item = item;
         this.slot = slot;
         this.selectedSlot = selectedSlot;
         this.fromOffhand = slot == 45;
         this.fromHotbar = slot >= 36 && slot <= 44;
         this.delayTicks = delayTicks;
         this.rotation = rotation;
         this.afterUse = afterUse;
      }

      private int activeHotbarSlot() {
         return this.fromHotbar ? this.slot - 36 : this.selectedSlot;
      }

      private boolean allowWorldInteraction() {
         return this.stage == 2;
      }

      private void capture(Module module) {
         if (module.getOptions() == null || module.getPlayer() == null) {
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
         this.movementCaptured = true;
      }

      private void pause(Module module) {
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
         }
         Vec3d velocity = module.getPlayer().getVelocity();
         module.getPlayer().setVelocity(0.0, velocity.y, 0.0);
      }

      private void restore(Module module) {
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
   }
}
