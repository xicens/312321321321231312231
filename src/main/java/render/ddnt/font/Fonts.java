package render.ddnt.font;

import java.awt.*;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Fonts {

    private static final Map<String, FontRenderer> fontCache = new HashMap<>();

    public static FontRenderer create(float size, String name) {
        String path = "assets/ddnt/fonts/" + name + ".otf";
        ClassLoader cl = Fonts.class.getClassLoader();
        InputStream inputStream = cl.getResourceAsStream(path);
        try {
            Font font;
            if (inputStream != null) {
                font = Font.createFont(Font.TRUETYPE_FONT, Objects.requireNonNull(inputStream))
                        .deriveFont(Font.PLAIN, size / 2f);
                inputStream.close();
            } else {
                font = new Font("Segoe UI", Font.PLAIN, Math.max(8, (int) (size / 2f)));
            }
            return new FontRenderer(font, size / 2f);
        } catch (Exception e) {
            return new FontRenderer(new Font("Segoe UI", Font.PLAIN, (int) (size / 2f)), size / 2f);
        }
    }

    public static void init() {
        for (Type type : Type.values()) {
            for (int size = 4; size <= 32; size++) {
                fontCache.put(cacheKey(size, type), create(size, type.fontName));
            }
        }
    }

    public static FontRenderer getSize(int size) {
        return getSize(size, Type.BOLD);
    }

    public static FontRenderer getSize(int size, Type type) {
        return fontCache.computeIfAbsent(cacheKey(size, type), k -> create(size, type.fontName));
    }

    private static String cacheKey(int size, Type type) {
        return size + ":" + type.name();
    }

    public enum Type {
        DEFAULT("default"),
        BOLD("default");

        public final String fontName;

        Type(String fontName) {
            this.fontName = fontName;
        }
    }
}
