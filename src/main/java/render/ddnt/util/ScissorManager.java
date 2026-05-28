package render.ddnt.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Stack;

public final class ScissorManager {

    private static final Stack<ScissorRect> STACK = new Stack<>();

    public static void push(Matrix4f matrix4f, float x, float y, float width, float height) {
        Vector3f pos = matrix4f.transformPosition(x, y, 0, new Vector3f());
        Vector3f scale = matrix4f.getScale(new Vector3f());
        float w = width * scale.x;
        float h = height * scale.y;
        ScissorRect r = new ScissorRect((int) Math.round(pos.x), (int) Math.round(pos.y), (int) Math.round(w), (int) Math.round(h));
        STACK.push(r);
        apply(r);
    }

    public static void pop() {
        if (STACK.isEmpty()) return;
        STACK.pop();
        if (STACK.isEmpty()) {
            RenderSystem.disableScissor();
        } else {
            apply(STACK.peek());
        }
    }

    private static void apply(ScissorRect r) {
        var mc = MinecraftClient.getInstance();
        var window = mc.getWindow();
        int scaleFactor = (int) window.getScaleFactor();
        int x = Math.max(0, r.x * scaleFactor);
        int y = window.getHeight() - (r.y * scaleFactor + r.height * scaleFactor);
        y = Math.max(0, y);
        int w = Math.max(0, r.width * scaleFactor);
        int h = Math.max(0, r.height * scaleFactor);
        RenderSystem.enableScissor(x, y, w, h);
    }

    private static final class ScissorRect {
        final int x, y, width, height;
        ScissorRect(int x, int y, int width, int height) {
            this.x = Math.max(0, x);
            this.y = Math.max(0, y);
            this.width = Math.max(0, width);
            this.height = Math.max(0, height);
        }
    }
}
