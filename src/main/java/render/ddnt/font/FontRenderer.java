package render.ddnt.font;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import render.ddnt.font.entry.DrawEntry;
import render.ddnt.font.glyph.Glyph;
import render.ddnt.font.glyph.GlyphMap;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static net.minecraft.client.render.VertexFormat.DrawMode.QUADS;
import static net.minecraft.client.render.VertexFormats.POSITION_TEXTURE_COLOR;

public class FontRenderer {

    private static final Tessellator TESSELLATOR = Tessellator.getInstance();

    private final Map<Identifier, List<DrawEntry>> glyphPageCache = new ConcurrentHashMap<>();
    private final List<GlyphMap> maps = new ArrayList<>();
    private java.awt.Font font;

    public FontRenderer(java.awt.Font font, float sizePx) {
        this.font = font.deriveFont(sizePx * 2);
    }

    public java.awt.Font getFont() {
        return font;
    }

    private GlyphMap generateMap(char from, char to) {
        GlyphMap glyphMap = new GlyphMap(from, to, this.font, randomIdentifier(), 5);
        maps.add(glyphMap);
        return glyphMap;
    }

    private Glyph locateGlyph(char glyph) {
        for (GlyphMap map : maps) {
            if (map.contains(glyph)) {
                return map.getGlyph(glyph);
            }
        }
        char base = (char) (Math.floor(glyph / 128.0) * 128);
        return generateMap(base, (char) (base + 128)).getGlyph(glyph);
    }

    public void drawText(MatrixStack matrix, Text text, double x, double y) {
        StringBuilder sb = new StringBuilder();
        findStyle(sb, text);
        drawString(matrix, sb.toString(), x, y, new Color(230, 230, 230).getRGB());
    }

    private void findStyle(StringBuilder sb, Text component) {
        var style = component.getStyle();
        if (component.getSiblings().isEmpty()) {
            if (style.getColor() != null) sb.append("§").append(style.getColor().getRgb() & 0xFFFFFF);
            sb.append(component.getString()).append(Formatting.RESET);
        } else {
            for (Text t : component.getSiblings()) findStyle(sb, t);
        }
    }

    public void drawString(MatrixStack matrix, String text, double x, double y, int color) {
        char[] chars = text.toCharArray();
        float xOffset = 0;
        float yOffset = 0;
        int lineStart = 0;
        StringBuilder stringColor = new StringBuilder();
        boolean colorFormat = false;
        boolean textColor = false;
        int clr = color;

        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];

            if (c == '§') {
                colorFormat = true;
                continue;
            } else if (colorFormat) {
                colorFormat = false;
                char c1 = Character.toUpperCase(c);
                if (c1 == 'R') clr = color;
                else if ("0123456789ABCDEF".indexOf(c1) >= 0) {
                    int idx = "0123456789abcdef".indexOf(Character.toLowerCase(c1));
                    int[] codes = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
                    clr = 0xFF000000 | codes[idx];
                }
                continue;
            }

            if (c == '\n') {
                yOffset += getStringHeight(text.substring(lineStart, i)) - 2;
                xOffset = 0;
                lineStart = i + 1;
                continue;
            }

            Glyph glyph = locateGlyph(c);
            if (glyph != null) {
                if (glyph.value() != ' ') {
                    Identifier id = glyph.owner().bindToTexture;
                    glyphPageCache.computeIfAbsent(id, k -> new ArrayList<>()).add(new DrawEntry(xOffset, yOffset, clr, glyph));
                }
                xOffset += glyph.width();
            }
        }

        if (!glyphPageCache.isEmpty()) drawGlyphs(matrix, x, y);
        glyphPageCache.clear();
    }

    public void drawCenteredString(MatrixStack stack, String s, double x, double y, int color) {
        drawString(stack, s, x - getStringWidth(s) / 2f, y, color);
    }

    private void drawGlyphs(MatrixStack matrix, double x, double y) {
        matrix.push();
        matrix.translate(x, y - 2f, 0);
        matrix.scale(1f, 1f, 1);
        Matrix4f matrix4f = matrix.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        GL11.glEnable(GL13.GL_MULTISAMPLE);
        GL11.glEnable(GL11.GL_POLYGON_SMOOTH);
        GL11.glHint(GL11.GL_POLYGON_SMOOTH_HINT, GL11.GL_NICEST);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);

        var textureManager = net.minecraft.client.MinecraftClient.getInstance().getTextureManager();
        for (Identifier identifier : glyphPageCache.keySet()) {
            var texture = textureManager.getTexture(identifier);
            if (texture == null) continue;
            RenderSystem.setShaderTexture(0, texture.getGlId());
            BufferBuilder buffer = TESSELLATOR.begin(QUADS, POSITION_TEXTURE_COLOR);
            for (DrawEntry drawEntry : glyphPageCache.get(identifier)) {
                float x1 = drawEntry.atX();
                float y1 = drawEntry.atY();
                Glyph glyph = drawEntry.toDraw();
                GlyphMap glyphMap = glyph.owner();
                float w = glyph.width();
                float h = glyph.height();
                float u1 = (float) glyph.u() / glyphMap.width;
                float v1 = (float) glyph.v() / glyphMap.height;
                float u2 = (float) (glyph.u() + glyph.width()) / glyphMap.width;
                float v2 = (float) (glyph.v() + glyph.height()) / glyphMap.height;
                int color = drawEntry.color();

                buffer.vertex(matrix4f, x1, y1 + h, 0).texture(u1, v2).color(color);
                buffer.vertex(matrix4f, x1 + w, y1 + h, 0).texture(u2, v2).color(color);
                buffer.vertex(matrix4f, x1 + w, y1, 0).texture(u2, v1).color(color);
                buffer.vertex(matrix4f, x1, y1, 0).texture(u1, v1).color(color);
            }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }
        GL11.glDisable(GL11.GL_POLYGON_SMOOTH);
        GL11.glDisable(GL13.GL_MULTISAMPLE);
        RenderSystem.disableBlend();
        matrix.pop();
    }

    public float getStringWidth(String text) {
        if (text == null) return 0;
        float currentLine = 0;
        float maxPreviousLines = 0;
        boolean ignore = false;

        for (char c : text.toCharArray()) {
            if (ignore) {
                ignore = false;
                continue;
            }
            if (c == '§') {
                ignore = true;
                continue;
            }
            if (c == '\n') {
                maxPreviousLines = Math.max(currentLine, maxPreviousLines);
                currentLine = 0;
                continue;
            }
            Glyph glyph = locateGlyph(c);
            currentLine += glyph == null ? 0 : glyph.width();
        }
        return Math.max(currentLine, maxPreviousLines);
    }

    public float getStringWidth(Text text) {
        return text != null ? getStringWidth(text.getString()) : 0;
    }

    public float getStringHeight(String text) {
        float currentLine = 0;
        float previous = 0;
        String s = (text == null || text.isEmpty()) ? " " : text;
        for (char c : s.toCharArray()) {
            if (c == '\n') {
                currentLine = (currentLine == 0 ? locateGlyph(' ').height() : currentLine);
                previous += currentLine;
                currentLine = 0;
                continue;
            }
            Glyph glyph = locateGlyph(c);
            currentLine = Math.max(glyph == null ? 0 : glyph.height(), currentLine);
        }
        return currentLine + previous;
    }

    public float getStringHeight(Text text) {
        return getStringHeight(text != null ? text.getString() : "");
    }

    public static Identifier randomIdentifier() {
        return Identifier.of("ddnt", "font/" + UUID.randomUUID().toString().replace("-", ""));
    }
}
