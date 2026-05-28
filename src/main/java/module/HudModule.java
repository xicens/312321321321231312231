package module;

import config.Config;
import core.ClientMain;
import data.Position;
import enums.Category;
import hud.HudManager;
import java.util.HashMap;
import java.util.List;
import setting.ActionSetting;
import setting.BooleanSetting;
import setting.GroupSetting;
import setting.ListSetting;
import setting.SliderSetting;

public class HudModule extends Module {
   private final ListSetting hudModeSetting = new ListSetting("HUD Mode", "Watermark style", List.<String>of("Guishka"), List.<String>of("Guishka"), false);
   private final BooleanSetting compactHudSetting = new BooleanSetting("Compact HUD", "Use tighter spacing and smaller chrome", true);
   private final BooleanSetting softGlowSetting = new BooleanSetting("Soft Glow", "Draw a soft themed glow behind HUD and menu panels", true);
   private BooleanSetting watermarkSetting = new BooleanSetting("Watermark", "Render the watermark", true);
   private GroupSetting watermarkSettingsGroup = new GroupSetting("Watermark Settings", "Watermark elements", false);
   private BooleanSetting fpsSetting = new BooleanSetting("FPS", "Show FPS", true);
   private BooleanSetting pingSetting = new BooleanSetting("Ping", "Show ping", true);
   private BooleanSetting tpsSetting = new BooleanSetting("TPS", "Show server TPS", true);
   private BooleanSetting timeSetting = new BooleanSetting("Time", "Show current time", true);
   private BooleanSetting clientNameSetting = new BooleanSetting("Client Name", "Show client name", true);
   private BooleanSetting licenseDaysSetting = new BooleanSetting("License Days", "Show license time left", true);
   private SliderSetting watermarkWidthSetting = new SliderSetting("Watermark Width", "Minimum watermark width", 760.0, 180.0, 980.0, 1.0, "px", 0);
   private SliderSetting watermarkHeightSetting = new SliderSetting("Watermark Height", "Watermark height", 66.0, 24.0, 110.0, 1.0, "px", 0);
   private SliderSetting watermarkRoundSetting = new SliderSetting("Watermark Round", "Watermark corner radius", 18.0, 2.0, 28.0, 1.0, "px", 0);
   private BooleanSetting keybindsSetting = new BooleanSetting("Keybinds", "Render keybinds", true);
   private BooleanSetting visualsInBindsSetting = new BooleanSetting("Visual Binds", "Show visual module binds", true);
   private SliderSetting keybindsWidthSetting = new SliderSetting("Binds Width", "Keybinds panel width", 570.0, 160.0, 760.0, 1.0, "px", 0);
   private SliderSetting keybindsHeightSetting = new SliderSetting("Binds Height", "Binds panel minimum height", 260.0, 80.0, 420.0, 1.0, "px", 0);
   private BooleanSetting potionEffectsSetting = new BooleanSetting("Potion Effects", "Render active potion effects", true);
   private SliderSetting potionsWidthSetting = new SliderSetting("Potions Width", "Potions panel width", 570.0, 160.0, 780.0, 1.0, "px", 0);
   private SliderSetting potionsHeightSetting = new SliderSetting("Potions Height", "Potions panel minimum height", 260.0, 80.0, 420.0, 1.0, "px", 0);
   private BooleanSetting armorSetting = new BooleanSetting("Armor", "Render armor list", true);
   private BooleanSetting targetHudSetting = new BooleanSetting("Target HUD", "Render target HUD", true);
   private final BooleanSetting customHotbarSetting = new BooleanSetting("Custom Hotbar", "Use custom hotbar", true);
   private final BooleanSetting customInventorySetting = new BooleanSetting("Custom Inventory", "Use custom inventory", true);
   private final BooleanSetting liquidGlassSetting = new BooleanSetting("Liquid Glass", "Apply transparent glass style to HUD and menus", false);
   private final SliderSetting liquidGlassOpacitySetting = new SliderSetting("Glass Opacity", "Transparency strength for HUD and menus", 0.72, 0.18, 1.00, 0.01);
   private final SliderSetting hudScaleSetting = new SliderSetting("Render Scale", "Global HUD render scale", 1.0, 0.30, 3.0, 0.001, "x", 3);
   private final BooleanSetting saturationSetting = new BooleanSetting("Saturation", "Show saturation", true);
   private ActionSetting resetPositions = new ActionSetting("Reset HUD Positions", "Reset all HUD element positions to default");

   public HudModule() {
      super("HUD", "Render HUD elements", Category.CLIENT);
      this.resetPositions.setCallback(this::resetHudPositions);
      this.watermarkSettingsGroup.addSettings(
         this.clientNameSetting,
         this.fpsSetting,
         this.pingSetting,
         this.tpsSetting,
         this.timeSetting,
         this.licenseDaysSetting,
         this.watermarkWidthSetting,
         this.watermarkHeightSetting,
         this.watermarkRoundSetting
      );
      this.visualsInBindsSetting.setVisibilitySupplier(this.keybindsSetting::getValue);
      this.liquidGlassOpacitySetting.setVisibilitySupplier(this.liquidGlassSetting::getValue);
      this.addSettings(
         this.hudModeSetting,
         this.compactHudSetting,
         this.softGlowSetting,
         this.watermarkSetting,
         this.watermarkSettingsGroup,
         this.keybindsSetting,
         this.visualsInBindsSetting,
         this.keybindsWidthSetting,
         this.keybindsHeightSetting,
         this.potionEffectsSetting,
         this.potionsWidthSetting,
         this.potionsHeightSetting,
         this.armorSetting,
         this.targetHudSetting,
         this.customHotbarSetting,
         this.customInventorySetting,
         this.liquidGlassSetting,
         this.liquidGlassOpacitySetting,
         this.hudScaleSetting,
         this.saturationSetting,
         this.resetPositions
      );
   }

   private void resetHudPositions() {
      try {
         Config config = ClientMain.getInstance().getConfigManager().x();
         if (config != null) {
            if (config.d() != null) {
               config.d().clear();
            } else {
               config.q(new HashMap<String, Position>());
            }

            HudManager.b().l();
            if (!ClientMain.getInstance().getConfigSyncManager().k()) {
               ClientMain.getInstance().getConfigSyncManager().d(config);
            }
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public BooleanSetting b() {
      return this.watermarkSetting;
   }

   public GroupSetting c() {
      return this.watermarkSettingsGroup;
   }

   public BooleanSetting d() {
      return this.fpsSetting;
   }

   public BooleanSetting e() {
      return this.pingSetting;
   }

   public BooleanSetting f() {
      return this.tpsSetting;
   }

   public BooleanSetting g() {
      return this.timeSetting;
   }

   public BooleanSetting r() {
      return this.clientNameSetting;
   }

   public BooleanSetting s() {
      return this.licenseDaysSetting;
   }

   public SliderSetting t() {
      return this.watermarkWidthSetting;
   }

   public SliderSetting u() {
      return this.watermarkHeightSetting;
   }

   public SliderSetting v() {
      return this.watermarkRoundSetting;
   }

   public BooleanSetting h() {
      return this.keybindsSetting;
   }

   public BooleanSetting i() {
      return this.visualsInBindsSetting;
   }

   public BooleanSetting j() {
      return this.potionEffectsSetting;
   }

   public BooleanSetting k() {
      return this.armorSetting;
   }

   public BooleanSetting l() {
      return this.targetHudSetting;
   }

   public BooleanSetting m() {
      return this.targetHudSetting;
   }

   public BooleanSetting n() {
      return this.customHotbarSetting;
   }

   public BooleanSetting o() {
      return this.customInventorySetting;
   }

   public BooleanSetting p() {
      return this.saturationSetting;
   }

   public ListSetting q() {
      return this.hudModeSetting;
   }

   public BooleanSetting compactHudSetting() {
      return this.compactHudSetting;
   }

   public BooleanSetting softGlowSetting() {
      return this.softGlowSetting;
   }

   public BooleanSetting liquidGlassSetting() {
      return this.liquidGlassSetting;
   }

   public SliderSetting liquidGlassOpacitySetting() {
      return this.liquidGlassOpacitySetting;
   }

   public SliderSetting hudScaleSetting() {
      return this.hudScaleSetting;
   }

   public SliderSetting keybindsWidthSetting() {
      return this.keybindsWidthSetting;
   }

   public SliderSetting keybindsHeightSetting() {
      return this.keybindsHeightSetting;
   }

   public SliderSetting potionsWidthSetting() {
      return this.potionsWidthSetting;
   }

   public SliderSetting potionsHeightSetting() {
      return this.potionsHeightSetting;
   }
}
