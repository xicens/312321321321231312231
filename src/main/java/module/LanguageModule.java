package module;

import core.Localization;
import enums.Category;
import enums.Language;
import java.util.List;
import setting.ListSetting;
import setting.Setting;

public class LanguageModule extends Module {
   private final ListSetting language = new ListSetting("Language", "Client interface language", List.<String>of("English", "Russian"), List.<String>of("English"), false);

   public LanguageModule() {
      super("Language", "Switch the client between English and Russian", Category.CLIENT);
      this.addSettings(this.language);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   protected void onSettingChanged(Setting setting) {
      if (setting == this.language) {
         Localization.a().e(this.language.isSelected("Russian") ? Language.RUSSIAN : Language.ENGLISH);
      }
   }
}
