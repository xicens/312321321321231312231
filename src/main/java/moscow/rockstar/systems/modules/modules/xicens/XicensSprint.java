package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Sprint", category = ModuleCategory.MOVEMENT, enabledByDefault = true)
public class XicensSprint extends XicensBridgeModule<module.SprintModule> {
   public XicensSprint() { super(module.SprintModule.class); }
}
