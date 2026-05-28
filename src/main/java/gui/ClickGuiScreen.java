package gui;

import core.ClientMain;
import enums.Category;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import module.CustomThemeModule;
import module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import setting.BooleanSetting;
import setting.KeyBindSetting;
import setting.ListSetting;
import setting.Setting;
import setting.SliderSetting;

public class ClickGuiScreen extends Screen {
   private static final Identifier ICON_COMBAT = Identifier.of("rockstar", "icons/category/combat.png");
   private static final Identifier ICON_MOVEMENT = Identifier.of("rockstar", "icons/category/movement.png");
   private static final Identifier ICON_PLAYER = Identifier.of("rockstar", "icons/category/player.png");
   private static final Identifier ICON_RENDER = Identifier.of("rockstar", "icons/category/visuals.png");
   private static final Identifier ICON_CLIENT = Identifier.of("rockstar", "icons/category/other.png");

   private static final float DESIGN_WIDTH = 1280.0F;
   private static final float SIDE_X = 12.0F;
   private static final float SIDE_Y = 28.0F;
   private static final float SIDE_W = 88.0F;
   private static final float SIDE_ROW = 18.0F;
   private static final float PANEL_W = 128.0F;
   private static final float HEADER_H = 28.0F;
   private static final float SLOT_H = 18.0F;
   private static final float SLOT_GAP = 5.0F;
   private static final float PANEL_GAP = 14.0F;
   private static final float RADIUS = 10.0F;

   private final bze friends = new bze();
   private final Set<String> favourites = new HashSet<>();
   private final List<Hit> hits = new ArrayList<>();
   private final List<Hit> navHits = new ArrayList<>();
   private final Map<Category, Float> scroll = new EnumMap<>(Category.class);
   private final Map<Module, Float> settingScroll = new HashMap<>();

   private Page page = Page.MODULES;
   private Module expanded;
   private Module binding;
   private String search = "";
   private boolean searchFocused;

   public ClickGuiScreen() {
      super(Text.of("Xicens Client"));
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   public List<Module> getAllModules() {
      return ClientMain.getInstance().getModuleManager().getAllModules();
   }

   public void toggleModuleFavourite(String name) {
      if (name != null && !this.favourites.add(name)) {
         this.favourites.remove(name);
      }
   }

   public boolean isModuleFavourite(String name) {
      return this.favourites.contains(name);
   }

   public bze getFriends() {
      return this.friends;
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      super.render(context, mouseX, mouseY, delta);
      GuiDdntRender.begin(context);
      Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
      this.hits.clear();
      this.navHits.clear();

      this.drawBackdrop(matrix);
      this.drawNavigation(matrix);
      this.drawSearch(matrix);
      if (this.page == Page.MODULES) {
         this.drawModules(matrix, mouseX, mouseY);
      } else {
         this.drawEmptyPage(matrix);
      }
      GuiDdntRender.end();
   }

   private void drawBackdrop(Matrix4f matrix) {
      GuiDdntRender.drawRect(matrix, 0.0F, 0.0F, this.width, this.height, 0x3A000000);
   }

   private void drawNavigation(Matrix4f matrix) {
      float s = scale();
      float x = SIDE_X * s;
      float y = SIDE_Y * s;
      float w = SIDE_W * s;
      float row = SIDE_ROW * s;
      float h = Page.values().length * row + 8.0F * s;
      drawGlass(matrix, x, y, w, h, 10.0F * s);

      float cy = y + 4.0F * s;
      for (Page p : Page.values()) {
         boolean active = p == this.page;
         int fill = active ? tint(themeAccent(), 72) : 0x10000000;
         GuiDdntRender.drawRoundRect(matrix, x + 4.0F * s, cy, w - 8.0F * s, row - 3.0F * s, 4.0F * s, fill);
         if (active) {
            GuiDdntRender.drawRoundRect(matrix, x + 6.0F * s, cy + 3.0F * s, 2.0F * s, row - 9.0F * s, 1.0F * s, themeAccent());
         }
         GuiDdntRender.drawText(matrix, p.label, x + 12.0F * s, cy + 4.0F * s, 7.0F * s, active ? 0xFFFFFFFF : 0xD8FFFFFF);
         this.navHits.add(new Hit(x, cy, w, row, p));
         cy += row;
      }
   }

   private void drawSearch(Matrix4f matrix) {
      float s = scale();
      float w = 128.0F * s;
      float h = 22.0F * s;
      float x = this.width * 0.5F - w * 0.5F;
      float y = 22.0F * s;
      drawGlass(matrix, x, y, w, h, 7.0F * s);
      String text = this.search.isBlank() ? "Search" : this.search;
      GuiDdntRender.drawText(matrix, text, x + 12.0F * s, y + 6.0F * s, 7.5F * s, this.search.isBlank() ? 0x90FFFFFF : 0xFFFFFFFF);
   }

   private void drawModules(Matrix4f matrix, int mouseX, int mouseY) {
      float s = scale();
      Category[] categories = new Category[]{Category.COMBAT, Category.MOVEMENT, Category.PLAYER, Category.RENDER, Category.CLIENT};
      float total = categories.length * PANEL_W * s + (categories.length - 1) * PANEL_GAP * s;
      float startX = Math.max(118.0F * s, this.width * 0.5F - total * 0.5F);
      float baseY = Math.max(72.0F * s, this.height * 0.5F - 210.0F * s);

      for (int i = 0; i < categories.length; i++) {
         Category category = categories[i];
         List<Module> modules = modulesFor(category);
         if (modules.isEmpty()) {
            continue;
         }
         float x = startX + i * (PANEL_W + PANEL_GAP) * s;
         float content = modules.size() * (SLOT_H + SLOT_GAP) * s + 8.0F * s;
         float panelH = Math.min(this.height - baseY - 38.0F * s, HEADER_H * s + Math.max(content, 54.0F * s));
         drawGlass(matrix, x, baseY, PANEL_W * s, panelH, RADIUS * s);
         drawHeader(matrix, category, x, baseY, PANEL_W * s, HEADER_H * s);

         float innerX = x + 8.0F * s;
         float innerY = baseY + HEADER_H * s + 2.0F * s;
         float innerW = PANEL_W * s - 16.0F * s;
         float innerH = panelH - HEADER_H * s - 8.0F * s;
         GuiDdntRender.enableScissor(innerX, innerY, innerW, innerH);
         float y = innerY - this.scroll.getOrDefault(category, 0.0F);
         for (Module module : modules) {
            drawModuleSlot(matrix, module, innerX, y, innerW, SLOT_H * s, s, mouseX, mouseY);
            y += (SLOT_H + SLOT_GAP) * s;
            if (module == this.expanded) {
               float settingsHeight = drawSettings(matrix, module, innerX + 3.0F * s, y, innerW - 6.0F * s, s);
               y += settingsHeight + SLOT_GAP * s;
            }
         }
         GuiDdntRender.disableScissor();
      }
   }

   private void drawHeader(Matrix4f matrix, Category category, float x, float y, float w, float h) {
      float s = scale();
      Identifier icon = iconFor(category);
      GuiDdntRender.drawTexture(matrix, icon, x + 9.0F * s, y + 8.0F * s, 10.0F * s, 10.0F * s, tint(themeAccent(), 255));
      GuiDdntRender.drawText(matrix, category.getDisplayName(), x + 24.0F * s, y + 8.0F * s, 9.5F * s, 0xFFFFFFFF);
   }

   private void drawModuleSlot(Matrix4f matrix, Module module, float x, float y, float w, float h, float s, int mouseX, int mouseY) {
      boolean hover = contains(mouseX, mouseY, x, y, w, h);
      int fill = module.isEnabled() ? mix(0xEE11151D, tint(themeAccent(), 70), 0.55F) : (hover ? 0xD51A202A : 0xCC111720);
      GuiDdntRender.drawRoundRect(matrix, x, y, w, h, 5.0F * s, fill);
      if (module.isEnabled()) {
         GuiDdntRender.drawRoundRect(matrix, x + 2.0F * s, y + 3.0F * s, 2.0F * s, h - 6.0F * s, 1.0F * s, themeAccent());
      }
      String key = module == this.binding ? "..." : module.getKeyBindSetting().getFullKeyName();
      GuiDdntRender.drawText(matrix, module.getDisplayName(), x + 10.0F * s, y + 5.0F * s, 7.2F * s, module.isEnabled() ? 0xFFFFFFFF : 0xE8FFFFFF);
      if (!"None".equals(key)) {
         GuiDdntRender.drawText(matrix, key, x + w - 36.0F * s, y + 5.0F * s, 6.2F * s, tint(themeAccent(), 230));
      }
      GuiDdntRender.drawText(matrix, "+", x + w - 13.0F * s, y + 4.6F * s, 7.0F * s, 0xBFFFFFFF);
      this.hits.add(new Hit(x, y, w, h, module));
   }

   private float drawSettings(Matrix4f matrix, Module module, float x, float y, float w, float s) {
      List<Setting> settings = module.getVisibleSettings();
      float row = 17.0F * s;
      float h = Math.min(128.0F * s, settings.size() * row + 6.0F * s);
      drawGlass(matrix, x, y, w, h, 6.0F * s);
      GuiDdntRender.enableScissor(x, y, w, h);
      float cy = y + 4.0F * s - this.settingScroll.getOrDefault(module, 0.0F);
      for (Setting setting : settings) {
         if (setting instanceof KeyBindSetting) {
            continue;
         }
         drawSetting(matrix, module, setting, x + 6.0F * s, cy, w - 12.0F * s, row, s);
         cy += row;
      }
      GuiDdntRender.disableScissor();
      return h;
   }

   private void drawSetting(Matrix4f matrix, Module module, Setting setting, float x, float y, float w, float h, float s) {
      GuiDdntRender.drawText(matrix, setting.getName(), x, y + 4.0F * s, 6.2F * s, 0xDFFFFFFF);
      if (setting instanceof BooleanSetting bool) {
         float sw = 20.0F * s;
         int fill = bool.getValue() ? themeAccent() : 0x553B4350;
         GuiDdntRender.drawRoundRect(matrix, x + w - sw, y + 3.0F * s, sw, 9.0F * s, 4.5F * s, fill);
         GuiDdntRender.drawText(matrix, bool.getValue() ? "v" : "-", x + w - sw + 7.0F * s, y + 3.0F * s, 6.0F * s, 0xFFFFFFFF);
         this.hits.add(new Hit(x, y, w, h, bool));
      } else if (setting instanceof SliderSetting slider) {
         float barX = x + w * 0.50F;
         float barW = w * 0.48F;
         float pct = (float)((slider.getValue() - slider.getMin()) / Math.max(0.0001D, slider.getMax() - slider.getMin()));
         GuiDdntRender.drawRoundRect(matrix, barX, y + 8.0F * s, barW, 2.0F * s, 1.0F * s, 0x6638404C);
         GuiDdntRender.drawRoundRect(matrix, barX, y + 8.0F * s, barW * Math.max(0.0F, Math.min(1.0F, pct)), 2.0F * s, 1.0F * s, themeAccent());
         GuiDdntRender.drawText(matrix, slider.getFormattedValue(), x + w - 36.0F * s, y + 3.8F * s, 5.8F * s, 0xD8FFFFFF);
         this.hits.add(new Hit(barX, y, barW, h, slider));
      } else if (setting instanceof ListSetting list) {
         String value = list.getFormattedValue();
         GuiDdntRender.drawText(matrix, value, x + w - Math.min(54.0F * s, value.length() * 4.0F * s), y + 4.0F * s, 5.8F * s, tint(themeAccent(), 235));
         this.hits.add(new Hit(x, y, w, h, list));
      }
   }

   private void drawEmptyPage(Matrix4f matrix) {
      float s = scale();
      float w = 220.0F * s;
      float h = 72.0F * s;
      float x = this.width * 0.5F - w * 0.5F;
      float y = this.height * 0.5F - h * 0.5F;
      drawGlass(matrix, x, y, w, h, 12.0F * s);
      GuiDdntRender.drawText(matrix, this.page.label, x + 18.0F * s, y + 16.0F * s, 10.0F * s, 0xFFFFFFFF);
      GuiDdntRender.drawText(matrix, "This page is handled by commands/config files.", x + 18.0F * s, y + 40.0F * s, 6.5F * s, 0xA8FFFFFF);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      this.searchFocused = contains(mouseX, mouseY, searchX(), searchY(), searchW(), searchH());
      for (Hit hit : this.navHits) {
         if (hit.contains(mouseX, mouseY) && hit.value instanceof Page p) {
            this.page = p;
            return true;
         }
      }
      for (Hit hit : this.hits) {
         if (!hit.contains(mouseX, mouseY)) {
            continue;
         }
         if (hit.value instanceof Module module) {
            if (button == 0) {
               module.toggle();
            } else if (button == 1) {
               this.expanded = this.expanded == module ? null : module;
            } else if (button == 2) {
               this.binding = module;
            }
            return true;
         }
         if (button == 0) {
            if (hit.value instanceof BooleanSetting bool) {
               bool.toggle();
               return true;
            }
            if (hit.value instanceof SliderSetting slider) {
               float pct = (float)((mouseX - hit.x) / Math.max(1.0F, hit.w));
               slider.setPercentage(pct * 100.0D);
               return true;
            }
            if (hit.value instanceof ListSetting list) {
               List<String> values = list.getAvailableValues();
               if (!values.isEmpty()) {
                  int index = Math.max(0, values.indexOf(list.getFirst()));
                  list.setSelectedValues(List.of(values.get((index + 1) % values.size())));
               }
               return true;
            }
         }
      }
      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (this.expanded != null) {
         float current = this.settingScroll.getOrDefault(this.expanded, 0.0F);
         this.settingScroll.put(this.expanded, Math.max(0.0F, current - (float)verticalAmount * 12.0F));
         return true;
      }
      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.binding != null) {
         this.binding.getKeyBindSetting().setKeyAndModifiers(keyCode == GLFW.GLFW_KEY_ESCAPE ? -1 : keyCode, modifiers);
         this.binding = null;
         return true;
      }
      if (this.searchFocused) {
         if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !this.search.isEmpty()) {
            this.search = this.search.substring(0, this.search.length() - 1);
            return true;
         }
         if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.searchFocused = false;
            return true;
         }
      }
      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   @Override
   public boolean charTyped(char chr, int modifiers) {
      if (this.searchFocused && !Character.isISOControl(chr)) {
         this.search += chr;
         return true;
      }
      return super.charTyped(chr, modifiers);
   }

   private List<Module> modulesFor(Category category) {
      String filter = this.search.toLowerCase(Locale.ROOT).trim();
      List<Module> modules = new ArrayList<>();
      for (Module module : this.getAllModules()) {
         if (displayCategory(module.getCategory()) != category) {
            continue;
         }
         if (!filter.isEmpty() && !module.getDisplayName().toLowerCase(Locale.ROOT).contains(filter)) {
            continue;
         }
         modules.add(module);
      }
      modules.sort(Comparator.comparing(Module::getDisplayName, String.CASE_INSENSITIVE_ORDER));
      return modules;
   }

   private Category displayCategory(Category category) {
      return category == Category.VISUAL || category == Category.PARTICLES ? Category.RENDER : category;
   }

   private Identifier iconFor(Category category) {
      return switch (category) {
         case COMBAT -> ICON_COMBAT;
         case MOVEMENT -> ICON_MOVEMENT;
         case PLAYER -> ICON_PLAYER;
         case RENDER, VISUAL, PARTICLES -> ICON_RENDER;
         case CLIENT -> ICON_CLIENT;
      };
   }

   private void drawGlass(Matrix4f matrix, float x, float y, float w, float h, float r) {
      GuiDdntRender.drawSoftShadow(matrix, x, y, w, h, r, 9.0F * scale(), 130);
      GuiDdntRender.drawRoundRectGradient(matrix, x, y, w, h, r, 0xEA0A0D14, 0xE80B0E16, 0xE106080C, 0xE006080C);
      GuiDdntRender.drawRoundRectBorder(matrix, x, y, w, h, r, 0x22FFFFFF);
   }

   private int themeAccent() {
      CustomThemeModule theme = ClientMain.getInstance().getModuleManager().getModule(CustomThemeModule.class);
      if (theme == null) {
         return 0xFF6EA8FF;
      }
      Color color = theme.h().getColor();
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), 255).getRGB();
   }

   private float scale() {
      return Math.max(0.62F, Math.min(0.92F, this.width / DESIGN_WIDTH));
   }

   private float searchW() {
      return 128.0F * scale();
   }

   private float searchH() {
      return 22.0F * scale();
   }

   private float searchX() {
      return this.width * 0.5F - searchW() * 0.5F;
   }

   private float searchY() {
      return 22.0F * scale();
   }

   private static boolean contains(double mx, double my, float x, float y, float w, float h) {
      return mx >= x && mx <= x + w && my >= y && my <= y + h;
   }

   private static int tint(int color, int alpha) {
      return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
   }

   private static int mix(int a, int b, float t) {
      float clamped = Math.max(0.0F, Math.min(1.0F, t));
      int aa = (a >>> 24) & 255;
      int ar = (a >>> 16) & 255;
      int ag = (a >>> 8) & 255;
      int ab = a & 255;
      int ba = (b >>> 24) & 255;
      int br = (b >>> 16) & 255;
      int bg = (b >>> 8) & 255;
      int bb = b & 255;
      return ((int)(aa + (ba - aa) * clamped) << 24)
         | ((int)(ar + (br - ar) * clamped) << 16)
         | ((int)(ag + (bg - ag) * clamped) << 8)
         | (int)(ab + (bb - ab) * clamped);
   }

   private enum Page {
      MODULES("Modules"),
      CONFIGS("Configs"),
      FRIENDS("Friends"),
      THEMES("Themes"),
      SELF_DESTRUCT("SelfDestruct");

      private final String label;

      Page(String label) {
         this.label = label;
      }
   }

   private static final class Hit {
      private final float x;
      private final float y;
      private final float w;
      private final float h;
      private final Object value;

      private Hit(float x, float y, float w, float h, Object value) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         this.value = value;
      }

      private boolean contains(double mx, double my) {
         return ClickGuiScreen.contains(mx, my, this.x, this.y, this.w, this.h);
      }
   }
}
