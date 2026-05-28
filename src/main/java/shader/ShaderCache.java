package shader;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

public class ShaderCache {
   private static final Map<String, ShaderData> cache = new HashMap<String, ShaderData>();
   private static boolean initialized = false;

   private static final String[][] ASSET_SHADER_ALIASES = new String[][]{
      {"blur", "blur"},
      {"liquid_glass", "liquidglass"}
   };

   public static synchronized void a() {
      if (!initialized) {
         try {
            ShaderDataFetcher shaderdatafetcher = new ShaderDataFetcher();
            for (ShaderData shaderdata : shaderdatafetcher.a()) {
               cache.put(shaderdata.getName(), shaderdata);
            }
         } catch (Throwable t) {
         }
         initialized = true;
      }
   }

   public static ShaderData getShader(String s) {
      if (!initialized) {
         a();
      }
      ShaderData data = cache.get(s);
      if (data != null) {
         return data;
      }
      data = loadFromAssets(s);
      if (data != null) {
         cache.put(s, data);
      }
      return data;
   }

   private static ShaderData loadFromAssets(String cacheKey) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client == null || client.getResourceManager() == null) {
         return null;
      }
      String assetName = null;
      for (String[] pair : ASSET_SHADER_ALIASES) {
         if (pair[1].equals(cacheKey)) {
            assetName = pair[0];
            break;
         }
      }
      if (assetName == null) {
         return null;
      }
      String base = "shaders/core/" + assetName;
      byte[] json = readResource(client, Identifier.of("minecraft", base + ".json"));
      byte[] fsh = readResource(client, Identifier.of("minecraft", base + ".fsh"));
      byte[] vsh = readResource(client, Identifier.of("minecraft", base + ".vsh"));
      if (json == null || json.length == 0) {
         return null;
      }
      return new ShaderDataFromAssets(cacheKey, json, fsh != null ? fsh : new byte[0], vsh != null ? vsh : new byte[0]);
   }

   private static byte[] readResource(MinecraftClient client, Identifier id) {
      try {
         var opt = client.getResourceManager().getResource(id);
         if (opt.isEmpty()) {
            return null;
         }
         try (InputStream in = opt.get().getInputStream()) {
            return in.readAllBytes();
         }
      } catch (Exception e) {
         return null;
      }
   }

   public static void clear() {
      cache.clear();
      initialized = false;
   }
}
