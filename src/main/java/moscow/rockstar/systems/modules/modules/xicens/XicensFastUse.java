package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Fast Use", category = ModuleCategory.PLAYER)
public class XicensFastUse extends XicensBridgeModule<module.FastUseModule> {
   public XicensFastUse() { super(module.FastUseModule.class); }
}
