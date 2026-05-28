package render.ddnt;

public final class DdntColorUtil {

    public static int red(int c) { return (c >> 16) & 0xFF; }
    public static int green(int c) { return (c >> 8) & 0xFF; }
    public static int blue(int c) { return c & 0xFF; }
    public static int alpha(int c) { return (c >> 24) & 0xFF; }

    public static float redf(int c) { return red(c) / 255.0f; }
    public static float greenf(int c) { return green(c) / 255.0f; }
    public static float bluef(int c) { return blue(c) / 255.0f; }
    public static float alphaf(int c) { return alpha(c) / 255.0f; }

    public static int multAlpha(int color, float percent01) {
        return getColor(red(color), green(color), blue(color), Math.round(alpha(color) * percent01));
    }

    public static int getColor(int red, int green, int blue, int alpha) {
        return ((Math.max(0, Math.min(255, alpha)) << 24) |
                (Math.max(0, Math.min(255, red)) << 16) |
                (Math.max(0, Math.min(255, green)) << 8) |
                Math.max(0, Math.min(255, blue)));
    }
}
