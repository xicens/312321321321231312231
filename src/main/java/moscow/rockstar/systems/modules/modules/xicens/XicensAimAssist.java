package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.event.EventListener;
import moscow.rockstar.systems.event.impl.render.HudRenderEvent;
import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Aim Assist", category = ModuleCategory.COMBAT)
public class XicensAimAssist extends XicensBridgeModule<module.AimAssistModule> {
   private final EventListener<HudRenderEvent> onHudRender = event -> {
      module.AimAssistModule module = this.delegate();
      if (module != null && this.isEnabled()) {
         this.syncXicensSettingsFromGui();
         if (!module.isEnabled()) {
            module.setEnabled(true);
         }

         module.onRenderStart();
      }
   };

   public XicensAimAssist() { super(module.AimAssistModule.class); }
}
