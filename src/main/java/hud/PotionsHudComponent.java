package hud;

import core.ClientMain;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;
import org.joml.Matrix4f;

public class PotionsHudComponent extends ListHudComponent<ud> {
   public PotionsHudComponent(float x, float y) {
      super(x, y, "Potions", "Potions_template_v3", 34.0F, 220.0F);
      this.width = 570.0F;
   }

   @Override
   public boolean isAlwaysVisible() {
      return true;
   }

   @Override
   protected void b() {
      HashSet<String> preview = new HashSet<>();
      preview.add("Speed_0");
      preview.add("Strength_1");
      preview.add("Resistance_0");
      this.entryManager.a(preview, id -> switch (id) {
         case "Speed_0" -> new ud("Speed", "5:00", null, null, id);
         case "Strength_1" -> new ud("Strength II", "2:14", null, null, id);
         default -> new ud("Resistance", "0:48", null, null, id);
      });
   }

   @Override
   protected void a() {
      MinecraftClient client = MinecraftClient.getInstance();
      HudModule hud = ClientMain.getInstance().getModuleManager().getModule(HudModule.class);
      float configuredWidth = hud == null ? 156.0F : hud.potionsWidthSetting().getFloatValue();
      this.width = Math.max(420.0F * this.hudScale(), configuredWidth * this.hudScale());
      if (client.player == null) {
         return;
      }
      HashSet<String> ids = new HashSet<>();
      HashMap<String, StatusEffectInstance> map = new HashMap<>();
      Collection<StatusEffectInstance> effects = client.player.getStatusEffects();
      for (StatusEffectInstance instance : effects) {
         StatusEffect effect = instance.getEffectType().value();
         String id = effect.getName().getString() + "_" + instance.getAmplifier();
         ids.add(id);
         map.put(id, instance);
      }
      this.entryManager.a(ids, id -> {
         StatusEffectInstance instance = map.get(id);
         if (instance == null) {
            return null;
         }
         String name = oz.f(instance.getEffectType().value(), 15);
         if (instance.getAmplifier() > 0) {
            name = name + " " + oz.a(instance.getAmplifier() + 1);
         }
         return new ud(name, oz.b(instance.getDuration()), instance.getEffectType(), instance, id);
      });
      float needed = this.width;
      for (ud entry : this.entryManager.e()) {
         float s = this.hudScale();
         float nameWidth = this.aja != null ? this.aja.c(entry.TK, 7.5F * s) : entry.TK.length() * 6.0F * s;
         float timeWidth = this.Cj != null ? this.Cj.c(entry.BP, 7.0F * s) : entry.BP.length() * 5.5F * s;
         needed = Math.max(needed, 22.0F * s + nameWidth + timeWidth + 40.0F * s);
      }
      this.width = Math.min(620.0F, needed);
   }

   @Override
   protected float calculateContentHeight() {
      HudModule hud = ClientMain.getInstance().getModuleManager().getModule(HudModule.class);
      float height = super.calculateContentHeight();
      float min = hud == null ? 24.0F : hud.potionsHeightSetting().getFloatValue();
      return Math.max(height, min * this.hudScale());
   }

   @Override
   protected void d(Matrix4f matrix4f, float x, float y, ud entry, float rowHeight, float alpha) {
      float s = this.hudScale();
      float rowX = x + 10.0F * s;
      float rowWidth = this.width - 20.0F * s;
      gui.GuiDdntRender.drawRoundRect(matrix4f, rowX, y, rowWidth, rowHeight, 9.0F * s, withAlpha(this.themeSurfaceAlt(0xFF11131A), 230));
      gui.GuiDdntRender.drawRoundRect(
         matrix4f,
         rowX + 5.0F * s,
         y + 4.0F * s,
         9.0F * s,
         9.0F * s,
         4.5F * s,
         withAlpha(this.themeAccent(0xFF7C8DFF), 245)
      );
      this.drawTextWithFallback(matrix4f, this.aja, trim(entry.TK, 18), rowX + 20.0F * s, y + 5.0F * s, 8.0F * s, Bz, alpha);
      float timeWidth = this.Cj != null ? this.Cj.c(entry.BP, 7.0F * s) : entry.BP.length() * 10.0F;
      float pillWidth = Math.max(30.0F * s, timeWidth + 10.0F * s);
      float pillX = rowX + rowWidth - pillWidth - 5.0F * s;
      gui.GuiDdntRender.drawRoundRect(matrix4f, pillX, y + 4.0F * s, pillWidth, rowHeight - 8.0F * s, 8.0F * s, withAlpha(this.themeSurface(0xFF202431), 236));
      this.drawTextWithFallback(matrix4f, this.Cj, entry.BP, pillX + (pillWidth - timeWidth) * 0.5F, y + 5.0F * s, 7.0F * s, KY, alpha);
   }

   private static String trim(String text, int max) {
      if (text == null) {
         return "";
      }
      return text.length() <= max ? text : text.substring(0, Math.max(0, max - 2)) + "..";
   }
}
