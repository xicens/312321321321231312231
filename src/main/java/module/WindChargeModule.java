package module;

import core.ClientMain;
import enums.Category;
import event.MovementEvent;
import event.PacketEvent;
import event.UseItemEvent;
import moscow.rockstar.Rockstar;
import moscow.rockstar.systems.event.impl.player.InputEvent;
import moscow.rockstar.systems.modules.modules.xicens.XicensMaceHelper;
import moscow.rockstar.utility.game.EntityUtility;
import moscow.rockstar.utility.rotations.RotationMath;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.World;
import setting.ActionKeySetting;
import setting.SliderSetting;

public class WindChargeModule extends Module {
   private final ActionKeySetting throwKeySetting = new ActionKeySetting("Use Key", "Key used to throw a wind charge", 66, this::startThrow);
   private final SliderSetting delaySetting = new SliderSetting("Delay", "Delay between swap, use and return in ticks", 1.0, 0.0, 5.0, 1.0);
   private final ItemUseTask useTask = new ItemUseTask(this);

   public WindChargeModule() {
      super("Wind Charge", "Throws a wind charge with the selected key", Category.MOVEMENT);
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
      this.useTask.queue(Items.WIND_CHARGE, this.delaySetting.getIntValue(), new WindChargeRotation(), this::selectMaceAfterWindCharge);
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

   private void selectMaceAfterWindCharge() {
      MaceSwapModule mace = ClientMain.getInstance().getModuleManager().<MaceSwapModule>getModule(MaceSwapModule.class);
      if (mace != null && (mace.isEnabled() || this.isGuiMaceHelperEnabled())) {
         if (!mace.isEnabled()) {
            mace.setEnabled(true);
         }
         mace.selectMaceAfterWindCharge();
      }
   }

   private boolean isGuiMaceHelperEnabled() {
      try {
         XicensMaceHelper helper = Rockstar.getInstance().getModuleManager().getModule(XicensMaceHelper.class);
         return helper != null && helper.isEnabled();
      } catch (Throwable ignored) {
         return false;
      }
   }

   private static final class WindChargeRotation implements ItemUseTask.UseRotation {
      @Override
      public float yaw(Module module) {
         if (module.getPlayer() == null || module.getWorld() == null) {
            return 0.0F;
         }
         if (!module.getPlayer().isOnGround() && EntityUtility.getBlock(0.0, -2.0, 0.0) == Blocks.AIR && module.getPlayer().getVelocity().y > 0.4F) {
            float pitch = 75.0F;
            float yaw = module.getPlayer().getYaw();

            for (int i = 0; i < 360; i += 45) {
               BlockHitResult result = module.getWorld()
                  .raycast(
                     new RaycastContext(
                        module.getPlayer().getEyePos(),
                        module.getPlayer().getEyePos().add(module.getPlayer().getRotationVector(pitch, i).multiply(1.5)),
                        ShapeType.COLLIDER,
                        FluidHandling.NONE,
                        module.getPlayer()
                     )
                  );
               if (result.getType() == Type.BLOCK) {
                  yaw = RotationMath.adjustAngle(module.getPlayer().getYaw(), i);
               }
            }

            return yaw;
         }
         return module.getPlayer().getYaw();
      }

      @Override
      public float pitch(Module module) {
         if (module.getPlayer() == null) {
            return 90.0F;
         }
         return !module.getPlayer().isOnGround() && EntityUtility.getBlock(0.0, -2.0, 0.0) == Blocks.AIR && module.getPlayer().getVelocity().y > 0.4F
            ? 75.0F
            : 90.0F;
      }
   }
}
