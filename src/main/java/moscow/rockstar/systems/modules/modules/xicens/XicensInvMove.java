package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Inv Move", category = ModuleCategory.MOVEMENT)
public class XicensInvMove extends XicensBridgeModule<module.InvMoveModule> {
   public XicensInvMove() { super(module.InvMoveModule.class); }
}
