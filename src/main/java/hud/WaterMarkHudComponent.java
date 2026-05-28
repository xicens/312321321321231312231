package hud;

import core.ClientMain;
import gui.GuiDdntRender;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import util.TPSTracker;

public class WaterMarkHudComponent extends HudComponent {
   private final MinecraftClient mc = MinecraftClient.getInstance();
   private static final Identifier GHOST_LOGO = Identifier.of("minecraft", "textures/ghost_logo.png");

   public WaterMarkHudComponent(float x, float y) {
      super(x, y, "Watermark", "watermark_template_v3", false);
   }

   @Override
   public boolean isAlwaysVisible() {
      return true;
   }

   @Override
   protected float calculateContentHeight() {
      return 17.0F;
   }

   @Override
   protected void renderContent(Matrix4f matrix4f, float contentX, float contentY, float alpha) {
   }

   @Override
   public void render(Matrix4f matrix4f, float alpha) {
      this.initialize();
      HudModule hud = ClientMain.getInstance().getModuleManager().getModule(HudModule.class);
      float s = hud == null ? this.hudScale() : hud.hudScaleSetting().getFloatValue();
      List<String> cells = new ArrayList<>();
      if (hud == null || hud.r().getValue()) cells.add("Xicens");
      if (hud == null || hud.d().getValue()) cells.add(fpsText());
      if (hud == null || hud.e().getValue()) cells.add(pingText());
      if (hud == null || hud.f().getValue()) cells.add(tpsText());
      float[] widths = new float[cells.size()];
      float total = 22.0F * s + 56.0F * s;
      for (int i = 0; i < cells.size(); i++) {
         widths[i] = Math.max(116.0F * s, cells.get(i).length() * 13.5F * s + 48.0F * s);
         total += widths[i];
      }

      this.width = Math.max(Math.max(520.0F * s, hud == null ? 0.0F : hud.t().getFloatValue()), total);
      this.totalHeight = Math.max(Math.max(56.0F * s, hud == null ? 0.0F : hud.u().getFloatValue()), 18.0F * s);
      this.clampPosition();

      int accent = this.themeAccent(0xFF7C8DFF);
      int accent2 = this.themeAccent2(0xFF60A5FA);
      float radius = Math.max(12.0F * s, hud == null ? 18.0F * s : hud.v().getFloatValue());
      GuiDdntRender.drawSoftShadow(matrix4f, this.x, this.y, this.width, this.totalHeight, radius, 6.0F * s, 82);
      GuiDdntRender.drawRoundRect(matrix4f, this.x, this.y, this.width, this.totalHeight, radius, withAlpha(0xFFFFFFFF, 18));
      GuiDdntRender.drawRoundRectGradient(
         matrix4f,
         this.x + s,
         this.y + s,
         this.width - 2.0F * s,
         this.totalHeight - 2.0F * s,
         Math.max(1.0F, radius - s),
         withAlpha(mix(this.themeSurfaceAlt(0xFF242832), 0xFF242832, 0.62F), 232),
         withAlpha(mix(this.themeSurface(0xFF0F0F14), 0xFF0F0F14, 0.78F), 235),
         withAlpha(mix(this.themeSurface(0xFF0F0F14), 0xFF0F0F14, 0.82F), 238),
         withAlpha(0xFF08090D, 238)
      );
      float iconSize = 44.0F * s;
      float iconY = this.y + (this.totalHeight - iconSize) * 0.5F;
      GuiDdntRender.drawRoundRectGradient(matrix4f, this.x + 18.0F * s, iconY + 4.0F * s, 34.0F * s, 34.0F * s, 17.0F * s, withAlpha(accent, 82), withAlpha(accent2, 64), withAlpha(accent, 42), withAlpha(accent2, 74));
      GuiDdntRender.drawTexture(matrix4f, GHOST_LOGO, this.x + 13.0F * s, iconY, iconSize, iconSize, 0xFFFFFFFF);
      float x = this.x + 70.0F * s;
      float textY = this.y + (this.totalHeight - 25.0F * s) * 0.5F - 0.4F * s;
      for (int i = 0; i < cells.size(); i++) {
         if (i > 0) {
            GuiDdntRender.drawRect(matrix4f, x, this.y + 14.0F * s, 1.0F, this.totalHeight - 28.0F * s, withAlpha(this.themeStroke(0xFF343743), 115));
         }
         this.drawTextWithFallback(matrix4f, this.Cj, cells.get(i), x + 24.0F * s, textY, 24.0F * s, new Color(i == 0 ? accent : 0xFFFFFFFF, true), alpha);
         x += widths[i];
      }
   }

   private String fpsText() {
      return this.mc == null ? "0 fps" : this.mc.getCurrentFps() + " fps";
   }

   private String pingText() {
      if (this.mc == null || this.mc.player == null || this.mc.player.networkHandler == null) {
         return "0 ms";
      }
      PlayerListEntry entry = this.mc.player.networkHandler.getPlayerListEntry(this.mc.player.getUuid());
      return (entry == null ? 0 : entry.getLatency()) + " ms";
   }

   private String tpsText() {
      try {
         return Math.round(TPSTracker.getInstance().getTps() * 10.0F) / 10.0F + " tps";
      } catch (Throwable ignored) {
         return "20 tps";
      }
   }
}
