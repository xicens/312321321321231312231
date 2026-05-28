package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Mace Helper", category = ModuleCategory.COMBAT)
public class XicensMaceHelper extends XicensBridgeModule<module.MaceSwapModule> {
   public XicensMaceHelper() { super(module.MaceSwapModule.class); }
}
