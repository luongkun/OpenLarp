package com.larpclient.module;

import com.larpclient.BloomQuality;
import com.larpclient.ClientLog;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.RenderClock;
import com.larpclient.RenderQuality;
import com.larpclient.WeaponTrailMesher;
import com.larpclient.WeaponTrailRenderer;
import com.larpclient.WorldEffect;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public final class AstralWeaponTrails extends Module implements WorldEffect {
   private static AstralWeaponTrails astralWeaponTrails;
   private final ModeSetting style = this.addSetting(new ModeSetting("Style", "Energy ribbon appearance", "Astral", "Astral", "Prismatic", "Void"));
   private final NumberSetting trailDuration = this.addSetting(new NumberSetting("Trail Duration", "Seconds of recent blade motion", 0.28, 0.1, 0.7, 0.02));
   private final NumberSetting width = this.addSetting(new NumberSetting("Width", "Ribbon span along the actual blade", 0.65, 0.15, 1.0, 0.05));
   private final NumberSetting intensity = this.addSetting(new NumberSetting("Intensity", "Body and leading edge brightness", 1.0, 0.2, 2.0, 0.1));
   private final BooleanSetting themeColors = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme palette", true));
   private final ColorSetting primaryColor = this.addSetting(new ColorSetting("Primary Color", "Leading energy color", -8790017));
   private final ColorSetting secondaryColor = this.addSetting(new ColorSetting("Secondary Color", "Fading wake color", -9142785));
   private final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Soft emissive halo on the native hand ribbon", true));
   private final BooleanSetting sparks = this.addSetting(new BooleanSetting("Sparks", "Small streaks separating from the swing", true));
   private final BooleanSetting z = this.addSetting(new BooleanSetting("First Person", "Show trails on the local rendered weapon", true));
   private final BooleanSetting motionSmoothing = this.addSetting(new BooleanSetting("Motion Smoothing", "Curve between captured blade poses", true));
   private Object lock;
   private Object x;
   private Vec3d vec3d;
   private int intValue = -1;
   private int intValue2 = -1;
   private boolean flag;

   public AstralWeaponTrails() {
      super("Astral Weapon Trails", "Luminous ribbons following the rendered sword or knife", Category.VISUALS, -1);
      astralWeaponTrails = this;
      this.primaryColor.visibleWhen(() -> !this.themeColors.getValue());
      this.secondaryColor.visibleWhen(() -> !this.themeColors.getValue());
      this.style.onChanged(arg -> {
         WeaponTrailRenderer.reset();
         ClientLog.debug("WeaponTrails", "Style changed to {}; history reset", arg);
      });
      this.z.onChanged(arg -> WeaponTrailRenderer.reset());
   }

   public static AstralWeaponTrails getAstralWeaponTrails() {
      return astralWeaponTrails;
   }

   public List<Setting<?>> styleSettings() {
      return List.of(this.style, this.trailDuration, this.width, this.intensity);
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.themeColors, this.primaryColor, this.secondaryColor, this.bloom);
   }

   public List<Setting<?>> motionSettings() {
      return List.of(this.sparks, this.z, this.motionSmoothing);
   }

   public int sampleBudget() {
      return Math.max(16, RenderQuality.scaleBudget(64));
   }

   public WeaponTrailMesher.Style getStyle() {
      return new WeaponTrailMesher.Style(
         this.style.getValue(),
         this.trailDuration.getValue(),
         this.width.getValue(),
         this.intensity.getValue(),
         this.themeColors.getValue() ? GuiTheme.intValue : this.primaryColor.getValue(),
         this.themeColors.getValue() ? GuiTheme.intValue2 : this.secondaryColor.getValue(),
         this.bloom.getValue() && RenderQuality.level != BloomQuality.Level.Off,
         this.sparks.getValue(),
         this.motionSmoothing.getValue(),
         RenderQuality.isMediumOrHigher() ? 3 : 2
      );
   }

   public boolean isTrailItem(ItemStack stack) {
      if (!this.isEnabled()) {
         return false;
      } else {
         MinecraftClient client2 = getMc();
         return this.isRuntimeActive()
            && this.z.getValue()
            && SwordModels.isSword(stack)
            && client2.player != null
            && client2.world != null
            && client2.player.isAlive()
            && !client2.player.isUsingSpyglass()
            && client2.options.getPerspective().isFirstPerson();
      }
   }

   @Override
   public String effectName() {
      return "WeaponTrails";
   }

   @Override
   public void onEnable() {
      this.clear();
      ClientLog.info(
         "WeaponTrails", "Enabled {}; native sword layer and articulated knife blade capture, two hands, at most 128 retained samples", this.style.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.clear();
   }

   @Override
   public void tick(MinecraftClient client3) {
      if (this.isEnabled() && !Halloween.isReady()) {
         if (!this.isRuntimeActive()) {
            this.clear();
         } else {
            boolean flag2 = client3.options.getPerspective().isFirstPerson();
            if (this.lock != client3.world || this.x != client3.player || this.flag != flag2 || this.intValue != BloomQuality.intValue) {
               this.clear();
               this.lock = client3.world;
               this.x = client3.player;
               this.flag = flag2;
               this.intValue = BloomQuality.intValue;
            }

            if (client3.player != null && client3.world != null && client3.player.isAlive() && flag2) {
               Vec3d vec = client3.player.getEntityPos();
               if (this.vec3d != null && this.vec3d.squaredDistanceTo(vec) > 64.0) {
                  WeaponTrailRenderer.reset();
                  ClientLog.debug("WeaponTrails", "Cleared blade history after player relocation");
               }

               this.vec3d = vec;
               int i = client3.player.getInventory().getSelectedSlot();
               if (this.intValue2 != i) {
                  WeaponTrailRenderer.clearHand(Hand.MAIN_HAND);
               }

               this.intValue2 = i;
               if (!SwordModels.isSword(client3.player.getMainHandStack())) {
                  WeaponTrailRenderer.clearHand(Hand.MAIN_HAND);
               }

               if (!SwordModels.isSword(client3.player.getOffHandStack())) {
                  WeaponTrailRenderer.clearHand(Hand.OFF_HAND);
               }

               WeaponTrailRenderer.prune(RenderClock.tickSeconds(), this.trailDuration.getValue());
            } else {
               WeaponTrailRenderer.reset();
            }
         }
      }
   }

   @Override
   public void prepare(float f, CameraRenderState cameraRenderState) {
      if (this.isEnabled()) {
      }
   }

   @Override
   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag3) {
      if (this.isEnabled()) {
      }
   }

   @Override
   public boolean glowing() {
      return this.isEnabled() ? false : false;
   }

   @Override
   public void clear() {
      WeaponTrailRenderer.reset();
      this.lock = this.x = null;
      this.vec3d = null;
      this.intValue2 = -1;
   }
}
