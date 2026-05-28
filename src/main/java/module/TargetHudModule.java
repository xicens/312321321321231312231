package module;

import enums.Category;
import java.awt.Color;
import java.util.List;
import setting.ColorSetting;
import setting.ListSetting;
import setting.SliderSetting;

public class TargetHudModule extends Module {
   private final ListSetting modeSetting = new ListSetting("Target HUD Mode", "Target HUD style", List.<String>of("Eva"), List.<String>of("Eva"), false);
   private final SliderSetting scaleSetting = new SliderSetting("Scale", "Target HUD scale", 1.0, 0.30, 3.0, 0.001, "x", 3);
   private final SliderSetting widthSetting = new SliderSetting("Width", "Base width", 206.0, 120.0, 760.0, 0.1, "px", 1);
   private final SliderSetting heightSetting = new SliderSetting("Height", "Base height", 62.0, 34.0, 260.0, 0.1, "px", 1);
   private final SliderSetting avatarSetting = new SliderSetting("Avatar", "Avatar size", 38.0, 18.0, 150.0, 0.1, "px", 1);
   private final SliderSetting roundSetting = new SliderSetting("Round", "Corner radius", 12.0, 4.0, 32.0, 0.1, "px", 1);
   private final SliderSetting barHeightSetting = new SliderSetting("Bar height", "Health bar height", 3.0, 2.0, 24.0, 0.1, "px", 1);
   private final ColorSetting primaryColor = new ColorSetting("Primary", "Primary accent", new Color(181, 162, 255), true);
   private final ColorSetting secondaryColor = new ColorSetting("Secondary", "Secondary accent", new Color(96, 165, 250), true);

   public TargetHudModule() {
      super("Target HUD", "Renders target information on the HUD", Category.CLIENT);
      this.addSettings(this.modeSetting, this.scaleSetting, this.widthSetting, this.heightSetting, this.avatarSetting, this.roundSetting, this.barHeightSetting, this.primaryColor, this.secondaryColor);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public ListSetting b() {
      return this.modeSetting;
   }

   public SliderSetting c() { return this.scaleSetting; }

   public SliderSetting d() { return this.widthSetting; }

   public SliderSetting e() { return this.heightSetting; }

   public SliderSetting f() { return this.avatarSetting; }

   public SliderSetting g() { return this.roundSetting; }

   public SliderSetting h() { return this.barHeightSetting; }

   public ColorSetting i() { return this.primaryColor; }

   public ColorSetting j() { return this.secondaryColor; }
}
