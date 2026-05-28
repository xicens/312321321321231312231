package render.ddnt.shape.implement;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import render.ddnt.DrawEngine;
import render.ddnt.DrawEngineImpl;
import render.ddnt.DdntColorUtil;
import render.ddnt.shape.Shape;
import render.ddnt.shape.ShapeProperties;

public class RoundRectangle implements Shape {

    private static final DrawEngine DRAW_ENGINE = new DrawEngineImpl();
    private static final Tessellator TESSELLATOR = Tessellator.getInstance();
    private static final ShaderProgramKey SHADER_KEY = new ShaderProgramKey(
            Identifier.of("ddnt", "core/round"), VertexFormats.POSITION, Defines.EMPTY);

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

        ShaderProgram shader = RenderSystem.setShader(SHADER_KEY);
        if (shader != null) {
            int c1 = shape.getColor().x, c2 = shape.getColor().y, c3 = shape.getColor().z, c4 = shape.getColor().w;
            int oc = shape.getOutlineColor();
            shader.getUniformOrDefault("size").set(width, height);
            shader.getUniformOrDefault("location").set(pos.x, window.getHeight() - height - pos.y);
            shader.getUniformOrDefault("radius").set(round);
            shader.getUniformOrDefault("softness").set(softness);
            shader.getUniformOrDefault("thickness").set(thickness);
            shader.getUniformOrDefault("color1").set(DdntColorUtil.redf(c1), DdntColorUtil.greenf(c1), DdntColorUtil.bluef(c1), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(c1, alpha)));
            shader.getUniformOrDefault("color2").set(DdntColorUtil.redf(c2), DdntColorUtil.greenf(c2), DdntColorUtil.bluef(c2), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(c2, alpha)));
            shader.getUniformOrDefault("color3").set(DdntColorUtil.redf(c3), DdntColorUtil.greenf(c3), DdntColorUtil.bluef(c3), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(c3, alpha)));
            shader.getUniformOrDefault("color4").set(DdntColorUtil.redf(c4), DdntColorUtil.greenf(c4), DdntColorUtil.bluef(c4), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(c4, alpha)));
            shader.getUniformOrDefault("outlineColor").set(DdntColorUtil.redf(oc), DdntColorUtil.greenf(oc), DdntColorUtil.bluef(oc), DdntColorUtil.alphaf(DdntColorUtil.multAlpha(oc, alpha)));
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }
}
