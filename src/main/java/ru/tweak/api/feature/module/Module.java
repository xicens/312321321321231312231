package ru.tweak.api.feature.module;

import java.lang.reflect.Method;
import ru.tweak.api.event.EventHandler;
import ru.tweak.implement.events.player.TickEvent;
import setting.Setting;

public abstract class Module extends module.Module {
   protected Module(String name, String description, ModuleCategory category) {
      super(name, description, category.getLegacyCategory());
   }

   public void setup(Setting... settings) {
      this.addSettings(settings);
   }

   public void activate() {
   }

   public void deactivate() {
   }

   @Override
   public void onEnable() {
      this.activate();
   }

   @Override
   public void onDisable() {
      this.deactivate();
   }

   @Override
   public void onStartTick() {
      TickEvent event = new TickEvent();

      for (Method method : this.getClass().getMethods()) {
         if (!method.isAnnotationPresent(EventHandler.class)) {
            continue;
         }

         Class<?>[] parameterTypes = method.getParameterTypes();
         if (parameterTypes.length != 1 || parameterTypes[0] != TickEvent.class) {
            continue;
         }

         try {
            method.invoke(this, event);
         } catch (ReflectiveOperationException ignored) {
         }
      }
   }
}
