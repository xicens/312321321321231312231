package gui;

import core.SoundManager;
import enums.SoundType;
import org.joml.Matrix4f;

public class zv extends ii {
   private boolean aiZ = false;

   public zv(float f, float f1, Runnable runnable) {
      super(f, f1, 30.0F, "W", 14.0F, 8.0F, 8.0F, runnable);
   }

   @Override
   protected void a(Matrix4f matrix4f, float f, float f1, int i, int j, float f3, float f2) {
      this.eV.a(this.cH);
      this.eV.f();
      Matrix4f matrix4f1 = this.b(matrix4f, f, f1, this.eV.d());
      this.drawRoundRect(matrix4f1, f, f1, 30.0F, 30.0F, 8.0F, ((int)(f2 * 255) << 24) | 0x141418);
      String s = this.aiZ ? "X" : "W";
      String icon = GuiIconChars.forIcon(s);
      if (icon != null) {
         this.drawIcon(matrix4f1, icon, f + 3.6F, f1 + 3.0F, 20.0F, Bz);
      } else {
         this.drawText(matrix4f1, s, f + 3.6F, f1 + 3.0F, 20.0F, Bz);
      }
   }

   @Override
   protected boolean b(double d0, double d1, int i) {
      if (i == 0 && this.sY != null) {
         this.eV.b(true);
         if (!this.aiZ) {
            SoundManager.getInstance().c(SoundType.FAVOURITE_ADD);
         }

         this.sY.run();
         return true;
      } else {
         return false;
      }
   }

   public boolean a() {
      return this.aiZ;
   }

   public void b(boolean flag) {
      this.aiZ = flag;
   }
}
