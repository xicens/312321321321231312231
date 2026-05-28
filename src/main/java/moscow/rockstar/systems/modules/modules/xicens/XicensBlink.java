package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Blink", category = ModuleCategory.MOVEMENT)
public class XicensBlink extends XicensBridgeModule<module.BlinkModule> {
   public XicensBlink() { super(module.BlinkModule.class); }
}
