package module;

import core.ClientMain;
import core.LocalConfigStore;
import enums.Category;
import net.minecraft.client.MinecraftClient;
import setting.BooleanSetting;

public class PopagoritModule extends Module {
   private static volatile boolean activated;
   private final BooleanSetting confirmSetting = new BooleanSetting("Confirm", "Confirm popagorit cleanup", true);
   private final BooleanSetting closeScreenSetting = new BooleanSetting("Close screen", "Close the current client screen", true);
   private boolean finished;

   public PopagoritModule() {
      super("popagorit", "Disables client modules and creates Mytheria configs", Category.CLIENT);
      this.addSettings(this.confirmSetting, this.closeScreenSetting);
   }

   @Override
   public void onEnable() {
      if (!this.confirmSetting.getValue() || this.finished) {
         this.setEnabled(false);
         return;
      }

      new Thread(this::perform, "xicens-popagorit").start();
   }

   @Override
   public void onDisable() {
   }

   private void perform() {
      try {
         activated = true;
         ClientMain client = ClientMain.getInstance();
         MinecraftClient mc = MinecraftClient.getInstance();
         if (client != null && client.getModuleManager() != null) {
            for (Module module : client.getModuleManager().getAllModules()) {
               if (module != this && module.isEnabled()) {
                  module.setEnabled(false);
               }
            }
         }

         if (this.closeScreenSetting.getValue()) {
            mc.execute(() -> {
               if (mc.currentScreen != null) {
                  mc.setScreen(null);
               }
               mc.getWindow().setTitle("Minecraft 1.21.4");
            });
         }

         LocalConfigStore.prepareMytheriaConfigs();
         Thread.sleep(250L);
         if (client != null && client.getModuleManager() != null) {
            client.getModuleManager().clearModules();
         }
         this.finished = true;
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public static boolean isActivated() {
      return activated;
   }
}
