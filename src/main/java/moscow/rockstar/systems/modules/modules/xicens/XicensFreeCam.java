package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Free Cam", category = ModuleCategory.MOVEMENT)
public class XicensFreeCam extends XicensBridgeModule<module.FreeCamModule> {
   public XicensFreeCam() { super(module.FreeCamModule.class); }
}
