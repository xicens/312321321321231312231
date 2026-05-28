package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Chest Stealer", category = ModuleCategory.PLAYER)
public class XicensChestStealer extends XicensBridgeModule<module.ChestStealerModule> {
   public XicensChestStealer() { super(module.ChestStealerModule.class); }
}
