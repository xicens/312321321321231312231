package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "No Server Rotate", category = ModuleCategory.PLAYER)
public class XicensNoServerRotate extends XicensBridgeModule<module.NoServerRotateModule> {
   public XicensNoServerRotate() { super(module.NoServerRotateModule.class); }
}
