package ru.tweak.implement.features.draggables;

public class Notifications {
   private static final Notifications INSTANCE = new Notifications();

   public static Notifications getInstance() {
      return INSTANCE;
   }

   public void addList(String message, int duration) {
   }
}
