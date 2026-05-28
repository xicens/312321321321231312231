package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Wind Charge", category = ModuleCategory.MOVEMENT)
public class XicensWindCharge extends XicensBridgeModule<module.WindChargeModule> {
   public XicensWindCharge() { super(module.WindChargeModule.class); }
}
