package core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import module.AimAssistModule;
import module.AntiBotModule;
import module.ArrayListModule;
import module.AspectRatioModule;
import module.AuraModule;
import module.AuctionHelperModule;
import module.AutoAcceptModule;
import module.AutoHealthPotModule;
import module.AutoLeaveModule;
import module.AutoRespawnModule;
import module.AutoSwapModule;
import module.AutoToolModule;
import module.AutoTotemModule;
import module.AutoWardenLootModule;
import module.AnhookModule;
import module.PopagoritModule;
import module.BlinkModule;
import module.BlockESPModule;
import module.BlockOutlineModule;
import module.CamTweaksModule;
import module.ChatTweaksModule;
import module.ChestStealerModule;
import module.CleanHudModule;
import module.ClickGuiModule;
import module.CustomFogModule;
import module.CustomThemeModule;
import module.CustomTimeModule;
import module.ElytraSwapModule;
import module.FakeLagModule;
import module.FastUseModule;
import module.FpsBoostModule;
import module.FreeCamModule;
import module.FullBrightModule;
import module.HandTweaksModule;
import module.HitParticlesModule;
import module.HitboxModule;
import module.HitboxTweaksModule;
import module.HudModule;
import module.InvMoveModule;
import module.ItemESPModule;
import module.ItemRadiusModule;
import module.ItemScrollerModule;
import module.JumpParticlesModule;
import module.JumpResetModule;
import module.LanguageModule;
import module.KeyPearlModule;
import module.LagRangeModule;
import module.MaceSwapModule;
import module.Module;
import module.NoArmorStandModule;
import module.NoJumpDelayModule;
import module.NoOverlayModule;
import module.NoServerRotateModule;
import module.ParticlesModule;
import module.PearlParticlesModule;
import module.PearlTracerModule;
import module.PlayerChamsModule;
import module.PlayerESPModule;
import module.PlayerOutlinesModule;
import module.PlayerScalerModule;
import module.ShieldBreakerModule;
import module.ShiftTapModule;
import module.ShowInvisibleModule;
import module.SoundsModule;
import module.SprintModule;
import module.ServerHelperModule;
import module.SwingAnimationModule;
import module.TabTweaksModule;
import module.TargetESPModule;
import module.TargetHudModule;
import module.TracersModule;
import module.TrailsModule;
import module.TrajectoriesModule;
import module.TranslatorModule;
import module.TriggerBotModule;
import module.ViewModelModule;
import module.WaypointsModule;
import module.WindChargeModule;
import module.WorldTintModule;
import module.ZoomModule;

public class ModuleRegistry {
   private static final Map<Integer, Supplier<Module>> registry = new LinkedHashMap<Integer, Supplier<Module>>();

   private static void register(int i, Supplier<Module> supplier) {
      registry.put(i, supplier);
   }

   public static Module createModule(int i) {
      Supplier supplier = registry.get(i);
      return supplier != null ? (Module)supplier.get() : null;
   }

   public static List<Module> createAllModules() {
      ArrayList arraylist = new ArrayList();

      for (Supplier supplier : registry.values()) {
         try {
            arraylist.add((Module)supplier.get());
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }

      return arraylist;
   }

   public static Set<Integer> parseModuleIds(String s) {
      HashSet hashset = new HashSet();
      if (s != null && !s.isEmpty()) {
         String[] astring = s.split(",");

         for (String s1 : astring) {
            try {
               int i = Integer.parseInt(s1.trim());
               if (registry.containsKey(i)) {
                  hashset.add(i);
               }
            } catch (NumberFormatException numberformatexception) {
            }
         }

         return hashset;
      } else {
         return hashset;
      }
   }

   public static List<Module> createModules(Set<Integer> set) {
      ArrayList arraylist = new ArrayList();

      for (Integer integer : set) {
         Module module = createModule(integer);
         if (module != null) {
            arraylist.add(module);
         }
      }

      return arraylist;
   }

   static {
      register(11, AimAssistModule::new);
      register(12, TriggerBotModule::new);
      register(13, AuraModule::new);
      register(14, HitboxModule::new);
      register(16, ShieldBreakerModule::new);
      register(17, AutoTotemModule::new);
      register(18, MaceSwapModule::new);
      register(19, AntiBotModule::new);
      register(21, InvMoveModule::new);
      register(22, ElytraSwapModule::new);
      register(24, KeyPearlModule::new);
      register(25, FreeCamModule::new);
      register(26, NoJumpDelayModule::new);
      register(27, JumpResetModule::new);
      register(28, SprintModule::new);
      register(29, WindChargeModule::new);
      register(35, FakeLagModule::new);
      register(36, LagRangeModule::new);
      register(37, BlinkModule::new);
      register(41, FastUseModule::new);
      register(42, AutoHealthPotModule::new);
      register(44, AutoRespawnModule::new);
      register(45, NoArmorStandModule::new);
      register(46, AutoToolModule::new);
      register(47, AutoSwapModule::new);
      register(49, AutoLeaveModule::new);
      register(83, ItemScrollerModule::new);
      register(85, ShiftTapModule::new);
      register(95, AutoAcceptModule::new);
      register(97, NoServerRotateModule::new);
      register(98, ChestStealerModule::new);
      register(99, AuctionHelperModule::new);
      register(100, AutoWardenLootModule::new);
      register(101, ServerHelperModule::new);
   }
}
