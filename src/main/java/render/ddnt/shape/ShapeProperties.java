package render.ddnt.shape;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Vector4f;
import org.joml.Vector4i;

public class ShapeProperties {
    private MatrixStack matrix;
    private float x, y, width, height;
    private float softness, thickness;
    private float start, end;
    private float quality = 20;
    private Vector4f round;
    private int outlineColor = -1;
    private Vector4i color;

    public ShapeProperties() {
        this.round = new Vector4f(0);
        this.color = new Vector4i(-1);
    }

    public static ShapePropertiesBuilder builder() {
        return new ShapePropertiesBuilder();
    }

    public static ShapePropertiesBuilder create(MatrixStack matrix, double x, double y, double width, double height) {
        return builder().matrix(matrix).x((float) x).y((float) y).width((float) width).height((float) height);
    }

    public MatrixStack getMatrix() { return matrix; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public float getSoftness() { return softness; }
    public float getThickness() { return thickness; }
    public float getStart() { return start; }
    public float getEnd() { return end; }
    public float getQuality() { return quality; }
    public Vector4f getRound() { return round != null ? round : new Vector4f(0); }
    public int getOutlineColor() { return outlineColor; }
    public Vector4i getColor() { return color != null ? color : new Vector4i(-1); }

    public static final class ShapePropertiesBuilder {
        private final ShapeProperties p = new ShapeProperties();

        public ShapePropertiesBuilder matrix(MatrixStack m) { p.matrix = m; return this; }
        public ShapePropertiesBuilder x(float v) { p.x = v; return this; }
        public ShapePropertiesBuilder y(float v) { p.y = v; return this; }
        public ShapePropertiesBuilder width(float v) { p.width = v; return this; }
        public ShapePropertiesBuilder height(float v) { p.height = v; return this; }
        public ShapePropertiesBuilder softness(float v) { p.softness = v; return this; }
        public ShapePropertiesBuilder thickness(float v) { p.thickness = v; return this; }
        public ShapePropertiesBuilder quality(float v) { p.quality = v; return this; }
        public ShapePropertiesBuilder round(float v) { p.round = new Vector4f(v); return this; }
        public ShapePropertiesBuilder round(Vector4f v) { p.round = v; return this; }
        public ShapePropertiesBuilder outlineColor(int v) { p.outlineColor = v; return this; }
        public ShapePropertiesBuilder color(int c) { p.color = new Vector4i(c); return this; }
        public ShapePropertiesBuilder color(Vector4i c) { p.color = c; return this; }
        public ShapeProperties build() { return p; }
    }
}
