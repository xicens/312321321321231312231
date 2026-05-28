package baritone.api;

import baritone.api.pathing.goals.GoalBlock;

public final class BaritoneAPI {
   private static final Provider PROVIDER = new Provider();

   private BaritoneAPI() {
   }

   public static Provider getProvider() {
      return PROVIDER;
   }

   public static final class Provider {
      private final IBaritone primaryBaritone = new NoOpBaritone();

      public IBaritone getPrimaryBaritone() {
         return this.primaryBaritone;
      }
   }

   private static final class NoOpBaritone implements IBaritone {
      private final CustomGoalProcess customGoalProcess = new NoOpCustomGoalProcess();
      private final PathingBehavior pathingBehavior = new NoOpPathingBehavior();

      @Override
      public CustomGoalProcess getCustomGoalProcess() {
         return this.customGoalProcess;
      }

      @Override
      public PathingBehavior getPathingBehavior() {
         return this.pathingBehavior;
      }
   }

   private static final class NoOpCustomGoalProcess implements IBaritone.CustomGoalProcess {
      @Override
      public boolean isActive() {
         return false;
      }

      @Override
      public void setGoalAndPath(GoalBlock goal) {
      }
   }

   private static final class NoOpPathingBehavior implements IBaritone.PathingBehavior {
      @Override
      public void cancelEverything() {
      }
   }
}
