package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Auto Totem", category = ModuleCategory.COMBAT)
public class XicensAutoTotem extends XicensBridgeModule<module.AutoTotemModule> {
   public XicensAutoTotem() { super(module.AutoTotemModule.class); }
}
