package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.DebugProfiler;
import com.larpclient.GuiTextureDrawing;
import com.larpclient.NotificationHud;
import com.larpclient.NotificationSound;
import com.larpclient.RenderCamera;
import com.larpclient.ScoreboardHealthResolver;
import com.larpclient.ScreenProjection;
import com.larpclient.TextDrawing;
import com.larpclient.ThemeSettings;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class ESP extends Module {
   private final ModeSetting mode = this.addSetting(
      new ModeSetting(
         "Mode", "Box/corners/fill, schematic skeleton, or entity silhouette", "Corners", "Box", "Corners", "Filled", "Skeleton", "Outline", "3D Box"
      )
   );
   private final BooleanSetting players = this.addSetting(new BooleanSetting("Players", "Show players", true));
   private final BooleanSetting mobs = this.addSetting(new BooleanSetting("Mobs", "Show hostile mobs", true));
   private final BooleanSetting animals = this.addSetting(new BooleanSetting("Animals", "Show animals", false));
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Max render distance", 128.0, 8.0, 512.0, 8.0));
   private final ThemeSettings themeSettings = new ThemeSettings(var1 -> this.addSetting(var1));
   private final NumberSetting maxEntities = this.addSetting(new NumberSetting("Max Entities", "Nearest entities drawn", 128.0, 16.0, 512.0, 16.0));
   private final BooleanSetting healthBars = this.addSetting(new BooleanSetting("Health Bars", "High-contrast screen-space health bar", true));
   private final NumberSetting z = this.addSetting(new NumberSetting("Health Width", "Health bar width in GUI pixels", 3.0, 2.0, 6.0, 1.0));
   private final BooleanSetting healthText = this.addSetting(new BooleanSetting("Health Text", "Show numeric HP beneath the health bar", true));
   private static ESP eSP;
   private final Set<Integer> integerSet = new HashSet<>();
   private final BooleanSetting notifications = this.addSetting(new BooleanSetting("Notifications", "Notify when new player enters range", false));
   private final Set<Integer> integerSet2 = new HashSet<>();
   private final Set<Integer> integerSet3 = new HashSet<>();
   private boolean flag = true;

   public ESP() {
      super("ESP", "See entities through walls", Category.RENDER, -1);
      eSP = this;
      this.z.visibleWhen(this.healthBars::getValue);
      this.healthText.visibleWhen(this.healthBars::getValue);
      this.themeSettings
         .bindVisibility(() -> true, () -> !this.mode.is("Outline"), () -> !this.mode.is("Outline") || this.healthBars.getValue(), () -> this.mode.is("Filled"));
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register(this::render3d);
      HudElementRegistry.addLast(Identifier.of("larp-client", "entity_esp"), this::render2d);
   }

   @Override
   public void onEnable() {
      this.integerSet.clear();
      this.integerSet2.clear();
      this.integerSet3.clear();
      this.flag = true;
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.players, this.mobs, this.animals);
   }

   public List<Setting<?>> modeSettings() {
      return List.of(this.mode, this.range);
   }

   public List<Setting<?>> colorSettings() {
      return this.themeSettings.getColor();
   }

   public List<Setting<?>> styleSettings() {
      ArrayList list = new ArrayList<>(this.themeSettings.getLineWidth());
      list.addAll(this.themeSettings.getFillOpacity());
      return List.copyOf(list);
   }

   public List<Setting<?>> healthSettings() {
      return List.of(this.healthBars, this.z, this.healthText);
   }

   public List<Setting<?>> getMaxEntities() {
      return List.of(this.maxEntities, this.notifications);
   }

   @Override
   public void onDisable() {
      this.integerSet.clear();
      this.integerSet2.clear();
      this.integerSet3.clear();
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         this.integerSet.clear();
         if (this.mode.is("Outline")) {
            for (Entity entity2 : ThemeSettings.nearby(
               mc.world.getEntities(), mc.player, this.range.getValue(), this.maxEntities.getValue().intValue(), this::isTarget
            )) {
               this.integerSet.add(entity2.getId());
            }
         }

         if (this.notifications.getValue()) {
            HashSet set = new HashSet();

            for (Entity entity3 : mc.world.getEntities()) {
               if (entity3 != mc.player && entity3 instanceof PlayerEntity player2 && player2.isAlive()) {
                  double d = mc.player.distanceTo(entity3);
                  if (!(d > this.range.getValue())) {
                     set.add(entity3.getId());
                     int i = !this.integerSet2.contains(entity3.getId()) ? 1 : 0;
                     int i2 = !this.integerSet3.contains(entity3.getId()) ? 1 : 0;
                     if ((i != 0 || i2 != 0) && !this.flag) {
                        this.integerSet2.add(entity3.getId());
                        String text = player2.getName().getString();
                        int i3 = (int)ScoreboardHealthResolver.healthOf(player2);
                        String text2 = String.format("%.0fm", d);
                        NotificationHud.getInstance()
                           .showFor("Player Detected", text + " - " + i3 + "HP - " + text2, NotificationHud.Severity.WARNING, 10000L);
                        NotificationSound.play();
                     } else {
                        this.integerSet2.add(entity3.getId());
                     }
                  }
               }
            }

            this.integerSet2.retainAll(set);
            this.integerSet3.clear();
            this.integerSet3.addAll(set);
            this.flag = false;
         }
      }
   }

   private boolean isTarget(Entity entity4) {
      return entity4 instanceof LivingEntity
         && (
            entity4 instanceof PlayerEntity
               ? this.players.getValue()
               : (entity4 instanceof Monster ? this.mobs.getValue() : entity4 instanceof AnimalEntity && this.animals.getValue())
         );
   }

   public static int outlineColor(LivingEntity living) {
      if (eSP != null && eSP.isEnabled()) {
         if (eSP != null
            && eSP.isOperational()
            && eSP.mode.is("Outline")
            && eSP.isInGame()
            && living != mc.player
            && living.isAlive()
            && eSP.isTarget(living)
            && eSP.integerSet.contains(living.getId())) {
            double d2 = mc.player.distanceTo(living);
            return d2 >= eSP.range.getValue() ? 0 : eSP.colorFor(living, d2);
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   private int colorFor(LivingEntity living2, double d3) {
      int i4 = living2 instanceof PlayerEntity ? -4221441 : (living2 instanceof Monster ? -943189 : -7677757);
      return this.themeSettings.colorFor(i4, d3, this.range.getValue(), ThemeSettings.healthFraction(living2), living2.getId());
   }

   private void render3d(WorldRenderContext worldRenderContext) {
      if (this.isEnabled() && this.isOperational() && this.isInGame() && this.mode.is("3D Box")) {
         float f = mc.getRenderTickCounter().getTickProgress(false);
         long l = DebugProfiler.startTimer();

         try {
            for (Entity entity5 : ThemeSettings.nearby(
               mc.world.getEntities(), mc.player, this.range.getValue(), this.maxEntities.getValue().intValue(), this::isTarget
            )) {
               int i5 = this.colorFor((LivingEntity)entity5, mc.player.distanceTo(entity5));
               Box box = ThemeSettings.interpolatedBox(entity5, f);
               this.themeSettings.drawBox(box, "Box", i5);
            }
         } catch (RuntimeException e) {
            ClientLog.errorOnce("ESP", "Entity overlay failed", e);
         } finally {
            DebugProfiler.addSample("ESP", l);
         }
      }
   }

   private void render2d(DrawContext context, RenderTickCounter renderTickCounter) {
      if (this.isOperational() && this.isInGame() && !mc.options.hudHidden) {
         Camera camera = mc.gameRenderer.getCamera();
         Matrix4f matrix = RenderCamera.viewProjection(new Matrix4f());
         int i6 = mc.getWindow().getScaledWidth();
         int i7 = mc.getWindow().getScaledHeight();
         float f2 = renderTickCounter.getTickProgress(false);
         byte b = 0;

         for (Entity entity6 : ThemeSettings.nearby(
            mc.world.getEntities(), mc.player, this.range.getValue(), this.maxEntities.getValue().intValue(), this::isTarget
         )) {
            if (this.themeSettings.isY() || mc.player.canSee(entity6)) {
               ScreenProjection.Rect rect = ScreenProjection.projectBox(
                  ThemeSettings.interpolatedBox(entity6, f2), camera.getCameraPos(), matrix, i6, i7, b != 0
               );
               if (rect != null) {
                  int i8 = rect.left();
                  int i9 = rect.top();
                  int i10 = rect.right() - i8;
                  int i11 = rect.bottom() - i9;
                  LivingEntity living3 = (LivingEntity)entity6;
                  int i12 = this.colorFor(living3, mc.player.distanceTo(entity6));
                  if (i12 >>> 24 != 0) {
                     if (this.mode.is("Box") || this.mode.is("Corners") || this.mode.is("Filled")) {
                        if (this.mode.is("Filled")) {
                           GuiTextureDrawing.fill(context, i8, i9, i10, i11, ColorMath.fade(i12, this.themeSettings.fillOpacity()));
                        }

                        int i13 = Math.max(1, Math.round(this.themeSettings.lineWidth()));
                        int i14 = this.mode.is("Corners") ? Math.max(3, i10 / 4) : i10;
                        int i15 = this.mode.is("Corners") ? Math.max(3, i11 / 5) : i11;
                        ArrayList list2 = new ArrayList();
                        if (!this.mode.is("Corners")) {
                           list2.add(new int[]{i8, i9, i10, i13});
                           list2.add(new int[]{i8, i9 + i11 - i13, i10, i13});
                           list2.add(new int[]{i8, i9, i13, i11});
                           list2.add(new int[]{i8 + i10 - i13, i9, i13, i11});
                        } else {
                           for (int i16 = 0; i16 < 2; i16++) {
                              for (int i17 = 0; i17 < 2; i17++) {
                                 list2.add(new int[]{i16 == 0 ? i8 : i8 + i10 - i14, i17 == 0 ? i9 : i9 + i11 - i13, i14, i13});
                                 list2.add(new int[]{i16 == 0 ? i8 : i8 + i10 - i13, i17 == 0 ? i9 : i9 + i11 - i15, i13, i15});
                              }
                           }
                        }

                        for (int[] is2 : (Iterable<int[]>) (Iterable<?>) list2) {
                           GuiTextureDrawing.fill(context, is2[0] - 1, is2[1] - 1, is2[2] + 2, is2[3] + 2, -401600234);
                        }

                        for (int[] is3 : (Iterable<int[]>) (Iterable<?>) list2) {
                           GuiTextureDrawing.fill(context, is3[0], is3[1], is3[2], is3[3], i12);
                        }
                     }

                     if (this.mode.is("Skeleton")) {
                        try {
                           this.drawEntity(context, living3, f2, camera, matrix, i6, i7, b != 0, i12);
                        } catch (RuntimeException e2) {
                           ClientLog.errorOnce("ESP", "Skeleton overlay failed", e2);
                        }
                     }

                     if (this.healthBars.getValue()) {
                        int i22 = this.z.getValue().intValue();
                        int i23 = i8 - i22 - 5;
                        if (i23 < 4) {
                           i23 = Math.min(i6 - i22 - 2, i8 + i10 + 5);
                        }

                        double d4 = ThemeSettings.healthFraction(living3);
                        int i24 = (int)Math.round(i11 * d4);
                        GuiTextureDrawing.fill(context, i23 - 1, i9 - 1, i22 + 2, i11 + 2, -267382506);
                        GuiTextureDrawing.fill(context, i23, i9, i22, i11, -13420994);
                        int i25 = d4 < 0.5
                           ? ColorMath.lerpColor(-44442, -10660, d4 * 2.0)
                           : ColorMath.lerpColor(-10660, -10951269, (d4 - 0.5) * 2.0);
                        GuiTextureDrawing.fill(context, i23, i9 + i11 - i24, i22, i24, i25);
                        if (living3.getAbsorptionAmount() > 0.0F) {
                           int i18 = Math.round(i11 * Math.min(1.0F, living3.getAbsorptionAmount() / Math.max(1.0F, living3.getMaxHealth())));
                           GuiTextureDrawing.fill(context, i23 - 3, i9 + i11 - i18, 2, i18, -10660);
                        }

                        if (this.healthText.getValue()) {
                           String text3 = (int)Math.ceil(ScoreboardHealthResolver.healthOf(living3)) + " HP";
                           int i19 = TextDrawing.regularWidth(text3);
                           int i20 = Math.max(1, Math.min(i6 - i19 - 3, i23));
                           int i21 = Math.min(i7 - 12, i9 + i11 + 3);
                           GuiTextureDrawing.fill(context, i20 - 2, i21 - 1, i19 + 4, 11, -401600234);
                           TextDrawing.drawText(context, text3, i20, i21, -1);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void drawEntity(DrawContext context2, LivingEntity living4, float f3, Camera camera2, Matrix4f matrix2, int i26, int i27, boolean flag2, int i28) {
      Vec3d vec = living4.getLerpedPos(f3);
      double d5 = living4.getHeight();
      double d6 = living4.getWidth();
      double d7 = Math.toRadians(MathHelper.lerpAngleDegrees(f3, living4.lastBodyYaw, living4.bodyYaw));
      Vec3d vec2 = new Vec3d(-Math.sin(d7), 0.0, Math.cos(d7));
      Vec3d vec3 = new Vec3d(Math.cos(d7), 0.0, Math.sin(d7));
      double d8 = living4.limbAnimator.getAnimationProgress(f3) * 0.6662;
      double d9 = Math.min(1.0F, living4.limbAnimator.getAmplitude(f3));
      double d10 = Math.cos(d8) * 1.4 * d9;
      double d11 = Math.cos(d8) * d9;
      Vec3d vec4 = vec.add(0.0, d5 * 0.375, 0.0);
      Vec3d vec5 = vec.add(0.0, d5 * 0.75, 0.0);
      Vec3d vec6 = vec.add(0.0, d5 * 0.6875, 0.0);
      Vec3d vec7 = vec6.add(vec3.multiply(d6 * 0.55));
      Vec3d vec8 = vec6.add(vec3.multiply(-d6 * 0.55));
      Vec3d vec9 = vec4.add(vec3.multiply(d6 * 0.18));
      Vec3d vec10 = vec4.add(vec3.multiply(-d6 * 0.18));
      Vec3d[][] vecs = new Vec3d[][]{
         {vec4, vec5},
         {vec7, vec8},
         {vec9, vec10},
         {vec7, offset(vec7, vec2, d5 * 0.3125, d11)},
         {vec8, offset(vec8, vec2, d5 * 0.3125, -d11)},
         {vec9, offset(vec9, vec2, d5 * 0.375, -d10)},
         {vec10, offset(vec10, vec2, d5 * 0.375, d10)}
      };
      Vec3d vec11 = camera2.getCameraPos();
      ArrayList list3 = new ArrayList(vecs.length);

      for (Vec3d[] vecs2 : vecs) {
         ScreenProjection.Line line = ScreenProjection.projectLine(vecs2[0], vecs2[1], vec11, matrix2, i26, i27, flag2);
         if (line != null) {
            list3.add(line);
         }
      }

      ScreenProjection.Point point = ScreenProjection.projectPoint(
         vec.add(0.0, d5 * 0.875, 0.0), vec11, matrix2, new Vector3f(camera2.getVerticalPlane()), i26, i27, flag2
      );
      int i30 = point == null ? 0 : Math.max(1, Math.round(point.scale() * (float)d5 * 0.125F));
      int i31 = Math.max(1, Math.round(this.themeSettings.lineWidth()));
      int i32 = ColorMath.fade(-401600234, (i28 >>> 24) / 255.0);

      for (int i33 = 0; i33 < 2; i33++) {
         int i29 = i33 == 0 ? i32 : i28;
         float f4 = i33 == 0 ? i31 + 2 : i31;

         for (ScreenProjection.Line line2 : (Iterable<ScreenProjection.Line>) (Iterable<?>) list3) {
            GuiTextureDrawing.drawLine(context2, line2.x1(), line2.y1(), line2.x2(), line2.y2(), f4, i29);
         }

         if (point != null) {
            GuiTextureDrawing.fillRect(context2, Math.round(point.x()), Math.round(point.y()), i30 + (i33 == 0 ? 1 : 0), i29);
         }
      }
   }

   private static Vec3d offset(Vec3d vec12, Vec3d vec13, double d12, double d13) {
      return vec12.add(vec13.multiply(-Math.sin(d13) * d12)).add(0.0, -Math.cos(d13) * d12, 0.0);
   }
}
