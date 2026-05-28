package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Auto Warden Loot", category = ModuleCategory.PLAYER)
public class XicensAutoWardenLoot extends XicensBridgeModule<module.AutoWardenLootModule> {
   public XicensAutoWardenLoot() { super(module.AutoWardenLootModule.class); }
}
