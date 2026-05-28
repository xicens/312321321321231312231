package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Trigger Bot", category = ModuleCategory.COMBAT)
public class XicensTriggerBot extends XicensBridgeModule<module.TriggerBotModule> {
   public XicensTriggerBot() { super(module.TriggerBotModule.class); }
}
