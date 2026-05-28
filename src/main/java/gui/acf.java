package gui;

enum acf {
   xu,
   Gb,
   adG;

   public static acf a(String s) {
      return Enum.<acf>valueOf(acf.class, s);
   }

   private static acf[] b() {
      return new acf[]{xu, Gb, adG};
   }
}
