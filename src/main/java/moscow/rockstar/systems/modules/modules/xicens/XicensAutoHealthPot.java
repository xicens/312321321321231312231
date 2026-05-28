package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Auto Health Pot", category = ModuleCategory.PLAYER)
public class XicensAutoHealthPot extends XicensBridgeModule<module.AutoHealthPotModule> {
   public XicensAutoHealthPot() { super(module.AutoHealthPotModule.class); }
}
