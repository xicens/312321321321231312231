package moscow.rockstar.systems.modules;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import moscow.rockstar.Rockstar;
import moscow.rockstar.systems.event.EventListener;
import moscow.rockstar.systems.event.impl.player.ClientPlayerTickEvent;
import moscow.rockstar.systems.event.impl.render.HudRenderEvent;
import moscow.rockstar.systems.event.impl.window.KeyPressEvent;
import moscow.rockstar.systems.event.impl.window.MouseEvent;
import moscow.rockstar.systems.modules.exception.UnknownModuleException;
import moscow.rockstar.systems.modules.impl.BaseModule;
import moscow.rockstar.systems.modules.modules.combat.AimBot;
import moscow.rockstar.systems.modules.modules.combat.AntiBot;
import moscow.rockstar.systems.modules.modules.combat.Aura;
import moscow.rockstar.systems.modules.modules.combat.AutoArmor;
import moscow.rockstar.systems.modules.modules.combat.AutoExplosion;
import moscow.rockstar.systems.modules.modules.combat.AutoGapple;
import moscow.rockstar.systems.modules.modules.combat.AutoPotion;
import moscow.rockstar.systems.modules.modules.combat.AutoSoup;
import moscow.rockstar.systems.modules.modules.combat.AutoTotem;
import moscow.rockstar.systems.modules.modules.combat.BackTrack;
import moscow.rockstar.systems.modules.modules.combat.Criticals;
import moscow.rockstar.systems.modules.modules.combat.ElytraTarget;
import moscow.rockstar.systems.modules.modules.combat.Hitboxes;
import moscow.rockstar.systems.modules.modules.combat.TriggerBot;
import moscow.rockstar.systems.modules.modules.combat.Velocity;
import moscow.rockstar.systems.modules.modules.movement.AutoSprint;
import moscow.rockstar.systems.modules.modules.movement.ElytraStrafe;
import moscow.rockstar.systems.modules.modules.movement.Flight;
import moscow.rockstar.systems.modules.modules.movement.NoSlow;
import moscow.rockstar.systems.modules.modules.movement.NoWeb;
import moscow.rockstar.systems.modules.modules.movement.Speed;
import moscow.rockstar.systems.modules.modules.movement.Spider;
import moscow.rockstar.systems.modules.modules.movement.Timer;
import moscow.rockstar.systems.modules.modules.movement.WindHop;
import moscow.rockstar.systems.modules.modules.other.Assist;
import moscow.rockstar.systems.modules.modules.other.Auction;
import moscow.rockstar.systems.modules.modules.other.AutoAccept;
import moscow.rockstar.systems.modules.modules.other.AutoAuth;
import moscow.rockstar.systems.modules.modules.other.AutoDuels;
import moscow.rockstar.systems.modules.modules.other.AutoJoin;
import moscow.rockstar.systems.modules.modules.other.AutoResell;
import moscow.rockstar.systems.modules.modules.other.CounterMine;
import moscow.rockstar.systems.modules.modules.other.DeathCords;
import moscow.rockstar.systems.modules.modules.other.EffectRemover;
import moscow.rockstar.systems.modules.modules.other.FastItemUse;
import moscow.rockstar.systems.modules.modules.other.InventoryCleaner;
import moscow.rockstar.systems.modules.modules.other.ItemPickup;
import moscow.rockstar.systems.modules.modules.other.NameProtect;
import moscow.rockstar.systems.modules.modules.other.Panic;
import moscow.rockstar.systems.modules.modules.other.RussianRoulette;
import moscow.rockstar.systems.modules.modules.other.Sounds;
import moscow.rockstar.systems.modules.modules.other.TestModule;
import moscow.rockstar.systems.modules.modules.player.AutoBrew;
import moscow.rockstar.systems.modules.modules.player.AutoEat;
import moscow.rockstar.systems.modules.modules.player.AutoFarm;
import moscow.rockstar.systems.modules.modules.player.AutoInvisible;
import moscow.rockstar.systems.modules.modules.player.AutoLeave;
import moscow.rockstar.systems.modules.modules.player.AutoSwap;
import moscow.rockstar.systems.modules.modules.player.Blink;
import moscow.rockstar.systems.modules.modules.player.CreeperFarm;
import moscow.rockstar.systems.modules.modules.player.ElytraUtils;
import moscow.rockstar.systems.modules.modules.player.FreeCam;
import moscow.rockstar.systems.modules.modules.player.GuiMove;
import moscow.rockstar.systems.modules.modules.player.InvUtils;
import moscow.rockstar.systems.modules.modules.player.MiddleClick;
import moscow.rockstar.systems.modules.modules.player.MineHelper;
import moscow.rockstar.systems.modules.modules.player.NoDelay;
import moscow.rockstar.systems.modules.modules.player.NoFall;
import moscow.rockstar.systems.modules.modules.player.NoInteract;
import moscow.rockstar.systems.modules.modules.player.NoPush;
import moscow.rockstar.systems.modules.modules.player.NoRotate;
import moscow.rockstar.systems.modules.modules.player.Nuker;
import moscow.rockstar.systems.modules.modules.player.PlayerUtils;
import moscow.rockstar.systems.modules.modules.player.Scaffold;
import moscow.rockstar.systems.modules.modules.player.Stealer;
import moscow.rockstar.systems.modules.modules.player.TargetPearl;
import moscow.rockstar.systems.modules.modules.visuals.Ambience;
import moscow.rockstar.systems.modules.modules.visuals.AntiInvisible;
import moscow.rockstar.systems.modules.modules.visuals.Arrows;
import moscow.rockstar.systems.modules.modules.visuals.CustomFog;
import moscow.rockstar.systems.modules.modules.visuals.FriendMarkers;
import moscow.rockstar.systems.modules.modules.visuals.Interface;
import moscow.rockstar.systems.modules.modules.visuals.KillEffects;
import moscow.rockstar.systems.modules.modules.visuals.MenuModule;
import moscow.rockstar.systems.modules.modules.visuals.Nametags;
import moscow.rockstar.systems.modules.modules.visuals.ObjectInfo;
import moscow.rockstar.systems.modules.modules.visuals.Prediction;
import moscow.rockstar.systems.modules.modules.visuals.Removals;
import moscow.rockstar.systems.modules.modules.visuals.SoundESP;
import moscow.rockstar.systems.modules.modules.visuals.StorageESP;
import moscow.rockstar.systems.modules.modules.visuals.SwingAnimation;
import moscow.rockstar.systems.modules.modules.visuals.TNTTimer;
import moscow.rockstar.systems.modules.modules.visuals.TargetESP;
import moscow.rockstar.systems.modules.modules.visuals.TrapESP;
import moscow.rockstar.systems.modules.modules.visuals.ViewModel;
import moscow.rockstar.systems.modules.modules.visuals.Waypoints;
import moscow.rockstar.systems.modules.modules.visuals.World;
import moscow.rockstar.systems.modules.modules.visuals.XRay;
import moscow.rockstar.systems.modules.modules.xicens.*;
import net.minecraft.client.MinecraftClient;
import ru.kotopushka.compiler.sdk.annotations.CompileBytecode;

public class ModuleManager {
   private final List<Module> modules = new ArrayList<>();
   private final List<Module> compatibilityModules = new ArrayList<>();
   private final EventListener<ClientPlayerTickEvent> tickListener;
   private final EventListener<HudRenderEvent> moduleWidgetRenderer;
   private final EventListener<KeyPressEvent> onKeyPress = event -> {
      if (MinecraftClient.getInstance().currentScreen == null) {
         for (Module module : this.getModules()) {
            if (module.getKey() == event.getKey() && module.getKey() != -1 && event.getAction() == 1) {
               module.toggle();
            }
         }
      }
   };
   private final EventListener<MouseEvent> onMouseButtonPress = event -> {
      if (MinecraftClient.getInstance().currentScreen == null) {
         for (Module module : this.getModules()) {
            if (module.getKey() == event.getButton() && module.getKey() != -1 && event.getAction() == 1) {
               module.toggle();
            }
         }
      }
   };

   public ModuleManager(EventListener<ClientPlayerTickEvent> tickListener, EventListener<HudRenderEvent> moduleWidgetRenderer) {
      this.tickListener = tickListener;
      this.moduleWidgetRenderer = moduleWidgetRenderer;
      Rockstar.getInstance().getEventManager().subscribe(this);
   }

   @CompileBytecode
   public void registerModules() {
      this.register(new MenuModule());
      this.register(new Nametags());
      this.register(new Removals());
      this.register(new Ambience());
      this.register(new SwingAnimation());
      this.register(new SoundESP());
      this.register(new FriendMarkers());
      this.register(new Arrows());
      this.register(new TNTTimer());
      this.register(new ViewModel());
      this.register(new TrapESP());
      this.register(new Blink());
      this.register(new Interface());
      this.register(new TargetESP());
      this.register(new StorageESP());
      this.register(new XRay());
      this.register(new AntiInvisible());
      this.register(new CustomFog());
      this.register(new World());
      this.register(new KillEffects());
      this.register(new Prediction());
      this.register(new ObjectInfo());
      this.register(new Waypoints());
      this.register(new EffectRemover());
      this.register(new NameProtect());
      this.register(new Panic());
      this.register(new DeathCords());
      this.register(new Sounds());
      this.registerCompatibilityModules();
      this.registerXicensModules();
   }

   private void registerCompatibilityModules() {
      this.registerCompatibility(new Aura());
      this.registerCompatibility(new AutoTotem());
      this.registerCompatibility(new TriggerBot());
      this.registerCompatibility(new AutoGapple());
      this.registerCompatibility(new AimBot());
      this.registerCompatibility(new AutoPotion());
      this.registerCompatibility(new AntiBot());
      this.registerCompatibility(new Velocity());
      this.registerCompatibility(new AutoArmor());
      this.registerCompatibility(new AutoExplosion());
      this.registerCompatibility(new BackTrack());
      this.registerCompatibility(new Hitboxes());
      this.registerCompatibility(new ElytraTarget());
      this.registerCompatibility(new Criticals());
      this.registerCompatibility(new AutoSoup());
      this.registerCompatibility(new AutoSprint());
      this.registerCompatibility(new NoWeb());
      this.registerCompatibility(new Flight());
      this.registerCompatibility(new Speed());
      this.registerCompatibility(new Timer());
      this.registerCompatibility(new NoSlow());
      this.registerCompatibility(new Spider());
      this.registerCompatibility(new ElytraStrafe());
      this.registerCompatibility(new InventoryCleaner());
      this.registerCompatibility(new AutoInvisible());
      this.registerCompatibility(new MineHelper());
      this.registerCompatibility(new TargetPearl());
      this.registerCompatibility(new Stealer());
      this.registerCompatibility(new MiddleClick());
      this.registerCompatibility(new AutoBrew());
      this.registerCompatibility(new AutoFarm());
      this.registerCompatibility(new InvUtils());
      this.registerCompatibility(new AutoEat());
      this.registerCompatibility(new FreeCam());
      this.registerCompatibility(new NoDelay());
      this.registerCompatibility(new PlayerUtils());
      this.registerCompatibility(new NoPush());
      this.registerCompatibility(new ItemPickup());
      this.registerCompatibility(new Scaffold());
      this.registerCompatibility(new CreeperFarm());
      this.registerCompatibility(new Nuker());
      this.registerCompatibility(new NoRotate());
      this.registerCompatibility(new NoInteract());
      this.registerCompatibility(new NoFall());
      this.registerCompatibility(new ElytraUtils());
      this.registerCompatibility(new CounterMine());
      this.registerCompatibility(new FastItemUse());
      this.registerCompatibility(new AutoResell());
      this.registerCompatibility(new Auction());
      this.registerCompatibility(new AutoAccept());
      this.registerCompatibility(new AutoLeave());
      this.registerCompatibility(new AutoSwap());
      this.registerCompatibility(new RussianRoulette());
      this.registerCompatibility(new AutoDuels());
      this.registerCompatibility(new AutoAuth());
      this.registerCompatibility(new AutoJoin());
      this.registerCompatibility(new GuiMove());
      this.registerCompatibility(new Assist());
      this.registerCompatibility(new TestModule());
   }

   private void registerXicensModules() {
      this.register(new XicensAimAssist());
      this.register(new XicensTriggerBot());
      this.register(new XicensHitbox());
      this.register(new XicensShieldBreaker());
      this.register(new XicensAutoTotem());
      this.register(new XicensMaceHelper());
      this.register(new XicensAntiBot());
      this.register(new XicensShiftTap());
      this.register(new XicensAutoSwap());
      this.register(new XicensInvMove());
      this.register(new XicensElytraSwap());
      this.register(new XicensClickPearl());
      this.register(new XicensFreeCam());
      this.register(new XicensNoJumpDelay());
      this.register(new XicensJumpReset());
      this.register(new XicensSprint());
      this.register(new XicensWindCharge());
      this.register(new WindHop());
      this.register(new XicensFakeLag());
      this.register(new XicensLagRange());
      this.register(new XicensBlink());
      this.register(new XicensFastUse());
      this.register(new XicensAutoHealthPot());
      this.register(new XicensAutoRespawn());
      this.register(new XicensNoArmorStand());
      this.register(new XicensAutoTool());
      this.register(new XicensAutoLeave());
      this.register(new XicensItemScroller());
      this.register(new XicensAutoAccept());
      this.register(new XicensNoServerRotate());
      this.register(new XicensChestStealer());
      this.register(new XicensAuctionHelper());
      this.register(new XicensAutoWardenLoot());
      this.register(new XicensServerHelper());
   }

   @CompileBytecode
   public void enableModules() {
      for (Module module : this.modules) {
         if (module.getInfo().enabledByDefault()) {
            module.enable();
         }
      }
   }

   public void register(BaseModule module) {
      this.modules.add(module);
   }

   private void registerCompatibility(BaseModule module) {
      this.compatibilityModules.add(module);
   }

   public <T extends Module> T getModule(String name) {
      return (T)this.modules
         .stream()
         .filter(module -> module.getName().replace(" ", "").equalsIgnoreCase(name) || module.getName().equalsIgnoreCase(name))
         .findFirst()
         .orElseThrow(() -> new UnknownModuleException(name));
   }

   public <T extends Module> T getModule(Class<T> clazz) {
      return (T)this.modules
         .stream()
         .filter(module -> module.getClass().equals(clazz))
         .findFirst()
         .orElseGet(() -> this.compatibilityModules
            .stream()
            .filter(module -> module.getClass().equals(clazz))
            .findFirst()
            .orElseThrow(() -> new UnknownModuleException(clazz.getSimpleName())));
   }

   @Generated
   public List<Module> getModules() {
      return this.modules;
   }

   @Generated
   public EventListener<ClientPlayerTickEvent> getTickListener() {
      return this.tickListener;
   }

   @Generated
   public EventListener<HudRenderEvent> getModuleWidgetRenderer() {
      return this.moduleWidgetRenderer;
   }

   @Generated
   public EventListener<KeyPressEvent> getOnKeyPress() {
      return this.onKeyPress;
   }

   @Generated
   public EventListener<MouseEvent> getOnMouseButtonPress() {
      return this.onMouseButtonPress;
   }
}
