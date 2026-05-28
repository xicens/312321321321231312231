package moscow.rockstar.systems.modules.modules.xicens;

import core.ClientMain;
import enums.PacketDirection;
import event.ChatMessageEvent;
import event.MovementEvent;
import event.PacketEvent;
import event.RenderHudEvent;
import event.RotationEvent;
import event.SpeedEvent;
import event.UseItemEvent;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import moscow.rockstar.systems.event.EventListener;
import moscow.rockstar.systems.event.impl.game.BlockBreakEvent;
import moscow.rockstar.systems.event.impl.game.ClientUseItemEvent;
import moscow.rockstar.systems.event.impl.game.InternalAttackEvent;
import moscow.rockstar.systems.event.impl.game.StartBreakBlockEvent;
import moscow.rockstar.systems.event.impl.network.ReceivePacketEvent;
import moscow.rockstar.systems.event.impl.network.SendPacketEvent;
import moscow.rockstar.systems.event.impl.player.InputEvent;
import moscow.rockstar.systems.modules.impl.BaseModule;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;
import setting.ActionKeySetting;
import setting.GroupSetting;
import setting.Setting;

public abstract class XicensBridgeModule<T extends module.Module> extends BaseModule {
   private final Class<T> delegateClass;
   private boolean settingsImported;
   private int lastTickAge = -1;
   private T boundDelegate;
   private final Map<ActionKeySetting, Boolean> actionKeyStates = new IdentityHashMap<>();

   private final EventListener<SendPacketEvent> onSendPacket = event -> {
      T module = this.activeDelegate();
      if (module == null) {
         return;
      }

      PacketEvent packetEvent = new PacketEvent(event.getPacket(), PacketDirection.SEND);
      module.onPacket(packetEvent);
      if (packetEvent.isCancelled()) {
         event.cancel();
      }
   };

   private final EventListener<InternalAttackEvent> onInternalAttack = event -> {
      T module = this.activeDelegate();
      if (module == null || mc.player == null || mc.world == null || event.getEntity() == null) {
         return;
      }

      if (module instanceof module.ServerHelperModule serverHelper && serverHelper.isBusy()) {
         event.cancel();
         return;
      }

      module.onAttackEntity(mc.player, mc.world, Hand.MAIN_HAND, event.getEntity(), new EntityHitResult(event.getEntity()));
   };

   private final EventListener<StartBreakBlockEvent> onStartBreakBlock = event -> {
      T module = this.activeDelegate();
      if (module instanceof module.ServerHelperModule serverHelper && serverHelper.isBusy()) {
         event.cancel();
      }
   };

   private final EventListener<BlockBreakEvent> onBlockBreak = event -> {
      T module = this.activeDelegate();
      if (module instanceof module.ServerHelperModule serverHelper && serverHelper.isBusy()) {
         event.cancel();
      }
   };

   private final EventListener<ClientUseItemEvent> onUseItem = event -> {
      T module = this.activeDelegate();
      if (module == null) {
         return;
      }

      UseItemEvent useItemEvent = new UseItemEvent(event.getPlayer(), event.getHand(), event.getTarget());
      module.onUseItem(useItemEvent);
      if (useItemEvent.isCancelled()) {
         event.cancel();
      }
   };

   private final EventListener<InputEvent> onInput = event -> {
      T module = this.activeDelegate();
      if (module != null) {
         module.onInput(event);
      }
   };

   private final EventListener<ReceivePacketEvent> onReceivePacket = event -> {
      T module = this.activeDelegate();
      if (module == null) {
         return;
      }

      PacketEvent packetEvent = new PacketEvent(event.getPacket(), PacketDirection.RECEIVE);
      module.onPacket(packetEvent);
      if (packetEvent.isCancelled()) {
         event.cancel();
      }
   };

   protected XicensBridgeModule(Class<T> delegateClass) {
      this.delegateClass = delegateClass;
      this.importSettings();
   }

   protected T delegate() {
      if (this.boundDelegate != null) {
         return this.boundDelegate;
      }

      try {
         ClientMain client = ClientMain.getInstance();
         if (client != null && client.getModuleManager() != null) {
            T module = client.getModuleManager().getModule(this.delegateClass);
            if (module != null) {
               this.boundDelegate = module;
               return this.boundDelegate;
            }
         }
      } catch (Throwable ignored) {
      }

      try {
         this.boundDelegate = this.delegateClass.getDeclaredConstructor().newInstance();
         return this.boundDelegate;
      } catch (Throwable ignored) {
         return null;
      }
   }

   private T activeDelegate() {
      if (!this.isEnabled()) {
         return null;
      }

      T module = this.delegate();
      if (module != null && !module.isEnabled()) {
         module.setEnabled(true);
      }

      return module;
   }

   private void importSettings() {
      if (this.settingsImported) {
         return;
      }

      T module = this.delegate();
      if (module != null) {
         XicensSettingAdapters.attach(this, module.getSettings());
         this.settingsImported = true;
      }
   }

   @Override
   public void onEnable() {
      this.importSettings();
      T module = this.delegate();
      if (module != null && !module.isEnabled()) {
         module.setEnabled(true);
      }
   }

   @Override
   public void onDisable() {
      T module = this.delegate();
      if (module != null && module.isEnabled()) {
         module.setEnabled(false);
      }
   }

   @Override
   public void tick() {
      this.importSettings();
      T module = this.delegate();
      if (module != null && this.isEnabled()) {
         this.syncXicensSettingsFromGui();
         if (!module.isEnabled()) {
            module.setEnabled(true);
         }

         if (mc.player == null) {
            this.lastTickAge = -1;
            return;
         }

         int age = mc.player.age;
         if (age != this.lastTickAge) {
            this.lastTickAge = age;
            this.handleActionKeys(module);
            module.onStartTick();
            this.runRotation(module);
            module.onEndTick();
            module.onRenderStart();
         }
      }
   }

   private void handleActionKeys(T module) {
      if (mc.currentScreen != null || mc.getWindow() == null) {
         this.actionKeyStates.clear();
         return;
      }

      long handle = mc.getWindow().getHandle();
      if (handle == 0L) {
         return;
      }

      this.handleActionKeys(module.getSettings(), handle);
   }

   private void handleActionKeys(List<Setting> settings, long handle) {
      for (Setting setting : settings) {
         if (setting instanceof ActionKeySetting actionKey) {
            int key = actionKey.getKeyCode();
            if (key == -1 || !actionKey.isVisible()) {
               this.actionKeyStates.remove(actionKey);
               continue;
            }

            boolean pressed = this.isPressed(handle, key) && this.matchesModifiers(handle, actionKey.getModifierFlags());
            boolean wasPressed = this.actionKeyStates.getOrDefault(actionKey, false);
            if (pressed && !wasPressed) {
               actionKey.invoke();
            }

            this.actionKeyStates.put(actionKey, pressed);
         } else if (setting instanceof GroupSetting group) {
            this.handleActionKeys(group.getSettings(), handle);
         }
      }
   }

   private boolean isPressed(long handle, int key) {
      return key >= 0 && key <= 7 ? GLFW.glfwGetMouseButton(handle, key) == GLFW.GLFW_PRESS : GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
   }

   private boolean matchesModifiers(long handle, int modifiers) {
      if (modifiers == 0) {
         return true;
      }

      boolean ctrlRequired = (modifiers & 2) != 0;
      boolean shiftRequired = (modifiers & 1) != 0;
      boolean altRequired = (modifiers & 4) != 0;
      boolean ctrlPressed = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
         || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
      boolean shiftPressed = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
         || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
      boolean altPressed = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS
         || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS;
      return ctrlRequired == ctrlPressed && shiftRequired == shiftPressed && altRequired == altPressed;
   }

   private void runRotation(T module) {
      if (mc.player == null || mc.player.hasVehicle()) {
         return;
      }

      RotationEvent event = new RotationEvent(mc.player.getPitch(), mc.player.getYaw(), false);
      module.onRotation(event);
      if (!event.isModified()) {
         return;
      }

      mc.player.updatePrevAngles();
      mc.player.setPitch(event.getPitch());
      mc.player.setYaw(event.getYaw());
      mc.player.setHeadYaw(event.getYaw());
   }

   public void onXicensEndTick() {
      T module = this.delegate();
      if (module != null) module.onEndTick();
   }

   public void onXicensStartTick() {
      T module = this.delegate();
      if (module != null) module.onStartTick();
   }

   public void onXicensRenderStart() {
      T module = this.delegate();
      if (module != null) module.onRenderStart();
   }

   public void onXicensRenderHud(RenderHudEvent event) {
      T module = this.delegate();
      if (module != null) module.onRenderHud(event);
   }

   public void onXicensRenderAfterEntities(WorldRenderContext context) {
      T module = this.delegate();
      if (module != null) module.onRenderAfterEntities(context);
   }

   public void onXicensRenderBeforeEntities(WorldRenderContext context) {
      T module = this.delegate();
      if (module != null) module.onRenderBeforeEntities(context);
   }

   public void onXicensRenderAfterSetup(WorldRenderContext context) {
      T module = this.delegate();
      if (module != null) module.onRenderAfterSetup(context);
   }

   public void onXicensRenderAfterTranslucent(WorldRenderContext context) {
      T module = this.delegate();
      if (module != null) module.onRenderAfterTranslucent(context);
   }

   public void onXicensRenderEnd(WorldRenderContext context) {
      T module = this.delegate();
      if (module != null) module.onRenderEnd(context);
   }

   public void onXicensRenderLate(WorldRenderContext context) {
      T module = this.delegate();
      if (module != null) module.onRenderLate(context);
   }

   public RotationEvent onXicensRotation(RotationEvent event) {
      T module = this.delegate();
      if (module != null) module.onRotation(event);
      return event;
   }

   public void onXicensMovement(MovementEvent event) {
      T module = this.delegate();
      if (module != null) module.onMovement(event);
   }

   public void onXicensInput(InputEvent event) {
      T module = this.delegate();
      if (module != null) module.onInput(event);
   }

   public void onXicensSpeed(SpeedEvent event) {
      T module = this.delegate();
      if (module != null) module.onSpeed(event);
   }

   public void onXicensPacket(PacketEvent event) {
      T module = this.delegate();
      if (module != null) module.onPacket(event);
   }

   public void onXicensUseItem(UseItemEvent event) {
      T module = this.delegate();
      if (module != null) module.onUseItem(event);
   }

   public void onXicensAttackEntity(PlayerEntity player, World world, Hand hand, Entity entity, EntityHitResult hit) {
      T module = this.delegate();
      if (module != null) module.onAttackEntity(player, world, hand, entity, hit);
   }

   public ActionResult onXicensUseBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
      T module = this.delegate();
      return module != null ? module.onUseBlock(player, world, hand, hit) : ActionResult.PASS;
   }

   public ActionResult onXicensUseEntity(PlayerEntity player, World world, Hand hand, Entity entity, EntityHitResult hit) {
      T module = this.delegate();
      return module != null ? module.onUseEntity(player, world, hand, entity, hit) : ActionResult.PASS;
   }

   public void onXicensChatSend(String message) {
      T module = this.delegate();
      if (module != null) module.onChatSend(message);
   }

   public void onXicensChatMessage(ChatMessageEvent event) {
      T module = this.delegate();
      if (module != null) module.onChatMessage(event);
   }

   public void resetXicensSettings() {
      T module = this.delegate();
      if (module == null) {
         return;
      }

      for (setting.Setting setting : module.getSettings()) {
         setting.reset();
      }

      XicensSettingAdapters.refreshFromDelegate(this.getSettings(), module.getSettings());
   }

   public void syncXicensSettingsFromGui() {
      T module = this.delegate();
      if (module == null) {
         return;
      }

      for (moscow.rockstar.systems.setting.Setting setting : this.getSettings()) {
         try {
            setting.load(setting.save());
         } catch (Throwable ignored) {
         }
      }
   }
}
