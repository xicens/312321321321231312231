package p;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.message.MessageSignatureData;

@Environment(EnvType.CLIENT)
public class io {
   private final MessageSignatureData signature;
   private final int deletableAfter;

   public io(MessageSignatureData messagesignaturedata, int i) {
      this.signature = messagesignaturedata;
      this.deletableAfter = i;
   }

   public MessageSignatureData signature() {
      return this.signature;
   }

   public int deletableAfter() {
      return this.deletableAfter;
   }
}
