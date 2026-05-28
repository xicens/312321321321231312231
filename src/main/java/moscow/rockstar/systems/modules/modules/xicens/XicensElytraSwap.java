package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Elytra Swap", category = ModuleCategory.MOVEMENT)
public class XicensElytraSwap extends XicensBridgeModule<module.ElytraSwapModule> {
   public XicensElytraSwap() { super(module.ElytraSwapModule.class); }
}
