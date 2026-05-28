package module;

import enums.Category;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import setting.BooleanSetting;
import setting.SliderSetting;

public class FpsBoostModule extends Module {
   private final BooleanSetting lowCloudsSetting = new BooleanSetting("Low Clouds", "Disable cloud rendering", true);
   private final BooleanSetting lowParticlesSetting = new BooleanSetting("Low Particles", "Disable particle-heavy client modules", true);
   private final BooleanSetting lowBobbingSetting = new BooleanSetting("Low Bobbing", "Disable view bobbing", true);
   private final BooleanSetting lowDistortionSetting = new BooleanSetting("Low Distortion", "Disable nausea distortion", true);
   private final BooleanSetting reduceMipmapsSetting = new BooleanSetting("Reduce Mipmaps", "Use lower mipmap level", true);
   private final BooleanSetting reduceEntityDistanceSetting = new BooleanSetting("Reduce Entity Distance", "Lower entity distance scale", true);
   private final SliderSetting renderDistanceSetting = new SliderSetting("Render Distance", "Chunk distance while module is enabled", 8.0, 2.0, 16.0, 1.0, "c", 0);
   private final SliderSetting simulationDistanceSetting = new SliderSetting("Simulation Distance", "Simulation distance while module is enabled", 5.0, 2.0, 12.0, 1.0, "c", 0);
   private final Map<String, Object> savedOptionValues = new HashMap<>();
   private final Map<Class<? extends Module>, Boolean> savedModuleStates = new HashMap<>();

   public FpsBoostModule() {
      super("FPS Boost", "Pushes client settings toward max FPS and restores them when disabled", Category.CLIENT);
      this.addSettings(
         this.lowCloudsSetting,
         this.lowParticlesSetting,
         this.lowBobbingSetting,
         this.lowDistortionSetting,
         this.reduceMipmapsSetting,
         this.reduceEntityDistanceSetting,
         this.renderDistanceSetting,
         this.simulationDistanceSetting
      );
   }

   @Override
   public void onEnable() {
      this.savedOptionValues.clear();
      this.savedModuleStates.clear();
      this.applyBoostProfile();
   }

   @Override
   public void onDisable() {
      this.restoreBoostProfile();
   }

   @Override
   public void onEndTick() {
      if (this.getClient() == null || this.getClient().options == null) {
         return;
      }
      this.applyOption("getViewDistance", Integer.valueOf(this.renderDistanceSetting.getIntValue()));
      this.applyOption("getSimulationDistance", Integer.valueOf(this.simulationDistanceSetting.getIntValue()));
      if (this.lowParticlesSetting.getValue()) {
         this.forceHeavyModules(false);
      }
   }

   private void applyBoostProfile() {
      this.applyOption("getViewDistance", Integer.valueOf(this.renderDistanceSetting.getIntValue()));
      this.applyOption("getSimulationDistance", Integer.valueOf(this.simulationDistanceSetting.getIntValue()));
      if (this.lowCloudsSetting.getValue()) {
         this.applyEnumOption("getCloudRenderMode", "net.minecraft.client.option.CloudRenderMode", "OFF");
         this.applyEnumOption("getCloudRenderModeValue", "net.minecraft.client.option.CloudRenderMode", "OFF");
      }
      if (this.lowBobbingSetting.getValue()) {
         this.applyOption("getBobView", Boolean.FALSE);
      }
      if (this.lowDistortionSetting.getValue()) {
         this.applyOption("getDistortionEffectScale", Double.valueOf(0.0));
      }
      if (this.reduceMipmapsSetting.getValue()) {
         this.applyOption("getMipmapLevels", Integer.valueOf(0));
      }
      if (this.reduceEntityDistanceSetting.getValue()) {
         this.applyOption("getEntityDistanceScaling", Double.valueOf(0.5));
      }
      this.applyOption("getFovEffectScale", Double.valueOf(0.0));
      this.applyOption("getBiomeBlendRadius", Integer.valueOf(0));
      this.applyOption("getGraphicsMode", "FABULOUS", "FAST");
      this.applyOption("getAo", "MAX", "OFF");
      this.applyOption("getParticles", "ALL", "MINIMAL");
      this.applyOption("getAttackIndicator", "CROSSHAIR", "HOTBAR");
      if (this.lowParticlesSetting.getValue()) {
         this.forceHeavyModules(false);
      }
   }

   private void restoreBoostProfile() {
      for (Map.Entry<String, Object> entry : this.savedOptionValues.entrySet()) {
         this.setOptionValue(entry.getKey(), entry.getValue());
      }
      this.savedOptionValues.clear();

      for (Map.Entry<Class<? extends Module>, Boolean> entry : this.savedModuleStates.entrySet()) {
         Module module = core.ClientMain.getInstance().getModuleManager().getModule(entry.getKey());
         if (module != null && module.isEnabled() != entry.getValue()) {
            module.setEnabled(entry.getValue());
         }
      }
      this.savedModuleStates.clear();
   }

   private void forceHeavyModules(boolean state) {
      this.captureModuleState(module.ParticlesModule.class);
      this.captureModuleState(module.JumpParticlesModule.class);
      this.captureModuleState(module.HitParticlesModule.class);
      this.captureModuleState(module.PearlParticlesModule.class);
      this.captureModuleState(module.TrailsModule.class);
      this.captureModuleState(module.PlayerOutlinesModule.class);

      this.setModuleState(module.ParticlesModule.class, state);
      this.setModuleState(module.JumpParticlesModule.class, state);
      this.setModuleState(module.HitParticlesModule.class, state);
      this.setModuleState(module.PearlParticlesModule.class, state);
      this.setModuleState(module.TrailsModule.class, state);
      this.setModuleState(module.PlayerOutlinesModule.class, state);
   }

   private void captureModuleState(Class<? extends Module> moduleClass) {
      if (!this.savedModuleStates.containsKey(moduleClass)) {
         Module module = core.ClientMain.getInstance().getModuleManager().getModule(moduleClass);
         if (module != null) {
            this.savedModuleStates.put(moduleClass, module.isEnabled());
         }
      }
   }

   private void setModuleState(Class<? extends Module> moduleClass, boolean enabled) {
      Module module = core.ClientMain.getInstance().getModuleManager().getModule(moduleClass);
      if (module != null && module.isEnabled() != enabled) {
         module.setEnabled(enabled);
      }
   }

   private void applyEnumOption(String getterName, String enumClassName, String constantName) {
      try {
         Class<?> enumClass = Class.forName(enumClassName);
         Object value = Enum.valueOf((Class<Enum>)enumClass.asSubclass(Enum.class), constantName);
         this.applyOption(getterName, value);
      } catch (Throwable ignored) {
      }
   }

   private void applyOption(String getterName, Object value) {
      try {
         Object option = this.getOptions().getClass().getMethod(getterName).invoke(this.getOptions());
         if (option == null) {
            return;
         }
         if (!this.savedOptionValues.containsKey(getterName)) {
            Object current = this.readOptionValue(option);
            if (current != null) {
               this.savedOptionValues.put(getterName, current);
            }
         }
         this.writeOptionValue(option, value);
      } catch (Throwable ignored) {
      }
   }

   private void applyOption(String getterName, String rejectEnum, String fallbackEnum) {
      try {
         Object option = this.getOptions().getClass().getMethod(getterName).invoke(this.getOptions());
         if (option == null) {
            return;
         }
         Object current = this.readOptionValue(option);
         if (current == null || !current.getClass().isEnum()) {
            return;
         }
         if (!this.savedOptionValues.containsKey(getterName)) {
            this.savedOptionValues.put(getterName, current);
         }
         Class<?> enumClass = current.getClass();
         Object value = current.toString().equalsIgnoreCase(rejectEnum)
            ? Enum.valueOf((Class<Enum>)enumClass.asSubclass(Enum.class), fallbackEnum)
            : current;
         this.writeOptionValue(option, value);
      } catch (Throwable ignored) {
      }
   }

   private void setOptionValue(String getterName, Object value) {
      try {
         Object option = this.getOptions().getClass().getMethod(getterName).invoke(this.getOptions());
         if (option != null) {
            this.writeOptionValue(option, value);
         }
      } catch (Throwable ignored) {
      }
   }

   private Object readOptionValue(Object option) {
      try {
         Method getValue = option.getClass().getMethod("getValue");
         return getValue.invoke(option);
      } catch (Throwable ignored) {
      }
      try {
         Field callbacks = option.getClass().getDeclaredField("callbacks");
         callbacks.setAccessible(true);
         Object[] values = this.extractPossibleValues(callbacks.get(option));
         return values.length > 0 ? values[0] : null;
      } catch (Throwable ignored) {
         return null;
      }
   }

   private void writeOptionValue(Object option, Object value) {
      try {
         for (Method method : option.getClass().getMethods()) {
            if (!method.getName().equals("setValue") || method.getParameterCount() != 1) {
               continue;
            }
            Class<?> type = method.getParameterTypes()[0];
            Object converted = this.convertValue(type, value);
            if (converted != null || !type.isPrimitive()) {
               method.invoke(option, converted);
               return;
            }
         }
      } catch (Throwable ignored) {
      }
   }

   private Object convertValue(Class<?> type, Object value) {
      if (value == null) {
         return null;
      }
      if (type.isInstance(value)) {
         return value;
      }
      if (type == Integer.TYPE || type == Integer.class) {
         return value instanceof Number number ? Integer.valueOf(number.intValue()) : Integer.valueOf(String.valueOf(value));
      }
      if (type == Double.TYPE || type == Double.class) {
         return value instanceof Number number ? Double.valueOf(number.doubleValue()) : Double.valueOf(String.valueOf(value));
      }
      if (type == Float.TYPE || type == Float.class) {
         return value instanceof Number number ? Float.valueOf(number.floatValue()) : Float.valueOf(String.valueOf(value));
      }
      if (type == Boolean.TYPE || type == Boolean.class) {
         return value instanceof Boolean bool ? bool : Boolean.valueOf(String.valueOf(value));
      }
      if (type.isEnum()) {
         return Enum.valueOf((Class<Enum>)type.asSubclass(Enum.class), String.valueOf(value));
      }
      return value;
   }

   private Object[] extractPossibleValues(Object callbacks) {
      if (callbacks == null) {
         return new Object[0];
      }
      try {
         for (Field field : callbacks.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            Object candidate = field.get(callbacks);
            if (candidate == null) {
               continue;
            }
            if (candidate.getClass().isArray()) {
               int length = Array.getLength(candidate);
               Object[] values = new Object[length];
               for (int i = 0; i < length; i++) {
                  values[i] = Array.get(candidate, i);
               }
               return values;
            }
         }
      } catch (Throwable ignored) {
      }
      return new Object[0];
   }
}
