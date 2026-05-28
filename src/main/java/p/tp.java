package p;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class tp {
   private final Text name;
   private final int score;
   private final Text formattedScore;
   private final int scoreWidth;

   public tp(Text text, int i, @Nullable Text text1, int j) {
      this.name = text;
      this.score = i;
      this.formattedScore = text1;
      this.scoreWidth = j;
   }

   public Text name() {
      return this.name;
   }

   public int score() {
      return this.score;
   }

   public Text formattedScore() {
      return this.formattedScore;
   }

   public int scoreWidth() {
      return this.scoreWidth;
   }
}
