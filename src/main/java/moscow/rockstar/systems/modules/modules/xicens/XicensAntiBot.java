package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Anti Bot", category = ModuleCategory.COMBAT)
public class XicensAntiBot extends XicensBridgeModule<module.AntiBotModule> {
   public XicensAntiBot() { super(module.AntiBotModule.class); }
}
