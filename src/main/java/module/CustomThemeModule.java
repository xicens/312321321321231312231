package module;

import enums.Category;
import java.awt.Color;
import java.util.List;
import setting.ActionSetting;
import setting.BooleanSetting;
import setting.ColorSetting;
import setting.GroupSetting;
import setting.ListSetting;
import setting.SliderSetting;

public class CustomThemeModule extends Module {
   private static final List<String> THEME_PRESETS = List.<String>of(
      "Blue + White",
      "Sky + White",
      "Mint + White",
      "Lavender + White",
      "Rose + White",
      "Amber + White",
      "Emerald + White",
      "Aqua + White",
      "Coral + White",
      "Black + White",
      "Graphite",
      "Ghost",
      "Neon",
      "Custom"
   );
   private ListSetting themeSetting = new ListSetting("Theme", "Theme preset", THEME_PRESETS, List.<String>of("Blue + White"), false);
   private ListSetting renderSetting = new ListSetting("Render", "Theme renderer", List.<String>of("Normal", "LiquidGlass"), List.<String>of("Normal"), false);
   private ColorSetting color1Setting = new ColorSetting("First Color", "Gradient color 1", new Color(43, 46, 50, 255), true);
   private ColorSetting color2Setting = new ColorSetting("Second Color", "Gradient color 2", new Color(25, 26, 29, 255), true);
   private ColorSetting color3Setting = new ColorSetting("Third Color", "Gradient color 3", new Color(15, 15, 17, 255), true);
   private ColorSetting color4Setting = new ColorSetting("Fourth Color", "Gradient color 4", new Color(4, 4, 4, 255), true);
   private ColorSetting borderColor1Setting = new ColorSetting("First Border", "Border color 1", new Color(72, 76, 83, 255), true);
   private ColorSetting borderColor2Setting = new ColorSetting("Second Border", "Border color 2", new Color(38, 38, 38, 255), true);
   private ColorSetting borderColor3Setting = new ColorSetting("Third Border", "Border color 3", new Color(16, 16, 16, 0), true);
   private ColorSetting borderColor4Setting = new ColorSetting("Fourth Border", "Border color 4", new Color(0, 0, 0, 0), true);
   private GroupSetting gradientPositionsGroup = new GroupSetting("Gradient Position", "Gradient position controls");
   private SliderSetting scaleXSetting = new SliderSetting("Scale X", "Gradient scale X", 0.7, -10.0, 10.0, 0.01);
   private SliderSetting scaleYSetting = new SliderSetting("Scale Y", "Gradient scale Y", -0.4, -10.0, 10.0, 0.01);
   private SliderSetting radiusSetting = new SliderSetting("Radius", "Gradient radius", 1.9, 0.0, 10.0, 0.01);
   private SliderSetting centerXSetting = new SliderSetting("Center X", "Gradient center X", 1.0, 0.0, 1.0, 0.01);
   private SliderSetting centerYSetting = new SliderSetting("Center Y", "Gradient center Y", 0.0, -10.0, 10.0, 0.01);
   private SliderSetting noiseSetting = new SliderSetting("Noise", "Noise amount", 1.0, 0.0, 10.0, 0.01);
   private BooleanSetting textShadowSetting = new BooleanSetting("Text Shadow", "Enable text shadow", true);
   private SliderSetting fresnelSetting = new SliderSetting("Fresnel", "LiquidGlass fresnel", 4.5, 1.0, 100.0, 0.5);
   private SliderSetting brightnessSetting = new SliderSetting("Brightness", "LiquidGlass brightness", 0.8, 0.1, 3.0, 0.01);
   private ActionSetting resetPosition = new ActionSetting("Reset Position", "Reset gradient position");
   private ActionSetting resetGradient = new ActionSetting("Reset Gradient", "Reset gradient colors");
   private ActionSetting resetBorder = new ActionSetting("Reset Border", "Reset border colors");
   private ActionSetting resetLiquidGlass = new ActionSetting("Reset LiquidGlass", "Reset LiquidGlass settings");

   public CustomThemeModule() {
      super("Custom Theme", "Change the client theme", Category.CLIENT);
      this.resetPosition.setCallback(this::resetPosition);
      this.resetGradient.setCallback(this::resetGradient);
      this.resetBorder.setCallback(this::resetBorder);
      this.resetLiquidGlass.setCallback(this::resetLiquidGlass);
      this.gradientPositionsGroup.addSettings(this.scaleXSetting, this.scaleYSetting, this.radiusSetting, this.centerXSetting, this.centerYSetting);
      this.themeSetting.setVisibilitySupplier(() -> !this.e());
      this.color1Setting.setVisibilitySupplier(() -> !this.e());
      this.color2Setting.setVisibilitySupplier(() -> !this.e());
      this.color3Setting.setVisibilitySupplier(() -> !this.e());
      this.color4Setting.setVisibilitySupplier(() -> !this.e());
      this.borderColor1Setting.setVisibilitySupplier(() -> !this.e());
      this.borderColor2Setting.setVisibilitySupplier(() -> !this.e());
      this.borderColor3Setting.setVisibilitySupplier(() -> !this.e());
      this.borderColor4Setting.setVisibilitySupplier(() -> !this.e());
      this.noiseSetting.setVisibilitySupplier(() -> !this.e());
      this.gradientPositionsGroup.setVisibilitySupplier(() -> !this.e());
      this.resetPosition.setVisibilitySupplier(() -> !this.e());
      this.resetGradient.setVisibilitySupplier(() -> !this.e());
      this.resetBorder.setVisibilitySupplier(() -> !this.e());
      this.fresnelSetting.setVisibilitySupplier(this::e);
      this.brightnessSetting.setVisibilitySupplier(this::e);
      this.resetLiquidGlass.setVisibilitySupplier(this::e);
      this.addSettings(
         this.themeSetting,
         this.renderSetting,
         this.color1Setting,
         this.color2Setting,
         this.color3Setting,
         this.color4Setting,
         this.borderColor1Setting,
         this.borderColor2Setting,
         this.borderColor3Setting,
         this.borderColor4Setting,
         this.noiseSetting,
         this.textShadowSetting,
         this.gradientPositionsGroup,
         this.resetPosition,
         this.resetGradient,
         this.resetBorder,
         this.fresnelSetting,
         this.brightnessSetting,
         this.resetLiquidGlass
      );
      this.applyPreset();
   }

   private void resetPosition() {
      this.scaleXSetting.setValue(0.7);
      this.scaleYSetting.setValue(-0.4);
      this.radiusSetting.setValue(1.9);
      this.centerXSetting.setValue(1.0);
      this.centerYSetting.setValue(0.0);
      this.noiseSetting.setValue(1.0);
   }

   private void resetGradient() {
      this.color1Setting.setColor(new Color(43, 46, 50, 255));
      this.color2Setting.setColor(new Color(25, 26, 29, 255));
      this.color3Setting.setColor(new Color(15, 15, 17, 255));
      this.color4Setting.setColor(new Color(4, 4, 4, 255));
   }

   private void resetBorder() {
      this.borderColor1Setting.setColor(new Color(72, 76, 83, 255));
      this.borderColor2Setting.setColor(new Color(38, 38, 38, 255));
      this.borderColor3Setting.setColor(new Color(16, 16, 16, 0));
      this.borderColor4Setting.setColor(new Color(0, 0, 0, 0));
   }

   private void resetLiquidGlass() {
      this.fresnelSetting.setValue(4.5);
      this.brightnessSetting.setValue(0.7);
   }

   @Override
   protected void onSettingChanged(setting.Setting setting) {
      if (setting == this.themeSetting) {
         this.applyPreset();
      }
   }

   private void applyPreset() {
      String preset = this.themeSetting.getFirst();
      if ("Custom".equals(preset)) {
         return;
      } else if ("Sky + White".equals(preset)) {
         this.setTheme(new Color(106, 169, 222, 255), new Color(231, 246, 255, 255), new Color(17, 23, 31, 242), new Color(7, 10, 15, 248));
      } else if ("Mint + White".equals(preset)) {
         this.setTheme(new Color(104, 194, 166, 255), new Color(231, 255, 246, 255), new Color(16, 24, 22, 242), new Color(7, 12, 11, 248));
      } else if ("Lavender + White".equals(preset)) {
         this.setTheme(new Color(156, 137, 214, 255), new Color(242, 238, 255, 255), new Color(20, 18, 29, 242), new Color(9, 8, 14, 248));
      } else if ("Rose + White".equals(preset)) {
         this.setTheme(new Color(214, 126, 150, 255), new Color(255, 238, 244, 255), new Color(27, 18, 23, 242), new Color(13, 7, 10, 248));
      } else if ("Amber + White".equals(preset)) {
         this.setTheme(new Color(218, 166, 82, 255), new Color(255, 246, 226, 255), new Color(27, 23, 16, 242), new Color(13, 10, 6, 248));
      } else if ("Emerald + White".equals(preset)) {
         this.setTheme(new Color(92, 178, 119, 255), new Color(235, 255, 240, 255), new Color(15, 24, 18, 242), new Color(6, 12, 8, 248));
      } else if ("Aqua + White".equals(preset)) {
         this.setTheme(new Color(82, 188, 196, 255), new Color(230, 254, 255, 255), new Color(14, 24, 26, 242), new Color(5, 11, 13, 248));
      } else if ("Coral + White".equals(preset)) {
         this.setTheme(new Color(222, 126, 104, 255), new Color(255, 240, 235, 255), new Color(28, 19, 17, 242), new Color(13, 8, 7, 248));
      } else if ("Black + White".equals(preset)) {
         this.setTheme(new Color(232, 234, 238, 255), new Color(120, 126, 136, 255), new Color(15, 16, 18, 244), new Color(4, 5, 6, 250));
      } else if ("Graphite".equals(preset)) {
         this.setTheme(new Color(172, 181, 194, 255), new Color(215, 220, 228, 255), new Color(18, 20, 23, 244), new Color(6, 7, 9, 250));
      } else if ("Ghost".equals(preset)) {
         this.setTheme(new Color(158, 176, 255, 255), new Color(245, 248, 255, 255), new Color(16, 18, 27, 244), new Color(5, 7, 12, 250));
      } else if ("Neon".equals(preset)) {
         this.setTheme(new Color(111, 255, 205, 255), new Color(128, 148, 255, 255), new Color(13, 18, 23, 244), new Color(3, 6, 10, 250));
      } else {
         this.setTheme(new Color(96, 151, 210, 255), new Color(234, 246, 255, 255), new Color(16, 21, 29, 242), new Color(6, 9, 14, 248));
      }
   }

   private void setTheme(Color accent, Color accent2, Color panel, Color background) {
      this.color1Setting.setColor(accent);
      this.color2Setting.setColor(accent2);
      this.color3Setting.setColor(panel);
      this.color4Setting.setColor(background);
      this.borderColor1Setting.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 120));
      this.borderColor2Setting.setColor(new Color(255, 255, 255, 45));
   }

   public boolean e() {
      return this.renderSetting.getFirst().contains("LiquidGlass");
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public ListSetting f() { return this.themeSetting; }
   public ListSetting g() { return this.renderSetting; }
   public ColorSetting h() { return this.color1Setting; }
   public ColorSetting i() { return this.color2Setting; }
   public ColorSetting j() { return this.color3Setting; }
   public ColorSetting k() { return this.color4Setting; }
   public ColorSetting l() { return this.borderColor1Setting; }
   public ColorSetting m() { return this.borderColor2Setting; }
   public ColorSetting n() { return this.borderColor3Setting; }
   public ColorSetting o() { return this.borderColor4Setting; }
   public SliderSetting p() { return this.scaleXSetting; }
   public SliderSetting q() { return this.scaleYSetting; }
   public SliderSetting r() { return this.radiusSetting; }
   public SliderSetting s() { return this.centerXSetting; }
   public SliderSetting t() { return this.centerYSetting; }
   public SliderSetting u() { return this.noiseSetting; }
   public BooleanSetting v() { return this.textShadowSetting; }
   public SliderSetting w() { return this.fresnelSetting; }
   public SliderSetting x() { return this.brightnessSetting; }
   public ActionSetting y() { return this.resetPosition; }
   public ActionSetting z() { return this.resetGradient; }
   public ActionSetting A() { return this.resetBorder; }
   public ActionSetting B() { return this.resetLiquidGlass; }
}
