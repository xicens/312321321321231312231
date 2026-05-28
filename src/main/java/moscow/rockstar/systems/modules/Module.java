package moscow.rockstar.systems.modules;

import moscow.rockstar.systems.localization.Localizator;
import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;
import moscow.rockstar.systems.setting.SettingsContainer;
import moscow.rockstar.utility.animation.base.Animation;
import moscow.rockstar.utility.interfaces.IMinecraft;
import moscow.rockstar.utility.interfaces.IScaledResolution;
import moscow.rockstar.utility.interfaces.Toggleable;

public interface Module extends Toggleable, IMinecraft, IScaledResolution, SettingsContainer {
   void disable();

   void enable();

   void tick();

   ModuleInfo getInfo();

   String getName();

   default String getDescription() {
      String translationKey = "modules.descriptions.%s".formatted(this.getName().toLowerCase().replace(" ", "_"));
      String translated = Localizator.translate(translationKey);
      if (!translated.equals(translationKey)) {
         return translated;
      }

      String aliasKey = switch (this.getName().toLowerCase()) {
         case "hitbox" -> "modules.descriptions.hitboxes";
         case "click gui" -> "modules.descriptions.menu";
         default -> "";
      };
      if (!aliasKey.isEmpty()) {
         translated = Localizator.translate(aliasKey);
         if (!translated.equals(aliasKey)) {
            return translated;
         }
      }

      String fallback = this.fallbackDescription();
      if (!fallback.isBlank()) {
         return fallback;
      }

      return Localizator.translate("modules.descriptions.test");
   }

   default String fallbackDescription() {
      String lang = Localizator.getCurrentLanguage().getCode();
      String key = this.getName().toLowerCase();
      return switch (key) {
         case "mace helper" -> switch (lang) {
            case "en_us" -> "Switches to mace after wind charge, then returns the previous item";
            case "uk_ua" -> "Бере булаву після заряду вітру і повертає попередній предмет";
            case "pl_pl" -> "Przełącza na maczugę po ładunku wiatru i zwraca poprzedni przedmiot";
            default -> "Берет булаву после заряда ветра и возвращает прошлый предмет";
         };
         case "shift tap" -> switch (lang) {
            case "en_us" -> "Controls sprint taps for cleaner knockback";
            case "uk_ua" -> "Керує спринт-тапами для кращого відкидання";
            case "pl_pl" -> "Steruje sprint tapami dla lepszego odrzutu";
            default -> "Управляет спринт-тапами для лучшего откидывания";
         };
         case "shield breaker" -> switch (lang) {
            case "en_us" -> "Helps break enemy shields";
            case "uk_ua" -> "Допомагає ламати щити ворогів";
            case "pl_pl" -> "Pomaga przebijać tarcze przeciwników";
            default -> "Помогает ломать щиты противников";
         };
         case "aim assist" -> switch (lang) {
            case "en_us" -> "Smoothly helps aim at selected targets";
            case "uk_ua" -> "Плавно допомагає наводитися на вибрані цілі";
            case "pl_pl" -> "Płynnie pomaga celować w wybrane cele";
            default -> "Плавно помогает наводиться на выбранные цели";
         };
         default -> "";
      };
   }

   int getKey();

   ModuleCategory getCategory();

   boolean isEnabled();

   boolean isHidden();

   Animation getKeybindsAnimation();

   void setKey(int var1);

   void setEnabled(boolean var1, boolean var2);
}
