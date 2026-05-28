package hud;

import core.ClientMain;
import core.ModuleManager;
import enums.Category;
import java.util.HashSet;
import module.HudModule;
import module.Module;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import setting.GroupSetting;
import setting.KeyBindSetting;
import setting.Setting;

public class KeyBindsHudComponent extends ListHudComponent<ed> {
   public KeyBindsHudComponent(float x, float y) {
      super(x, y, "Binds", "KeyBinds_template_v3", 34.0F, 220.0F);
      this.width = 570.0F;
   }

   @Override
   public boolean isAlwaysVisible() {
      return true;
   }

   @Override
   protected void b() {
      HashSet<String> preview = new HashSet<>();
      preview.add("Aura_R");
      preview.add("Sprint_G");
      preview.add("ClickGUI_RIGHT_SHIFT");
      this.entryManager.a(preview, key -> {
         String[] parts = key.split("_", 2);
         return new ed(parts[0], null, parts.length > 1 ? parts[1] : "None", key);
      });
   }

   @Override
   protected void a() {
      ModuleManager manager = ClientMain.getInstance().getModuleManager();
      HudModule hud = manager.getModule(HudModule.class);
      this.width = this.scaledPanelWidth(hud == null ? 150.0F : hud.keybindsWidthSetting().getFloatValue());
      boolean includeVisual = hud == null || hud.i().getValue();
      HashSet<String> keys = new HashSet<>();
      for (Module module : manager.getEnabledModules()) {
         if (!includeVisual && isVisual(module)) {
            continue;
         }
         KeyBindSetting bind = findBind(module.getSettings());
         if (bind != null && bind.getKeyCode() != -1) {
            keys.add(module.getName() + "_" + bind.getFullKeyName());
         }
      }
      this.entryManager.a(keys, key -> {
         String[] parts = key.split("_", 2);
         String moduleName = parts[0];
         Module module = manager.getEnabledModules().stream().filter(candidate -> candidate.getName().equals(moduleName)).findFirst().orElse(null);
         KeyBindSetting bind = module == null ? null : findBind(module.getSettings());
         return new ed(module != null ? module.getDisplayName() : moduleName, bind, key);
      });
   }

   @Override
   protected float calculateContentHeight() {
      HudModule hud = ClientMain.getInstance().getModuleManager().getModule(HudModule.class);
      float height = super.calculateContentHeight();
      float min = hud == null ? 24.0F : hud.keybindsHeightSetting().getFloatValue();
      return Math.max(height, min * this.hudScale());
   }

   private boolean isVisual(Module module) {
      Category category = module.getCategory();
      return category == Category.RENDER || category == Category.VISUAL || category.isSubCategory() && category.getParent() == Category.VISUAL;
   }

   private KeyBindSetting findBind(java.util.List<Setting> settings) {
      for (Setting setting : settings) {
         if (setting instanceof KeyBindSetting key) {
            return key;
         }
         if (setting instanceof GroupSetting group) {
            KeyBindSetting nested = findBind(group.getSettings());
            if (nested != null) {
               return nested;
            }
         }
      }
      return null;
   }

   @Override
   protected void d(Matrix4f matrix4f, float x, float y, ed entry, float rowHeight, float alpha) {
      float s = this.hudScale();
      float rowX = x + 10.0F * s;
      float rowWidth = this.width - 20.0F * s;
      int rowColor = withAlpha(this.themeSurfaceAlt(0xFF11131A), 230);
      int pillColor = withAlpha(this.themeSurface(0xFF202431), 236);
      gui.GuiDdntRender.drawRoundRect(matrix4f, rowX, y, rowWidth, rowHeight, 9.0F * s, rowColor);
      String moduleName = entry.auh == null || entry.auh.isBlank() ? "Module" : trim(entry.auh, 16);
      String bind = entry.Wf != null ? entry.Wf.getFullKeyName() : entry.adf;
      if (bind == null || bind.isBlank()) {
         bind = "None";
      }
      float textSize = 8.0F * s;
      float bindWidth = this.Cj != null ? this.Cj.c(bind, textSize) : bind.length() * 10.0F;
      float pillWidth = Math.max(30.0F * s, bindWidth + 10.0F * s);
      float pillX = rowX + rowWidth - pillWidth - 5.0F * s;
      float maxLabelWidth = Math.max(36.0F * s, pillX - (rowX + 10.0F * s) - 6.0F * s);
      while (textWidth(moduleName, textSize) > maxLabelWidth && moduleName.length() > 4) {
         moduleName = moduleName.substring(0, moduleName.length() - 4) + "...";
      }
      float baselineY = y + Math.max(4.0F * s, (rowHeight - 9.0F * s) * 0.5F);
      gui.GuiDdntRender.drawRoundRect(matrix4f, rowX + 7.0F * s, y + 6.0F * s, 2.0F * s, rowHeight - 12.0F * s, 1.0F * s, withAlpha(this.themeAccent(0xFF7C8DFF), 245));
      this.drawTextWithFallback(matrix4f, this.Cj, moduleName, rowX + 12.0F * s, baselineY, textSize, Bz, alpha);
      gui.GuiDdntRender.drawRoundRect(matrix4f, pillX, y + 4.0F * s, pillWidth, rowHeight - 8.0F * s, 8.0F * s, pillColor);
      this.drawTextWithFallback(matrix4f, this.Cj, bind, pillX + (pillWidth - bindWidth) * 0.5F, baselineY, textSize, KY, alpha);
   }

   private float textWidth(String text, float size) {
      return MinecraftClient.getInstance().textRenderer.getWidth(text) * Math.max(0.64F, size / 10.0F);
   }

   private static String trim(String text, int max) {
      if (text == null) {
         return "";
      }
      return text.length() <= max ? text : text.substring(0, Math.max(0, max - 3)) + "...";
   }

   private float scaledPanelWidth(float value) {
      return Math.max(420.0F * this.hudScale(), value * this.hudScale());
   }
}
