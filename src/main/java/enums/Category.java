package enums;

import core.Localization;

public enum Category {
   COMBAT("Combat", "C"),
   MOVEMENT("Movement", "U"),
   PLAYER("Player", "M"),
   RENDER("Render", "N"),
   VISUAL("Visual", "O"),
   PARTICLES("Particles", "", VISUAL),
   CLIENT("Client", "P");

   private final String displayName;
   private final String icon;
   private final Category parent;

   private Category(String s1, String s2) {
      this(s1, s2, null);
   }

   private Category(String s1, String s2, Category category1) {
      this.displayName = s1;
      this.icon = s2;
      this.parent = category1;
   }

   public String getLocalizedName() {
      return Localization.a().c(this.displayName);
   }

   public boolean isSubCategory() {
      return this.parent != null;
   }

   @Override
   public String toString() {
      return this.displayName;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getIcon() {
      return this.icon;
   }

   public Category getParent() {
      return this.parent;
   }

   private static Category[] g() {
      return new Category[]{COMBAT, MOVEMENT, PLAYER, RENDER, VISUAL, PARTICLES, CLIENT};
   }
}
