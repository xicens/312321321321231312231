package module;

import enums.Category;
import java.util.List;
import setting.BooleanSetting;
import setting.ListSetting;
import setting.SliderSetting;

public class ArrayListModule extends Module {
   private final ListSetting positionSetting = new ListSetting(
      "Position",
      "Screen corner for the enabled module list",
      List.<String>of("Top Right", "Top Left", "Bottom Right", "Bottom Left"),
      List.<String>of("Top Right"),
      false
   );
   private final SliderSetting offsetXSetting = new SliderSetting("Offset X", "Horizontal offset", 8.0, 0.0, 400.0, 1.0, "px", 0);
   private final SliderSetting offsetYSetting = new SliderSetting("Offset Y", "Vertical offset", 28.0, 0.0, 400.0, 1.0, "px", 0);
   private final SliderSetting scaleSetting = new SliderSetting("Scale", "Array list scale", 0.9, 0.30, 2.0, 0.001, "x", 3);
   private final SliderSetting widthSetting = new SliderSetting("Width", "Array list width", 112.0, 70.0, 260.0, 1.0, "px", 0);
   private final BooleanSetting showBoundOffSetting = new BooleanSetting("Show Bound Off", "Show disabled modules that have a bind", true);

   public ArrayListModule() {
      super("Array List", "Shows currently enabled modules", Category.CLIENT);
      this.addSettings(this.positionSetting, this.offsetXSetting, this.offsetYSetting, this.scaleSetting, this.widthSetting, this.showBoundOffSetting);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public ListSetting positionSetting() {
      return this.positionSetting;
   }

   public SliderSetting offsetXSetting() {
      return this.offsetXSetting;
   }

   public SliderSetting offsetYSetting() {
      return this.offsetYSetting;
   }

   public SliderSetting scaleSetting() {
      return this.scaleSetting;
   }

   public SliderSetting widthSetting() {
      return this.widthSetting;
   }

   public BooleanSetting showBoundOffSetting() {
      return this.showBoundOffSetting;
   }
}
