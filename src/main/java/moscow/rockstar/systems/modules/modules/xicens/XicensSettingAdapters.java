package moscow.rockstar.systems.modules.modules.xicens;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import moscow.rockstar.systems.setting.SettingsContainer;
import moscow.rockstar.systems.setting.settings.BindSetting;
import moscow.rockstar.systems.setting.settings.ButtonSetting;
import moscow.rockstar.systems.setting.settings.ModeSetting;
import moscow.rockstar.systems.setting.settings.SelectSetting;
import moscow.rockstar.utility.colors.ColorRGBA;

final class XicensSettingAdapters {
   private XicensSettingAdapters() {
   }

   static void attach(SettingsContainer parent, List<setting.Setting> settings) {
      for (setting.Setting setting : settings) {
         if (setting instanceof setting.KeyBindSetting keyBindSetting && "Toggle Key".equalsIgnoreCase(keyBindSetting.getName())) {
            continue;
         }

         adapt(parent, setting);
      }
   }

   static void refreshFromDelegate(List<moscow.rockstar.systems.setting.Setting> rockstarSettings, List<setting.Setting> xicensSettings) {
      for (setting.Setting xicensSetting : xicensSettings) {
         for (moscow.rockstar.systems.setting.Setting rockstarSetting : rockstarSettings) {
            if (rockstarSetting.getName().equals(xicensSetting.getDisplayName())) {
               rockstarSetting.load(xicensSetting.toJson());
               break;
            }
         }
      }
   }

   private static void adapt(SettingsContainer parent, setting.Setting setting) {
      if (setting instanceof setting.BooleanSetting booleanSetting) {
         new BooleanAdapter(parent, booleanSetting);
      } else if (setting instanceof setting.SliderSetting sliderSetting) {
         new SliderAdapter(parent, sliderSetting);
      } else if (setting instanceof setting.ListSetting listSetting) {
         if (listSetting.isAllowMultiple()) {
            new SelectAdapter(parent, listSetting);
         } else {
            new ModeAdapter(parent, listSetting);
         }
      } else if (setting instanceof setting.ActionKeySetting actionKeySetting) {
         new ActionKeyAdapter(parent, actionKeySetting);
      } else if (setting instanceof setting.KeyBindSetting keyBindSetting) {
         new KeyBindAdapter(parent, keyBindSetting);
      } else if (setting instanceof setting.TextSetting textSetting) {
         new TextAdapter(parent, textSetting);
      } else if (setting instanceof setting.ColorSetting colorSetting) {
         new ColorAdapter(parent, colorSetting);
      } else if (setting instanceof setting.ActionSetting actionSetting) {
         new ButtonSetting(parent, setting.getDisplayName(), setting.getDisplayDescription(), () -> !setting.isVisible()).action(actionSetting::invoke);
      }
   }

   private static class BooleanAdapter extends moscow.rockstar.systems.setting.settings.BooleanSetting {
      private final setting.BooleanSetting delegate;

      BooleanAdapter(SettingsContainer parent, setting.BooleanSetting delegate) {
         super(parent, delegate.getDisplayName(), delegate.getDisplayDescription(), () -> !delegate.isVisible());
         this.delegate = delegate;
         super.setEnabled(delegate.getValue());
      }

      @Override
      public String getDescription() {
         return this.delegate.getDisplayDescription();
      }

      @Override
      public boolean isEnabled() {
         return this.delegate.getValue();
      }

      @Override
      public void setEnabled(boolean enabled) {
         this.delegate.setValue(enabled);
         super.setEnabled(enabled);
      }

      @Override
      public void toggle() {
         this.setEnabled(!this.delegate.getValue());
      }

      @Override
      public JsonElement save() {
         return this.delegate.toJson();
      }

      @Override
      public void load(JsonElement element) {
         if (element != null && element.isJsonObject()) {
            this.delegate.fromJson(element.getAsJsonObject());
            super.setEnabled(this.delegate.getValue());
         } else {
            this.setEnabled(element.getAsBoolean());
         }
      }
   }

   private static class SliderAdapter extends moscow.rockstar.systems.setting.settings.SliderSetting {
      private final setting.SliderSetting delegate;

      SliderAdapter(SettingsContainer parent, setting.SliderSetting delegate) {
         super(parent, delegate.getDisplayName(), delegate.getDisplayDescription(), () -> !delegate.isVisible());
         this.delegate = delegate;
         this.min((float)delegate.getMin()).max((float)delegate.getMax()).step((float)Math.max(delegate.getStep(), 0.001)).currentValue((float)delegate.getValue());
         if (delegate.getUnit() != null && !delegate.getUnit().isEmpty()) {
            this.suffix(delegate.getUnit());
         }
      }

      @Override
      public String getDescription() {
         return this.delegate.getDisplayDescription();
      }

      @Override
      public float getCurrentValue() {
         return (float)this.delegate.getValue();
      }

      @Override
      public void setCurrentValue(float currentValue) {
         this.delegate.setValue(currentValue);
         super.setCurrentValue((float)this.delegate.getValue());
      }

      @Override
      public JsonElement save() {
         return this.delegate.toJson();
      }

      @Override
      public void load(JsonElement element) {
         if (element != null && element.isJsonObject()) {
            this.delegate.fromJson(element.getAsJsonObject());
            super.setCurrentValue((float)this.delegate.getValue());
         } else {
            this.setCurrentValue(element.getAsFloat());
         }
      }
   }

   private static class ModeAdapter extends ModeSetting {
      private final setting.ListSetting delegate;

      ModeAdapter(SettingsContainer parent, setting.ListSetting delegate) {
         super(parent, delegate.getDisplayName(), delegate.getDisplayDescription(), () -> !delegate.isVisible());
         this.delegate = delegate;
         for (String value : delegate.getAvailableValues()) {
            new ModeSetting.Value(this, value);
         }
         this.selectDelegateValue();
      }

      private void selectDelegateValue() {
         String selected = this.delegate.getFirst();
         for (ModeSetting.Value value : this.getValues()) {
            if (value.getName().equals(selected)) {
               super.setValue(value);
               return;
            }
         }
      }

      @Override
      public String getDescription() {
         return this.delegate.getDisplayDescription();
      }

      @Override
      public void setValue(ModeSetting.Value value) {
         super.setValue(value);
         this.delegate.select(value.getName());
      }

      @Override
      public JsonElement save() {
         return this.delegate.toJson();
      }

      @Override
      public void load(JsonElement element) {
         if (element != null && element.isJsonObject()) {
            this.delegate.fromJson(element.getAsJsonObject());
            this.selectDelegateValue();
         } else {
            super.load(element);
            if (this.getValue() != null) {
               this.delegate.select(this.getValue().getName());
            }
         }
      }
   }

   private static class SelectAdapter extends SelectSetting {
      private final setting.ListSetting delegate;
      private final List<SelectSetting.Value> selected = new SyncingList();
      private boolean syncing;

      SelectAdapter(SettingsContainer parent, setting.ListSetting delegate) {
         super(parent, delegate.getDisplayName(), delegate.getDisplayDescription(), () -> !delegate.isVisible());
         this.delegate = delegate;
         this.min(delegate.getMinSelections());
         for (String value : delegate.getAvailableValues()) {
            SelectSetting.Value selectValue = new SelectSetting.Value(this, value);
            if (delegate.isSelected(value)) {
               this.selected.add(selectValue);
            }
         }
      }

      private void syncDelegate() {
         if (this.syncing) {
            return;
         }

         ArrayList<String> selectedNames = new ArrayList<>();
         for (SelectSetting.Value value : this.selected) {
            selectedNames.add(value.getName());
         }
         this.delegate.setSelectedValues(selectedNames);
      }

      private void refreshSelectedFromDelegate() {
         this.syncing = true;
         this.selected.clear();
         for (SelectSetting.Value value : this.getValues()) {
            if (this.delegate.isSelected(value.getName())) {
               this.selected.add(value);
            }
         }
         this.syncing = false;
      }

      @Override
      public String getDescription() {
         return this.delegate.getDisplayDescription();
      }

      @Override
      public List<SelectSetting.Value> getSelectedValues() {
         return this.selected;
      }

      @Override
      public void setSelectedValues(List<SelectSetting.Value> selectedValues) {
         this.selected.clear();
         this.selected.addAll(selectedValues);
         this.syncDelegate();
      }

      @Override
      public JsonElement save() {
         this.syncDelegate();
         return this.delegate.toJson();
      }

      @Override
      public void load(JsonElement element) {
         if (element != null && element.isJsonObject()) {
            this.delegate.fromJson(element.getAsJsonObject());
            this.refreshSelectedFromDelegate();
         }
      }

      private class SyncingList extends ArrayList<SelectSetting.Value> {
         @Override
         public boolean add(SelectSetting.Value value) {
            boolean changed = super.add(value);
            if (changed) {
               SelectAdapter.this.syncDelegate();
            }
            return changed;
         }

         @Override
         public boolean remove(Object value) {
            boolean changed = super.remove(value);
            if (changed) {
               SelectAdapter.this.syncDelegate();
            }
            return changed;
         }

         @Override
         public void clear() {
            if (!this.isEmpty()) {
               super.clear();
               SelectAdapter.this.syncDelegate();
            } else {
               super.clear();
            }
         }
      }
   }

   private static class ActionKeyAdapter extends BindSetting {
      private final setting.ActionKeySetting delegate;

      ActionKeyAdapter(SettingsContainer parent, setting.ActionKeySetting delegate) {
         super(parent, delegate.getDisplayName(), () -> !delegate.isVisible());
         this.delegate = delegate;
         super.setKey(delegate.getKeyCode());
      }

      @Override
      public String getDescription() {
         return this.delegate.getDisplayDescription();
      }

      @Override
      public int getKey() {
         return this.delegate.getKeyCode();
      }

      @Override
      public void setKey(int key) {
         this.delegate.setKeyCode(key);
         super.setKey(key);
      }

      @Override
      public JsonElement save() {
         return this.delegate.toJson();
      }

      @Override
      public void load(JsonElement element) {
         if (element != null && element.isJsonObject()) {
            this.delegate.fromJson(element.getAsJsonObject());
            super.setKey(this.delegate.getKeyCode());
         } else {
            this.setKey(element.getAsInt());
         }
      }
   }

   private static class KeyBindAdapter extends BindSetting {
      private final setting.KeyBindSetting delegate;

      KeyBindAdapter(SettingsContainer parent, setting.KeyBindSetting delegate) {
         super(parent, delegate.getDisplayName(), () -> !delegate.isVisible());
         this.delegate = delegate;
         super.setKey(delegate.getKeyCode());
      }

      @Override
      public String getDescription() {
         return this.delegate.getDisplayDescription();
      }

      @Override
      public int getKey() {
         return this.delegate.getKeyCode();
      }

      @Override
      public void setKey(int key) {
         this.delegate.setKeyCode(key);
         super.setKey(key);
      }

      @Override
      public JsonElement save() {
         return this.delegate.toJson();
      }

      @Override
      public void load(JsonElement element) {
         if (element != null && element.isJsonObject()) {
            this.delegate.fromJson(element.getAsJsonObject());
            super.setKey(this.delegate.getKeyCode());
         } else {
            this.setKey(element.getAsInt());
         }
      }
   }

   private static class TextAdapter extends moscow.rockstar.systems.setting.settings.StringSetting {
      private final setting.TextSetting delegate;

      TextAdapter(SettingsContainer parent, setting.TextSetting delegate) {
         super(parent, delegate.getDisplayName(), delegate.getDisplayDescription(), () -> !delegate.isVisible());
         this.delegate = delegate;
         super.text(delegate.getValue());
      }

      @Override
      public String getDescription() {
         return this.delegate.getDisplayDescription();
      }

      @Override
      public void setText(String text) {
         this.delegate.setValue(text);
         super.setText(this.delegate.getValue());
      }

      @Override
      public moscow.rockstar.systems.setting.settings.StringSetting text(String text) {
         this.setText(text);
         return this;
      }

      @Override
      public String getText() {
         return this.delegate.getValue();
      }

      @Override
      public JsonElement save() {
         return this.delegate.toJson();
      }

      @Override
      public void load(JsonElement element) {
         if (element != null && element.isJsonObject()) {
            this.delegate.fromJson(element.getAsJsonObject());
            super.setText(this.delegate.getValue());
         } else {
            this.setText(element.getAsString());
         }
      }
   }

   private static class ColorAdapter extends moscow.rockstar.systems.setting.settings.ColorSetting {
      private final setting.ColorSetting delegate;

      ColorAdapter(SettingsContainer parent, setting.ColorSetting delegate) {
         super(parent, delegate.getDisplayName(), () -> !delegate.isVisible());
         this.delegate = delegate;
         super.color(toRockstarColor(delegate.getColor())).alpha(delegate.hasAlpha());
      }

      private static ColorRGBA toRockstarColor(java.awt.Color color) {
         return new ColorRGBA(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      }

      private static java.awt.Color toAwtColor(ColorRGBA color) {
         return new java.awt.Color((int)color.getRed(), (int)color.getGreen(), (int)color.getBlue(), (int)color.getAlpha());
      }

      @Override
      public String getDescription() {
         return this.delegate.getDisplayDescription();
      }

      @Override
      public ColorRGBA getColor() {
         return toRockstarColor(this.delegate.getColor());
      }

      @Override
      public void setColor(ColorRGBA color) {
         this.delegate.setColor(toAwtColor(color));
         super.setColor(color);
      }

      @Override
      public moscow.rockstar.systems.setting.settings.ColorSetting color(ColorRGBA color) {
         this.setColor(color);
         return this;
      }

      @Override
      public JsonElement save() {
         return this.delegate.toJson();
      }

      @Override
      public void load(JsonElement element) {
         if (element != null && element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("red")) {
               this.delegate.fromJson(object);
            } else {
               super.load(element);
               this.delegate.setColor(toAwtColor(super.getColor()));
            }
         }
      }
   }
}
