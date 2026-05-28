package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Fake Lag", category = ModuleCategory.MOVEMENT)
public class XicensFakeLag extends XicensBridgeModule<module.FakeLagModule> {
   public XicensFakeLag() { super(module.FakeLagModule.class); }
}
