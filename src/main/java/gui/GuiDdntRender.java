package gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import render.ShaderUtil;
import render.ddnt.DrawEngine;
import render.ddnt.DrawEngineImpl;
import render.ddnt.font.FontRenderer;
import render.ddnt.font.Fonts;

public final class GuiDdntRender {

    private static final ThreadLocal<MatrixStack> CURRENT_STACK = new ThreadLocal<>();
    private static final ThreadLocal<DrawContext> CURRENT_CONTEXT = new ThreadLocal<>();
    private static final DrawEngine DRAW_ENGINE = new DrawEngineImpl();
    private static final Tessellator TESSELLATOR = Tessellator.getInstance();
    private static final net.minecraft.client.gl.ShaderProgramKey WHITE_RECTANGLE_KEY =
        ShaderUtil.a("white_rectangle", VertexFormats.POSITION_COLOR, net.minecraft.client.gl.Defines.EMPTY);

    public static void begin(DrawContext context) {
        CURRENT_CONTEXT.set(context);
        CURRENT_STACK.set(context.getMatrices());
        GL11.glEnable(GL13.GL_MULTISAMPLE);
    }

    public static void begin(MatrixStack matrices) {
        CURRENT_STACK.set(matrices);
        GL11.glEnable(GL13.GL_MULTISAMPLE);
    }

    public static void end() {
        GL11.glDisable(GL13.GL_MULTISAMPLE);
        CURRENT_CONTEXT.remove();
        CURRENT_STACK.remove();
    }

    public static void drawText(Matrix4f matrix4f, String text, float x, float y, float size, int color) {
        MatrixStack stack = CURRENT_STACK.get();
        if (stack == null || text == null) return;
        FontRenderer font = Fonts.getSize((int) Math.max(4, Math.min(32, size)));
        if (font == null) return;
        float[] shaderColor = RenderSystem.getShaderColor();
        int a = (color >> 24) & 0xFF;
        if (shaderColor.length > 3 && shaderColor[3] < 1f)
            color = (color & 0x00FFFFFF) | ((int) (a * shaderColor[3]) << 24);
        x = snapToPixel(x);
        y = snapToPixel(y);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        stack.push();
        stack.peek().getPositionMatrix().set(matrix4f);
        float effectiveSize = Math.abs(matrix4f.m00()) * size;
        int shadowAlpha = Math.min(18, Math.max(0, (color >>> 24) / 16));
        if (shadowAlpha > 0) {
            font.drawString(stack, text, x + 0.35F, y + 0.35F, shadowAlpha << 24);
        }
        font.drawString(stack, text, x, y, color);
        stack.pop();
        if (shaderColor.length > 3)
            RenderSystem.setShaderColor(shaderColor[0], shaderColor[1], shaderColor[2], shaderColor[3]);
    }

    private static float snapToPixel(float value) {
        MinecraftClient client = MinecraftClient.getInstance();
        double scale = client == null || client.getWindow() == null ? 1.0D : Math.max(1.0D, client.getWindow().getScaleFactor());
        return (float)(Math.round(value * scale) / scale);
    }

    public static final int PANEL_COLOR = 0xF0181820;
    public static final int ELEMENT_COLOR = 0xF0202028;
    public static final int BORDER_COLOR = 0x40FFFFFF;

    public static void drawRect(Matrix4f matrix4f, float x, float y, float w, float h, int color) {
        float[] shaderColor = RenderSystem.getShaderColor();
        if (shaderColor.length > 3 && shaderColor[3] < 1f) {
            int a = (color >> 24) & 0xFF;
            color = (color & 0x00FFFFFF) | ((int) (a * shaderColor[3]) << 24);
        }
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        GL11.glEnable(GL13.GL_MULTISAMPLE);
        BufferBuilder buffer = TESSELLATOR.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        DRAW_ENGINE.quad(matrix4f, buffer, x, y, w, h, color);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        GL11.glDisable(GL13.GL_MULTISAMPLE);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        if (shaderColor.length > 3)
            RenderSystem.setShaderColor(shaderColor[0], shaderColor[1], shaderColor[2], shaderColor[3]);
    }

    public static void drawTexture(Matrix4f matrix4f, Identifier texture, float x, float y, float w, float h, int color) {
        if (texture == null) return;
        float[] shaderColor = RenderSystem.getShaderColor();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        GL11.glEnable(GL13.GL_MULTISAMPLE);
        var textureObject = MinecraftClient.getInstance().getTextureManager().getTexture(texture);
        if (textureObject != null) {
            textureObject.setFilter(true, false);
            RenderSystem.setShaderTexture(0, textureObject.getGlId());
        } else {
            RenderSystem.setShaderTexture(0, texture);
        }
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        BufferBuilder buffer = TESSELLATOR.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        buffer.vertex(matrix4f, x, y + h, 0.0F).texture(0.0F, 1.0F).color(color);
        buffer.vertex(matrix4f, x + w, y + h, 0.0F).texture(1.0F, 1.0F).color(color);
        buffer.vertex(matrix4f, x + w, y, 0.0F).texture(1.0F, 0.0F).color(color);
        buffer.vertex(matrix4f, x, y, 0.0F).texture(0.0F, 0.0F).color(color);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        GL11.glDisable(GL13.GL_MULTISAMPLE);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        if (shaderColor.length > 3)
            RenderSystem.setShaderColor(shaderColor[0], shaderColor[1], shaderColor[2], shaderColor[3]);
    }

    public static void drawRoundRect(Matrix4f matrix4f, float x, float y, float w, float h, float radius, int color) {
        drawRoundRectFallback(matrix4f, x, y, w, h, radius, color, color, color, color);
    }

    public static void drawRectGradient(Matrix4f matrix4f, float x, float y, float w, float h,
            int colorTopLeft, int colorTopRight, int colorBottomLeft, int colorBottomRight) {
        float[] shaderColor = RenderSystem.getShaderColor();
        float alphaMul = shaderColor.length > 3 ? shaderColor[3] : 1f;
        if (alphaMul < 1f) {
            colorTopLeft = (colorTopLeft & 0x00FFFFFF) | (Math.min(255, (int)(((colorTopLeft >> 24) & 0xFF) * alphaMul)) << 24);
            colorTopRight = (colorTopRight & 0x00FFFFFF) | (Math.min(255, (int)(((colorTopRight >> 24) & 0xFF) * alphaMul)) << 24);
            colorBottomLeft = (colorBottomLeft & 0x00FFFFFF) | (Math.min(255, (int)(((colorBottomLeft >> 24) & 0xFF) * alphaMul)) << 24);
            colorBottomRight = (colorBottomRight & 0x00FFFFFF) | (Math.min(255, (int)(((colorBottomRight >> 24) & 0xFF) * alphaMul)) << 24);
        }
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        GL11.glEnable(GL13.GL_MULTISAMPLE);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = TESSELLATOR.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        DRAW_ENGINE.quadGradient(matrix4f, buffer, x, y, w, h, colorTopLeft, colorTopRight, colorBottomLeft, colorBottomRight);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        GL11.glDisable(GL13.GL_MULTISAMPLE);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        if (shaderColor.length > 3)
            RenderSystem.setShaderColor(shaderColor[0], shaderColor[1], shaderColor[2], shaderColor[3]);
    }

    public static void drawRoundRectGradient(Matrix4f matrix4f, float x, float y, float w, float h, float radius,
            int colorTopLeft, int colorTopRight, int colorBottomLeft, int colorBottomRight) {
        drawRoundRectFallback(matrix4f, x, y, w, h, radius, colorTopLeft, colorTopRight, colorBottomLeft, colorBottomRight);
    }

    private static void drawRoundRectFallback(Matrix4f matrix4f, float x, float y, float w, float h, float radius,
            int c1, int c2, int c3, int c4) {
        float r = Math.min(radius, Math.min(w, h) * 0.5f);
        if (r <= 0f) {
            drawRectGradient(matrix4f, x, y, w, h, c1, c2, c3, c4);
            return;
        }
        if (drawRoundRectShader(matrix4f, x, y, w, h, r, c1, c2, c3, c4)) {
            return;
        }
        int rows = Math.max(1, (int)Math.ceil(h));
        for (int i = 0; i < rows; i++) {
            float stripY = y + i;
            float stripH = Math.min(1f, y + h - stripY);
            if (stripH <= 0f) continue;

            float localY = i + 0.5f;
            float inset = 0f;
            if (localY < r) {
                float dy = r - localY;
                inset = r - (float)Math.sqrt(Math.max(0f, r * r - dy * dy));
            } else if (localY > h - r) {
                float dy = localY - (h - r);
                inset = r - (float)Math.sqrt(Math.max(0f, r * r - dy * dy));
            }

            float stripX = x + inset;
            float stripW = w - inset * 2f;
            if (stripW <= 0f) continue;
            float t = h <= 1f ? 0f : Math.max(0f, Math.min(1f, localY / h));
            int left = lerpColor(c1, c3, t);
            int right = lerpColor(c2, c4, t);
            drawRectGradient(matrix4f, stripX, stripY, stripW, stripH, left, right, left, right);
        }
    }

    private static boolean drawRoundRectShader(Matrix4f matrix4f, float x, float y, float w, float h, float radius,
            int c1, int c2, int c3, int c4) {
        ShaderProgram shader;
        try {
            shader = RenderSystem.setShader(WHITE_RECTANGLE_KEY);
        } catch (Throwable throwable) {
            return false;
        }
        if (shader == null) {
            return false;
        }
        try {
            shader.getUniform("Size").set(w, h);
            shader.getUniform("Offset").set(0.0F, 0.0F);
            shader.getUniform("CornerRadius").set(radius);
            shader.getUniform("BlurRadius").set(1.0F);
            shader.getUniform("ShadowOffset").set(0.0F);
            shader.getUniform("ShadowStrength").set(0.0F);
            shader.getUniform("BorderThickness").set(-1.0F);
            shader.getUniform("BorderSoftness").set(0.1F);
            shader.getUniform("EdgeSoftness").set(0.85F);
            shader.getUniform("DitherStrength").set(0.0F);
            shader.getUniform("Margin").set(0.0F);
            shader.getUniform("NoiseStrength").set(0.0F);
            shader.getUniform("GlobalAlpha").set(1.0F);
            setColorUniform(shader, "GradientColor1", c1);
            setColorUniform(shader, "GradientColor2", c2);
            setColorUniform(shader, "GradientColor3", c3);
            setColorUniform(shader, "GradientColor4", c4);
            shader.getUniform("BorderColor").set(((c1 >> 16) & 0xFF) / 255.0F, ((c1 >> 8) & 0xFF) / 255.0F, (c1 & 0xFF) / 255.0F);
        } catch (Throwable throwable) {
            return false;
        }
        float[] shaderColor = RenderSystem.getShaderColor();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        GL11.glEnable(GL13.GL_MULTISAMPLE);
        GL11.glEnable(GL11.GL_POLYGON_SMOOTH);
        GL11.glHint(GL11.GL_POLYGON_SMOOTH_HINT, GL11.GL_NICEST);
        BufferBuilder buffer = TESSELLATOR.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        buffer.vertex(matrix4f, x, y + h, 0.0F).color(0xFFFFFFFF);
        buffer.vertex(matrix4f, x + w, y + h, 0.0F).color(0xFFFFFFFF);
        buffer.vertex(matrix4f, x + w, y, 0.0F).color(0xFFFFFFFF);
        buffer.vertex(matrix4f, x, y, 0.0F).color(0xFFFFFFFF);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        GL11.glDisable(GL11.GL_POLYGON_SMOOTH);
        GL11.glDisable(GL13.GL_MULTISAMPLE);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        if (shaderColor.length > 3) {
            RenderSystem.setShaderColor(shaderColor[0], shaderColor[1], shaderColor[2], shaderColor[3]);
        }
        return true;
    }

    private static void setColorUniform(ShaderProgram shader, String name, int color) {
        shader.getUniform(name).set(
            ((color >> 16) & 0xFF) / 255.0F,
            ((color >> 8) & 0xFF) / 255.0F,
            (color & 0xFF) / 255.0F,
            ((color >> 24) & 0xFF) / 255.0F
        );
    }

    private static int lerpColor(int a, int b, float t) {
        int aa = (a >>> 24) & 0xFF;
        int ar = (a >>> 16) & 0xFF;
        int ag = (a >>> 8) & 0xFF;
        int ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF;
        int br = (b >>> 16) & 0xFF;
        int bg = (b >>> 8) & 0xFF;
        int bb = b & 0xFF;
        int ca = aa + Math.round((ba - aa) * t);
        int cr = ar + Math.round((br - ar) * t);
        int cg = ag + Math.round((bg - ag) * t);
        int cb = ab + Math.round((bb - ab) * t);
        return (ca << 24) | (cr << 16) | (cg << 8) | cb;
    }

    public static void drawRoundRectWithBorder(Matrix4f matrix4f, float x, float y, float w, float h, float radius, int fillColor, int borderColor) {
        drawRoundRect(matrix4f, x, y, w, h, radius, fillColor);
        drawRoundRectBorder(matrix4f, x, y, w, h, radius, borderColor);
    }

    public static void drawRoundRectBorder(Matrix4f matrix4f, float x, float y, float w, float h, float radius, int borderColor) {
        GL11.glLineWidth(1.0F);
        float t = 1f;
        if (radius > t) {
            drawRect(matrix4f, x + radius, y, w - radius * 2f, t, borderColor);
            drawRect(matrix4f, x + radius, y + h - t, w - radius * 2f, t, borderColor);
            drawRect(matrix4f, x, y + radius, t, h - radius * 2f, borderColor);
            drawRect(matrix4f, x + w - t, y + radius, t, h - radius * 2f, borderColor);
        } else {
            drawRect(matrix4f, x, y, w, t, borderColor);
            drawRect(matrix4f, x, y + h - t, w, t, borderColor);
            drawRect(matrix4f, x, y, t, h, borderColor);
            drawRect(matrix4f, x + w - t, y, t, h, borderColor);
        }
    }

    public static void drawSoftShadow(Matrix4f matrix4f, float x, float y, float w, float h, float radius, float spread, int alpha) {
        int layers = Math.max(4, Math.min(10, Math.round(spread)));
        for (int i = layers; i >= 1; i--) {
            float t = i / (float)layers;
            float grow = spread * t;
            int layerAlpha = Math.round(alpha * t * t * 0.12F);
            if (layerAlpha <= 0) {
                continue;
            }
            drawRoundRect(matrix4f, x - grow, y - grow * 0.25F, w + grow * 2.0F, h + grow * 1.65F, radius + grow, layerAlpha << 24);
        }
    }

    public static void enableScissor(float x, float y, float w, float h) {
        DrawContext context = CURRENT_CONTEXT.get();
        if (context == null || w <= 0.0F || h <= 0.0F) {
            return;
        }
        context.enableScissor(
            (int)Math.floor(x),
            (int)Math.floor(y),
            (int)Math.ceil(x + w),
            (int)Math.ceil(y + h)
        );
    }

    public static void disableScissor() {
        DrawContext context = CURRENT_CONTEXT.get();
        if (context != null) {
            context.disableScissor();
        }
    }
}
