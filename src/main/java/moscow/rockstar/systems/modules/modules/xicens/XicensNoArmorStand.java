package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "No Armor Stand", category = ModuleCategory.PLAYER)
public class XicensNoArmorStand extends XicensBridgeModule<module.NoArmorStandModule> {
   public XicensNoArmorStand() { super(module.NoArmorStandModule.class); }
}
