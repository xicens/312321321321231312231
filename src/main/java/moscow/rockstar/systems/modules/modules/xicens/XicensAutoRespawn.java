package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Auto Respawn", category = ModuleCategory.PLAYER)
public class XicensAutoRespawn extends XicensBridgeModule<module.AutoRespawnModule> {
   public XicensAutoRespawn() { super(module.AutoRespawnModule.class); }
}
