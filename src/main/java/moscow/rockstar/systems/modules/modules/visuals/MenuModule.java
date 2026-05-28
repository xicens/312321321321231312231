package moscow.rockstar.systems.modules.modules.visuals;

import lombok.Generated;
import moscow.rockstar.Rockstar;
import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;
import moscow.rockstar.systems.modules.impl.BaseModule;
import moscow.rockstar.systems.modules.modules.other.Sounds;
import moscow.rockstar.ui.menu.MenuScreen;
import moscow.rockstar.ui.menu.api.MenuCloseListener;
import moscow.rockstar.ui.menu.modern.ModernScreen;
import moscow.rockstar.utility.sounds.ClientSounds;

@ModuleInfo(name = "Click GUI", category = ModuleCategory.VISUALS, key = 344, desc = "modules.descriptions.menu")
public class MenuModule extends BaseModule {
   private static final MenuCloseListener menuCloseListener = new MenuCloseListener();

   @Override
   public void onEnable() {
      if (!(mc.currentScreen instanceof MenuScreen)) {
         MenuScreen menuScreen = Rockstar.getInstance().getMenuScreen();
         if (!(menuScreen instanceof ModernScreen)) {
            menuScreen = new ModernScreen();
            Rockstar.getInstance().setMenuScreen(menuScreen);
         }

         mc.setScreen(menuScreen);
         Sounds soundsModule = Rockstar.getInstance().getModuleManager().getModule(Sounds.class);
         if (soundsModule.isEnabled()) {
            ClientSounds.CLICKGUI_OPEN.play(soundsModule.getVolume().getCurrentValue());
         }

         super.onEnable();
      }
   }

   @Override
   public void onDisable() {
      if (mc.currentScreen instanceof MenuScreen) {
         mc.setScreen(null);
         Rockstar.getInstance().getMenuScreen().setClosing(true);
      }

      super.onDisable();
   }

   @Generated
   public boolean isModernOnly() {
      return true;
   }
}
