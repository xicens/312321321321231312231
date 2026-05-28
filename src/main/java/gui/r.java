package gui;

enum r {
   fy,
   fQ,
   oJ,
   Q;

   public static r a(String s) {
      return Enum.<r>valueOf(r.class, s);
   }

   private static r[] b() {
      return new r[]{fy, fQ, oJ, Q};
   }
}
