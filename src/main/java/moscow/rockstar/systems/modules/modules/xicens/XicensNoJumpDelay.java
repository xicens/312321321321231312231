package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "No Jump Delay", category = ModuleCategory.MOVEMENT)
public class XicensNoJumpDelay extends XicensBridgeModule<module.NoJumpDelayModule> {
   public XicensNoJumpDelay() { super(module.NoJumpDelayModule.class); }
}
