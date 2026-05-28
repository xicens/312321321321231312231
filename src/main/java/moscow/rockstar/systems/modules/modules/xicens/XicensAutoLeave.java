package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Auto Leave", category = ModuleCategory.PLAYER)
public class XicensAutoLeave extends XicensBridgeModule<module.AutoLeaveModule> {
   public XicensAutoLeave() { super(module.AutoLeaveModule.class); }
}
