package moscow.rockstar.systems.config;

import moscow.rockstar.Rockstar;
import moscow.rockstar.systems.modules.Module;
import moscow.rockstar.systems.modules.modules.visuals.Interface;
import moscow.rockstar.systems.modules.modules.xicens.XicensBridgeModule;
import moscow.rockstar.systems.setting.Setting;

public final class ConfigResetter {
   private ConfigResetter() {
   }

   public static void resetCurrentConfig() {
      for (Module module : Rockstar.getInstance().getModuleManager().getModules()) {
         resetSettings(module);
         module.setKey(module.getInfo().key());
         module.setEnabled(module instanceof Interface, true);
      }

      ConfigManager configManager = Rockstar.getInstance().getConfigManager();
      ConfigFile config = configManager.getCurrent() != null ? configManager.getCurrent() : configManager.getAutoSaveConfig();
      if (config == null) {
         configManager.createConfig("autosave");
      } else {
         config.save();
      }

      ConfigFile autosave = configManager.getAutoSaveConfig();
      if (autosave != null && autosave != config) {
         autosave.save();
      }
   }

   private static void resetSettings(Module module) {
      if (module instanceof XicensBridgeModule<?> bridgeModule) {
         bridgeModule.resetXicensSettings();
         return;
      }

      try {
         Object instance = module.getClass().getDeclaredConstructor().newInstance();
         if (instance instanceof Module defaultModule) {
            for (Setting setting : module.getSettings()) {
               defaultModule.getSettings()
                  .stream()
                  .filter(defaultSetting -> defaultSetting.getName().equals(setting.getName()))
                  .findFirst()
                  .ifPresent(defaultSetting -> setting.load(defaultSetting.save()));
            }
         }
      } catch (Throwable ignored) {
      }
   }
}
