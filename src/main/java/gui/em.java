package gui;

import core.SoundManager;
import enums.SoundType;
import gui.Component;
import org.joml.Matrix4f;
import render.BuiltRectangle;
import render.BuiltWhiteRectangle;
import render.RectangleCache;

public class em extends Component {
   private static final float HJ = 40.0F;
   private static final float BX = 20.0F;
   private static final float ami = 16.0F;
   private static final float apL = 2.0F;
   private final BuiltRectangle RJ;
   private final BuiltRectangle fJ;
   private final BuiltWhiteRectangle acp;
   private final mw Ej;
   private Runnable alF;
   private boolean acB = false;

   public em(float f, float f1) {
      super(f, f1, 40.0F, 20.0F);
      this.RJ = RectangleCache.b(40.0F, 20.0F, 10.0F);
      this.fJ = RectangleCache.b(16.0F, 16.0F, 8.0F);
      this.acp = new ewt().a(16.0F, 16.0F).b(8.0F).a();
      this.Ej = new mw();
      this.Ej.a();
   }

   @Override
   protected void a(Matrix4f matrix4f, float f, float f1, int i, int j, float f5, float f2) {
      this.Ej.f();
      int rowTop = ((int)(f2 * 255) << 24) | 0x16161A;
      int rowBottom = ((int)(f2 * 255) << 24) | 0x1C1C22;
      GuiDdntRender.drawRoundRectGradient(matrix4f, f, f1, HJ, BX, 6.0F, rowTop, rowTop, rowBottom, rowBottom);
      float f3 = this.Ej.d();
      float f4 = this.Ej.e();
      float boxX = f + f3;
      float boxY = f1 + apL;
      int a = (int)(f2 * 255);
      int r = (int)((1.0F - f4) * 0x20 + f4 * 0x38) & 0xFF;
      int g = (int)((1.0F - f4) * 0x20 + f4 * 0x38) & 0xFF;
      int b = (int)((1.0F - f4) * 0x28 + f4 * 0x40) & 0xFF;
      int boxColor = (a << 24) | (r << 16) | (g << 8) | b;
      this.drawRoundRect(matrix4f, boxX, boxY, ami, ami, 5.0F, boxColor);
   }

   @Override
   protected boolean b(double d0, double d1, int i) {
      if (i == 0) {
         this.b(!this.acB, true);
         if (this.alF != null) {
            this.alF.run();
         }

         return true;
      } else {
         return false;
      }
   }

   public void a(boolean flag) {
      this.b(flag, false);
   }

   public void b(boolean flag, boolean flag1) {
      this.acB = flag;
      this.Ej.b(flag);
      if (flag1) {
         if (flag) {
            SoundManager.getInstance().c(SoundType.TOGGLE_ON);
            return;
         }

         SoundManager.getInstance().c(SoundType.TOGGLE_OFF);
      }
   }

   public void c(Runnable runnable) {
      this.alF = runnable;
   }

   public boolean d() {
      return this.acB;
   }
}
