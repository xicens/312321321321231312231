package hook;

import net.minecraft.util.Identifier;

public final class GameRendererInitHook {
   public static final Identifier cape = Identifier.of("rockstar", "textures/empty.png");
   public static final Identifier arrow = Identifier.of("rockstar", "textures/arrow.png");
   public static final Identifier arrow_3d = Identifier.of("rockstar", "textures/arrow.png");

   private GameRendererInitHook() {
   }
}
