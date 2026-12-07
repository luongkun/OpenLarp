package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.Category;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.NoWeather;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Removals;
import java.nio.ByteBuffer;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.Heightmap.Type;

public final class SnowGround extends Module {
   private static SnowGround snowGround;
   public final NumberSetting coverage = this.number("Coverage", "Snow coverage on exposed ground and roofs, percent", 100.0, 0.0, 100.0, 5.0);
   public final NumberSetting depth = this.number("Depth", "Soft drift relief and snow along upper edges, percent", 75.0, 0.0, 100.0, 5.0);
   public final NumberSetting sparkle = this.number("Sparkle", "Small sunlit ice crystals, percent", 30.0, 0.0, 100.0, 5.0);
   public final BooleanSetting snowfall = this.addSetting(new BooleanSetting("Snowfall", "Falling snow even in clear server weather", true));
   public final NumberSetting density = this.number("Density", "Falling snow density, percent", 85.0, 0.0, 100.0, 5.0);
   public final NumberSetting wind = this.number("Wind", "Sideways drift and rolling gusts, percent", 35.0, 0.0, 100.0, 5.0);
   public final NumberSetting radius = this.number("Radius", "Snowfall radius around the camera in blocks", 24.0, 12.0, 40.0, 2.0);
   public final ModeSetting quality = this.addSetting(new ModeSetting("Quality", "Snow detail and bounded flake count", "High", "Low", "Medium", "High"));
   public final BooleanSetting footsteps = this.addSetting(new BooleanSetting("Footsteps", "Clear powder beneath you and leave a soft walking trail", true));
   public final NumberSetting trailTime = this.number("Trail Time", "Seconds before walking trails fill back in", 12.0, 2.0, 30.0, 1.0);
   private final SnowfallTracker snowfallTracker = new SnowfallTracker();
   private Vec3d vec3d = Vec3d.ZERO;
   private final SnowOptions snowOptions = new SnowOptions();
   private Object z;
   private Object lock;
   private int intValue = -1;
   private int intValue2 = -1;

   private NumberSetting number(String text, String text2, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text, text2, d, d2, d3, d4));
   }

   public SnowGround() {
      super("Snow Ground", "Deep powder, wind-shaped snow drifts and dense falling snow", Category.RENDER, -1);
      snowGround = this;
      this.density.visibleWhen(this.snowfall::getValue);
      this.wind.visibleWhen(this.snowfall::getValue);
      this.radius.visibleWhen(this.snowfall::getValue);
      this.trailTime.visibleWhen(this.footsteps::getValue);
      this.footsteps.onChanged(arg -> this.snowfallTracker.clear());
      this.snowfall.onChanged(arg -> this.snowOptions.reset());
      this.quality.onChanged(arg -> {
         this.snowOptions.reset();
         WetReflectionEffect.reloadTerrain();
      });
      this.radius.onChanged(arg -> this.snowOptions.reset());
   }

   public static boolean isActive() {
      return snowGround != null && snowGround.isEnabled() ? snowGround != null && snowGround.isRuntimeActive() : false;
   }

   public static SnowGround getSnowGround() {
      return snowGround;
   }

   public int qualityLevel() {
      return this.quality.is("High") ? 2 : (this.quality.is("Medium") ? 1 : 0);
   }

   public static int flakeBudget(int i) {
      return i >= 2 ? 3200 : (i == 1 ? 1600 : 800);
   }

   public static boolean isVisible() {
      if (snowGround != null && snowGround.isEnabled()) {
         SnowGround snowGround2 = snowGround;
         return snowGround2 != null
            && isActive()
            && snowGround2.intValue != BloomQuality.intValue
            && snowGround2.snowfall.getValue()
            && snowGround2.density.getValue() > 0.0
            && !NoWeather.isActive()
            && !Removals.isHidden("weather");
      } else {
         return false;
      }
   }

   public SnowOptions getSnowOptions() {
      return this.snowOptions;
   }

   public void reset() {
      this.snowOptions.reset();
      this.snowfallTracker.clear();
      this.vec3d = Vec3d.ZERO;
      this.z = this.lock = null;
   }

   public SnowfallTracker getSnowfallTracker() {
      return this.snowfallTracker;
   }

   public void writeUniforms(ByteBuffer buffer, Vec3d vec, double d5, boolean flag) {
      if (this.isEnabled()) {
         this.snowfallTracker
            .writeFlakes(
               buffer,
               vec,
               this.vec3d,
               d5,
               this.trailTime.getValue(),
               flag && isActive() && this.footsteps.getValue() && this.z == mc.world && this.lock == mc.player
            );
      }
   }

   public void reload() {
      this.reset();
      this.intValue = BloomQuality.intValue;
   }

   public static boolean isSnowing() {
      return snowGround != null && snowGround.isEnabled() ? isVisible() && snowGround.snowOptions.getActiveCount() > 0 : false;
   }

   @Override
   public void onEnable() {
      this.reset();
      WetReflectionEffect.logStatus();
      WetReflectionEffect.reloadTerrain();
      ClientLog.info(
         "SnowGround",
         "Enabled powder and snowfall; quality={}, flake cap={}, radius={} blocks, footsteps={}, trail={} seconds",
         this.quality.getValue(),
         flakeBudget(this.qualityLevel()),
         this.radius.getValue(),
         this.footsteps.getValue(),
         this.trailTime.getValue()
      );
      WetReflectionEffect.announceSnow(this.qualityLevel());
      boolean flag2 = NoWeather.isActive();
      if (this.snowfall.getValue() && (flag2 || Removals.isHidden("weather"))) {
         ClientLog.info("SnowGround", "Snowfall hidden while {} removes weather; powder and footsteps still draw", flag2 ? "NoWeather" : "Removals");
      }
   }

   @Override
   public void onDisable() {
      this.reset();
      WetReflectionEffect.reloadTerrain();
      WetReflectionEffect.releaseIfIdle();
   }

   @Override
   public String getStatus() {
      return this.isRuntimeActive() && WetReflectionEffect.isTerrainPatched() ? "Material fallback" : "";
   }

   @Override
   public void onTick() {
      if (this.intValue2 != BloomQuality.intValue) {
         this.reset();
         this.intValue2 = BloomQuality.intValue;
      }

      if (!this.isInGame()) {
         this.reset();
      } else {
         if (this.z != mc.world || this.lock != mc.player) {
            this.reset();
            this.z = mc.world;
            this.lock = mc.player;
         }

         if (!mc.isPaused()) {
            Vec3d vec2 = new Vec3d(mc.player.getX(), mc.player.getBoundingBox().minY, mc.player.getZ());
            this.vec3d = vec2;
            if (!this.footsteps.getValue()) {
               this.snowfallTracker.clear();
            } else {
               this.snowfallTracker
                  .track(
                     vec2,
                     mc.player.isOnGround()
                        && !mc.player.hasVehicle()
                        && !mc.player.isSpectator()
                        && !mc.player.isTouchingWater()
                        && !mc.player.getAbilities().flying,
                     RenderClock.tickSeconds(),
                     this.trailTime.getValue()
                  );
            }

            if (!isVisible()) {
               this.snowOptions.reset();
            } else {
               this.snowOptions
                  .simulate(
                     mc.gameRenderer.getCamera().getCameraPos(),
                     new SnowOptions.Snapshot(
                        this.radius.getValue(), this.density.getValue() / 100.0, this.wind.getValue() / 100.0, flakeBudget(this.qualityLevel())
                     ),
                     (arg2, arg3) -> {
                        if (!mc.world.isChunkLoaded(arg2 >> 4, arg3 >> 4)) {
                           return SnowOptions.Roof.UNAVAILABLE;
                        } else {
                           int i2 = mc.world.getTopY(Type.MOTION_BLOCKING, arg2, arg3) - 1;
                           BlockPos pos2 = new BlockPos(arg2, i2, arg3);
                           BlockState state2 = mc.world.getBlockState(pos2);
                           VoxelShape voxelShape = state2.getCollisionShape(mc.world, pos2);
                           double d6 = i2 + (!voxelShape.isEmpty() && state2.getFluidState().isEmpty() ? voxelShape.getMax(Axis.Y) : 1.0);
                           int i3 = mc.world.getLightLevel(pos2.up());
                           return new SnowOptions.Roof(d6, i3 / 15.0);
                        }
                     }
                  );
            }
         }
      }
   }

   public void tick(float f, CameraRenderState cameraRenderState) {
      if (this.isEnabled()) {
         if (isActive() && this.z == mc.world && this.lock == mc.player) {
            this.vec3d = mc.player.getCameraPosVec(f).subtract(0.0, mc.player.getStandingEyeHeight(), 0.0);
            if (!isVisible()) {
               this.snowOptions.reset();
            } else {
               this.snowOptions.tick(cameraRenderState.pos, f);
            }
         } else {
            this.reset();
         }
      }
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer) {
      if (this.isEnabled() && isActive() && isVisible() && this.z == mc.world && this.lock == mc.player) {
         this.snowOptions.render(effectGeometryRenderer);
      }
   }
}
