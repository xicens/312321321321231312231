package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Click Pearl", category = ModuleCategory.MOVEMENT)
public class XicensClickPearl extends XicensBridgeModule<module.KeyPearlModule> {
   public XicensClickPearl() { super(module.KeyPearlModule.class); }
}
