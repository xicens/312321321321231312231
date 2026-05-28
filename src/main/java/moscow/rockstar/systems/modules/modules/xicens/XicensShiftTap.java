package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Shift Tap", category = ModuleCategory.COMBAT)
public class XicensShiftTap extends XicensBridgeModule<module.ShiftTapModule> {
   public XicensShiftTap() { super(module.ShiftTapModule.class); }
}
