package com.larpclient.module;

import com.google.gson.JsonObject;
import com.larpclient.ChinaHatFireRenderer;
import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.CosmeticSubmissionHandler;
import com.larpclient.EffectDrawBuffers;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.HatMeshLoader;
import com.larpclient.HornsMeshRenderer;
import com.larpclient.ParticleStyle;
import com.larpclient.RenderClock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class ChinaHat extends Module {
   private static ChinaHat chinaHat;
   private final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "Hat style", "Cone", "Cone", "Kippah", "Crown", "Halo", "Horns"));
   private final ColorSetting kippahColor = this.addSetting(new ColorSetting("Kippah Color", "Skullcap fabric color", -15258800));
   private final ColorSetting starColor = this.addSetting(new ColorSetting("Star Color", "Star of David embroidery", -7517));
   private final NumberSetting kippahSize = this.addSetting(numberSetting("Kippah Size", "Skullcap radius in blocks", 0.22, 0.15, 0.3, 0.01));
   private final NumberSetting kippahHeight = this.addSetting(numberSetting("Kippah Height", "Rounded dome height in blocks", 0.08, 0.03, 0.14, 0.01));
   private final NumberSetting kippahOffset = this.addSetting(
      new NumberSetting("Kippah Offset", "Clearance above the head in blocks", 0.005, 0.0, 0.1, 0.005) {
         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, "%.3f", this.getValue());
         }
      }
   );
   private final NumberSetting accessorySize = this.addSetting(numberSetting("Accessory Size", "Crown, halo or horns scale", 1.0, 0.6, 1.4, 0.05));
   private final NumberSetting accessoryOpacity = this.addSetting(numberSetting("Accessory Opacity", "Crown or halo transparency", 1.0, 0.1, 1.0, 0.05));
   private final BooleanSetting z = this.addSetting(new BooleanSetting("Self", "Show your hat in third person", true));
   private final BooleanSetting otherPlayers = this.addSetting(
      new BooleanSetting("Other Players", "Local preview on nearby players; never advertises their hats", false)
   );
   private final BooleanSetting x = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme gradient", true));
   private final ColorSetting topColor = this.addSetting(new ColorSetting("Top Color", "Cone tip color", -3429889));
   private final ColorSetting rimColor = this.addSetting(new ColorSetting("Rim Color", "Brim color", -8890948));
   private final NumberSetting radius = this.addSetting(new NumberSetting("Radius", "Brim radius in blocks", 0.6, 0.25, 1.0, 0.05));
   private final NumberSetting height = this.addSetting(new NumberSetting("Height", "Cone height in blocks", 0.3, 0.1, 0.7, 0.05));
   private final NumberSetting offset = this.addSetting(new NumberSetting("Offset", "Height above the head", 0.04, 0.0, 0.5, 0.01));
   private final NumberSetting opacity = this.addSetting(new NumberSetting("Opacity", "Hat transparency", 0.65, 0.1, 1.0, 0.05));
   private final BooleanSetting outline = this.addSetting(new BooleanSetting("Outline", "Fine brim outline", true));
   private final ColorSetting hornColor = this.addSetting(new ColorSetting("Horn Color", "Horn and thorn color", -61184));
   private final BooleanSetting hornTheme = this.addSetting(new BooleanSetting("Horn Theme", "Horns use the theme's second color", false));
   private final ColorSetting fireColor = this.addSetting(new ColorSetting("Fire Color", "Outer flames and the horn tips", -42752));
   private final ColorSetting fireCoreColor = this.addSetting(new ColorSetting("Fire Core Color", "Bright inner flames and the hottest tip points", -2304));
   private final BooleanSetting fireTheme = this.addSetting(new BooleanSetting("Fire Theme", "Fire uses the theme accent", false));
   private final NumberSetting fireSize = this.addSetting(numberSetting("Fire Size", "Width and height of the fire between the horns", 1.0, 0.5, 2.0, 0.05));
   private final NumberSetting fireHeat = this.addSetting(numberSetting("Fire Heat", "How fast and high the flames rise", 1.0, 0.5, 2.0, 0.05));
   private List<ChinaHat.Snapshot> snapshots = List.of();
   private ClientWorld y;
   private final Map<Integer, ChinaHatFireRenderer> chinaHatFireRendererByInteger = new HashMap<>();
   private long longValue;
   private long longValue2 = -1L;

   public ChinaHat() {
      super("China Hat", "Wear a cone hat, kippah, crown, halo or fiery horns", Category.VISUALS, -1);
      chinaHat = this;

      for (Setting setting : new Setting[]{this.kippahColor, this.starColor, this.kippahSize, this.kippahHeight, this.kippahOffset}) {
         setting.visibleWhen(() -> this.mode.is("Kippah"));
      }

      for (Setting setting2 : new Setting[]{this.x, this.radius, this.height, this.offset}) {
         setting2.visibleWhen(() -> this.mode.is("Cone"));
      }

      this.accessorySize.visibleWhen(() -> this.getHatType() != null || this.isHorns());
      this.accessoryOpacity.visibleWhen(() -> this.getHatType() != null);

      for (Setting setting3 : new Setting[]{this.opacity, this.outline}) {
         setting3.visibleWhen(() -> this.getHatType() == null && !this.isHorns());
      }

      for (Setting setting4 : new Setting[]{this.hornTheme, this.fireTheme, this.fireSize, this.fireHeat}) {
         setting4.visibleWhen(this::isHorns);
      }

      this.hornColor.visibleWhen(() -> this.isHorns() && !this.hornTheme.getValue());

      for (Setting setting5 : new Setting[]{this.fireColor, this.fireCoreColor}) {
         setting5.visibleWhen(() -> this.isHorns() && !this.fireTheme.getValue());
      }

      this.topColor.visibleWhen(() -> this.mode.is("Cone") && !this.x.getValue());
      this.rimColor.visibleWhen(() -> this.mode.is("Cone") && !this.x.getValue());
   }

   private static NumberSetting numberSetting(String text2, String text3, double d, double d2, double d3, double d4) {
      return new NumberSetting(text2, text3, d, d2, d3, d4) {
         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, "%.2f", this.getValue());
         }
      };
   }

   private HatMeshLoader.HatType getHatType() {
      return this.mode.is("Crown") ? HatMeshLoader.HatType.CROWN : (this.mode.is("Halo") ? HatMeshLoader.HatType.HALO : null);
   }

   private boolean isHorns() {
      return this.mode.is("Horns");
   }

   private ChinaHat.Look getLook() {
      int i = this.fireTheme.getValue() ? GuiTheme.intValue : this.fireColor.getValue();
      return new ChinaHat.Look(
         this.hornTheme.getValue() ? GuiTheme.intValue2 : this.hornColor.getValue(),
         i,
         this.fireTheme.getValue() ? HornsMeshRenderer.tipColor(GuiTheme.intValue) : this.fireCoreColor.getValue(),
         this.fireSize.getValue(),
         this.fireHeat.getValue()
      );
   }

   public Setting<?> getMode() {
      return this.mode;
   }

   public Setting<?> getZ() {
      return this.z;
   }

   public static ChinaHat getChinaHat() {
      return chinaHat;
   }

   @Override
   public void onEnable() {
      ClientLog.info(
         "ChinaHat", "Cosmetic enabled; mode={}, cached geometry, depth tested; Kippah, Crown, Halo and Horns follow vanilla head pose", this.mode.getValue()
      );
   }

   private JsonObject getJsonObject() {
      JsonObject json = new JsonObject();
      json.addProperty("version", 1);
      json.addProperty("enabled", this.isOperational() && this.mode.is("Cone"));
      json.addProperty("top", this.x.getValue() ? GuiTheme.intValue : this.topColor.getValue());
      json.addProperty("rim", this.x.getValue() ? GuiTheme.intValue2 : this.rimColor.getValue());
      json.addProperty("radius", this.radius.getValue());
      json.addProperty("height", this.height.getValue());
      json.addProperty("offset", this.offset.getValue());
      json.addProperty("opacity", this.opacity.getValue());
      json.addProperty("outline", this.outline.getValue());
      return json;
   }

   public ChinaHat.HatStyle getHatStyle() {
      if (this.isEnabled()) {
         if (!this.isOperational() || !this.z.getValue()) {
            return null;
         } else if (this.isHorns()) {
            double d7 = this.accessorySize.getValue();
            double d6 = (0.24F + ChinaHatFireRenderer.flicker(1.0, this.fireHeat.getValue()) * this.fireSize.getValue()) * d7;
            return new ChinaHat.HatStyle(false, d7, Math.max(HornsMeshRenderer.meshRise(d7), d6), 0.0, -1, 0, false, null, this.getLook());
         } else {
            HatMeshLoader.HatType hatType = this.getHatType();
            if (hatType != null) {
               return new ChinaHat.HatStyle(
                  false,
                  this.accessorySize.getValue(),
                  HatMeshLoader.hatRise(hatType, this.accessorySize.getValue()),
                  0.0,
                  ColorMath.withAlpha(16777215, this.accessoryOpacity.getValue()),
                  0,
                  false,
                  hatType
               );
            } else {
               double d5 = this.opacity.getValue();
               return this.mode.is("Kippah")
                  ? new ChinaHat.HatStyle(
                     true,
                     this.kippahSize.getValue(),
                     this.kippahHeight.getValue(),
                     this.kippahOffset.getValue(),
                     ColorMath.withAlpha(this.kippahColor.getValue(), d5),
                     ColorMath.withAlpha(this.starColor.getValue(), d5),
                     this.outline.getValue()
                  )
                  : new ChinaHat.HatStyle(
                     false,
                     this.radius.getValue(),
                     this.height.getValue(),
                     this.offset.getValue(),
                     ColorMath.withAlpha(this.x.getValue() ? GuiTheme.intValue : this.topColor.getValue(), d5),
                     ColorMath.withAlpha(this.x.getValue() ? GuiTheme.intValue2 : this.rimColor.getValue(), d5),
                     this.outline.getValue()
                  );
            }
         }
      } else {
         return null;
      }
   }

   public List<Setting<?>> visibilitySettings() {
      return List.of(this.z, this.otherPlayers);
   }

   public List<Setting<?>> hatSettings() {
      return List.of(
         this.mode,
         this.x,
         this.topColor,
         this.rimColor,
         this.kippahColor,
         this.starColor,
         this.hornTheme,
         this.hornColor,
         this.fireTheme,
         this.fireColor,
         this.fireCoreColor,
         this.opacity,
         this.accessoryOpacity,
         this.outline,
         this.fireSize,
         this.fireHeat
      );
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.radius, this.height, this.offset, this.kippahSize, this.kippahHeight, this.kippahOffset, this.accessorySize);
   }

   @Override
   public void onDisable() {
      this.snapshots = List.of();
      this.y = null;
      this.chinaHatFireRendererByInteger.clear();
      this.longValue2 = -1L;
   }

   public void tick(float f) {
      if (this.isEnabled()) {
         if (this.y != null && this.y != mc.world) {
            this.chinaHatFireRendererByInteger.clear();
         }

         this.snapshots = List.of();
         this.y = null;
         this.longValue2 = -1L;
         if (!this.isInGame()) {
            this.chinaHatFireRendererByInteger.clear();
         } else {
            ArrayList<ChinaHat.Snapshot> list = new ArrayList<>();
            JsonObject json2 = this.getJsonObject();
            json2.addProperty("enabled", this.isEnabled());
            boolean flag = this.mode.is("Kippah");
            HatMeshLoader.HatType hatType2 = this.getHatType();
            HornsMeshRenderer.Snapshot snapshot = this.isHorns() ? HornsMeshRenderer.mesh() : null;
            ChinaHat.Look look = snapshot == null ? null : this.getLook();
            int i2 = 0;

            for (AbstractClientPlayerEntity abstractClientPlayerEntity : mc.world.getPlayers()) {
               if ((
                     abstractClientPlayerEntity == mc.player
                        ? this.isOperational() && this.z.getValue() && !mc.options.getPerspective().isFirstPerson()
                        : this.isOperational() && this.otherPlayers.getValue()
                  )
                  && json2.get("enabled").getAsBoolean()) {
                  int i3 = ColorMath.withAlpha(json2.get("top").getAsInt(), json2.get("opacity").getAsDouble());
                  int i4 = ColorMath.withAlpha(json2.get("rim").getAsInt(), json2.get("opacity").getAsDouble());
                  if (abstractClientPlayerEntity.isAlive()
                     && !abstractClientPlayerEntity.isInvisible()
                     && !abstractClientPlayerEntity.isSpectator()
                     && !abstractClientPlayerEntity.isSwimming()
                     && !abstractClientPlayerEntity.isGliding()
                     && !abstractClientPlayerEntity.isCrawling()
                     && !abstractClientPlayerEntity.isSleeping()
                     && !(abstractClientPlayerEntity.squaredDistanceTo(mc.player) > 2304.0)) {
                     if (this.isHorns()) {
                        if (snapshot != null && (abstractClientPlayerEntity == mc.player || i2++ < 16)) {
                           ChinaHatFireRenderer chinaHatFireRenderer = this.chinaHatFireRendererByInteger
                              .computeIfAbsent(abstractClientPlayerEntity.getId(), arg -> new ChinaHatFireRenderer(arg.intValue()));
                           list.add(
                              new ChinaHat.Snapshot(
                                 false,
                                 null,
                                 CosmeticSubmissionHandler.renderStateOf(abstractClientPlayerEntity, f),
                                 this.accessorySize.getValue(),
                                 0.0,
                                 0.0,
                                 -1,
                                 0,
                                 false,
                                 null,
                                 look,
                                 chinaHatFireRenderer
                              )
                           );
                        }
                     } else if (hatType2 != null) {
                        if (abstractClientPlayerEntity == mc.player || i2++ < 16) {
                           list.add(
                              new ChinaHat.Snapshot(
                                 false,
                                 null,
                                 CosmeticSubmissionHandler.renderStateOf(abstractClientPlayerEntity, f),
                                 this.accessorySize.getValue(),
                                 0.0,
                                 0.0,
                                 ColorMath.withAlpha(16777215, this.accessoryOpacity.getValue()),
                                 0,
                                 false,
                                 hatType2,
                                 null,
                                 null
                              )
                           );
                        }
                     } else if (flag) {
                        if (abstractClientPlayerEntity == mc.player || i2++ < 16) {
                           double d8 = this.opacity.getValue();
                           list.add(
                              new ChinaHat.Snapshot(
                                 true,
                                 null,
                                 CosmeticSubmissionHandler.renderStateOf(abstractClientPlayerEntity, f),
                                 this.kippahSize.getValue(),
                                 this.kippahHeight.getValue(),
                                 this.kippahOffset.getValue(),
                                 ColorMath.withAlpha(this.kippahColor.getValue(), d8),
                                 ColorMath.withAlpha(this.starColor.getValue(), d8),
                                 this.outline.getValue()
                              )
                           );
                        }
                     } else {
                        Vec3d vec = abstractClientPlayerEntity.getLerpedPos(f).add(0.0, abstractClientPlayerEntity.getHeight() + json2.get("offset").getAsDouble(), 0.0);
                        list.add(
                           new ChinaHat.Snapshot(
                              false,
                              vec,
                              CosmeticSubmissionHandler.renderStateOf(abstractClientPlayerEntity, f),
                              json2.get("radius").getAsDouble(),
                              json2.get("height").getAsDouble(),
                              json2.get("offset").getAsDouble(),
                              i3,
                              i4,
                              json2.get("outline").getAsBoolean()
                           )
                        );
                     }
                  }
               }
            }

            this.y = mc.world;
            this.snapshots = List.copyOf(list);
            this.chinaHatFireRendererByInteger.values().removeIf(arg2 -> list.stream().noneMatch(arg3 -> arg3.fire == arg2));
         }
      }
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, float f2) {
      if (this.isEnabled()) {
         this.longValue++;
         if (this.y == mc.world) {
            effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
            double d9 = RenderClock.getTime();
            byte b = 0;

            for (ChinaHat.Snapshot snapshot2 : this.snapshots) {
               if (snapshot2.horns != null) {
                  if (b != 0 || (b = (byte)(HornsMeshRenderer.retint(snapshot2.horns.horn(), snapshot2.horns.fire(), snapshot2.horns.core()) ? 1 : 0)) != 0) {
                     Matrix4f matrix = snapshot2.model == null ? null : effectGeometryRenderer.hornTransform(snapshot2.model, snapshot2.radius);
                     if (matrix != null) {
                        snapshot2.fire.matrix4f.set(matrix);
                        snapshot2.fire.longValue = this.longValue2 = this.longValue;
                     }
                  }
               } else if (snapshot2.accessory != null) {
                  if (snapshot2.model != null) {
                     effectGeometryRenderer.renderHat(snapshot2.model, snapshot2.accessory, snapshot2.radius, (snapshot2.top >>> 24) / 255.0);
                  }
               } else if (snapshot2.kippah && snapshot2.model != null) {
                  effectGeometryRenderer.renderCape(snapshot2.model, snapshot2.radius, snapshot2.height, snapshot2.offset, snapshot2.top, snapshot2.rim, snapshot2.outline);
               } else if (!snapshot2.kippah) {
                  effectGeometryRenderer.renderChinaHat(snapshot2.model, snapshot2.base, snapshot2.radius, snapshot2.height, snapshot2.offset, snapshot2.top, snapshot2.rim, snapshot2.outline);
               }
            }

            for (ChinaHat.Snapshot snapshot3 : this.snapshots) {
               if (snapshot3.fire != null && snapshot3.fire.longValue == this.longValue) {
                  effectGeometryRenderer.renderFireParticles(
                     snapshot3.fire, snapshot3.fire.matrix4f, snapshot3.radius, snapshot3.horns.size(), snapshot3.horns.heat(), snapshot3.horns.fire(), snapshot3.horns.core(), d9
                  );
               }
            }
         }
      }
   }

   public boolean isActive() {
      return this.isEnabled() ? this.isOperational() && this.y == mc.world && this.longValue2 == this.longValue : false;
   }

   public void renderHorns(EffectGeometryRenderer effectGeometryRenderer2, EffectDrawBuffers effectDrawBuffers) {
      if (this.isEnabled() && this.isActive()) {
         for (ChinaHat.Snapshot snapshot4 : this.snapshots) {
            if (snapshot4.fire != null && snapshot4.fire.longValue == this.longValue) {
               effectGeometryRenderer2.renderHorns(snapshot4.fire.matrix4f, snapshot4.radius);
            }
         }

         for (ChinaHat.Snapshot snapshot5 : this.snapshots) {
            if (snapshot5.fire != null && snapshot5.fire.longValue == this.longValue) {
               effectGeometryRenderer2.renderFire(snapshot5.fire, snapshot5.horns.fire(), snapshot5.horns.core(), 0.6);
            }
         }

         effectDrawBuffers.flush();
      }
   }

   public record HatStyle(
      boolean kippah, double radius, double height, double offset, int top, int rim, boolean outline, HatMeshLoader.HatType accessory, ChinaHat.Look horns
   ) {
      public HatStyle(boolean flag2, double d10, double d11, double d12, int i5, int i6, boolean flag3) {
         this(flag2, d10, d11, d12, i5, i6, flag3, null, null);
      }

      public HatStyle(boolean flag4, double d13, double d14, double d15, int i7, int i8, boolean flag5, HatMeshLoader.HatType hatType3) {
         this(flag4, d13, d14, d15, i7, i8, flag5, hatType3, null);
      }

      public double rise() {
         return this.offset + this.height;
      }

      public String label() {
         return this.horns != null ? "Horns" : (this.accessory != null ? this.accessory.text : (this.kippah ? "Kippah" : "Cone"));
      }
   }

   public record Look(int horn, int fire, int core, double size, double heat) {
   }

   private record Snapshot(
      boolean kippah,
      Vec3d base,
      EntityRenderState model,
      double radius,
      double height,
      double offset,
      int top,
      int rim,
      boolean outline,
      HatMeshLoader.HatType accessory,
      ChinaHat.Look horns,
      ChinaHatFireRenderer fire
   ) {
      Snapshot(boolean flag6, Vec3d vec2, EntityRenderState entityRenderState, double d16, double d17, double d18, int i9, int i10, boolean flag7) {
         this(flag6, vec2, entityRenderState, d16, d17, d18, i9, i10, flag7, null, null, null);
      }
   }
}
