package ru.tweak.implement.features.modules.combat.killaura.rotation;

import net.minecraft.client.MinecraftClient;
import ru.tweak.common.util.task.TaskPriority;

public class RotationController {
   public static final RotationController INSTANCE = new RotationController();

   public void rotateTo(Angle angle, RotationConfig config, TaskPriority priority, Object owner) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player == null || angle == null) {
         return;
      }

      mc.player.setYaw(angle.getYaw());
      mc.player.setPitch(angle.getPitch());
      mc.player.setHeadYaw(angle.getYaw());
      mc.player.setBodyYaw(angle.getYaw());
   }
}
