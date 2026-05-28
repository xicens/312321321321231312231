package gui;

public enum nku {
   sZ,
   Ij;

   public static nku a(String s) {
      return Enum.<nku>valueOf(nku.class, s);
   }

   private static nku[] b() {
      return new nku[]{sZ, Ij};
   }
}
