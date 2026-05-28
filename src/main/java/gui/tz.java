package gui;

enum tz {
   Xm,
   tJ,
   cf;

   public static tz a(String s) {
      return Enum.<tz>valueOf(tz.class, s);
   }

   private static tz[] b() {
      return new tz[]{Xm, tJ, cf};
   }
}
