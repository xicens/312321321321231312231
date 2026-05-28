package ru.tweak.api.feature.module;

import enums.Category;

public enum ModuleCategory {
   COMBAT(Category.COMBAT),
   MOVEMENT(Category.MOVEMENT),
   PLAYER(Category.PLAYER),
   RENDER(Category.RENDER),
   MISC(Category.PLAYER),
   CLIENT(Category.CLIENT);

   private final Category legacyCategory;

   ModuleCategory(Category legacyCategory) {
      this.legacyCategory = legacyCategory;
   }

   public Category getLegacyCategory() {
      return this.legacyCategory;
   }
}
