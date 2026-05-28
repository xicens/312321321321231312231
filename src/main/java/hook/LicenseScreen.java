package hook;

import core.LicenseManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class LicenseScreen extends Screen {
   private TextFieldWidget keyField;
   private ButtonWidget verifyButton;

   public LicenseScreen() {
      super(Text.literal("Xicens Client"));
   }

   @Override
   protected void init() {
      super.init();
      int panelWidth = 300;
      int panelX = this.width / 2 - panelWidth / 2;
      int panelY = this.height / 2 - 74;
      this.keyField = new TextFieldWidget(this.textRenderer, panelX + 20, panelY + 68, panelWidth - 40, 20, Text.literal("License key"));
      this.keyField.setMaxLength(96);
      this.keyField.setPlaceholder(Text.literal("Enter license key"));
      this.keyField.setText(LicenseManager.getLicensedKey());
      this.keyField.setEditable(true);
      this.keyField.setFocusUnlocked(true);
      this.addDrawableChild(this.keyField);
      this.setInitialFocus(this.keyField);
      this.setFocused(this.keyField);
      this.verifyButton = this.addDrawableChild(
         ButtonWidget.builder(Text.literal("Verify"), button -> this.verify()).dimensions(panelX + 20, panelY + 96, panelWidth - 40, 20).build()
      );
   }

   @Override
   public void tick() {
      if (this.verifyButton != null) {
         this.verifyButton.active = !LicenseManager.isChecking();
      }
   }

   private void verify() {
      String key = this.keyField == null ? "" : this.keyField.getText();
      LicenseManager.verifyKey(key, true).thenAccept(success -> {
         MinecraftClient client = MinecraftClient.getInstance();
         client.execute(() -> {
            if (success) {
               client.setScreen(client.player == null ? new CustomTitleScreen() : null);
            }
         });
      });
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 257 || keyCode == 335) {
         this.verify();
         return true;
      }
      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return LicenseManager.isVerified();
   }

   @Override
   public void close() {
      if (LicenseManager.isVerified()) {
         super.close();
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      this.renderBackground(context, mouseX, mouseY, delta);
      int panelWidth = 300;
      int panelHeight = 148;
      int panelX = this.width / 2 - panelWidth / 2;
      int panelY = this.height / 2 - panelHeight / 2;
      context.fill(0, 0, this.width, this.height, 0xE6080A0F);
      context.fill(panelX - 1, panelY - 1, panelX + panelWidth + 1, panelY + panelHeight + 1, 0xFF5E8CFF);
      context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF10141D);
      context.fill(panelX, panelY, panelX + panelWidth, panelY + 34, 0xFF151C2A);
      context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Xicens Client"), this.width / 2, panelY + 12, 0xFFFFFFFF);
      context.drawTextWithShadow(this.textRenderer, Text.literal("License key"), panelX + 20, panelY + 54, 0xFFE8EEF8);
      context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(LicenseManager.getMessage()), this.width / 2, panelY + 124, statusColor());
      super.render(context, mouseX, mouseY, delta);
   }

   private static int statusColor() {
      String message = LicenseManager.getMessage().toLowerCase();
      if (message.contains("accepted")) {
         return 0xFF7DFFA3;
      }
      if (message.contains("checking") || message.contains("enter")) {
         return 0xFFDDE7FF;
      }
      return 0xFFFF8585;
   }
}
