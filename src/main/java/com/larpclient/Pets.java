package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.Category;
import com.larpclient.module.ColorSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class Pets extends Module {
   private static Pets y;
   private final ModeSetting pet = this.addSetting(
      new ModeSetting("Pet", "Companion style", "Tung Tung Tung Sahur", "Dragon", "Jellyfish", "Rune Orb", "Ghost", "Tung Tung Tung Sahur")
   );
   private final BooleanSetting realism = this.addSetting(new BooleanSetting("Realism", "Detailed anatomy, natural finishes and reactive gaze", false));
   private final ModeSetting realisticPet = this.addSetting(
      new ModeSetting(
         "Realistic Pet", "Detailed companion style", "Tung Tung Tung Sahur", "Dragon", "Jellyfish", "Rune Orb", "Bee", "Ghost", "Tung Tung Tung Sahur"
      )
   );
   private final NumberSetting realisticSize = this.addSetting(new NumberSetting("Realistic Size", "Detailed companion size", 1.0, 0.5, 2.5, 0.05));
   private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Pet size", 1.3, 0.5, 2.5, 0.05));
   private final ModeSetting position = this.addSetting(new ModeSetting("Position", "Where the companion follows", "Shoulder", "Shoulder", "Orbit", "Behind"));
   private final BooleanSetting sparkleTrail = this.addSetting(new BooleanSetting("Sparkle trail", "Sparks follow the companion", true));
   private final BooleanSetting inFirstPerson = this.addSetting(new BooleanSetting("In first person", "Show the companion in first person", true));
   private final BooleanSetting speechBubbles = this.addSetting(new BooleanSetting("Speech bubbles", "Show notifications above an on-screen companion", true));
   private final ModeSetting colorMode = this.addSetting(new ModeSetting("Color mode", "Realistic companion palette", "Natural", "Natural", "Theme", "Custom"));
   private final ColorSetting customColor = this.addSetting(new ColorSetting("Custom color", "Realistic companion glow", -1459895));
   private final Map<String, Pets.Settings> settingsByString = new LinkedHashMap<>();
   private Object lock;
   private Object lock2;
   private Vec3d vec3d;
   private Vec3d vec3d2 = Vec3d.ZERO;
   private float floatValue = Float.NaN;
   private float floatValue2;
   private float floatValue3;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private double doubleValue5;
   private double doubleValue6;
   private double doubleValue7 = 6.5;
   private double doubleValue8;
   private double x;
   private double doubleValue9;
   private int intValue;
   private boolean flag;
   private String text;
   private final ArrayDeque<Pets.Snapshot2> snapshot2s = new ArrayDeque<>();
   private final ArrayDeque<Pets.Snapshot> snapshots = new ArrayDeque<>();
   private Pets.Snapshot snapshot;
   private long longValue;
   private long longValue2;
   private Pets.RenderState z;
   private final Random random = new Random(1279349328L);
   private double doubleValue10;

   public Pets() {
      super("Pets", "A local companion with reactive motion and speech bubbles", Category.RENDER, -1);
      y = this;
      this.pet.visibleWhen(() -> !this.realism.getValue());
      this.size.visibleWhen(() -> !this.realism.getValue());
      this.realisticPet.visibleWhen(() -> this.realism.getValue());
      this.realisticSize.visibleWhen(() -> this.realism.getValue());
      this.settingsByString.put("Dragon", new Pets.Settings("Dragon", 50, "Scales", "Obsidian", "Gold"));
      this.settingsByString.put("Jellyfish", new Pets.Settings("Jellyfish", 70, "Glass", "Energy", "Crystal"));
      this.settingsByString.put("Rune Orb", new Pets.Settings("Rune Orb", 70, "Glass", "Crystal", "Obsidian"));
      this.settingsByString.put("Ghost", new Pets.Settings("Ghost", 50, "Wisp", "Silk", "Glass"));
      this.speechBubbles.onChanged(arg -> {
         if (!arg) {
            this.flushBubbles();
            this.snapshots.clear();
            this.snapshot = null;
         }
      });
      this.colorMode.visibleWhen(() -> this.realism.getValue() && !equals2(this.realisticPet.getValue()));
      this.customColor.visibleWhen(() -> this.colorMode.isVisible() && this.colorMode.is("Custom"));
   }

   public static Pets getY() {
      return y;
   }

   public List<Setting<?>> appearanceSettings() {
      return List.of(this.realism, this.pet, this.realisticPet, this.size, this.realisticSize);
   }

   public List<Setting<?>> behaviorSettings() {
      return List.of(this.position, this.inFirstPerson, this.sparkleTrail, this.speechBubbles);
   }

   public List<Setting<?>> enabledPets() {
      ArrayList list = new ArrayList<>(List.of(this.colorMode, this.customColor));

      for (Pets.Settings settings : this.settingsByString.values()) {
         list.addAll(List.of(settings.companionSurfaceFinish, settings.useTheFinishPalette, settings.mainCompanionColor));
      }

      return List.copyOf(list);
   }

   public List<Setting<?>> allSettings() {
      ArrayList list2 = new ArrayList();

      for (Pets.Settings settings2 : this.settingsByString.values()) {
         list2.addAll(List.of(settings2.magicGlowStrengthInPercent, settings2.companionGlowColor));
      }

      return List.copyOf(list2);
   }

   @Override
   public void onEnable() {
      this.reset();
      ClientLog.debug("Pets", "Local companion activated: {}", this.pet.getValue());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   public void reset() {
      this.z = null;
      this.longValue2 = 0L;
      this.flushBubbles();
      this.lock = this.lock2 = null;
      this.vec3d = null;
      this.vec3d2 = Vec3d.ZERO;
      this.floatValue = Float.NaN;
      this.z = null;
      this.snapshot2s.clear();
      this.snapshots.clear();
      this.snapshot = null;
      this.longValue2 = 0L;
      this.doubleValue9 = RenderClock.getTime();
      this.text = null;
      this.doubleValue = this.doubleValue2 = this.doubleValue3 = this.doubleValue4 = this.doubleValue6 = this.doubleValue8 = this.x = 0.0;
      this.doubleValue5 = 1.0;
      this.doubleValue7 = 6.5;
      this.intValue = 0;
      this.flag = false;
      this.doubleValue10 = 0.0;
      this.random.setSeed(1279349328L);
   }

   private void flushBubbles() {
      Pets.Snapshot snapshot2 = this.snapshot;
      long l = this.longValue;
      List list3 = List.copyOf(this.snapshots);
      this.snapshot = null;
      this.snapshots.clear();
      NotificationHud notificationHud = NotificationHud.getInstance();
      if (snapshot2 != null) {
         long l2 = snapshot2.duration - (System.nanoTime() - l) / 1000000L;
         if (l2 > 0L) {
            notificationHud.push(snapshot2.title, snapshot2.text, snapshot2.type, l2);
         }
      }

      for (Pets.Snapshot snapshot3 : (Iterable<Pets.Snapshot>) (Iterable<?>) list3) {
         notificationHud.push(snapshot3.title, snapshot3.text, snapshot3.type, snapshot3.duration);
      }
   }

   public void refresh() {
      if (this.isEnabled() && this.isRuntimeActive()) {
         this.doubleValue4 = Math.max(this.doubleValue4, 1.5);
         this.doubleValue5 = 0.0;
      }
   }

   public void tick(float f, CameraRenderState cameraRenderState) {
      if (this.isEnabled()) {
         this.z = null;
         if (this.isRuntimeActive() && this.isInGame()) {
            MinecraftClient client2 = getMc();
            boolean flag2 = this.realism.getValue();
            String text2 = flag2 ? this.realisticPet.getValue() : this.pet.getValue();
            boolean flag3 = equals2(text2);
            if (this.lock != client2.world || this.lock2 != client2.player || !Objects.equals(this.text, text2 + ":" + flag2)) {
               this.reset();
               this.lock = client2.world;
               this.lock2 = client2.player;
               this.text = text2 + ":" + flag2;
               this.doubleValue9 = RenderClock.getTime();
            }

            double d = Math.clamp(RenderClock.getTime() - this.doubleValue9, 0.0, 0.1);
            this.doubleValue9 = RenderClock.getTime();
            this.x += d;
            double d2 = styleScale(text2, flag2 ? this.realisticSize.getValue() : this.size.getValue());
            Vec3d vec = client2.player.getCameraPosVec(f);
            Vec3d vec2 = client2.player.getVelocity();
            float f2 = (float)Math.toRadians(client2.player.getYaw(f));
            if (Float.isNaN(this.floatValue)) {
               this.floatValue = f2;
            }

            if (vec2.horizontalLength() * 20.0 > 1.0) {
               this.floatValue = this.floatValue + wrapAngle((float)Math.atan2(-vec2.x, vec2.z) - this.floatValue) * (float)Math.min(1.0, d * 3.0);
            } else if ((client2.options.useKey.isPressed() || client2.options.attackKey.isPressed()) && this.vec3d != null) {
               Vec3d vec3 = this.vec3d.subtract(vec);
               if (vec3.length() < 6.0
                  && vec3.length() > 0.001
                  && vec3.normalize().dotProduct(client2.player.getRotationVec(f)) > Math.cos(Math.toRadians(28.0))) {
                  this.floatValue = this.floatValue + wrapAngle(f2 - this.floatValue) * (float)Math.min(1.0, d * 6.0);
               }
            }

            Vec3d vec9 = new Vec3d(-Math.sin(this.floatValue), 0.0, Math.cos(this.floatValue));
            Vec3d vec4 = new Vec3d(-vec9.z, 0.0, vec9.x);
            String text3 = this.position.getValue();

            Vec3d vec5 = switch (text3) {
               case "Orbit" -> vec.add(Math.cos(this.x * 0.9) * 1.3 * d2, -0.15 + Math.sin(this.x * 1.7) * 0.15, Math.sin(this.x * 0.9) * 1.3 * d2);
               case "Behind" -> vec.add(vec9.multiply(-1.4 * d2)).add(vec4.multiply(0.35)).add(0.0, -0.95, 0.0);
               default -> vec.add(vec4.multiply(0.72 * d2)).add(vec9.multiply(-0.35)).add(0.0, 0.28 * d2, 0.0);
            };
            BlockHitResult blockHitResult2 = client2.world.raycast(new RaycastContext(vec, vec5, ShapeType.COLLIDER, FluidHandling.NONE, client2.player));
            if (blockHitResult2.getType() == Type.BLOCK) {
               vec5 = blockHitResult2.getPos().subtract(vec5.subtract(vec).normalize().multiply(0.3 * d2));
            }

            if (this.vec3d == null || this.vec3d.squaredDistanceTo(vec5) > 400.0) {
               this.vec3d = vec5;
               this.vec3d2 = Vec3d.ZERO;
               this.snapshot2s.clear();
            }

            int i6 = client2.player.hurtTime;
            if (!flag3 && i6 > this.intValue && i6 >= 6) {
               this.doubleValue3 = 1.0;
               this.vec3d2 = this.vec3d2.add(this.vec3d.subtract(vec).normalize().multiply(2.5));
            }

            this.intValue = i6;
            this.doubleValue3 = Math.max(0.0, this.doubleValue3 - d * 1.6);
            this.doubleValue4 = Math.max(0.0, this.doubleValue4 - d);
            if (client2.player.handSwinging && !this.flag) {
               this.doubleValue4 = Math.max(this.doubleValue4, 1.1);
               this.doubleValue5 = 0.0;
            }

            this.flag = client2.player.handSwinging;
            this.doubleValue5 = Math.min(1.0, this.doubleValue5 + d / 0.65);
            this.vec3d2 = this.vec3d2.add(vec5.subtract(this.vec3d).multiply(26.0 * d)).multiply(Math.pow(0.004, d));
            this.vec3d = this.vec3d.add(this.vec3d2.multiply(d));
            double d3 = this.vec3d2.length();
            float f3 = d3 > 0.6 ? (float)Math.atan2(-this.vec3d2.x, this.vec3d2.z) : this.floatValue;
            this.floatValue2 = this.floatValue2 + wrapAngle(f3 - this.floatValue2) * (float)Math.min(1.0, d * 6.0);
            this.floatValue3 = this.floatValue3 + ((float)Math.clamp(-this.vec3d2.y * 0.35, -0.6, 0.6) - this.floatValue3) * (float)Math.min(1.0, d * 5.0);
            Vec3d vec6 = this.vec3d
               .add(
                  0.0,
                  Math.sin(this.x * 2.1) * 0.05 * d2 + (!flag3 && this.doubleValue5 < 1.0 ? Math.sin(this.doubleValue5 * Math.PI) * 0.12 * d2 : 0.0),
                  0.0
               );
            Vec3d vec7 = (client2.crosshairTarget != null && client2.crosshairTarget.getType() != Type.MISS
                  ? client2.crosshairTarget.getPos()
                  : vec.add(client2.player.getRotationVec(f).multiply(6.0)))
               .subtract(vec6);
            double d4 = wrapAngle((float)(Math.atan2(-vec7.x, vec7.z) - this.floatValue2));
            double d5 = -Math.atan2(vec7.y, vec7.horizontalLength());
            int i = Math.abs(d4) < 1.6 ? 1 : 0;
            this.doubleValue = this.doubleValue
               + ((i != 0 ? Math.clamp(d4, -1.1, 1.1) : Math.sin(this.x * 0.6) * 0.35) - this.doubleValue) * (1.0 - Math.exp(-4.0 * d));
            this.doubleValue2 = this.doubleValue2 + ((i != 0 ? Math.clamp(d5, -0.6, 0.6) : 0.0) - this.doubleValue2) * (1.0 - Math.exp(-4.0 * d));
            this.doubleValue8 = this.doubleValue8 + (Math.clamp((d3 - 2.5) / 3.0, 0.0, 1.0) - this.doubleValue8) * Math.min(1.0, d * 3.0);
            this.doubleValue7 = this.doubleValue7
               + (6.5 + Math.min(d3, 2.5) * 0.6 - this.doubleValue8 * 3.0 - this.doubleValue7) * Math.min(1.0, d * 2.0);
            this.doubleValue6 = (this.doubleValue6 + d * this.doubleValue7) % (Math.PI * 2);
            double d6 = Math.sin(this.doubleValue6) * (1.0 - this.doubleValue8 * 0.75) + this.doubleValue8 * 0.15;
            int i2 = client2.options.getPerspective().isFirstPerson() && !this.inFirstPerson.getValue() ? 0 : 1;
            if (i2 != 0) {
               if (flag3) {
                  SahurPetRenderer.load();
               }

               Pets.Settings settings3 = this.settingsByString.getOrDefault(text2, this.settingsByString.get("Dragon"));
               int i3;
               int i4;
               double d7;
               if (flag3) {
                  i3 = -1;
                  i4 = GuiTheme.intValue;
                  d7 = this.sparkleTrail.getValue() ? 0.5 : 0.0;
               } else if (flag2) {
                  int i5 = switch (text2) {
                     case "Dragon" -> -10976403;
                     case "Ghost" -> -1840922;
                     case "Jellyfish" -> -7288099;
                     case "Rune Orb" -> -4025601;
                     default -> -2116013;
                  };
                  i3 = i5;
                  String text4 = this.colorMode.getValue();

                  i4 = switch (text4) {
                     case "Theme" -> GuiTheme.intValue;
                     case "Custom" -> this.customColor.getValue();
                     default -> i5;
                  };
                  d7 = 0.6;
               } else {
                  i3 = settings3.bodyColor();
                  i4 = settings3.glowColor();
                  d7 = settings3.magicGlowStrengthInPercent.getValue() / 100.0;
               }

               this.snapshot2s.removeIf(arg2 -> this.x - arg2.birth > arg2.lifetime);
               if (this.sparkleTrail.getValue() && d > 0.0) {
                  this.doubleValue10 = this.doubleValue10 + d * (15.0 + Math.min(36.0, d3 * 18.0));

                  while (this.doubleValue10 >= 1.0) {
                     this.doubleValue10--;
                     Vec3d vec10 = vec6.add(
                        this.random.nextGaussian() * 0.06 * d2, this.random.nextGaussian() * 0.06 * d2, this.random.nextGaussian() * 0.06 * d2
                     );
                     this.snapshot2s.addLast(new Pets.Snapshot2(vec10, this.x, 0.8 + this.random.nextDouble() * 0.8, 0.8 + this.random.nextDouble() * 0.8));

                     while (this.snapshot2s.size() > 96) {
                        this.snapshot2s.removeFirst();
                     }
                  }
               }

               if (!this.sparkleTrail.getValue()) {
                  this.snapshot2s.clear();
                  this.doubleValue10 = 0.0;
               }

               BlockHitResult blockHitResult = client2.world
                  .raycast(new RaycastContext(vec6, vec6.add(0.0, -4.5, 0.0), ShapeType.COLLIDER, FluidHandling.ANY, client2.player));
               Vec3d text4 = blockHitResult.getType() == Type.BLOCK ? blockHitResult.getPos().add(0.0, 0.012, 0.0) : null;
               double d9 = text4 == null ? 0.0 : Math.pow(Math.max(0.0, 1.0 - (vec6.y - text4.y) / 4.5), 2.0) * 0.4;
               Matrix4f matrix = new Matrix4f(RenderCamera.getProjection()).mul(RenderCamera.getView());
               Vector3f vec8 = new Quaternionf(cameraRenderState.orientation).transform(new Vector3f(0.0F, 1.0F, 0.0F));
               ScreenProjection.Point point2 = ScreenProjection.projectPoint(
                  vec6.add(0.0, 0.32 * d2, 0.0), cameraRenderState.pos, matrix, vec8, client2.getWindow().getScaledWidth(), client2.getWindow().getScaledHeight(), false
               );
               if (point2 != null) {
                  this.longValue2 = System.nanoTime();
               }

               double d8 = this.doubleValue5 < 1.0 ? (1.0 - Math.pow(1.0 - this.doubleValue5, 3.0)) * Math.PI * 2.0 : 0.0;
               Quaternionf rotation2 = flag3
                  ? new Quaternionf().rotationY(-this.floatValue2)
                  : new Quaternionf().rotationY((float)(-this.floatValue2 + d8)).rotateX(this.floatValue3);
               this.z = new Pets.RenderState(
                  text2,
                  settings3.companionSurfaceFinish.getValue(),
                  flag2,
                  vec6,
                  cameraRenderState.pos.subtract(vec6).normalize(),
                  rotation2,
                  d2,
                  this.x,
                  d3,
                  d6,
                  this.doubleValue,
                  this.doubleValue2,
                  Math.max(this.doubleValue4, this.doubleValue3),
                  i3,
                  i4,
                  d7,
                  text4,
                  d9,
                  List.copyOf(this.snapshot2s),
                  point2
               );
            }
         }
      }
   }

   private static float wrapAngle(float f4) {
      return (float)Math.atan2(Math.sin(f4), Math.cos(f4));
   }

   public static double styleScale(String text5, double d10) {
      return d10 * (text5.equals("Tung Tung Tung Sahur") ? 1.2 : 1.0);
   }

   static boolean equals2(String text6) {
      return text6.equals("Tung Tung Tung Sahur");
   }

   public boolean isGlowing() {
      return this.isEnabled() ? this.z != null && this.z.glowStrength > 0.0 : false;
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag4) {
      if (this.isEnabled()) {
         Pets.RenderState renderState = this.z;
         if (renderState != null && (!flag4 || !(renderState.glowStrength <= 0.0))) {
            if (!flag4 && renderState.shadow != null) {
               effectGeometryRenderer.spriteAt(renderState.shadow, 0.18 * renderState.scale, 0.16 * renderState.scale, ColorMath.withAlpha(-16777216, renderState.shadowAlpha));
            }

            PetModelRenderer.render(effectGeometryRenderer, renderState, flag4);

            for (Pets.Snapshot2 snapshot22 : renderState.sparks) {
               double d11 = Math.clamp(1.0 - (renderState.time - snapshot22.birth) / snapshot22.lifetime, 0.0, 1.0);
               effectGeometryRenderer.quad(
                  snapshot22.point.x,
                  snapshot22.point.y + 0.08 * (1.0 - d11),
                  snapshot22.point.z,
                  0.035 * renderState.scale * d11 * snapshot22.scale,
                  renderState.time,
                  ColorMath.withAlpha(renderState.glow, d11 * d11 * renderState.glowStrength)
               );
            }
         }
      }
   }

   public boolean say(String text7, String text8, NotificationHud.Severity severity, long l3) {
      if (this.isEnabled()) {
         int i7 = switch (severity) {
            case WARNING -> -996986;
            case DANGER -> -1415819;
            default -> GuiTheme.intValue;
         };
         if (this.isRuntimeActive()
            && SharedRenderEffects.isEnabled()
            && !getMc().options.hudHidden
            && !(getMc().currentScreen instanceof ClickGuiScreen)
            && this.speechBubbles.getValue()
            && this.z != null
            && this.z.label != null
            && System.nanoTime() - this.longValue2 <= 250000000L) {
            this.snapshots.removeIf(arg3 -> arg3.title.equals(text7));
            if (this.snapshot != null && this.snapshot.title.equals(text7)) {
               this.snapshot = null;
            }

            this.snapshots.addLast(new Pets.Snapshot(text7, text8 == null ? "" : text8, i7, Math.max(0L, l3), severity));

            while (this.snapshots.size() > 4) {
               this.snapshots.removeFirst();
            }

            this.doubleValue4 = Math.max(this.doubleValue4, 0.6);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void dismissBubble(String text9) {
      this.snapshots.removeIf(arg4 -> arg4.title.equals(text9));
      if (this.snapshot != null && this.snapshot.title.equals(text9)) {
         this.snapshot = null;
      }
   }

   public void drawBubbles(DrawContext context) {
      if (this.isEnabled()) {
         Pets.RenderState renderState2 = this.z;
         if (this.isRuntimeActive() && this.speechBubbles.getValue() && renderState2 != null && renderState2.label != null) {
            long l4 = System.nanoTime();
            if (this.snapshot != null && (l4 - this.longValue) / 1000000L > this.snapshot.duration + 220L) {
               this.snapshot = null;
            }

            if (this.snapshot == null && !this.snapshots.isEmpty()) {
               this.snapshot = this.snapshots.removeFirst();
               this.longValue = l4;
            }

            if (this.snapshot != null) {
               double d12 = (l4 - this.longValue) / 1000000.0;
               double d13 = Math.clamp(d12 / 120.0, 0.0, 1.0) * (1.0 - Math.clamp((d12 - this.snapshot.duration) / 220.0, 0.0, 1.0));
               double d14 = Math.clamp(d12 / 220.0, 0.0, 1.0);
               double d15 = 1.0 + 2.70158 * Math.pow(d14 - 1.0, 3.0) + 1.70158 * Math.pow(d14 - 1.0, 2.0);
               String text10 = TextDrawing.truncateFont(this.snapshot.title, 220, TextDrawing.Font.MEDIUM);
               String text11 = TextDrawing.truncateFont(this.snapshot.text, 220, TextDrawing.Font.REGULAR);
               int i8 = Math.max(90, Math.max(TextDrawing.measure(text10, TextDrawing.Font.MEDIUM), TextDrawing.regularWidth(text11)) + 24);
               int i9 = Math.clamp((long)Math.round(renderState2.label.x() - i8 / 2.0F), 4, Math.max(4, getMc().getWindow().getScaledWidth() - i8 - 4));
               int i10 = Math.max(4, Math.round(renderState2.label.y()) - 42);
               context.getMatrices().pushMatrix();

               try {
                  context.getMatrices().translate(renderState2.label.x(), renderState2.label.y());
                  context.getMatrices().scale((float)d15, (float)d15);
                  context.getMatrices().translate(-renderState2.label.x(), -renderState2.label.y());
                  GuiTextureDrawing.fillRounded(context, i9, i10, i8, 34.0F, 7.0F, ColorMath.fade(-185207568, d13));
                  int i11 = Math.clamp((long)Math.round(renderState2.label.x()), i9 + 10, i9 + i8 - 10);

                  for (int i12 = 0; i12 < 6; i12++) {
                     context.fill(i11 - 5 + i12, i10 + 34 + i12, i11 + 5 - i12, i10 + 35 + i12, ColorMath.fade(-185207568, d13));
                  }

                  GuiTextureDrawing.fillRounded(context, i9 + 8, i10 + 9, 3.0F, 3.0F, 1.0F, ColorMath.fade(this.snapshot.color, d13));
                  TextDrawing.draw(context, text10, i9 + 16, i10 + 5, ColorMath.fade(-14539990, d13), TextDrawing.Font.MEDIUM);
                  TextDrawing.drawText(context, text11, i9 + 8, i10 + 19, ColorMath.fade(-11381667, d13));
               } finally {
                  context.getMatrices().popMatrix();
               }
            }
         }
      }
   }

   public record RenderState(
      String style,
      String finish,
      boolean realism,
      Vec3d center,
      Vec3d view,
      Quaternionf rotation,
      double scale,
      double time,
      double speed,
      double wings,
      double gazeYaw,
      double gazePitch,
      double reaction,
      int body,
      int glow,
      double glowStrength,
      Vec3d shadow,
      double shadowAlpha,
      List<Pets.Snapshot2> sparks,
      ScreenProjection.Point label
   ) {
   }

   private final class Settings {
      final ModeSetting companionSurfaceFinish;
      final BooleanSetting useTheFinishPalette;
      final ColorSetting mainCompanionColor;
      final NumberSetting magicGlowStrengthInPercent;
      final ColorSetting companionGlowColor;

      Settings(String text12, int i13, String... var4) {
         this.companionSurfaceFinish = Pets.this.addSetting(new ModeSetting(text12 + " finish", "Companion surface finish", var4[0], var4));
         this.useTheFinishPalette = Pets.this.addSetting(new BooleanSetting(text12 + " natural colours", "Use the finish palette", false));
         this.mainCompanionColor = Pets.this.addSetting(new ColorSetting(text12 + " colour", "Main companion color", -1459895));
         this.magicGlowStrengthInPercent = Pets.this.addSetting(new NumberSetting(text12 + " glow", "Magic glow strength in percent", i13, 0.0, 100.0, 5.0));
         this.companionGlowColor = Pets.this.addSetting(new ColorSetting(text12 + " glow colour", "Companion glow color", -1459895));
         this.companionSurfaceFinish.visibleWhen(() -> Pets.this.pet.is(text12) && !Pets.this.realism.getValue());
         this.useTheFinishPalette.visibleWhen(() -> this.companionSurfaceFinish.isVisible());
         this.mainCompanionColor.visibleWhen(() -> this.companionSurfaceFinish.isVisible() && !this.useTheFinishPalette.getValue());
         this.magicGlowStrengthInPercent.visibleWhen(() -> this.companionSurfaceFinish.isVisible());
         this.companionGlowColor.visibleWhen(() -> this.companionSurfaceFinish.isVisible() && this.magicGlowStrengthInPercent.getValue() > 0.0);
      }

      int bodyColor() {
         int i14;
         if (this.useTheFinishPalette.getValue()) {
            String text13 = this.companionSurfaceFinish.getValue();

            i14 = switch (text13) {
               case "Scales" -> -10252932;
               case "Obsidian" -> -13356471;
               case "Gold" -> -2247330;
               case "Energy" -> -5341185;
               case "Crystal" -> -6496791;
               case "Wisp" -> -2037525;
               case "Silk" -> -4412714;
               default -> -5054483;
            };
         } else {
            i14 = this.mainCompanionColor.getValue().equals(this.mainCompanionColor.getDefaultValue())
               ? GuiTheme.intValue
               : this.mainCompanionColor.getValue();
         }

         String text14 = this.companionSurfaceFinish.getValue();

         return switch (text14) {
            case "Gold" -> ColorMath.lerpColor(i14, -12168, 0.4);
            case "Obsidian" -> ColorMath.lerpColor(i14, -15724259, 0.65);
            case "Crystal" -> ColorMath.lerpColor(i14, -1639937, 0.25);
            case "Silk" -> ColorMath.lerpColor(i14, -1122056, 0.18);
            default -> i14;
         };
      }

      int glowColor() {
         return this.companionGlowColor.getValue().equals(this.companionGlowColor.getDefaultValue()) ? GuiTheme.intValue : this.companionGlowColor.getValue();
      }
   }

   private record Snapshot(String title, String text, int color, long duration, NotificationHud.Severity type) {
   }

   private record Snapshot2(Vec3d point, double birth, double lifetime, double scale) {
   }
}
