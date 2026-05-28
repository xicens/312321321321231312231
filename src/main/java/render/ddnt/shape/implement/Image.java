package render.ddnt.shape.implement;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import render.ddnt.DrawEngine;
import render.ddnt.DrawEngineImpl;
import render.ddnt.shape.Shape;
import render.ddnt.shape.ShapeProperties;

public class Image implements Shape {

    private static final DrawEngine DRAW_ENGINE = new DrawEngineImpl();

    private String texture;

    public void setTexture(String texture) {
        this.texture = texture;
    }

    public static Image create(String texture) {
        Image img = new Image();
        img.setTexture(texture);
        return img;
    }

    @Override
    public void render(ShapeProperties shape) {
        if (texture == null || texture.isEmpty()) return;
        Identifier id = texture.contains(":") ? Identifier.of(texture) : Identifier.of("minecraft", texture);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderTexture(0, id);

        MatrixStack matrix = shape.getMatrix();
        float width = shape.getWidth();
        float x = shape.getX() + width;
        float y = shape.getY();

        matrix.push();
        matrix.translate(x, y, 0.0F);
        matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90));
        matrix.translate(-x, -y, 0.0F);

        DRAW_ENGINE.quad(matrix.peek().getPositionMatrix(), x, y, shape.getHeight(), width, shape.getColor().x);

        matrix.pop();
        RenderSystem.disableBlend();
    }
}
