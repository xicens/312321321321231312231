package moscow.rockstar.ui.menu.dropdown.components.settings;

import lombok.Generated;
import moscow.rockstar.Rockstar;
import moscow.rockstar.framework.base.CustomComponent;
import moscow.rockstar.framework.base.UIContext;
import moscow.rockstar.systems.localization.Localizator;
import moscow.rockstar.systems.modules.Module;
import moscow.rockstar.systems.modules.modules.visuals.Interface;
import moscow.rockstar.systems.modules.modules.xicens.XicensBridgeModule;
import moscow.rockstar.systems.setting.Setting;
import moscow.rockstar.ui.components.popup.Popup;
import moscow.rockstar.ui.menu.dropdown.DropDownScreen;
import moscow.rockstar.ui.menu.dropdown.components.module.ModuleComponent;
import moscow.rockstar.ui.menu.modern.components.ModernSettings;
import moscow.rockstar.utility.animation.base.Animation;
import moscow.rockstar.utility.animation.base.Easing;

public abstract class MenuSettingComponent<T extends Setting> extends CustomComponent {
   private final CustomComponent parent;
   protected final T setting;
   private final Animation visibilityAnimation = new Animation(300L, Easing.BAKEK_PAGES);
   protected final Animation hoverAnimation = new Animation(300L, Easing.FIGMA_EASE_IN_OUT);
   private String lastSavedState;

   public MenuSettingComponent(T setting, CustomComponent parent) {
      this.parent = parent;
      this.setting = setting;
   }

   @Override
   public void update(UIContext context) {
      this.applySettingChanges();
      String translatedDescription = Localizator.translateOrEmpty(this.setting.getDescription());
      if (this.parent instanceof ModuleComponent component
         && (component.getParent().isHovered(context) && this.isHovered(context) || Rockstar.getInstance().getMenuScreen() instanceof DropDownScreen)) {
         ((DropDownScreen)Rockstar.getInstance().getMenuScreen()).setDesc(Localizator.translate(translatedDescription));
      }

      if (this.parent instanceof Popup && this.isHovered(context)) {
         Rockstar.getInstance().getHud().setDesc(Localizator.translate(translatedDescription));
      }

      super.update(context);
   }

   private void applySettingChanges() {
      String savedState;
      try {
         savedState = this.setting.save().toString();
      } catch (Throwable ignored) {
         return;
      }

      if (this.lastSavedState == null) {
         this.lastSavedState = savedState;
         this.applyOwnerSideEffects();
         return;
      }

      if (!this.lastSavedState.equals(savedState)) {
         this.lastSavedState = savedState;
         try {
            this.setting.load(this.setting.save());
         } catch (Throwable ignored) {
         }

         this.applyOwnerSideEffects();
      }
   }

   protected final void notifySettingChanged() {
      String savedState;
      try {
         savedState = this.setting.save().toString();
      } catch (Throwable ignored) {
         return;
      }

      if (savedState.equals(this.lastSavedState)) {
         return;
      }

      try {
         this.setting.load(this.setting.save());
         this.lastSavedState = savedState;
      } catch (Throwable ignored) {
      }

      this.applyOwnerSideEffects();
   }

   private void applyOwnerSideEffects() {
      Module module = this.getOwnerModule();
      if (module instanceof Interface interfaceModule) {
         interfaceModule.applySettingsNow();
      }

      if (module instanceof XicensBridgeModule<?> bridgeModule) {
         bridgeModule.syncXicensSettingsFromGui();
      }
   }

   private Module getOwnerModule() {
      if (this.parent instanceof ModuleComponent component) {
         return component.getModule();
      }

      if (this.parent instanceof ModernSettings settings) {
         return settings.getModule().getModule();
      }

      return null;
   }

   @Override
   public void onInit() {
      super.onInit();
   }

   public float getOpacity() {
      return this.visibilityAnimation.getValue();
   }

   public void drawRegular8(UIContext context) {
   }

   public void drawSplit(UIContext context) {
   }

   @Generated
   public CustomComponent getParent() {
      return this.parent;
   }

   @Generated
   public T getSetting() {
      return this.setting;
   }

   @Generated
   public Animation getVisibilityAnimation() {
      return this.visibilityAnimation;
   }

   @Generated
   public Animation getHoverAnimation() {
      return this.hoverAnimation;
   }
}
