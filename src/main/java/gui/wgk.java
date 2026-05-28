package gui;

enum wgk {
   MT,
   IH,
   su;

   public static wgk a(String s) {
      return Enum.<wgk>valueOf(wgk.class, s);
   }

   private static wgk[] b() {
      return new wgk[]{MT, IH, su};
   }
}
