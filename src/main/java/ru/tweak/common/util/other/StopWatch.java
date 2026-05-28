package ru.tweak.common.util.other;

public class StopWatch {
   private long lastMark = System.currentTimeMillis();

   public void reset() {
      this.lastMark = System.currentTimeMillis();
   }

   public boolean finished(long delayMs) {
      return System.currentTimeMillis() - this.lastMark >= delayMs;
   }

   public boolean every(long delayMs) {
      if (!this.finished(delayMs)) {
         return false;
      }

      this.reset();
      return true;
   }
}
