package module;

import enums.Category;
import event.MovementEvent;
import event.PacketEvent;
import event.UseItemEvent;
import moscow.rockstar.systems.event.impl.player.InputEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import setting.ActionKeySetting;
import setting.SliderSetting;

public class KeyPearlModule extends Module {
   private final ActionKeySetting throwKeySetting = new ActionKeySetting("Use Key", "Key used to throw an ender pearl", 2, this::startThrow);
   private final SliderSetting delaySetting = new SliderSetting("Delay", "Delay between swap, use and return in ticks", 1.0, 0.0, 5.0, 1.0);
   private final ItemUseTask useTask = new ItemUseTask(this);

   public KeyPearlModule() {
      super("Click Pearl", "Throws an ender pearl with the selected key", Category.MOVEMENT);
      this.addSettings(this.throwKeySetting, this.delaySetting);
   }

   @Override
   public void onEnable() {
      this.useTask.cancel();
   }

   @Override
   public void onDisable() {
      this.useTask.cancel();
   }

   private void startThrow() {
      this.useTask.queue(Items.ENDER_PEARL, this.delaySetting.getIntValue(), null);
   }

   @Override
   public void onStartTick() {
      this.useTask.tick();
   }

   @Override
   public void onPacket(PacketEvent event) {
      this.useTask.onPacket(event);
   }

   @Override
   public void onMovement(MovementEvent event) {
      this.useTask.onMovement(event);
   }

   @Override
   public void onInput(InputEvent event) {
      this.useTask.onInput(event);
   }

   @Override
   public void onUseItem(UseItemEvent event) {
      if (this.useTask.shouldCancelWorldUse()) {
         event.setCancelled(true);
      }
   }

   @Override
   public ActionResult onUseBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
      return ItemUseTask.cancelResult(this.useTask.shouldCancelWorldUse());
   }

   @Override
   public ActionResult onUseEntity(PlayerEntity player, World world, Hand hand, Entity entity, EntityHitResult hitResult) {
      return ItemUseTask.cancelResult(this.useTask.shouldCancelWorldUse());
   }

   @Override
   public void onPlayerDeath(PlayerEntity player) {
      super.onPlayerDeath(player);
      this.useTask.cancel();
      if (this.enabledSetting != null && this.enabledSetting.getValue()) {
         this.setEnabled(false);
      }
   }
}
