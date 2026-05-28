public enum hef {
   fY,
   wo;

   public static hef a(String s) {
      return Enum.<hef>valueOf(hef.class, s);
   }

   private static hef[] b() {
      return new hef[]{fY, wo};
   }
}
