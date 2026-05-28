package moscow.rockstar.systems.event.impl.game;

import moscow.rockstar.systems.event.EventCancellable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;

public class ClientUseItemEvent extends EventCancellable {
   private final PlayerEntity player;
   private final Hand hand;
   private final HitResult target;

   public ClientUseItemEvent(PlayerEntity player, Hand hand, HitResult target) {
      this.player = player;
      this.hand = hand;
      this.target = target;
   }

   public PlayerEntity getPlayer() {
      return this.player;
   }

   public Hand getHand() {
      return this.hand;
   }

   public HitResult getTarget() {
      return this.target;
   }
}
