package render.ddnt.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import render.ddnt.DrawEngine;
import render.ddnt.DrawEngineImpl;
import render.ddnt.DdntColorUtil;

import java.util.ArrayList;
import java.util.List;

public final class Render2DUtil {

    private static final List<Quad> QUAD_QUEUE = new ArrayList<>();
    private static final DrawEngine DRAW_ENGINE = new DrawEngineImpl();
    private static final Tessellator TESSELLATOR = Tessellator.getInstance();

    public static void drawQuad(float x, float y, float width, float height, int color) {
        float[] shaderColor = RenderSystem.getShaderColor();
        float alpha = (shaderColor != null && shaderColor.length > 3) ? shaderColor[3] : 1f;
        QUAD_QUEUE.add(new Quad(x, y, width, height, DdntColorUtil.getColor(
                DdntColorUtil.red(color), DdntColorUtil.green(color), DdntColorUtil.blue(color),
                Math.round(DdntColorUtil.alpha(color) * alpha))));
    }

    public static void onRender(DrawContext context) {
        if (QUAD_QUEUE.isEmpty()) return;
        MatrixStack matrix = context.getMatrices();
        Matrix4f matrix4f = matrix.peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = TESSELLATOR.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (Quad q : QUAD_QUEUE) {
            DRAW_ENGINE.quad(matrix4f, buffer, q.x, q.y, q.width, q.height, q.color);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
        QUAD_QUEUE.clear();
    }

    public static void drawTexturedQuad(MatrixStack matrix, Identifier texture, float x1, float x2, float y1, float y2, float u1, float u2, float v1, float v2, int color) {
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        Matrix4f m = matrix.peek().getPositionMatrix();
        buffer.vertex(m, x1, y1, 0).texture(u1, v1).color(color);
        buffer.vertex(m, x1, y2, 0).texture(u1, v2).color(color);
        buffer.vertex(m, x2, y2, 0).texture(u2, v2).color(color);
        buffer.vertex(m, x2, y1, 0).texture(u2, v1).color(color);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    public record Quad(float x, float y, float width, float height, int color) {}
}
