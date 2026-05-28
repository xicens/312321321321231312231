package gui;

import gui.Component;
import gui.vp;
import java.util.List;
import org.joml.Matrix4f;
import setting.Setting;

public class mld extends sc {
   private static final int Va = 3;
   private static final float arn = 3.0F;
   private static final float Ea = 0.2F;
   public final vp QZ;
   private final Runnable aae;
   private final lh Kh;
   private boolean Aq = false;
   private boolean Cr = false;
   private x nL;

   public mld(float f, float f1, String s, List<Setting> list, Runnable runnable) {
      super(f, f1, 286.0F, 201.0F, s, list.size() > 3);
      this.aae = runnable;
      this.QZ = new vp();
      this.QZ.a();
      this.QZ.b();
      this.Kh = new lh(246.0F, 5.0F, this::c);
      this.e(list);
      this.g();
      this.a();
   }

   private void c() {
      if (!this.Aq && this.aae != null) {
         this.Aq = true;
         this.aae.run();
      }
   }

   public void d(Runnable runnable) {
      this.QZ.c(runnable);
   }

   private void e(List<Setting> list) {
      float f = this.Zt != null ? ek.c() + ek.e() : 0.0F;

      for (SettingEntry entry : kk.buildSettingEntries(list, 51.0F, f, null)) {
         this.lK.add(new SettingRow(entry.getLabel(), entry.getComponent(), entry.getYOffset(), entry.getSetting()));
         if (entry.getListDropdown() != null) {
            x x = entry.getListDropdown();
            x.t(obool -> {
               if (obool) {
                  if (this.nL != null && this.nL != x) {
                     this.nL.a(false);
                  }

                  this.nL = x;
               } else {
                  if (this.nL == x) {
                     this.nL = null;
                  }
               }
            });
         }
      }
   }

   private void f() {
      boolean flag = false;

      for (SettingRow row : this.lK) {
         if (row.setting != null) {
            boolean flag1 = row.setting.isVisible();
            boolean flag2 = row.isVisible();
            if (flag1 != flag2) {
               if (flag1) {
                  row.show();
               } else {
                  row.hide(null);
               }

               flag = true;
            }
         }
      }

      if (flag || this.Cr) {
         this.Cr = false;
      }
   }

   private void g() {
      float f = 51.0F;

      for (SettingRow row : this.lK) {
         row.updateAnimation();
         float f1 = row.getHeight();
         row.setY(f);
         if (f1 > 0.0F) {
            f += f1;
         }
      }

      this.Nx = true;
   }

   private void h() {
      boolean flag = false;

      for (SettingRow row : this.lK) {
         if (row.isAnimating()) {
            row.updateAnimation();
            flag = true;
         }
      }

      if (flag) {
         this.g();
      }
   }

   @Override
   protected void a() {
      float f = 0.0F;

      for (SettingRow row : this.lK) {
         if (row.isExpanded() || row.isAnimating()) {
            float f1 = row.getY() + row.getHeight();
            if (row.component instanceof x x && x.r()) {
               f1 += x.d();
            }

            if (f1 > f) {
               f = f1;
            }
         }
      }

      this.ayt = Math.max(0.0F, f - this.iP);
      this.Nx = false;
   }

   @Override
   protected void a(Matrix4f matrix4f, float f, float f1, int i, int j, float f2, float f3) {
      this.QZ.f();
      this.f();
      this.h();
      this.b();
      float f4 = f3 * this.QZ.k();
      if (!(f4 < 0.01F)) {
         Matrix4f matrix4f1 = this.QZ.g() ? this.d(matrix4f, f, f1, this.QZ.j(), 201.0F) : matrix4f;
         if (this.QZ.g()) {
            this.QZ.g(matrix4f, f, f1);
         }

         int top = ((int)(f4 * 255) << 24) | 0x121218;
         int bottom = ((int)(f4 * 255) << 24) | 0x1A1A22;
         GuiDdntRender.drawRoundRectGradient(matrix4f1, f, f1, 286.0F, 201.0F, 8.0F, top, top, bottom, bottom);
         GuiDdntRender.drawRoundRectBorder(matrix4f1, f, f1, 286.0F, 201.0F, 8.0F, ((int)(f4 * 72) << 24) | 0xFFFFFF);
         this.drawText(matrix4f1, this.acH, f + 10.0F, f1 + 12.0F, 15.0F, Bz);
         this.asw.a(matrix4f1, f, f1 + 40.0F, f4);
         this.c(matrix4f1, f, f1, i, j, f2, f4);
         this.f(this.Kh, f, f1, i, j, f2, f4, matrix4f1);
         if (this.Zt != null) {
            this.f(this.Zt, f, f1, i, j, f2, f4, matrix4f1);
         }
      }
   }

   public String i(double d0, double d1) {
      if (this.Kh != null && this.Kh.isHovered(d0, d1)) {
         return core.Localization.a().c("Закрыть группу настроек");
      } else {
         for (SettingRow row : this.lK) {
            if (row.isExpanded() && !(row.getAlpha() < 0.01F)) {
               float f = this.atW + row.yOffset - this.aoj;
               Component component = row.component;
               component.atW = f;
               if (component.isHovered(d0, d1)) {
                  if (row.setting != null && row.setting.getDisplayDescription() != null && !row.setting.getDisplayDescription().isEmpty()) {
                     return row.setting.getDisplayDescription();
                  }

                  if (row.setting != null) {
                     return row.setting.getDisplayName();
                  }

                  return row.label;
               }
            }
         }

         if (d0 >= this.it && d0 <= this.it + this.qd && d1 >= this.atW && d1 <= this.atW + this.aem) {
            String s = this.acH;
            return core.Localization.a().c("Группа настроек: ") + s;
         } else {
            return null;
         }
      }
   }

   @Override
   protected void e(Matrix4f matrix4f, float f, float f1, SettingRow row, int i, int j, float f2, float f3) {
      if (row.isExpanded()) {
         float f4 = f3 * row.getAlpha();
         if (!(f4 < 0.01F)) {
            float f5 = f1 + row.yOffset - this.aoj;
            Component component = row.component;
            component.it = f + component.getX();
            component.atW = f5;
            String s = row.setting != null ? row.setting.getDisplayName() : row.label;
            if ((component instanceof cm || component instanceof x) && s.length() > 25) {
               this.j(matrix4f, f, f5, s, f4);
            } else {
               this.drawText(matrix4f, s, f + 10.0F, f5 + 3.0F - 1.0F, 13.0F, hp);
            }

            component.render(matrix4f, f + component.getX(), f5, i, j, f2, f4);
         }
      }
   }

   private void j(Matrix4f matrix4f, float f, float f1, String s, float f2) {
      this.g(matrix4f, f, f1, s, f2, 25);
   }

   @Override
   protected boolean b(double d0, double d1, int i) {
      if ((!this.QZ.g() || !(this.QZ.k() < 0.5F)) && !this.Aq) {
         if (!this.i(this.Kh, d0, d1, i) && !this.i(this.Zt, d0, d1, i)) {
            for (SettingRow row : this.lK) {
               if (row.isExpanded() && !(row.getAlpha() < 0.01F)) {
                  row.component.it = this.it + row.component.getX();
                  row.component.atW = this.atW + row.yOffset - this.aoj;
                  if (row.component.mouseClicked(d0, d1, i)) {
                     return true;
                  }
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   protected boolean f(int i, int j, int k) {
      for (SettingRow row : this.lK) {
         if (row.component instanceof pl pl && pl.e()) {
            return pl.keyPressed(i, j, k);
         }
      }

      return false;
   }

   @Override
   protected boolean e(double d0, double d1, double d2, double d3) {
      if (this.nL != null && this.nL.r()) {
         for (SettingRow row : this.lK) {
            if (row.component == this.nL) {
               row.component.it = this.it + row.component.getX();
               row.component.atW = this.atW + row.yOffset - this.aoj;
               if (row.component.mouseScrolled(d0, d1, d2, d3)) {
                  return true;
               }
               break;
            }
         }
      }

      if (this.Zt == null) {
         return false;
      } else {
         float f3 = this.atW + 40.0F;
         float f4 = this.atW + this.aem;
         if (d0 >= this.it && d0 <= this.it + this.qd && d1 >= f3 && d1 <= f4) {
            float f = (float)(-d3 * 0.2F);
            float f1 = this.Zt.f() + f;
            f1 = Math.max(0.0F, Math.min(f1, 1.0F));
            this.Zt.a(f1);
            float f2 = f1 * this.ayt;
            this.oj.a(f2);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   protected boolean c(double d0, double d1, int i) {
      if (this.Kh != null) {
         this.Kh.mouseReleased(d0, d1, i);
      }

      return super.c(d0, d1, i);
   }
}
