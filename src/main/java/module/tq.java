package module;

public enum tq {
   KV,
   act,
   CU,
   ayR,
   agP,
   auP,
   LS,
   BM,
   WG,
   Xx,
   yO,
   aft;

   public static tq a(String s) {
      return Enum.<tq>valueOf(tq.class, s);
   }

   public float b(float f, float f1, float f2, float f3) {
      return f2 * (f / f3) + f1;
   }

   private static tq[] c() {
      return new tq[]{KV, act, CU, ayR, agP, auP, LS, BM, WG, Xx, yO, aft};
   }
}
