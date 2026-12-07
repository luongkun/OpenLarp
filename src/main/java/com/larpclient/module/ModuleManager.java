package com.larpclient.module;

import com.larpclient.AirPlace;
import com.larpclient.AuthorizationChangedException;
import com.larpclient.AuthorizationState;
import com.larpclient.AutoFarm;
import com.larpclient.AutoTunnel;
import com.larpclient.ClientLog;
import com.larpclient.CombatState;
import com.larpclient.ConsumeScheduler;
import com.larpclient.CryptoPets;
import com.larpclient.CrystalChams;
import com.larpclient.GuiCategory;
import com.larpclient.InteractionCoordinator;
import com.larpclient.Pets;
import com.larpclient.RealisticWater;
import com.larpclient.RotationArbiter;
import com.larpclient.SnowGround;
import com.larpclient.ViewController;
import com.larpclient.WalkStyle;
import com.larpclient.WavingFoliage;
import com.larpclient.WetGround;
import com.larpclient.WorldChangeDetector;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;

public class ModuleManager {
   private final List<Module> modules = new ArrayList<>();
   private final WorldChangeDetector worldChangeDetector = new WorldChangeDetector();

   public void init() {
      this.registerModules(true);
   }

   public void registerModules(boolean flag) {
      this.register(new Aura());
      this.register(new AntiKnockback());
      this.register(new Backtrack());
      this.register(new Criticals());
      this.register(new AutoTotem());
      this.register(new HoverTotem());
      this.register(new Mace());
      this.register(new LungeSwap());
      this.register(new TotemHit());
      this.register(new ShieldBreaker());
      this.register(new RodSwap());
      this.register(new Reach());
      this.register(new TriggerBot());
      this.register(new AutoClicker());
      this.register(new AutoCrystal());
      this.register(new CrystalOptimizer());
      this.register(new AnchorTap());
      this.register(new AutoAnchor());
      this.register(new AutoCart());
      this.register(new AntiTrap());
      this.register(new AutoWeb());
      this.register(new AutoTrap());
      this.register(new IgnoreEntity());
      this.register(new AimAssist());
      this.register(new WTap());
      this.register(new Fly());
      this.register(new Speed());
      this.register(new GrimSpeed());
      this.register(new TargetStrafe());
      this.register(new Scaffold());
      this.register(new Jesus());
      this.register(new NoFall());
      this.register(new NoSlowdown());
      this.register(new NoJumpDelay());
      this.register(new AutoSprint());
      this.register(new ElytraFly());
      this.register(new EntitySpeed());
      this.register(new BoatFly());
      this.register(new AirStuck());
      this.register(new ElytraMotion());
      this.register(new ElytraHelper());
      this.register(new AutoPearlCatch());
      this.register(new WindChargeHop());
      this.register(new AutoMLG());
      this.register(new Fullbright());
      this.register(new Zoom());
      this.register(new ESP());
      this.register(new XRay());
      this.register(new NoBlockRotation());
      this.register(new RealisticWater());
      this.register(new WavingFoliage());
      this.register(new WetGround());
      this.register(new SnowGround());
      this.register(new Tracers());
      this.register(new Nametags());
      this.register(new NoWeather());
      this.register(new Chams());
      this.register(new HandChams());
      this.register(new CrystalChams());
      this.register(new WalkStyle());
      this.register(new Emotes());
      this.register(new Pets());
      this.register(new CryptoPets());
      this.register(new ItemESP());
      this.register(new TimeChanger());
      this.register(new Animations());
      this.register(new ViewModel());
      this.register(new Removals());
      this.register(new GUIAnimation());
      this.register(new Module3DUI());
      this.register(new WorldMenu());
      this.register(new LineGlyphs());
      this.register(new PearlParticles());
      this.register(new SkyShader());
      this.register(new SwordModels());
      this.register(new StorageESP());
      this.register(new PlayerTrail());
      this.register(new HitFX());
      this.register(new KillFX());
      this.register(new Halloween());
      this.register(new ItemPhysic());
      this.register(new DamageMarkers());
      this.register(new WorldLyrics());
      this.register(new IslandLyrics());
      this.register(new EchoHand());
      this.register(new FlameHands());
      this.register(new HitSounds());
      this.register(new PlayerModel());
      this.register(new SkinChanger());
      this.register(new Capes());
      this.register(new JumpFX());
      this.register(new BlockOverlay());
      this.register(new TargetAura());
      this.register(new SelfVisuals());
      this.register(new WorldColor());
      this.register(new MotionBlur());
      this.register(new AmbientParticles());
      this.register(new AstralWeaponTrails());
      this.register(new CelestialWeather());
      this.register(new TargetHUD());
      this.register(new StaffList());
      this.register(new CustomCrosshair());
      this.register(new ClickPulse());
      this.register(new Freelook());
      this.register(new HUD());
      this.register(new CustomSky());
      this.register(new StretchedRes());
      this.register(new ChinaHat());
      this.register(new Wings());
      this.register(new HeadlessKorblox());
      this.register(new LARP());
      this.register(new NameChanger());
      if (flag) {
         this.get(HUD.class).setEnabled(true);
      }

      this.register(new Performance());
      this.register(new AutoTool());
      this.register(new PrimeChunkFinder());
      this.register(new Freecam());
      this.register(new SmoothCamera());
      this.register(new FakeLag());
      this.register(new AutoArmor());
      this.register(new AutoEat());
      this.register(new ChestStealer());
      this.register(new AutoRespawn());
      this.register(new AutoDisconnect());
      this.register(new InvCleaner());
      this.register(new MCFriend());
      this.register(new AutoGap());
      this.register(new NoBreakDelay());
      this.register(new FastUse());
      this.register(new AutoDrain());
      this.register(new SusChunkFinder());
      this.register(new SpawnerFinder());
      this.register(new BaseFinder());
      this.register(new AutoSell());
      this.register(new HomeMacro());
      this.register(new LightDebug());
      this.register(new MotionScanner());
      this.register(new HolesESP());
      this.register(new AirPlace());
      this.register(new AutoFarm());
      this.register(new AutoTunnel());
      this.register(new FakePay());
      this.register(new FakeSpawner());
      this.register(new SpinBot());
      if (flag) {
         this.get(FakeSpawner.class).load();
      }
   }

   private void register(Module module2) {
      if (GuiCategory.categoryOf(module2) == GuiCategory.COMBAT) {
         module2.offerHoldKeybind();
      }

      this.modules.add(module2);
   }

   public void enforceAuthorization() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (!AuthorizationState.isAuthorized() || false) {
         for (Module module3 : this.modules) {
            module3.suspendForDisconnect();
         }

         ConsumeScheduler.stop();
         ViewController.release();
         RotationArbiter.tick();
         InteractionCoordinator.reset();
         CombatState.reset();
      }

      if (this.worldChangeDetector.hasChanged(client2.player, client2.world, client2.player != null && client2.player.isAlive())) {
         for (Module module4 : this.modules) {
            module4.suspendForDisconnect();
         }

         FakeLag.reset();
         ConsumeScheduler.stop();
         ViewController.release();
         RotationArbiter.tick();
         InteractionCoordinator.reset();
         CombatState.reset();
      }
   }

   public void refresh() {
      this.enforceAuthorization();
      RotationArbiter.tick();
      InteractionCoordinator.cancel();

      for (Module module5 : this.modules) {
         module5.activatePending();
      }

      for (Module.TickPhase tickPhase : Module.TickPhase.values()) {
         for (Module module6 : this.modules) {
            if (module6.isRuntimeActive() && module6.getTickPhase() == tickPhase) {
               try {
                  module6.onTick();
               } catch (AuthorizationChangedException authorizationChangedException) {
                  module6.suspendForDisconnect();
               } catch (RuntimeException e) {
                  ClientLog.error("Module", "Tick failed; disabling " + module6.getName(), e);
                  module6.disable();
               }
            }
         }

         if (tickPhase == Module.TickPhase.INTENT) {
            RotationArbiter.release();
         }
      }
   }

   public List<Module> getModules() {
      return this.modules;
   }

   public List<Module> getModulesInCategory(Category category) {
      ArrayList list = new ArrayList();

      for (Module module7 : this.modules) {
         if (module7.getCategory() == category) {
            list.add(module7);
         }
      }

      return list;
   }

   public List<Module> getEnabledModules() {
      ArrayList list2 = new ArrayList();

      for (Module module8 : this.modules) {
         if (module8.isEnabled()) {
            list2.add(module8);
         }
      }

      return list2;
   }

   public Module getModule(String text) {
      for (Module module9 : this.modules) {
         if (module9.getName().equalsIgnoreCase(text)) {
            return module9;
         }
      }

      return null;
   }

   public <T extends Module> T get(Class<T> classValue) {
      for (Module module10 : this.modules) {
         if (classValue.isInstance(module10)) {
            return (T)module10;
         }
      }

      return null;
   }
}
