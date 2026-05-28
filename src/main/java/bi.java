import a.Loader;
import com.google.gson.reflect.TypeToken;
import java.util.List;
import p.gm;
import p.wi;

class bi extends TypeToken<List<wi>> {
   bi(gm gm) {
   }

   static {
      Loader.init(bi.class);
   }

   public static native void guard();
}
