package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Shield Breaker", category = ModuleCategory.COMBAT)
public class XicensShieldBreaker extends XicensBridgeModule<module.ShieldBreakerModule> {
   public XicensShieldBreaker() { super(module.ShieldBreakerModule.class); }
}
