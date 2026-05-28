package hud;

import core.ClientMain;
import core.ModuleManager;
import enums.Category;
import gui.GuiDdntRender;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import module.ArrayListModule;
import module.Module;
import setting.KeyBindSetting;

public class ArrayListHudComponent extends HudComponent {
   private static final int COLOR_BOUND_ON = 0xFFFF5A67;
   private static final int COLOR_BOUND_OFF = 0xFF57E389;
   private static final int COLOR_NEUTRAL = 0xFFE8E8EC;
   private static final int BG_COLOR = 0xE6080A0F;
   private static final int ROW_BG = 0xEE11131A;
   private static final int BORDER_COLOR = 0xFF252936;

   public ArrayListHudComponent(float x, float y) {
      super(x, y, "Array List", "array_list", false);
   }

   @Override
   public boolean isAlwaysVisible() {
      return true;
   }

   @Override
   protected float calculateContentHeight() {
      return Math.max(14.0F, entries().size() * rowHeight() + 6.0F);
   }

   @Override
   protected void renderContent(org.joml.Matrix4f matrix4f, float contentX, float contentY, float alpha) {
   }

   @Override
   public void render(org.joml.Matrix4f matrix4f, float alpha) {
      this.initialize();
      ArrayListModule settings = settings();
      List<Module> entries = entries();
      float scale = settings == null ? 1.0F : (float)settings.scaleSetting().getValue();
      float row = rowHeight() * scale;
      float maxText = 0.0F;
      for (Module module : entries) {
         maxText = Math.max(maxText, textWidth(module.getDisplayName(), 8.0F * scale));
      }

      float configuredWidth = settings == null ? 112.0F : (float)settings.widthSetting().getValue();
      this.width = Math.max(configuredWidth, Math.min(260.0F, maxText + 14.0F));
      this.totalHeight = Math.max(18.0F, entries.size() * (row + 2.0F) + 8.0F);
      applyConfiguredPosition(settings);

      boolean rightAligned = isRightAligned(settings);
      float y = this.y + 4.0F;
      for (Module module : entries) {
         String name = fit(module.getDisplayName(), this.width - 10.0F, 8.0F * scale);
         float textW = textWidth(name, 8.0F * scale);
         int color = colorFor(module);
         float rowWidth = Math.min(this.width, textW + 20.0F);
         float rowX = rightAligned ? this.x + this.width - rowWidth : this.x;
         float textX = rightAligned ? rowX + rowWidth - textW - 13.0F : rowX + 9.0F;
         GuiDdntRender.drawRoundRect(matrix4f, rowX, y, rowWidth, row, 5.0F, withAlpha(this.themeSurfaceAlt(ROW_BG), 232));
         GuiDdntRender.drawRoundRect(matrix4f, rightAligned ? rowX + rowWidth - 5.0F : rowX + 3.0F, y + 4.0F, 2.0F, row - 8.0F, 1.0F, color);
         this.drawTextWithFallback(matrix4f, this.Cj, name, textX, y + Math.max(2.0F, (row - 9.0F * scale) * 0.5F), 8.0F * scale, new Color(color, true), alpha);
         y += row + 2.0F;
      }
   }

   private List<Module> entries() {
      ModuleManager manager = ClientMain.getInstance().getModuleManager();
      if (manager == null) {
         return List.of();
      }

      ArrayListModule settings = settings();
      boolean showBoundOff = settings != null && settings.showBoundOffSetting().getValue();
      List<Module> modules = new ArrayList<>();
      for (Module module : manager.getAllModules()) {
         if (module == null || module instanceof ArrayListModule) {
            continue;
         }
         boolean boundOff = !module.isEnabled() && hasBind(module);
         if (!module.isEnabled() && (!showBoundOff || !boundOff)) {
            continue;
         }
         if (module.getCategory() == Category.CLIENT && ("Click GUI".equals(module.getName()) || "HUD".equals(module.getName()))) {
            continue;
         }
         modules.add(module);
      }

      modules.sort(Comparator.comparingInt((Module module) -> module.getDisplayName().length()).reversed()
         .thenComparing(Comparator.comparing((Module module) -> textWidth(module.getDisplayName(), 8.0F)).reversed()));
      return modules;
   }

   private void applyConfiguredPosition(ArrayListModule settings) {
      float screenW = 1920.0F;
      float screenH = HudManager.b().k();
      float offX = settings == null ? 8.0F : (float)settings.offsetXSetting().getValue();
      float offY = settings == null ? 28.0F : (float)settings.offsetYSetting().getValue();
      String position = settings == null ? "Top Right" : settings.positionSetting().getFormattedValue();
      boolean right = position.contains("Right");
      boolean bottom = position.contains("Bottom");
      this.x = right ? screenW - this.width - offX : offX;
      this.y = bottom ? screenH - this.totalHeight - offY : offY;
      this.savedX = this.x;
      this.savedY = this.y;
      this.clampPosition();
   }

   private boolean isRightAligned(ArrayListModule settings) {
      String position = settings == null ? "Top Right" : settings.positionSetting().getFormattedValue();
      return position.contains("Right");
   }

   private int colorFor(Module module) {
      KeyBindSetting bind = module.getKeyBindSetting();
      if (bind == null || bind.getKeyCode() == -1) {
         return COLOR_NEUTRAL;
      }
      return module.isEnabled() ? COLOR_BOUND_ON : COLOR_BOUND_OFF;
   }

   private boolean hasBind(Module module) {
      KeyBindSetting bind = module.getKeyBindSetting();
      return bind != null && bind.getKeyCode() != -1;
   }

   private ArrayListModule settings() {
      try {
         return ClientMain.getInstance().getModuleManager().getModule(ArrayListModule.class);
      } catch (Exception exception) {
         return null;
      }
   }

   private static float rowHeight() {
      return 14.0F;
   }

   private static float textWidth(String text, float size) {
      if (text == null) {
         return 0.0F;
      }
      return text.length() * Math.max(4.2F, size * 0.58F);
   }

   private static String fit(String text, float maxWidth, float size) {
      if (text == null || textWidth(text, size) <= maxWidth) {
         return text == null ? "" : text;
      }
      String value = text;
      while (value.length() > 1 && textWidth(value + "..", size) > maxWidth) {
         value = value.substring(0, value.length() - 1);
      }
      return value + "..";
   }
}
