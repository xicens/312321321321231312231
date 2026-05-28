package render;

import p.vt;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public final class BuiltColorPicker implements Renderable {
   private static final ShaderProgramKey Dt = new ShaderProgramKey(Identifier.of("minecraft", "core/colorpicker"), VertexFormats.POSITION_COLOR, Defines.EMPTY);
   private final float yL;
   private final float eJ;
   private final vt BV;
   private final float asJ;
   private final float mx;
   private final float up;
   private final float EW;

   public BuiltColorPicker(float f, float f1, vt vt, float f2, float f3, float f4, float f5) {
      this.yL = f;
      this.eJ = f1;
      this.BV = vt;
      this.asJ = f2;
      this.mx = f3;
      this.up = f4;
      this.EW = f5;
   }

   @Override
   public void render(Matrix4f matrix4f, float f, float f1, float f2) {
      this.a(matrix4f, f, f1, 1.0F);
   }

   public void a(Matrix4f matrix4f, float f, float f1, float f2) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      ShaderProgram shaderprogram = RenderSystem.setShader(Dt);
      if (shaderprogram != null) {
         GlUniform u;
         if ((u = shaderprogram.getUniform("Size")) != null) u.set(this.yL, this.eJ);
         if ((u = shaderprogram.getUniform("PickerType")) != null) u.set(this.BV.b());
         if ((u = shaderprogram.getUniform("Hue")) != null) u.set(this.asJ);
         if ((u = shaderprogram.getUniform("Saturation")) != null) u.set(this.mx);
         if ((u = shaderprogram.getUniform("Brightness")) != null) u.set(this.up);
         if ((u = shaderprogram.getUniform("Alpha")) != null) u.set(f2);
         if ((u = shaderprogram.getUniform("CornerRadius")) != null) u.set(this.EW);
      }
      BufferBuilder bufferbuilder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      int i = (int)(f2 * 255.0F) << 24 | 16777215;
      bufferbuilder.vertex(matrix4f, f, f1, 0.0F).color(i);
      bufferbuilder.vertex(matrix4f, f, f1 + this.eJ, 0.0F).color(i);
      bufferbuilder.vertex(matrix4f, f + this.yL, f1 + this.eJ, 0.0F).color(i);
      bufferbuilder.vertex(matrix4f, f + this.yL, f1, 0.0F).color(i);
      BufferRenderer.drawWithGlobalProgram(bufferbuilder.end());
      RenderSystem.enableDepthTest();
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
   }

   public float b() {
      return this.yL;
   }

   public float c() {
      return this.eJ;
   }
}
