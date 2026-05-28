package render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class jp {
   public final Text name;
   public final Text score;
   public final int scoreWidth;

   public jp(Text text, Text text1, int i) {
      this.name = text;
      this.score = text1;
      this.scoreWidth = i;
   }

   public Text name() {
      return this.name;
   }

   public Text score() {
      return this.score;
   }

   public int scoreWidth() {
      return this.scoreWidth;
   }
}
