package render.ddnt.shape.implement;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL13;
import render.ddnt.DrawEngine;
import render.ddnt.DrawEngineImpl;
import render.ddnt.DdntColorUtil;
import render.ddnt.shape.Shape;
import render.ddnt.shape.ShapeProperties;

public class Blur implements Shape {

    private static final DrawEngine DRAW_ENGINE = new DrawEngineImpl();
    private static final Tessellator TESSELLATOR = Tessellator.getInstance();
    private static final ShaderProgramKey SHADER_KEY = new ShaderProgramKey(
            Identifier.of("ddnt", "core/blur"), VertexFormats.POSITION, Defines.EMPTY);

    public Framebuffer input;
    public final Vector2f resolution = new Vector2f();

    @Override
    public void render(ShapeProperties shape) {
        var mc = MinecraftClient.getInstance();
        var window = mc.getWindow();
        float scale = (float) window.getScaleFactor();
        float alpha = RenderSystem.getShaderColor().length > 3 ? RenderSystem.getShaderColor()[3] : 1f;

        Matrix4f matrix4f = shape.getMatrix().peek().getPositionMatrix();
        Vector3f pos = matrix4f.transformPosition(shape.getX(), shape.getY(), 0, new Vector3f()).mul(scale);
        Vector3f size = matrix4f.getScale(new Vector3f()).mul(scale);
        Vector4f round = shape.getRound().mul(size.y);
        float quality = shape.getQuality();
        float softness = shape.getSoftness();
        float thickness = shape.getThickness();
        float width = shape.getWidth() * size.x;
        float height = shape.getHeight() * size.y;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();

        BufferBuilder buffer = TESSELLATOR.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
        DRAW_ENGINE.quad(matrix4f, buffer,
                shape.getX() - softness / 2, shape.getY() - softness / 2,
                shape.getWidth() + softness, shape.getHeight() + softness);

        if (input != null) {
            RenderSystem.activeTexture(GL13.GL_TEXTURE0);
            RenderSystem.bindTexture(input.getColorAttachment());
        }
        ShaderProgram shader = RenderSystem.setShader(SHADER_KEY);
        if (shader != null) {
            shader.getUniformOrDefault("size").set(width, height);
            shader.getUniformOrDefault("location").set(pos.x, window.getHeight() - height - pos.y);
            shader.getUniformOrDefault("radius").set(round);
            shader.getUniformOrDefault("softness").set(softness);
            shader.getUniformOrDefault("thickness").set(thickness);
            shader.getUniformOrDefault("Quality").set(quality);
            int cx = shape.getColor().x, cy = shape.getColor().y, cz = shape.getColor().z, cw = shape.getColor().w;
            int oc = shape.getOutlineColor();
            shader.getUniformOrDefault("color1").set(DdntColorUtil.redf(cx), DdntColorUtil.greenf(cx), DdntColorUtil.bluef(cx), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(cx, alpha)));
            shader.getUniformOrDefault("color2").set(DdntColorUtil.redf(cy), DdntColorUtil.greenf(cy), DdntColorUtil.bluef(cy), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(cy, alpha)));
            shader.getUniformOrDefault("color3").set(DdntColorUtil.redf(cz), DdntColorUtil.greenf(cz), DdntColorUtil.bluef(cz), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(cz, alpha)));
            shader.getUniformOrDefault("color4").set(DdntColorUtil.redf(cw), DdntColorUtil.greenf(cw), DdntColorUtil.bluef(cw), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(cw, alpha)));
            shader.getUniformOrDefault("outlineColor").set(DdntColorUtil.redf(oc), DdntColorUtil.greenf(oc), DdntColorUtil.bluef(oc), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(oc, alpha)));
            shader.getUniformOrDefault("InputResolution").set(resolution.x, resolution.y);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }

    public void setup() {
        var mc = MinecraftClient.getInstance();
        Framebuffer buffer = mc.getFramebuffer();
        if (input == null) {
            input = new SimpleFramebuffer(mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), false);
        }
        input.beginWrite(false);
        buffer.draw(input.textureWidth, input.textureHeight);
        buffer.beginWrite(false);
        if (input.textureWidth != mc.getWindow().getFramebufferWidth() || input.textureHeight != mc.getWindow().getFramebufferHeight()) {
            input.resize(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
        }
        resolution.set((float) buffer.textureWidth, (float) buffer.textureHeight);
    }
}
