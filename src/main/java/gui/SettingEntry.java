package gui;

import gui.x;
import setting.Setting;

public class SettingEntry {
   private final String label;
   private final gui.Component component;
   private final float yOffset;
   private final x listDropdown;
   private final Setting setting;

   public SettingEntry(String label, gui.Component component, float yOffset, Setting setting) {
      this(label, component, yOffset, component instanceof x ? (x)component : null, setting);
   }

   public SettingEntry(String label, gui.Component component, float yOffset, x listDropdown, Setting setting) {
      this.label = label;
      this.component = component;
      this.yOffset = yOffset;
      this.listDropdown = listDropdown;
      this.setting = setting;
   }

   public String getLabel() {
      return this.label;
   }

   public gui.Component getComponent() {
      return this.component;
   }

   public float getYOffset() {
      return this.yOffset;
   }

   public x getListDropdown() {
      return this.listDropdown;
   }

   public Setting getSetting() {
      return this.setting;
   }
}
