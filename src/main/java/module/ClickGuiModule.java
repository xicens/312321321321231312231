package module;

import core.ClientMain;
import command.ConfigCommand;
import enums.Category;
import event.ChatMessageEvent;
import gui.ClickGuiScreen;
import net.minecraft.client.MinecraftClient;
import org.apache.logging.log4j.LogManager;
import setting.BooleanSetting;

public class ClickGuiModule extends Module {
   private final BooleanSetting blurGuiSetting = new BooleanSetting("GUI blur", "Blur the background behind ClickGUI", false);
   private final BooleanSetting blurCustomInventorySetting = new BooleanSetting("Custom inventory blur", "Blur the background in the custom inventory", true);
   private final ConfigCommand configCommand = new ConfigCommand();

   public ClickGuiModule() {
      super("Click GUI", "Open or close the client menu", Category.CLIENT);
      this.keyBindSetting.setDefaultKeyCode(344);
      this.keyBindSetting.setKeyCode(344);
      this.addSettings(this.blurGuiSetting, this.blurCustomInventorySetting);
   }

   public void a() {
      if (this.keyBindSetting.getKeyCode() == -1) {
         this.keyBindSetting.setKeyCode(344);
      }
   }

   @Override
   public void toggle() {
      if (AnhookModule.isUnhooked()) return;
      var mm = ClientMain.getInstance().getModuleManager();
      if (mm == null) return;
      MinecraftClient minecraftclient = MinecraftClient.getInstance();
      if (minecraftclient.currentScreen == null) {
         try {
            minecraftclient.setScreen(new ClickGuiScreen());
         } catch (Throwable t) {
            LogManager.getLogger(ClickGuiModule.class).error("Failed to open ClickGUI", t);
         }
      } else if (minecraftclient.currentScreen instanceof ClickGuiScreen) {
         minecraftclient.setScreen(null);
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onChatMessage(ChatMessageEvent event) {
      this.configCommand.handleMessage(event);
   }

   public BooleanSetting b() {
      return this.blurGuiSetting;
   }

   public BooleanSetting c() {
      return this.blurCustomInventorySetting;
   }
}
