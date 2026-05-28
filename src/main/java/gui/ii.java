package gui;

import gui.Component;
import org.joml.Matrix4f;
import render.BuiltRectangle;

public class ii extends Component {
   protected final BuiltRectangle LA;
   protected final String uf;
   protected final float azn;
   protected final float azx;
   protected Runnable sY;
   protected final qm eV;
   private final Matrix4f qF = new Matrix4f();

   public ii(float f, float f1, float f2, String s, float f3, float f4, float f5, Runnable runnable) {
      super(f, f1, f2, f2);
      this.uf = s;
      this.azn = f3;
      this.azx = f4;
      this.sY = runnable;
      this.LA = null;
      this.eV = new qm();
      this.eV.a();
   }

   public void a(Runnable runnable) {
      this.sY = runnable;
   }

   @Override
   protected void a(Matrix4f matrix4f, float f, float f1, int i, int j, float f3, float f2) {
      this.eV.a(this.cH);
      this.eV.f();
      Matrix4f matrix4f1 = this.b(matrix4f, f, f1, this.eV.d());
      this.drawRoundRect(matrix4f1, f, f1, this.qd, this.aem, 8.0F, ((int)(f2 * 255) << 24) | 0x141418);
      String icon = this.uf != null && this.uf.length() == 1 ? GuiIconChars.forIcon(this.uf) : null;
      if (icon != null && GuiIconChars.forLetter(this.uf.charAt(0)) != null) {
         this.drawIcon(matrix4f1, icon, f + this.azx + 2.0F, f1 + this.azx + 1.0F, this.azn, Bz);
      } else {
         this.drawText(matrix4f1, this.uf, f + this.azx + 2.0F, f1 + this.azx + 1.0F, this.azn, Bz);
      }
   }

   protected Matrix4f b(Matrix4f matrix4f, float f, float f1, float f2) {
      if (f2 == 1.0F) {
         return matrix4f;
      } else {
         float f3 = f + this.qd / 2.0F;
         float f4 = f1 + this.aem / 2.0F;
         this.qF.set(matrix4f);
         this.qF.translate(f3, f4, 0.0F);
         this.qF.scale(f2, f2, 1.0F);
         this.qF.translate(-f3, -f4, 0.0F);
         return this.qF;
      }
   }

   @Override
   protected boolean b(double d0, double d1, int i) {
      if (i == 0 && this.sY != null) {
         this.eV.b(true);
         this.sY.run();
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected boolean c(double d0, double d1, int i) {
      if (i == 0) {
         this.eV.b(false);
         return true;
      } else {
         return false;
      }
   }
}
