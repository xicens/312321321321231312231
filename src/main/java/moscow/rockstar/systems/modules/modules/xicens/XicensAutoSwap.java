package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Auto Swap", category = ModuleCategory.COMBAT)
public class XicensAutoSwap extends XicensBridgeModule<module.AutoSwapModule> {
   public XicensAutoSwap() { super(module.AutoSwapModule.class); }
}
