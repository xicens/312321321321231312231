package p;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public class rh {
   public List<Vec3d> cj = new ArrayList<Vec3d>();
   public List<Vec3d> Bs = new ArrayList<Vec3d>();

   public rh() {
   }

   public void a(Vec3d vec3d, Vec3d vec3d1) {
      this.cj.add(vec3d);
      this.Bs.add(vec3d1);
   }

   public void b() {
      this.cj.clear();
      this.Bs.clear();
   }

   public int c() {
      return this.cj.size();
   }
}
