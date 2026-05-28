package p;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import shader.ShaderResource;

public class mz {
   private final Map<String, ShaderResource> fontAssets = new HashMap<String, ShaderResource>();
   private static final String[] FONT_NAMES = new String[]{"a", "aa", "b", "bb", "c", "icons"};
   private static final Identifier MSDF_ASSET = Identifier.of("ddnt", "fonts/unbounded-medium-atlas.json");

   public mz() {
      ng.a();

      for (String s : FONT_NAMES) {
         this.a(s);
      }
   }

   private void a(String s) {
      wi wi = ng.b(s);
      if (wi != null) {
         this.fontAssets.put(s + ".json", ShaderResource.b("fonts/" + s + ".json", wi.a()));
         return;
      }
      byte[] fromAssets = loadMsdfFromAssets(s);
      if (fromAssets == null) {
         fromAssets = loadMsdfFromAssets();
      }
      if (fromAssets != null) {
         this.fontAssets.put(s + ".json", ShaderResource.b("fonts/" + s + ".json", fromAssets));
      }
   }

   private static byte[] loadMsdfFromAssets(String fontName) {
      try {
         var rm = MinecraftClient.getInstance().getResourceManager();
         if (rm == null) return null;
         var id = Identifier.of("ddnt", "fonts/" + fontName + ".json");
         var res = rm.getResource(id).orElse(null);
         if (res == null) return null;
         try (InputStream in = res.getInputStream()) {
            return in.readAllBytes();
         }
      } catch (Throwable t) {
         return null;
      }
   }

   private static byte[] loadMsdfFromAssets() {
      try {
         var rm = MinecraftClient.getInstance().getResourceManager();
         if (rm == null) return null;
         var res = rm.getResource(MSDF_ASSET).orElse(null);
         if (res == null) return null;
         try (InputStream in = res.getInputStream()) {
            return in.readAllBytes();
         }
      } catch (Throwable t) {
         return null;
      }
   }

   public static mz b() {
      return new mz();
   }

   public Map<String, ShaderResource> c() {
      return this.fontAssets;
   }
}
