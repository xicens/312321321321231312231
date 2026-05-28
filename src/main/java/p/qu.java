package p;

import com.mojang.blaze3d.systems.RenderSystem;
import font.MSDFFont;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import font.Glyph;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import render.ShaderUtil;
import shader.ShaderResource;

public class qu {
   private static final Identifier FALLBACK_ATLAS = Identifier.of("ddnt", "fonts/unbounded-medium-atlas.png");
   private String name = "?";
   private String dataFileName;
   private Identifier atlasIdentifier;
   private String desktopAtlasFileName;

   public qu() {
   }

   public qu a(String s) {
      this.name = s;
      return this;
   }

   public qu b(String s) {
      this.dataFileName = s;
      return this;
   }

   public qu c(String s) {
      this.desktopAtlasFileName = s;
      this.atlasIdentifier = null;
      return this;
   }

   private NativeImage d(BufferedImage bufferedimage) {
      int i = bufferedimage.getWidth();
      int j = bufferedimage.getHeight();
      NativeImage nativeimage = new NativeImage(i, j, false);

      for (int k = 0; k < i; k++) {
         for (int l = 0; l < j; l++) {
            nativeimage.setColorArgb(k, l, bufferedimage.getRGB(k, l));
         }
      }

      return nativeimage;
   }

   public MSDFFont e() {
      bn bn = null;
      mz fontCache = mz.b();
      String s3 = this.dataFileName;
      String s = s3 + ".json";

      try {
         ShaderResource shaderresource = fontCache.c().get(s);
         if (shaderresource != null) {
            try (InputStream inputstream = shaderresource.toResource().getInputStream()) {
               String s1 = new String(inputstream.readAllBytes(), StandardCharsets.UTF_8);
               bn = ShaderUtil.<bn>b(s1, bn.class);
            }
         }
      } catch (Exception exception) {
         throw new RuntimeException("Failed to load font data: " + s, exception);
      }

      if (bn == null) {
         return null;
      } else {
         Object object;
         if (this.desktopAtlasFileName != null) {
            try {
               byte[] abyte = olt.c(this.dataFileName);
               if (abyte == null) {
                  throw new IOException("Font atlas not found in cache");
               }

               ByteArrayInputStream bytearrayinputstream = new ByteArrayInputStream(abyte);
               BufferedImage bufferedimage = ImageIO.read(bytearrayinputstream);
               if (bufferedimage == null) {
                  throw new IOException("Failed to read image from bytes");
               }

               object = new NativeImageBackedTexture(this.d(bufferedimage));
            } catch (IOException ioexception) {
               object = null;
               if (this.dataFileName != null) {
                  try {
                     Identifier assetAtlas = Identifier.of("ddnt", "fonts/" + this.dataFileName + ".png");
                     var rm = MinecraftClient.getInstance().getResourceManager();
                     if (rm != null) {
                        var res = rm.getResource(assetAtlas).orElse(null);
                        if (res != null) {
                           try (InputStream in = res.getInputStream()) {
                              BufferedImage img = ImageIO.read(in);
                              if (img != null) {
                                 object = new NativeImageBackedTexture(this.d(img));
                              }
                           }
                        }
                     }
                  } catch (Throwable t) {
                  }
               }
               if (object == null) {
                  Identifier atlasId = this.atlasIdentifier != null ? this.atlasIdentifier : FALLBACK_ATLAS;
                  object = MinecraftClient.getInstance().getTextureManager().getTexture(atlasId);
               }
            }
         } else {
            if (this.atlasIdentifier == null) {
               throw new RuntimeException("No atlas source specified");
            }

            object = MinecraftClient.getInstance().getTextureManager().getTexture(this.atlasIdentifier);
         }

         AbstractTexture texture = (AbstractTexture)object;
         RenderSystem.recordRenderCall(() -> {
            texture.setFilter(true, false);
         });
         float f = bn.a().b();
         float f1 = bn.a().c();
         Map<Integer, Glyph> map = bn.c().stream().collect(Collectors.toMap(pqg::a, pqg -> {
            return new Glyph(pqg, f, f1);
         }));
         HashMap<Integer, Map<Integer, Float>> hashmap = new HashMap<>();
         bn.d().forEach(um -> {
            Map<Integer, Float> map2 = hashmap.computeIfAbsent(um.a(), integer -> new HashMap<>());
            map2.put(um.b(), um.c());
         });
         String s2 = "?".equals(this.name) ? this.dataFileName : this.name;
         return new MSDFFont(s2, (AbstractTexture)object, bn.a(), bn.b(), map, hashmap);
      }
   }
}
