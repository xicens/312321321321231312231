package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Auto Tool", category = ModuleCategory.PLAYER)
public class XicensAutoTool extends XicensBridgeModule<module.AutoToolModule> {
   public XicensAutoTool() { super(module.AutoToolModule.class); }
}
