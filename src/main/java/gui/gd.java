package gui;

import p.uy;
import net.minecraft.client.MinecraftClient;
import util.ChatUtil;

class gd implements uy {
   final si mi;

   gd(si si) {
      this.mi = si;
   }

   @Override
   public void onResult(String s, String s1, String s2) {
      MinecraftClient.getInstance().execute(() -> {
         this.mi.getChatField().setText(s);
         this.mi.getChatField().setCursor(s.length(), false);
         ChatUtil.sendSuccess(core.Localization.a().c("Переведено (") + s1 + " → " + s2 + ")");
         this.mi.ajB = false;
      });
   }

   @Override
   public void onError(String s) {
      MinecraftClient.getInstance().execute(() -> {
         ChatUtil.sendError(s);
         this.mi.ajB = false;
      });
   }
}
