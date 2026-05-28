package baritone.api;

import baritone.api.pathing.goals.GoalBlock;

public interface IBaritone {
   CustomGoalProcess getCustomGoalProcess();

   PathingBehavior getPathingBehavior();

   interface CustomGoalProcess {
      boolean isActive();

      void setGoalAndPath(GoalBlock goal);
   }

   interface PathingBehavior {
      void cancelEverything();
   }
}
