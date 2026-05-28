package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Auto Accept", category = ModuleCategory.PLAYER)
public class XicensAutoAccept extends XicensBridgeModule<module.AutoAcceptModule> {
   public XicensAutoAccept() { super(module.AutoAcceptModule.class); }
}
