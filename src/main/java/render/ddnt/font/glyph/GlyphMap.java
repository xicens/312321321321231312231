package render.ddnt.font.glyph;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.awt.RenderingHints.*;

public class GlyphMap {
    private final Map<Character, Glyph> glyphs = new HashMap<>();
    private final char fromIncl, toExcl;
    private final Font font;
    public final Identifier bindToTexture;
    private final int pixelPadding;
    public int width, height;
    private boolean generated = false;

    public GlyphMap(char from, char to, Font font, Identifier identifier, int padding) {
        this.fromIncl = from;
        this.toExcl = to;
        this.font = font;
        this.bindToTexture = identifier;
        this.pixelPadding = padding;
    }

    public Glyph getGlyph(char c) {
        if (!generated) generate();
        return glyphs.get(c);
    }

    public boolean contains(char c) {
        return c >= fromIncl && c < toExcl;
    }

    private Font getFontForGlyph(char c) {
        if (font.canDisplay(c)) return font;
        return Arrays.stream(GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts())
                .filter(f -> f.canDisplay(c))
                .map(f -> new Font(f.getFontName(), Font.PLAIN, font.getSize()))
                .findFirst()
                .orElse(new Font("SansSerif", Font.PLAIN, font.getSize()));
    }

    public void generate() {
        if (generated) return;

        int range = toExcl - fromIncl - 1;
        int charsVert = (int) (Math.ceil(Math.sqrt(range)) * 1.5);
        glyphs.clear();

        int generatedChars = 0;
        int charNX = 0;
        int maxX = 0, maxY = 0;
        int currentX = 0, currentY = 0;
        int currentRowMaxY = 0;

        List<Glyph> glyphs1 = new ArrayList<>();
        FontRenderContext fontRenderContext = new FontRenderContext(new AffineTransform(), true, true);

        while (generatedChars <= range) {
            char currentChar = (char) (fromIncl + generatedChars);
            Font f = getFontForGlyph(currentChar);
            Rectangle2D stringBounds = f.getStringBounds(String.valueOf(currentChar), fontRenderContext);

            int w = (int) Math.ceil(stringBounds.getWidth());
            int h = (int) Math.ceil(stringBounds.getHeight());
            generatedChars++;

            maxX = Math.max(maxX, currentX + w);
            maxY = Math.max(maxY, currentY + h);

            if (charNX >= charsVert) {
                currentX = 0;
                currentY += currentRowMaxY + pixelPadding;
                charNX = 0;
                currentRowMaxY = 0;
            }

            currentRowMaxY = Math.max(currentRowMaxY, h);
            glyphs1.add(new Glyph(currentX, currentY, w, h, currentChar, this));

            currentX += w + pixelPadding;
            charNX++;
        }

        BufferedImage bufferedImage = new BufferedImage(
                Math.max(maxX + pixelPadding, 1),
                Math.max(maxY + pixelPadding, 1),
                BufferedImage.TYPE_INT_ARGB
        );

        width = bufferedImage.getWidth();
        height = bufferedImage.getHeight();

        Graphics2D g2d = bufferedImage.createGraphics();
        g2d.setColor(new Color(255, 255, 255, 0));
        g2d.fillRect(0, 0, width, height);
        g2d.setColor(Color.WHITE);

        g2d.setRenderingHint(KEY_FRACTIONALMETRICS, VALUE_FRACTIONALMETRICS_ON);
        g2d.setRenderingHint(KEY_ANTIALIASING, VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(KEY_TEXT_ANTIALIASING, VALUE_TEXT_ANTIALIAS_ON);

        for (Glyph glyph : glyphs1) {
            g2d.setFont(getFontForGlyph(glyph.value()));
            FontMetrics fontMetrics = g2d.getFontMetrics();
            g2d.drawString(String.valueOf(glyph.value()), glyph.u(), glyph.v() + fontMetrics.getAscent());
            glyphs.put(glyph.value(), glyph);
        }

        g2d.dispose();
        registerBufferedImageTexture(bindToTexture, bufferedImage);
        generated = true;
    }

    public static void registerBufferedImageTexture(Identifier textureIdentifier, BufferedImage inputImage) {
        int imageWidth = inputImage.getWidth();
        int imageHeight = inputImage.getHeight();
        NativeImage nativeImage = new NativeImage(imageWidth, imageHeight, false);

        for (int y = 0; y < imageHeight; y++) {
            for (int x = 0; x < imageWidth; x++) {
                nativeImage.setColorArgb(x, y, inputImage.getRGB(x, y));
            }
        }

        NativeImageBackedTexture texture = new NativeImageBackedTexture(nativeImage);
        texture.setFilter(true, true);
        texture.setClamp(true);
        texture.upload();

        if (RenderSystem.isOnRenderThread()) {
            MinecraftClient.getInstance().getTextureManager().registerTexture(textureIdentifier, texture);
        } else {
            RenderSystem.recordRenderCall(() ->
                    MinecraftClient.getInstance().getTextureManager().registerTexture(textureIdentifier, texture));
        }
    }
}
