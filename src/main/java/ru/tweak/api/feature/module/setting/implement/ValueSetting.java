package ru.tweak.api.feature.module.setting.implement;

import setting.SliderSetting;

public class ValueSetting extends SliderSetting {
   public ValueSetting(String name, String description) {
      super(name, description, 0.0, 0.0, 1000.0, 1.0, "", 0);
   }

   public ValueSetting setValue(int value) {
      super.setValue(value);
      return this;
   }

   public ValueSetting range(int min, int max) {
      this.setMin(min);
      this.setMax(max);
      if (this.getValue() < min) {
         super.setValue(min);
      } else if (this.getValue() > max) {
         super.setValue(max);
      }

      return this;
   }
}
