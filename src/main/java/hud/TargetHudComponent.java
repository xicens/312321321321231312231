package hud;

import core.ClientMain;
import gui.GuiDdntRender;
import java.awt.Color;
import module.TargetHudModule;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import render.ColorCache;
import render.ColorPair;
import render.RadiusConfig;
import render.Size;
import render.ddnt.font.Fonts;

public class TargetHudComponent extends HudComponent {
   private final MinecraftClient mc = MinecraftClient.getInstance();
   private static AbstractClientPlayerEntity target;
   private static long lastSeenAt;
   private static boolean callbackRegistered;
   private float shownHealth = 20.0F;
   private float shownMaxHealth = 20.0F;
   private float shownDistance = 0.0F;
   private float shownProgress = 1.0F;

   public TargetHudComponent(float x, float y) {
      super(x, y, "Target HUD", "target_template_v3", false);
      registerCallback();
   }

   @Override
   public boolean isAlwaysVisible() {
      return true;
   }

   @Override
   protected float calculateContentHeight() {
      return 0.0F;
   }

   @Override
   protected void renderContent(Matrix4f matrix4f, float contentX, float contentY, float alpha) {
   }

   @Override
   public void render(Matrix4f matrix4f, float alpha) {
      this.initialize();
      AbstractClientPlayerEntity player = this.resolveTarget();
      if (player == null) {
         return;
      }

      TargetHudModule settings = ClientMain.getInstance().getModuleManager().getModule(TargetHudModule.class);
      float scale = Math.max(0.3F, settings != null ? settings.c().getFloatValue() : 1.0F);
      float boxWidth = Math.max(120.0F, settings != null ? settings.d().getFloatValue() : 206.0F);
      float boxHeight = Math.max(34.0F, settings != null ? settings.e().getFloatValue() : 62.0F);
      float round = Math.max(8.0F, settings != null ? settings.g().getFloatValue() : 12.0F);
      float barHeight = Math.max(3.0F, settings != null ? settings.h().getFloatValue() : 3.0F);
      float pad = Math.max(6.0F, boxHeight * 0.19F);
      float avatarSize = Math.min(settings != null ? settings.f().getFloatValue() : 38.0F, boxHeight - pad * 2.0F);

      if (!this.dragging) {
         this.x = this.savedX;
         this.y = this.savedY;
      }

      this.width = boxWidth * scale;
      this.totalHeight = boxHeight * scale;
      this.clampPosition();

      this.shownHealth += (player.getHealth() - this.shownHealth) * 0.14F;
      this.shownMaxHealth += (Math.max(1.0F, player.getMaxHealth()) - this.shownMaxHealth) * 0.18F;
      if (this.mc.player != null) {
         this.shownDistance += (this.mc.player.distanceTo(player) - this.shownDistance) * 0.20F;
      }

      int accent = this.themeAccent(0xFF7C8DFF);
      int accent2 = this.themeAccent2(0xFF60A5FA);
      int bgLeft = withAlpha(mix(this.themeSurfaceAlt(0xFF232832), 0xFF232832, 0.62F), Math.round(238.0F * alpha));
      int bgRight = withAlpha(mix(this.themeSurface(0xFF0F0F14), 0xFF0F0F14, 0.86F), Math.round(240.0F * alpha));
      int bgBottom = withAlpha(0xFF08090D, Math.round(242.0F * alpha));

      float x = this.x;
      float y = this.y;
      float w = boxWidth * scale;
      float h = boxHeight * scale;
      float r = round * scale;
      float p = pad * scale;
      float head = avatarSize * scale;
      float headY = y + (h - head) * 0.5F;

      GuiDdntRender.drawSoftShadow(matrix4f, x, y, w, h, r, 7.0F * scale, Math.round(82.0F * alpha));
      GuiDdntRender.drawRoundRect(matrix4f, x, y, w, h, r, withAlpha(0xFFFFFFFF, Math.round(18.0F * alpha)));
      GuiDdntRender.drawRoundRectGradient(matrix4f, x + scale, y + scale, w - 2.0F * scale, h - 2.0F * scale, Math.max(1.0F, r - scale), bgLeft, bgRight, bgLeft, bgBottom);
      GuiDdntRender.drawRoundRect(matrix4f, x + p - 2.0F * scale, headY - 2.0F * scale, head + 4.0F * scale, head + 4.0F * scale, 10.0F * scale, withAlpha(0xFF151922, Math.round(250.0F * alpha)));

      float infoX = x + p + head + 12.0F * scale;
      float infoRight = x + w - p;
      float infoW = Math.max(70.0F * scale, infoRight - infoX);
      this.drawHead(matrix4f, player, x + p, headY, head);

      float targetProgress = Math.max(0.0F, Math.min(1.0F, this.shownHealth / Math.max(1.0F, this.shownMaxHealth)));
      this.shownProgress += (targetProgress - this.shownProgress) * 0.20F;
      float progress = Math.max(0.0F, Math.min(1.0F, this.shownProgress));
      String name = fitToWidth(player.getName().getString(), infoW - 38.0F * scale, 14.0F * scale);
      String hpLine = Math.round(this.shownHealth) + " hp";
      String distance = String.format(java.util.Locale.ROOT, "%.1fm", this.shownDistance);

      float nameSize = Math.max(7.0F, 14.0F * scale);
      float infoSize = Math.max(5.0F, 8.0F * scale);
      float hpWidth = widthOf(hpLine, infoSize);
      this.drawTextWithFallback(matrix4f, this.Cj, name, infoX, y + 10.0F * scale, nameSize, new Color(255, 255, 255), alpha);
      this.drawTextWithFallback(matrix4f, this.Cj, hpLine, infoRight - hpWidth, y + 11.5F * scale, infoSize, new Color(188, 188, 198), alpha);
      this.drawTextWithFallback(matrix4f, this.Cj, distance, infoX, y + 29.0F * scale, infoSize, new Color(168, 168, 178), alpha);

      float barH = barHeight * scale;
      float barY = y + h - 12.0F * scale - barH;
      float barRound = Math.max(1.0F, barH * 0.5F);
      GuiDdntRender.drawRoundRect(matrix4f, infoX, barY, infoW, barH, barRound, withAlpha(0xFF20242D, Math.round(238.0F * alpha)));
      GuiDdntRender.drawSoftShadow(matrix4f, infoX, barY, Math.max(barH, infoW * progress), barH, barRound, 3.0F * scale, Math.round(45.0F * alpha));
      GuiDdntRender.drawRoundRectGradient(matrix4f, infoX, barY, Math.max(barH, infoW * progress), barH, barRound, accent, accent2, accent, accent2);
   }

   private static void registerCallback() {
      if (callbackRegistered) {
         return;
      }
      callbackRegistered = true;
      AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
         if (player == MinecraftClient.getInstance().player && entity instanceof AbstractClientPlayerEntity targetPlayer) {
            target = targetPlayer;
            lastSeenAt = System.currentTimeMillis();
         }
         return ActionResult.PASS;
      });
   }

   private AbstractClientPlayerEntity resolveTarget() {
      if (this.hidden) {
         return this.mc.player;
      }
      if (this.mc.currentScreen instanceof ChatScreen && this.mc.player instanceof AbstractClientPlayerEntity self) {
         return self;
      }
      if (target != null && target.isAlive() && System.currentTimeMillis() - lastSeenAt < 5000L) {
         return target;
      }
      return null;
   }

   private String resolveArmorText(AbstractClientPlayerEntity player) {
      int armor = player.getArmor();
      return armor > 0 ? armor + " armor" : "no armor";
   }

   private void drawHead(Matrix4f matrix4f, AbstractClientPlayerEntity player, float x, float y, float size) {
      if (player == null) {
         return;
      }
      Identifier texture = player.getSkinTextures().texture();
      int color = ColorCache.d(255, 255, 255, 1.0F);
      ColorPair pair = ColorCache.e(color);
      float radius = Math.max(2.0F, Math.min(10.0F, size * 0.22F));
      qr.a()
         .a(new Size(size, size))
         .e(0.125F, 0.125F, 0.125F, 0.125F, MinecraftClient.getInstance().getTextureManager().getTexture(texture))
         .c(pair)
         .d(1.0F)
         .b(new RadiusConfig(radius, radius, radius, radius))
         .a()
         .render(matrix4f, x, y, 0.0F);
   }

   private float widthOf(String text, float size) {
      return text == null ? 0.0F : Fonts.getSize((int)Math.max(4.0F, Math.min(32.0F, size))).getStringWidth(text);
   }

   private String fitToWidth(String text, float maxWidth, float size) {
      if (text == null || text.isEmpty()) {
         return "";
      }
      if (this.widthOf(text, size) <= maxWidth) {
         return text;
      }
      String ellipsis = "...";
      String value = text;
      while (value.length() > 1 && this.widthOf(value + ellipsis, size) > maxWidth) {
         value = value.substring(0, value.length() - 1);
      }
      return value + ellipsis;
   }
}
