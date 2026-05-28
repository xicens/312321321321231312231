package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Item Scroller", category = ModuleCategory.PLAYER)
public class XicensItemScroller extends XicensBridgeModule<module.ItemScrollerModule> {
   public XicensItemScroller() { super(module.ItemScrollerModule.class); }
}
