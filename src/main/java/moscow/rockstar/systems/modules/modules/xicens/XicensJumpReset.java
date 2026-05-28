package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Jump Reset", category = ModuleCategory.MOVEMENT)
public class XicensJumpReset extends XicensBridgeModule<module.JumpResetModule> {
   public XicensJumpReset() { super(module.JumpResetModule.class); }
}
