package p;

public enum et {
   LL,
   pk;

   public static et a(String s) {
      return Enum.<et>valueOf(et.class, s);
   }

   private static et[] b() {
      return new et[]{LL, pk};
   }
}
