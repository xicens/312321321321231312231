package hud;

import gui.GuiDdntRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import org.joml.Matrix4f;

public class ArmorHudComponent extends HudComponent {
   private final MinecraftClient mc = MinecraftClient.getInstance();

   public ArmorHudComponent(float x, float y) {
      super(x, y, "Armor", "armor", false);
   }

   @Override
   public boolean isAlwaysVisible() {
      return true;
   }

   @Override
   protected float calculateContentHeight() {
      return 0.0F;
   }

   @Override
   protected void renderContent(Matrix4f matrix4f, float contentX, float contentY, float alpha) {
   }

   @Override
   public void render(Matrix4f matrix4f, float alpha) {
      this.initialize();
      this.width = 156.0F;
      this.totalHeight = 34.0F;
      if (!this.dragging) {
         this.x = this.savedX;
         this.y = this.savedY;
      }
      this.clampPosition();

      GuiDdntRender.drawRoundRect(matrix4f, this.x, this.y, this.width, this.totalHeight, 12.0F, withAlpha(0xEE1A2230, 242));
      GuiDdntRender.drawRoundRectBorder(matrix4f, this.x, this.y, this.width, this.totalHeight, 12.0F, withAlpha(0xFF314056, 255));

      float slotX = this.x + 8.0F;
      float slotY = this.y + 6.0F;
      ItemStack[] stacks = new ItemStack[4];
      for (int i = 0; i < 4; i++) {
         stacks[i] = this.mc.player != null ? this.mc.player.getInventory().getStack(36 + i) : ItemStack.EMPTY;
      }

      for (int index = 3; index >= 0; index--) {
         GuiDdntRender.drawRoundRect(matrix4f, slotX, slotY, 28.0F, 22.0F, 8.0F, withAlpha(0xFF121923, 255));
         GuiDdntRender.drawRoundRectBorder(matrix4f, slotX, slotY, 28.0F, 22.0F, 8.0F, withAlpha(0xFF2D3C52, 255));
         if (!stacks[index].isEmpty()) {
            ajs.a(matrix4f, stacks[index], slotX + 4.5F, slotY + 1.5F, 18.0F, alpha);
         }
         slotX += 35.0F;
      }
   }
}
