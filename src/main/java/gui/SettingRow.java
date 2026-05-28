package gui;

import gui.Component;
import java.util.Objects;
import setting.Setting;

public class SettingRow {
   public final String label;
   public final Component component;
   public float yOffset;
   private float rowHeight;
   public final Setting setting;
   private final vb animator;
   private boolean visible = true;

   public SettingRow(String label, Component component, float yOffset) {
      this(label, component, yOffset, null);
   }

   public SettingRow(String label, Component component, float yOffset, Setting setting) {
      this.label = label;
      this.component = component;
      this.yOffset = yOffset;
      this.rowHeight = component.getHeight() + 10.0F;
      this.setting = setting;
      this.animator = new vb();
      boolean flag = setting == null || setting.isVisible();
      this.visible = flag;
      this.animator.a(flag, this.rowHeight);
   }

   public float getHeight() {
      if (!this.visible && !this.animator.g()) {
         return 0.0F;
      } else {
         return this.visible && !this.animator.g() ? this.rowHeight : this.animator.l();
      }
   }

   public float getAlpha() {
      return this.animator.j();
   }

   public float getExpandProgress() {
      return this.animator.k();
   }

   public boolean isExpanded() {
      return this.animator.m();
   }

   public void updateAnimation() {
      this.animator.f();
   }

   public void show() {
      this.visible = true;
      this.animator.b(this.rowHeight);
   }

   public void hide(Runnable runnable) {
      this.animator.c(() -> {
         this.visible = false;
         if (runnable != null) {
            runnable.run();
         }
      });
   }

   public boolean isAnimating() {
      return this.animator.g();
   }

   public String getLabel() {
      return this.label;
   }

   public Component getComponent() {
      return this.component;
   }

   public float getYOffset() {
      return this.yOffset;
   }

   public Setting getSetting() {
      return this.setting;
   }

   @Override
   public boolean equals(Object object) {
      if (object == this) {
         return true;
      } else if (object != null && object.getClass() == this.getClass()) {
         SettingRow other = (SettingRow)object;
         return Objects.equals(this.label, other.label)
            && Objects.equals(this.component, other.component)
            && Float.floatToIntBits(this.yOffset) == Float.floatToIntBits(other.yOffset)
            && Objects.equals(this.setting, other.setting);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.label, this.component, this.yOffset, this.setting);
   }

   @Override
   public String toString() {
      return "SettingRow[label=" + this.label + ", component=" + this.component + ", yOffset=" + this.yOffset + ", setting=" + this.setting + "]";
   }

   public float getY() {
      return this.yOffset;
   }

   public void setY(float f) {
      this.yOffset = f;
   }

   public float getRowHeight() {
      return this.rowHeight;
   }

   public void setRowHeight(float f) {
      this.rowHeight = f;
   }

   public vb getAnimator() {
      return this.animator;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void setVisible(boolean flag) {
      this.visible = flag;
   }
}
