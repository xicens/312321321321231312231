package module;

import enums.Category;
import setting.BooleanSetting;
import setting.SliderSetting;

public class AspectRatioModule extends Module {
   public static SliderSetting stretchStrengthSetting = new SliderSetting("Сила растяга", "", 1.0, 0.1, 10.0, 0.1);
   private static final BooleanSetting resolutionModeSetting = new BooleanSetting(
      "Resolution Mode", "Считать соотношение сторон через разрешение экрана", false
   );
   private static final SliderSetting widthSetting = new SliderSetting("Screen Width", "Ширина экрана", 1920.0, 320.0, 7680.0, 1.0, "px", 0);
   private static final SliderSetting heightSetting = new SliderSetting("Screen Height", "Высота экрана", 1080.0, 240.0, 4320.0, 1.0, "px", 0);

   public AspectRatioModule() {
      super("АзпестРатио", "Позволяет растягивать экран", Category.VISUAL);
      widthSetting.setVisibilitySupplier(resolutionModeSetting::getValue);
      heightSetting.setVisibilitySupplier(resolutionModeSetting::getValue);
      stretchStrengthSetting.setVisibilitySupplier(() -> {
         return !resolutionModeSetting.getValue();
      });
      this.addSettings(stretchStrengthSetting, resolutionModeSetting, widthSetting, heightSetting);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static SliderSetting a() {
      return stretchStrengthSetting;
   }

   public static float getAspectRatio(float fallback) {
      if (resolutionModeSetting.getValue()) {
         return Math.max(1.0F, widthSetting.getFloatValue()) / Math.max(1.0F, heightSetting.getFloatValue());
      }
      return stretchStrengthSetting.getFloatValue();
   }
}
