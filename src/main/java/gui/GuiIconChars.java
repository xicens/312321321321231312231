package gui;

public final class GuiIconChars {
   private GuiIconChars() {}

   public static final String ICON_Q = "\uE001";
   public static final String ICON_V = "\uE002";
   public static final String ICON_S = "\uE003";
   public static final String ICON_C = "\uE00E";
   public static final String ICON_U = "\uE00F";
   public static final String ICON_O = "\uE010";
   public static final String ICON_P = "\uE011";
   public static final String ICON_N = "\uE012";
   public static final String ICON_M = "\uE013";
   public static final String ICON_T = "\uE007";
   public static final String ICON_Z = "\uE01B";
   public static final String ICON_K = "\uE005";
   public static final String ICON_F = "\uE004";
   public static final String ICON_R = "\uE01C";
   public static final String ICON_J = "\u006A";
   public static final String ICON_W = "\uE006";
   public static final String ICON_L = "\uE007";
   public static final String ICON_X = "\uE006";

   public static String forIcon(String iconLetter) {
      if (iconLetter == null || iconLetter.isEmpty()) return iconLetter;
      if (iconLetter.length() == 1) {
         String pua = forLetter(iconLetter.charAt(0));
         if (pua != null) return pua;
      }
      return iconLetter;
   }

   public static String forLetter(char c) {
      switch (c) {
         case 'Q': return ICON_Q;
         case 'V': return ICON_V;
         case 'S': return ICON_S;
         case 'C': return ICON_C;
         case 'U': return ICON_U;
         case 'O': return ICON_O;
         case 'P': return ICON_P;
         case 'N': return ICON_N;
         case 'M': return ICON_M;
         case 'T': return ICON_T;
         case 'Z': return ICON_Z;
         case 'K': return ICON_K;
         case 'F': return ICON_F;
         case 'R': return ICON_R;
         case 'j': return ICON_J;
         case 'J': return ICON_J;
         case 'W': return ICON_W;
         case 'L': return ICON_L;
         case 'X': return ICON_X;
         default: return null;
      }
   }
}
