package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Lag Range", category = ModuleCategory.MOVEMENT)
public class XicensLagRange extends XicensBridgeModule<module.LagRangeModule> {
   public XicensLagRange() { super(module.LagRangeModule.class); }
}
