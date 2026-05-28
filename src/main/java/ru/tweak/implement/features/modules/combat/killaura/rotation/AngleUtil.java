package ru.tweak.implement.features.modules.combat.killaura.rotation;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class AngleUtil {
   private AngleUtil() {
   }

   public static Angle calculateAngle(Vec3d targetPos) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player == null || targetPos == null) {
         return new Angle(0.0f, 0.0f);
      }

      Vec3d eyePos = mc.player.getEyePos();
      Vec3d delta = targetPos.subtract(eyePos);
      double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
      float yaw = (float)(MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0));
      float pitch = (float)(-Math.toDegrees(Math.atan2(delta.y, horizontal)));
      return new Angle(yaw, pitch);
   }
}
