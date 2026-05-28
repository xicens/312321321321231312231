package hud;

import com.google.common.base.Suppliers;
import config.Config;
import core.ClientMain;
import data.Position;
import font.MSDFFont;
import gui.GuiConstants;
import gui.GuiDdntRender;
import java.awt.Color;
import java.util.HashMap;
import java.util.function.Supplier;
import module.CustomThemeModule;
import module.HudModule;
import org.joml.Matrix4f;
import render.BuiltRectangle;
import render.BuiltText;
import render.BuiltLiquidGlass;
import render.ColorPair;
import render.RadiusConfig;
import render.Size;
import render.TextCache;

public abstract class HudComponent implements GuiConstants {
   protected static final float HUD_SCALE = 2.5F;
   private static final Supplier<MSDFFont> TITLE_FONT = Suppliers.memoize(() -> MSDFFont.g().b("b").c("b").e());
   private static final Supplier<MSDFFont> BODY_FONT = Suppliers.memoize(() -> MSDFFont.g().b("bb").c("bb").e());
   private static final Supplier<MSDFFont> SMALL_FONT = Suppliers.memoize(() -> MSDFFont.g().b("a").c("a").e());
   private static final Supplier<MSDFFont> MEDIUM_FONT = Suppliers.memoize(() -> MSDFFont.g().b("aa").c("aa").e());
   private static final Supplier<MSDFFont> ICON_FONT = Suppliers.memoize(() -> MSDFFont.g().b("icons").c("icons").e());

   protected final MSDFFont ew = TITLE_FONT.get();
   protected final MSDFFont aja = BODY_FONT.get();
   protected final MSDFFont Cj = SMALL_FONT.get();
   protected final MSDFFont Eb = MEDIUM_FONT.get();
   protected final MSDFFont iconFontOrNull = ICON_FONT.get();

   protected float x;
   protected float y;
   protected float savedX;
   protected float savedY;
   protected final float defaultX;
   protected final float defaultY;
   protected float width = 220.0F;
   protected float totalHeight = 40.0F;
   protected boolean dragging = false;
   protected double dragOffsetX;
   protected double dragOffsetY;
   protected boolean initialized = false;
   protected boolean hidden = false;
   protected final String displayName;
   protected final String configKey;
   protected final boolean hasHeader;
   protected BuiltRectangle backgroundRect;
   protected BuiltRectangle headerRect;
   private HudLayoutManager layoutManager;

   public HudComponent(float x, float y, String displayName, String configKey) {
      this(x, y, displayName, configKey, true);
   }

   public HudComponent(float x, float y, String displayName, String configKey, boolean hasHeader) {
      this.defaultX = x;
      this.defaultY = y;
      this.x = x;
      this.y = y;
      this.savedX = x;
      this.savedY = y;
      this.displayName = displayName;
      this.configKey = configKey;
      this.hasHeader = hasHeader;
   }

   protected void initialize() {
      if (this.initialized) {
         return;
      }
      Position stored = this.z();
      if (stored != null && isValidPosition(stored.getX(), stored.getY())) {
         this.x = stored.getX();
         this.y = stored.getY();
         this.savedX = this.x;
         this.savedY = this.y;
      } else {
         this.savePosition();
      }
      this.onInitialized();
      this.initialized = true;
   }

   protected void onInitialized() {
   }

   private boolean isValidPosition(float px, float py) {
      return !Float.isNaN(px) && !Float.isNaN(py) && !Float.isInfinite(px) && !Float.isInfinite(py);
   }

   protected abstract float calculateContentHeight();

   protected abstract void renderContent(Matrix4f matrix4f, float contentX, float contentY, float alpha);

   protected float getHeaderHeight() {
      return this.hasHeader ? 94.0F * this.hudScale() : 0.0F;
   }

   protected float getInnerPadding() {
      return 20.0F * this.hudScale();
   }

   protected void recalculateHeight() {
      float contentHeight = Math.max(0.0F, this.calculateContentHeight());
      float padding = contentHeight > 0.0F ? this.getInnerPadding() * 2.0F : 0.0F;
      this.totalHeight = this.getHeaderHeight() + contentHeight + padding;
      if (this.totalHeight <= 0.0F) {
         this.totalHeight = this.getHeaderHeight() + 12.0F;
      }
   }

   public void render(Matrix4f matrix4f, float alpha) {
      this.initialize();
      if (!this.dragging) {
         this.x = this.savedX;
         this.y = this.savedY;
      }
      this.recalculateHeight();
      this.clampPosition();
      this.renderChrome(matrix4f, alpha);
      float contentX = this.x + this.getInnerPadding();
      float contentY = this.y + this.getHeaderHeight() + this.getInnerPadding();
      this.renderContent(matrix4f, contentX, contentY, alpha);
   }

   protected void renderChrome(Matrix4f matrix4f, float alpha) {
      float s = this.hudScale();
      float radius = Math.max(8.0F, 18.0F * s);
      int background = withAlpha(mix(this.themeSurface(0xFF0F0F14), 0xFF0F0F14, 0.82F), Math.round(230 * alpha));
      int background2 = withAlpha(0xFF08090D, Math.round(238 * alpha));
      int headerFill = withAlpha(mix(this.themeSurfaceAlt(0xFF242832), 0xFF242832, 0.70F), Math.round(232 * alpha));
      int textColor = withAlpha(Bz.getRGB(), Math.round(255 * alpha));
      GuiDdntRender.drawSoftShadow(matrix4f, this.x, this.y, this.width, this.totalHeight, radius, 7.0F * s, Math.round(88 * alpha));
      GuiDdntRender.drawRoundRect(matrix4f, this.x, this.y, this.width, this.totalHeight, radius, withAlpha(0xFFFFFFFF, Math.round(24 * alpha)));
      GuiDdntRender.drawRoundRectGradient(matrix4f, this.x + s, this.y + s, this.width - 2.0F * s, this.totalHeight - 2.0F * s, Math.max(1.0F, radius - s), background, background, background2, background2);
      if (this.hasHeader) {
         float headerHeight = this.getHeaderHeight();
         GuiDdntRender.drawRoundRect(matrix4f, this.x + s, this.y + s, this.width - 2.0F * s, headerHeight - s, Math.max(2.0F, radius - s), headerFill);
         this.drawTextWithFallback(
            matrix4f,
            this.ew,
            this.displayName,
            this.x + 32.0F * s,
            this.y + 33.0F * s,
            36.0F * s,
            new Color(0xFFFFFFFF, true),
            alpha
         );
      }
   }

   protected int themeAccent(int fallback) {
      CustomThemeModule theme = this.getThemeModule();
      return theme != null ? theme.h().getRGBA() : fallback;
   }

   protected int themeAccent2(int fallback) {
      CustomThemeModule theme = this.getThemeModule();
      return theme != null ? theme.i().getRGBA() : fallback;
   }

   protected int themeSurface(int fallback) {
      CustomThemeModule theme = this.getThemeModule();
      return theme != null ? theme.k().getRGBA() : fallback;
   }

   protected int themeSurfaceAlt(int fallback) {
      CustomThemeModule theme = this.getThemeModule();
      return theme != null ? theme.j().getRGBA() : fallback;
   }

   protected int themeStroke(int fallback) {
      CustomThemeModule theme = this.getThemeModule();
      return theme != null ? theme.l().getRGBA() : fallback;
   }

   protected CustomThemeModule getThemeModule() {
      try {
         return ClientMain.getInstance().getModuleManager().getModule(CustomThemeModule.class);
      } catch (Exception exception) {
         return null;
      }
   }

   protected float hudScale() {
      try {
         HudModule module = ClientMain.getInstance().getModuleManager().getModule(HudModule.class);
         return module == null ? HUD_SCALE : module.hudScaleSetting().getFloatValue();
      } catch (Exception exception) {
         return HUD_SCALE;
      }
   }

   protected static int withAlpha(int color, int alpha) {
      return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
   }

   protected static int mix(int a, int b, float amount) {
      float clamped = Math.max(0.0F, Math.min(1.0F, amount));
      int aA = a >>> 24 & 0xFF;
      int aR = a >>> 16 & 0xFF;
      int aG = a >>> 8 & 0xFF;
      int aB = a & 0xFF;
      int bA = b >>> 24 & 0xFF;
      int bR = b >>> 16 & 0xFF;
      int bG = b >>> 8 & 0xFF;
      int bB = b & 0xFF;
      int outA = Math.round(aA + (bA - aA) * clamped);
      int outR = Math.round(aR + (bR - aR) * clamped);
      int outG = Math.round(aG + (bG - aG) * clamped);
      int outB = Math.round(aB + (bB - aB) * clamped);
      return outA << 24 | outR << 16 | outG << 8 | outB;
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0 && this.isHovered(mouseX, mouseY)) {
         this.dragging = true;
         this.dragOffsetX = mouseX - this.x;
         this.dragOffsetY = mouseY - this.y;
         return true;
      }
      return false;
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button == 0 && this.dragging) {
         this.dragging = false;
         this.savedX = this.x;
         this.savedY = this.y;
         this.savePosition();
         return true;
      }
      return false;
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      if (!this.dragging) {
         return false;
      }
      this.x = (float)(mouseX - this.dragOffsetX);
      this.y = (float)(mouseY - this.dragOffsetY);
      this.clampPosition();
      return true;
   }

   public boolean isHovered(double mouseX, double mouseY) {
      return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.totalHeight;
   }

   protected BuiltText w(MSDFFont font, String text, float size, Color color) {
      return TextCache.a(font, text, size, color);
   }

   protected void drawTextWithFallback(Matrix4f matrix4f, MSDFFont font, String text, float x, float y, float size, Color color, float alpha) {
      if (text == null || text.isEmpty()) {
         return;
      }
      int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));
      int rgb = color.getRGB() & 0x00FFFFFF;
      if (rgb != 0xFFFFFF && rgb != 0x60A5FA && rgb != 0x3B82F6) {
         int r = rgb >>> 16 & 0xFF;
         int g = rgb >>> 8 & 0xFF;
         int b = rgb & 0xFF;
         int luma = (r + g + b) / 3;
         if (luma > 135 && luma < 230) {
            rgb = 0xA0A0A0;
         }
      }
      GuiDdntRender.drawText(matrix4f, text, x, y, size, (a << 24) | rgb);
   }

   protected void drawIcon(Matrix4f matrix4f, String icon, float x, float y, float size, Color color, float alpha) {
      if (icon == null || icon.isEmpty() || this.iconFontOrNull == null) {
         return;
      }
      BuiltText builtText = TextCache.a(this.iconFontOrNull, icon, size, color);
      if (builtText != null) {
         builtText.a(matrix4f, x, y, alpha);
      }
   }

   protected void clampPosition() {
      float screenWidth = 1920.0F;
      float screenHeight = HudManager.b().k();
      this.x = Math.max(0.0F, Math.min(this.x, Math.max(0.0F, screenWidth - this.width)));
      this.y = Math.max(0.0F, Math.min(this.y, Math.max(0.0F, screenHeight - this.totalHeight)));
   }

   public void setPosition(float x, float y) {
      this.x = x;
      this.y = y;
      this.savedX = x;
      this.savedY = y;
      this.savePosition();
   }

   protected void savePosition() {
      try {
         ClientMain client = ClientMain.getInstance();
         if (client == null || !client.isModulesLoaded()) {
            return;
         }
         Config config = client.getConfigManager().x();
         if (config == null) {
            return;
         }
         if (config.d() == null) {
            config.q(new HashMap<String, Position>());
         }
         config.d().put(this.configKey, new Position(this.savedX, this.savedY));
         if (client.getConfigSyncManager() != null) {
            client.getConfigSyncManager().d(config);
         }
      } catch (Exception exception) {
      }
   }

   protected Position z() {
      try {
         ClientMain client = ClientMain.getInstance();
         if (client == null) {
            return null;
         }
         Config config = client.getConfigManager().x();
         if (config == null) {
            return null;
         }
         if (config.d() == null) {
            config.q(new HashMap<String, Position>());
            return null;
         }
         return config.d().get(this.configKey);
      } catch (Exception exception) {
         return null;
      }
   }

   public boolean isAlwaysVisible() {
      return false;
   }

   protected boolean isLiquidGlassEnabled() {
      try {
         HudModule module = ClientMain.getInstance().getModuleManager().getModule(HudModule.class);
         return module != null && module.isEnabled() && module.liquidGlassSetting().getValue();
      } catch (Exception exception) {
         return false;
      }
   }

   protected boolean isCompactHudEnabled() {
      try {
         HudModule module = ClientMain.getInstance().getModuleManager().getModule(HudModule.class);
         return module != null && module.isEnabled() && module.compactHudSetting().getValue();
      } catch (Exception exception) {
         return false;
      }
   }

   protected boolean isSoftGlowEnabled() {
      try {
         HudModule module = ClientMain.getInstance().getModuleManager().getModule(HudModule.class);
         return module != null && module.isEnabled() && module.softGlowSetting().getValue();
      } catch (Exception exception) {
         return true;
      }
   }

   protected float liquidGlassOpacity() {
      try {
         HudModule module = ClientMain.getInstance().getModuleManager().getModule(HudModule.class);
         return module != null ? module.liquidGlassOpacitySetting().getFloatValue() : 1.0F;
      } catch (Exception exception) {
         return 1.0F;
      }
   }

   protected int glassify(int color) {
      if (!this.isLiquidGlassEnabled()) {
         return color;
      }
      int alpha = color >>> 24 & 0xFF;
      int adjusted = Math.max(18, Math.min(255, Math.round(alpha * this.liquidGlassOpacity())));
      return (color & 0x00FFFFFF) | (adjusted << 24);
   }

   protected void drawLiquidGlass(Matrix4f matrix4f, float x, float y, float width, float height, float radius, float alpha, float distortStrength) {
      int glassAlpha = Math.max(24, Math.min(255, Math.round(255.0F * alpha * this.liquidGlassOpacity())));
      int glassColor = (glassAlpha << 24) | 0x00FFFFFF;
      BuiltLiquidGlass glass = new BuiltLiquidGlass(
         new Size(width, height),
         new RadiusConfig(radius),
         new ColorPair(glassColor),
         1.0F,
         Math.max(1.1F, radius * 0.18F),
         50.0F,
         distortStrength,
         this.isCompactHudEnabled() ? 8.0F : 10.0F,
         1.0F,
         0.0F,
         this.isSoftGlowEnabled() ? 0.24F : 0.0F,
         this.isCompactHudEnabled() ? 5.0F : 8.0F
      );
      glass.a(matrix4f, x, y, alpha);
   }

   public MSDFFont B() {
      return this.ew;
   }

   public MSDFFont C() {
      return this.aja;
   }

   public MSDFFont D() {
      return this.Cj;
   }

   public MSDFFont E() {
      return this.Eb;
   }

   public float getX() {
      return this.x;
   }

   public float getY() {
      return this.y;
   }

   public float getSavedX() {
      return this.savedX;
   }

   public float getSavedY() {
      return this.savedY;
   }

   public float getDefaultX() {
      return this.defaultX;
   }

   public float getDefaultY() {
      return this.defaultY;
   }

   public float getWidth() {
      return this.width;
   }

   public float getLayoutWidth() {
      return this.getWidth();
   }

   public float getTotalHeight() {
      return this.totalHeight;
   }

   public boolean isDragging() {
      return this.dragging;
   }

   public double O() {
      return this.dragOffsetX;
   }

   public double P() {
      return this.dragOffsetY;
   }

   public boolean Q() {
      return this.initialized;
   }

   public boolean R() {
      return this.hidden;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getConfigKey() {
      return this.configKey;
   }

   public boolean hasHeader() {
      return this.hasHeader;
   }

   public BuiltRectangle V() {
      return this.backgroundRect;
   }

   public BuiltRectangle W() {
      return this.headerRect;
   }

   public void X(float value) {
      this.x = value;
   }

   public void Y(float value) {
      this.y = value;
   }

   public void Z(float value) {
      this.savedX = value;
   }

   public void aa(float value) {
      this.savedY = value;
   }

   public void ab(float value) {
      this.width = value;
   }

   public void ac(float value) {
      this.totalHeight = value;
   }

   public void ad(boolean value) {
      this.dragging = value;
   }

   public void ae(double value) {
      this.dragOffsetX = value;
   }

   public void af(double value) {
      this.dragOffsetY = value;
   }

   public void ag(boolean value) {
      this.initialized = value;
   }

   public void ah(boolean value) {
      this.hidden = value;
   }

   public void ai(BuiltRectangle rectangle) {
      this.backgroundRect = rectangle;
   }

   public void aj(BuiltRectangle rectangle) {
      this.headerRect = rectangle;
   }

   public HudLayoutManager ak() {
      return this.layoutManager;
   }

   public void al(HudLayoutManager layoutManager) {
      this.layoutManager = layoutManager;
   }
}
