package render.ddnt;

import render.ddnt.font.FontRenderer;
import render.ddnt.font.Fonts;
import render.ddnt.shape.Rectangle;

public final class DdntRender {

    private static final DrawEngine DRAW_ENGINE = new DrawEngineImpl();
    private static final Rectangle RECTANGLE = new Rectangle();

    public static DrawEngine getDrawEngine() {
        return DRAW_ENGINE;
    }

    public static Rectangle getRectangle() {
        return RECTANGLE;
    }

    public static FontRenderer getFont(int size) {
        return Fonts.getSize(size);
    }

    public static FontRenderer getFont(int size, Fonts.Type type) {
        return Fonts.getSize(size, type);
    }

    public static void initFonts() {
        Fonts.init();
    }
}
