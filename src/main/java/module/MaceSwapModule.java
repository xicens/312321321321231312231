package module;

import enums.Category;
import event.RotationEvent;
import event.UseItemEvent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import setting.SliderSetting;

public class MaceSwapModule extends Module {
   private final SliderSetting returnDelaySetting = new SliderSetting("Return Delay", "Delay before swapping the mace back in seconds", 3.0, 0.0, 100.0, 1.0, "s", 0);
   private boolean returning = false;
   private int previousSlot = -1;
   private int sourceContainerSlot = -1;
   private long returnDeadline = 0L;
   private int pendingMaceSwapTicks;
   private boolean temporaryInventorySwap;

   public MaceSwapModule() {
      super("Mace Helper", "Swaps to a mace after a sword hit or after using a wind charge", Category.COMBAT);
      this.addSetting(this.returnDelaySetting);
   }

   @Override
   public void onEnable() {
      this.returning = false;
      this.previousSlot = -1;
      this.sourceContainerSlot = -1;
      this.returnDeadline = 0L;
      this.pendingMaceSwapTicks = 0;
      this.temporaryInventorySwap = false;
   }

   @Override
   public void onDisable() {
      this.finishReturn();
      this.returning = false;
      this.previousSlot = -1;
      this.sourceContainerSlot = -1;
      this.returnDeadline = 0L;
      this.pendingMaceSwapTicks = 0;
      this.temporaryInventorySwap = false;
   }

   @Override
   public void onUseItem(UseItemEvent event) {
      if (mc.player != null && event.getHand() == Hand.MAIN_HAND && !this.returning) {
         ItemStack stack = mc.player.getMainHandStack();
         if (!stack.isOf(Items.WIND_CHARGE)) {
            return;
         }

         if (this.findMaceHotbarSlot() != -1 || this.findMaceContainerSlot() != -1) {
            this.pendingMaceSwapTicks = 2;
         }
      }
   }

   @Override
   public void onEndTick() {
      if (mc.player == null || mc.options == null || this.getScreen() != null) {
         this.pendingMaceSwapTicks = 0;
         return;
      }

      if (this.pendingMaceSwapTicks > 0) {
         this.pendingMaceSwapTicks--;
         if (this.pendingMaceSwapTicks == 0) {
            this.startTemporarySwap();
         }
      }

      if (this.returning && this.returnDeadline > 0L && System.currentTimeMillis() >= this.returnDeadline) {
         this.finishReturn();
      }
   }

   private void startTemporarySwap() {
      if (this.returning) {
         return;
      }
      if (mc.player != null) {
         this.previousSlot = mc.player.getInventory().selectedSlot;
         this.sourceContainerSlot = -1;
         this.temporaryInventorySwap = false;
         boolean selected = this.moveOrSelectMace();
         if (!selected) {
            this.returning = false;
            this.previousSlot = -1;
            this.sourceContainerSlot = -1;
            this.returnDeadline = 0L;
            return;
         }

         this.returning = true;
         this.returnDeadline = System.currentTimeMillis() + Math.max(0L, this.returnDelaySetting.getIntValue()) * 1000L;
      }
   }

   private void selectSlot(int slot) {
      if (mc.player != null) {
         int clamped = Math.max(0, Math.min(8, slot));
         mc.player.getInventory().selectedSlot = clamped;
         if (this.getNetworkHandler() != null) {
            this.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(clamped));
         }
      }
   }

   private int findMaceHotbarSlot() {
      if (mc.player == null) {
         return -1;
      }

      PlayerInventory inventory = mc.player.getInventory();
      for (int i = 0; i < 9; i++) {
         ItemStack stack = inventory.getStack(i);
         if (stack.getItem() == Items.MACE) {
            return i;
         }
      }
      return -1;
   }

   private int findMaceContainerSlot() {
      if (this.getPlayer() == null) {
         return -1;
      }
      for (Slot slot : this.getPlayer().currentScreenHandler.slots) {
         if (slot.id >= 9 && slot.id <= 44 && slot.getStack().getItem() == Items.MACE) {
            return slot.id;
         }
      }
      return -1;
   }

   private boolean moveOrSelectMace() {
      if (mc.player == null || this.getInteractionManager() == null) {
         return false;
      }
      int hotbarSlot = this.findMaceHotbarSlot();
      if (hotbarSlot != -1) {
         this.selectSlot(hotbarSlot);
         return true;
      }

      int containerSlot = this.findMaceContainerSlot();
      if (containerSlot == -1) {
         return false;
      }

      int selected = mc.player.getInventory().selectedSlot;
      this.sourceContainerSlot = containerSlot;
      this.getInteractionManager().clickSlot(mc.player.currentScreenHandler.syncId, containerSlot, selected, SlotActionType.SWAP, mc.player);
      this.temporaryInventorySwap = true;
      this.selectSlot(selected);
      return true;
   }

   public boolean selectMaceAfterWindCharge() {
      this.startTemporarySwap();
      return this.returning;
   }

   @Override
   public void onRotation(RotationEvent event) {
   }

   @Override
   public void onAttackEntity(net.minecraft.entity.player.PlayerEntity playerentity, net.minecraft.world.World world, Hand hand, net.minecraft.entity.Entity entity, net.minecraft.util.hit.EntityHitResult entityhitresult) {
   }

   private void finishReturn() {
      if (mc.player == null || this.previousSlot == -1) {
         this.returning = false;
         this.previousSlot = -1;
         this.sourceContainerSlot = -1;
         this.returnDeadline = 0L;
         this.temporaryInventorySwap = false;
         return;
      }

      if (this.temporaryInventorySwap && this.sourceContainerSlot != -1 && this.getInteractionManager() != null) {
         this.getInteractionManager().clickSlot(mc.player.currentScreenHandler.syncId, this.sourceContainerSlot, this.previousSlot, SlotActionType.SWAP, mc.player);
      }

      this.selectSlot(this.previousSlot);
      this.returning = false;
      this.previousSlot = -1;
      this.sourceContainerSlot = -1;
      this.returnDeadline = 0L;
      this.temporaryInventorySwap = false;
   }
}
