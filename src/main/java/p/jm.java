package p;

public enum jm {
   qC,
   sr,
   ako;

   public static jm a(String s) {
      return Enum.<jm>valueOf(jm.class, s);
   }

   private static jm[] b() {
      return new jm[]{qC, sr, ako};
   }
}
