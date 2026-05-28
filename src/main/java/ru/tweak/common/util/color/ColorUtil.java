package ru.tweak.common.util.color;

import net.minecraft.util.Formatting;

public final class ColorUtil {
   private ColorUtil() {
   }

   public static String removeFormatting(String text) {
      return text == null ? "" : Formatting.strip(text);
   }
}
