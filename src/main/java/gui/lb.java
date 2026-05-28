package gui;

enum lb {
   VI,
   l;

   public static lb a(String s) {
      return Enum.<lb>valueOf(lb.class, s);
   }

   private static lb[] b() {
      return new lb[]{VI, l};
   }
}
