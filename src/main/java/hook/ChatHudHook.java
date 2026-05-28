package hook;

import enums.HookType;
import net.minecraft.client.gui.hud.ChatHud;
import render.CustomChatHud;
import render.CustomInGameHud;
import util.UnsafeFieldAccessor;

public class ChatHudHook extends Hook {
   public ChatHudHook() {
      super(HookType.Init);
   }

   @Override
   public void hook() {
      new UnsafeFieldAccessor<CustomChatHud>(this.mc.inGameHud, CustomInGameHud.class, ChatHud.class).check(new CustomChatHud(this.mc));
   }

   @Override
   public void unHook() {
   }
}
