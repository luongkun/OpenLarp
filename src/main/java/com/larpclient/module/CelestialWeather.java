package com.larpclient.module;

import com.larpclient.CelestialEffectEngine;
import com.larpclient.ClientLog;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.RenderCamera;
import com.larpclient.RenderQuality;
import com.larpclient.WorldEffect;
import com.larpclient.WorldRaycast;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.dimension.DimensionType.Skybox;

public final class CelestialWeather extends Module implements WorldEffect {
   private static CelestialWeather celestialWeather;
   public final ModeSetting style = this.addSetting(
      new ModeSetting("Style", "Local celestial atmosphere", "Meteor Shower", "Meteor Shower", "Stardust", "Astral Rain")
   );
   public final NumberSetting density = this.number("Density", "Emission strength within the weather budget", 1.0, 0.1, 4.0, 0.1);
   public final NumberSetting z = this.number("Speed", "Flight and floating motion", 1.0, 0.0, 3.0, 0.1);
   public final NumberSetting size = this.number("Size", "Meteor cores, dust and droplet width", 1.0, 0.4, 2.5, 0.1);
   public final BooleanSetting themeColors = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme palette", true));
   public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Celestial cores and dust", -2561281));
   public final ColorSetting secondaryColor = this.addSetting(new ColorSetting("Secondary Color", "Celestial tails and contact glow", -6059009));
   public final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Use shared world glow", true));
   public final NumberSetting radius = this.number("Radius", "World-space emission region in blocks", 28.0, 8.0, 48.0, 1.0);
   public final NumberSetting windStrength = this.number("Wind Strength", "Coherent horizontal drift", 0.8, 0.0, 6.0, 0.1);
   public final BooleanSetting surfaceImpacts = this.addSetting(
      new BooleanSetting("Surface Impacts", "Selected nearby flights contact actual block surfaces", true)
   );
   public final NumberSetting renderDistance = this.number("Render Distance", "Fade celestial weather beyond this distance", 80.0, 24.0, 128.0, 4.0);
   public final ModeSetting dimensionFilter = this.addSetting(
      new ModeSetting("Dimension Filter", "Choose where local weather appears", "Overworld", "Overworld", "All")
   );
   public final ModeSetting indoors = this.addSetting(new ModeSetting("Indoors", "Fade weather when the camera is sheltered", "Fade", "Fade", "Allow"));
   private final CelestialEffectEngine celestialEffectEngine = new CelestialEffectEngine();
   private Object lock;
   private Object lock2;
   private Vec3d vec3d;
   private int intValue;
   private boolean flag;
   private boolean x;

   public CelestialWeather() {
      super("Celestial Weather", "Meteor showers, floating stardust and luminous rain", Category.VISUALS, -1);
      celestialWeather = this;
      this.color.visibleWhen(() -> !this.themeColors.getValue());
      this.secondaryColor.visibleWhen(() -> !this.themeColors.getValue());
      this.surfaceImpacts.visibleWhen(() -> !this.style.is("Stardust"));
      this.style.onChanged(arg -> this.clear());
      this.dimensionFilter.onChanged(arg -> this.clear());
   }

   private NumberSetting number(String text, String text2, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text, text2, d, d2, d3, d4));
   }

   public List<Setting<?>> styleSettings() {
      return List.of(this.style, this.density, this.z, this.size);
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.themeColors, this.color, this.secondaryColor, this.bloom);
   }

   public List<Setting<?>> motionSettings() {
      return List.of(this.radius, this.windStrength, this.surfaceImpacts, this.renderDistance, this.dimensionFilter, this.indoors);
   }

   public static CelestialWeather getCelestialWeather() {
      return celestialWeather;
   }

   public CelestialEffectEngine getCelestialEffectEngine() {
      return this.celestialEffectEngine;
   }

   public CelestialEffectEngine.Snapshot snapshot() {
      CelestialEffectEngine.Style style2 = this.style.is("Stardust")
         ? CelestialEffectEngine.Style.STARDUST
         : (this.style.is("Astral Rain") ? CelestialEffectEngine.Style.ASTRAL_RAIN : CelestialEffectEngine.Style.METEOR_SHOWER);
      return new CelestialEffectEngine.Snapshot(
         style2,
         this.density.getValue(),
         this.radius.getValue(),
         this.z.getValue(),
         this.size.getValue(),
         this.windStrength.getValue(),
         this.renderDistance.getValue(),
         this.themeColors.getValue() ? GuiTheme.intValue : this.color.getValue(),
         this.themeColors.getValue() ? GuiTheme.intValue2 : this.secondaryColor.getValue(),
         this.bloom.getValue(),
         this.surfaceImpacts.getValue(),
         RenderQuality.scaleBudget(256)
      );
   }

   @Override
   public String effectName() {
      return "Celestial Weather";
   }

   @Override
   public void tick(MinecraftClient client2) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && client2.world != null && client2.player != null && client2.player.isAlive()) {
            this.x = client2.isPaused();
            if (!this.x) {
               Vec3d vec = client2.gameRenderer.getCamera().getCameraPos();
               if (this.lock != client2.world || this.lock2 != client2.player || this.vec3d != null && this.vec3d.squaredDistanceTo(vec) > 4096.0) {
                  this.clear();
                  this.lock = client2.world;
                  this.lock2 = client2.player;
                  ClientLog.debug(
                     this.effectName(),
                     "World field initialized; style={}; max flights={}; max sprites={}; max terrain queries/tick={}",
                     this.style.getValue(),
                     256,
                     1024,
                     4
                  );
               }

               this.vec3d = vec;
               if (this.dimensionFilter.is("Overworld") && client2.world.getDimension().skybox() != Skybox.OVERWORLD) {
                  this.celestialEffectEngine.clear();
               } else {
                  if (this.intValue++ % 5 == 0) {
                     BlockPos pos2 = BlockPos.ofFloored(vec);
                     int i = !this.indoors.is("Allow") && (!client2.world.isChunkLoaded(pos2) || !client2.world.isSkyVisible(pos2)) ? 0 : 1;
                     if (i != (this.flag ? 1 : 0)) {
                        ClientLog.debug(this.effectName(), "Exposure changed: {}; doorway fade active", i != 0 ? "outdoors" : "sheltered");
                     }

                     this.flag = i != 0;
                  }

                  this.celestialEffectEngine.update(vec, this.snapshot(), this.flag, (arg3, arg2) -> WorldRaycast.cast(client2.world, arg3, arg2));
               }
            }
         } else {
            this.clear();
         }
      }
   }

   @Override
   public void prepare(float f, CameraRenderState cameraRenderState) {
      if (this.isEnabled()) {
         if (!this.isRuntimeActive()) {
            this.celestialEffectEngine.clear();
         } else {
            this.celestialEffectEngine.tick(cameraRenderState.pos, this.x ? 1.0F : f, RenderCamera.getY());
         }
      }
   }

   @Override
   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag2) {
      if (this.isEnabled()) {
         this.celestialEffectEngine.render(effectGeometryRenderer, flag2);
      }
   }

   @Override
   public boolean glowing() {
      return this.isEnabled() ? this.celestialEffectEngine.isActive() : false;
   }

   @Override
   public boolean soft() {
      return this.celestialEffectEngine.hasParticles();
   }

   @Override
   public void clear() {
      this.celestialEffectEngine.clear();
      this.lock = this.lock2 = null;
      this.vec3d = null;
      this.intValue = 0;
      this.flag = this.x = false;
   }

   @Override
   public void onEnable() {
      this.clear();
      ClientLog.info(this.effectName(), "Enabled {}; isolated weather pool; terrain queries capped at {}/tick", this.style.getValue(), 4);
   }

   @Override
   public void onDisable() {
      this.clear();
   }
}
