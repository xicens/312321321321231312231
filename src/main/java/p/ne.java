package p;

public class ne {
   private final int QQ;
   private final Object aii;

   private ne(int i, Object object) {
      this.QQ = i;
      this.aii = object;
   }

   public static ne a(Object object) {
      return new ne(0, object);
   }

   public static ne b() {
      return new ne(1, null);
   }

   public static ne c() {
      return new ne(2, null);
   }

   public static ne d() {
      return new ne(3, null);
   }

   public Object e(Object object) {
      if (this.QQ == 1) {
         return object;
      } else if (this.QQ == 2) {
         return false;
      } else {
         return this.QQ == 3 ? 0 : this.aii;
      }
   }
}
