package p;

public enum je {
   apC,
   wx,
   Gt,
   nx;

   public static je a(String s) {
      return Enum.<je>valueOf(je.class, s);
   }

   private static je[] b() {
      return new je[]{apC, wx, Gt, nx};
   }
}
