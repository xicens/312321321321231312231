package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Hitbox", category = ModuleCategory.COMBAT)
public class XicensHitbox extends XicensBridgeModule<module.HitboxModule> {
   public XicensHitbox() { super(module.HitboxModule.class); }
}
