package ru.tweak.implement.features.modules.combat.killaura.rotation;

public class Angle {
   private final float yaw;
   private final float pitch;

   public Angle(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   public float getYaw() {
      return this.yaw;
   }

   public float getPitch() {
      return this.pitch;
   }
}
