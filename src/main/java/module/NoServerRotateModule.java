package module;

import enums.Category;
import enums.PacketDirection;
import event.PacketEvent;
import java.util.Set;
import net.minecraft.entity.player.PlayerPosition;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

public class NoServerRotateModule extends Module {
   public NoServerRotateModule() {
      super("НоЗерверРотате", "Отменяет принудительный поворот камеры от сервера", Category.PLAYER);
   }

   @Override
   public void onPacket(PacketEvent packetevent) {
      if (packetevent.getType() == PacketDirection.RECEIVE) {
         if (this.getClient().player != null) {
            if (packetevent.getPacket() instanceof PlayerPositionLookS2CPacket playerpositionlooks2cpacket) {
               int j;
               try {
                  j = playerpositionlooks2cpacket.teleportId();
               } catch (Throwable throwable2) {
                  throw new MatchException(throwable2.toString(), throwable2);
               }

               int i = j;
               PlayerPosition playerposition2;
               try {
                  playerposition2 = playerpositionlooks2cpacket.change();
               } catch (Throwable throwable1) {
                  throw new MatchException(throwable1.toString(), throwable1);
               }

               PlayerPosition playerposition1 = playerposition2;
               Set set1;
               try {
                  set1 = playerpositionlooks2cpacket.relatives();
               } catch (Throwable throwable) {
                  throw new MatchException(throwable.toString(), throwable);
               }

               Set set = set1;
               packetevent.setCancelled(true);
               PlayerPosition playerposition = new PlayerPosition(
                  playerposition1.position(), playerposition1.deltaMovement(), this.getClient().player.getYaw(), this.getClient().player.getPitch()
               );
               PacketEvent.receiveSilent(new PlayerPositionLookS2CPacket(i, playerposition, set));
            }
         }
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }
}
