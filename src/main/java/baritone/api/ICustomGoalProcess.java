package baritone.api;

import baritone.api.pathing.goals.GoalBlock;

public interface ICustomGoalProcess {
   boolean isActive();

   void setGoalAndPath(GoalBlock goal);
}
