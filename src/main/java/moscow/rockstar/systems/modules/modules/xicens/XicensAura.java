package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Aura", category = ModuleCategory.COMBAT)
public class XicensAura extends XicensBridgeModule<module.AuraModule> {
   public XicensAura() {
      super(module.AuraModule.class);
   }
}
