package p;

import module.ModuleBase;

public class ga {
   public float art = 0.0F;
   long QK = System.nanoTime();

   public ga() {
   }

   public float a() {
      return (float)(System.nanoTime() - this.QK) / (float)ModuleBase.NANOS_PER_SECOND;
   }
}
