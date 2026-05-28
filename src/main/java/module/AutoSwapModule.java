package module;

import enums.Category;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import setting.ActionKeySetting;
import setting.ListSetting;

public class AutoSwapModule extends Module {
   private enum SwapPhase {
      READY,
      SLOWING_DOWN,
      WAITING_STOP,
      SWAP,
      SPEEDING_UP
   }

   private final ListSetting modeSetting = new ListSetting("Mode", "Swap behavior", List.of("Default", "Legit"), List.of("Default"), false);
   private final ListSetting firstItemSetting = new ListSetting(
      "Primary Item",
      "First offhand item for swapping",
      List.of("Totem of Undying", "Player Head", "Golden Apple", "Shield"),
      List.of("Totem of Undying"),
      false
   );
   private final ListSetting secondItemSetting = new ListSetting(
      "Secondary Item",
      "Second offhand item for swapping",
      List.of("Totem of Undying", "Player Head", "Golden Apple", "Shield"),
      List.of("Shield"),
      false
   );
   private final ActionKeySetting bindSetting = new ActionKeySetting("Swap Key", "Swap selected items in offhand", -1);
   private boolean wasBindPressed;
   private SwapPhase swapPhase = SwapPhase.READY;
   private long actionStartTime;
   private int pendingContainerSlot = -1;
   private boolean keysOverridden;
   private boolean wasForwardPressed;
   private boolean wasBackPressed;
   private boolean wasLeftPressed;
   private boolean wasRightPressed;
   private boolean wasJumpPressed;

   public AutoSwapModule() {
      super("Auto Swap", "Rich-style offhand swap for selected items", Category.COMBAT);
      this.addSettings(this.modeSetting, this.firstItemSetting, this.secondItemSetting, this.bindSetting);
   }

   @Override
   public void onEnable() {
      this.resetState();
      this.wasBindPressed = false;
   }

   @Override
   public void onDisable() {
      this.resetState();
      this.wasBindPressed = false;
   }

   @Override
   public void onEndTick() {
      if (this.isNotInWorld() || mc.options == null || this.getInteractionManager() == null || this.getPlayer() == null) {
         this.resetState();
         this.wasBindPressed = false;
         return;
      }

      boolean pressed = this.bindSetting.isPressed();
      if (pressed && !this.wasBindPressed && this.swapPhase == SwapPhase.READY && this.getScreen() == null) {
         int containerSlot = this.findPreferredContainerSlot();
         if (containerSlot != -1) {
            if (this.modeSetting.isSelected("Legit")) {
               this.startLegitSwap(containerSlot);
            } else {
               this.swapToOffhand(containerSlot);
            }
         }
      }
      this.wasBindPressed = pressed;

      if (this.swapPhase != SwapPhase.READY) {
         this.processLegitSwap();
      }
   }

   private void startLegitSwap(int containerSlot) {
      if (mc.player == null || mc.options == null) {
         return;
      }
      this.pendingContainerSlot = containerSlot;
      this.wasForwardPressed = this.isPhysicalKeyPressed(mc.options.forwardKey);
      this.wasBackPressed = this.isPhysicalKeyPressed(mc.options.backKey);
      this.wasLeftPressed = this.isPhysicalKeyPressed(mc.options.leftKey);
      this.wasRightPressed = this.isPhysicalKeyPressed(mc.options.rightKey);
      this.wasJumpPressed = this.isPhysicalKeyPressed(mc.options.jumpKey);
      this.swapPhase = SwapPhase.SLOWING_DOWN;
      this.actionStartTime = System.currentTimeMillis();
      this.keysOverridden = false;
   }

   private void processLegitSwap() {
      if (mc.player == null || mc.options == null || this.getScreen() != null) {
         this.resetState();
         return;
      }

      long elapsed = System.currentTimeMillis() - this.actionStartTime;
      switch (this.swapPhase) {
         case SLOWING_DOWN -> {
            this.stopMovement();
            if (!this.keysOverridden) {
               this.overrideKeys(false, false, false, false, false);
               this.keysOverridden = true;
            }
            if (elapsed >= 15L) {
               this.swapPhase = SwapPhase.WAITING_STOP;
            }
         }
         case WAITING_STOP -> {
            this.stopMovement();
            double velocityX = Math.abs(mc.player.getVelocity().x);
            double velocityZ = Math.abs(mc.player.getVelocity().z);
            if (velocityX < 0.01 && velocityZ < 0.01 || elapsed >= 80L) {
               this.swapPhase = SwapPhase.SWAP;
            }
         }
         case SWAP -> {
            if (this.pendingContainerSlot != -1) {
               this.swapToOffhand(this.pendingContainerSlot);
            }
            this.pendingContainerSlot = -1;
            this.swapPhase = SwapPhase.SPEEDING_UP;
            this.actionStartTime = System.currentTimeMillis();
            if (this.keysOverridden) {
               this.restoreKeyStates();
            }
         }
         case SPEEDING_UP -> {
            long speedupElapsed = System.currentTimeMillis() - this.actionStartTime;
            float progress = Math.min(1.0F, speedupElapsed / 45.0F);
            if (mc.player.input != null) {
               boolean forward = this.isPhysicalKeyPressed(mc.options.forwardKey);
               float targetForward = forward ? 1.0F : 0.0F;
               mc.player.input.movementForward = this.lerp(mc.player.input.movementForward, targetForward * progress, 0.35F);
               if (progress > 0.5F && forward && !mc.player.isSprinting()) {
                  mc.player.setSprinting(true);
               }
            }
            if (speedupElapsed >= 55L) {
               this.resetState();
            }
         }
         case READY -> {
         }
      }
   }

   private void stopMovement() {
      if (mc.player == null) {
         return;
      }
      mc.player.input.movementForward = 0.0F;
      mc.player.input.movementSideways = 0.0F;
      mc.player.setVelocity(0.0, mc.player.getVelocity().y, 0.0);
      if (mc.player.isSprinting()) {
         mc.player.setSprinting(false);
      }
   }

   private void swapToOffhand(int containerSlot) {
      if (this.getInteractionManager() != null && this.getPlayer() != null && containerSlot >= 9 && containerSlot <= 44) {
         this.getInteractionManager().clickSlot(this.getPlayer().currentScreenHandler.syncId, containerSlot, 40, SlotActionType.SWAP, this.getPlayer());
      }
   }

   private int findPreferredContainerSlot() {
      Item first = this.getItemByType(this.firstItemSetting.getFirst());
      Item second = this.getItemByType(this.secondItemSetting.getFirst());
      Item offhand = this.getPlayer().getOffHandStack().getItem();

      if (offhand == first) {
         int secondSlot = this.findBestContainerSlot(second);
         if (secondSlot != -1) {
            return secondSlot;
         }
      }

      if (offhand == second) {
         int firstSlot = this.findBestContainerSlot(first);
         if (firstSlot != -1) {
            return firstSlot;
         }
      }

      if (offhand != first) {
         int firstSlot = this.findBestContainerSlot(first);
         if (firstSlot != -1) {
            return firstSlot;
         }
      }

      if (offhand != second) {
         return this.findBestContainerSlot(second);
      }
      return -1;
   }

   private int findBestContainerSlot(Item item) {
      if (item == null || item == Items.AIR || this.getPlayer() == null) {
         return -1;
      }
      return this.getPlayer().currentScreenHandler.slots.stream()
         .filter(slot -> slot.id >= 9 && slot.id <= 44)
         .filter(slot -> slot.getStack().getItem() == item)
         .max(Comparator.comparingInt(slot -> this.slotPriority(slot.id) + this.enchantPriority(slot.getStack())))
         .map(slot -> slot.id)
         .orElse(-1);
   }

   private int slotPriority(int containerSlot) {
      return containerSlot >= 36 && containerSlot <= 44 ? 1000 - containerSlot : 100 - containerSlot;
   }

   private int enchantPriority(ItemStack stack) {
      return stack.hasEnchantments() ? 50 : 0;
   }

   private Item getItemByType(String type) {
      return switch (type) {
         case "Totem of Undying" -> Items.TOTEM_OF_UNDYING;
         case "Player Head" -> Items.PLAYER_HEAD;
         case "Golden Apple" -> Items.GOLDEN_APPLE;
         case "Shield" -> Items.SHIELD;
         default -> Items.AIR;
      };
   }

   private boolean isPhysicalKeyPressed(KeyBinding keyBinding) {
      return mc != null && mc.getWindow() != null && InputUtil.isKeyPressed(mc.getWindow().getHandle(), keyBinding.getDefaultKey().getCode());
   }

   private void overrideKeys(boolean forward, boolean back, boolean left, boolean right, boolean jump) {
      mc.options.forwardKey.setPressed(forward);
      mc.options.backKey.setPressed(back);
      mc.options.leftKey.setPressed(left);
      mc.options.rightKey.setPressed(right);
      mc.options.jumpKey.setPressed(jump);
   }

   private void restoreKeyStates() {
      mc.options.forwardKey.setPressed(this.wasForwardPressed && this.isPhysicalKeyPressed(mc.options.forwardKey));
      mc.options.backKey.setPressed(this.wasBackPressed && this.isPhysicalKeyPressed(mc.options.backKey));
      mc.options.leftKey.setPressed(this.wasLeftPressed && this.isPhysicalKeyPressed(mc.options.leftKey));
      mc.options.rightKey.setPressed(this.wasRightPressed && this.isPhysicalKeyPressed(mc.options.rightKey));
      mc.options.jumpKey.setPressed(this.wasJumpPressed && this.isPhysicalKeyPressed(mc.options.jumpKey));
      this.keysOverridden = false;
   }

   private float lerp(float start, float end, float delta) {
      return start + (end - start) * delta;
   }

   private void resetState() {
      if (this.keysOverridden && mc != null && mc.options != null) {
         this.restoreKeyStates();
      }
      this.swapPhase = SwapPhase.READY;
      this.actionStartTime = 0L;
      this.pendingContainerSlot = -1;
      this.keysOverridden = false;
   }

   public boolean T() {
      return false;
   }

   public void U() {
      this.resetState();
   }

   public void S(int slot, SlotActionType actionType) {
   }

   public void M(Object context) {
   }
}
