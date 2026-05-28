package moscow.rockstar.systems.modules.modules.xicens;

import moscow.rockstar.systems.modules.api.ModuleCategory;
import moscow.rockstar.systems.modules.api.ModuleInfo;

@ModuleInfo(name = "Auction Helper", category = ModuleCategory.PLAYER)
public class XicensAuctionHelper extends XicensBridgeModule<module.AuctionHelperModule> {
   public XicensAuctionHelper() { super(module.AuctionHelperModule.class); }
}
