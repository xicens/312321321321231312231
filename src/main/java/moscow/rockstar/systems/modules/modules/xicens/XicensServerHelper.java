package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Server Helper", category = ModuleCategory.PLAYER)
public class XicensServerHelper extends XicensBridgeModule<module.ServerHelperModule> {
   public XicensServerHelper() { super(module.ServerHelperModule.class); }
}
