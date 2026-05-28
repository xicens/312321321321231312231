package p;

public final class ml {
   public static float n(float f) {
      float f1 = f - 1.0F;
      return f1 * f1 * f1 + 1.0F;
   }

   public static float o(float f) {
      return f < 0.5F ? 4.0F * f * f * f : 1.0F - (float)Math.pow(-2.0F * f + 2.0F, 3.0) / 2.0F;
   }
}
