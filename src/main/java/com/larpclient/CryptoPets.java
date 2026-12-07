package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.Category;
import com.larpclient.module.Module;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Quaternionf;

public final class CryptoPets extends Module {
   public static final int INT_VALUE = 12;
   private static CryptoPets cryptoPets;
   private final Map<BitcoinPetMesh.Kind, BooleanSetting> booleanSettingByKind = new LinkedHashMap<>();
   private final NumberSetting count = this.addSetting(new NumberSetting("Count", "How many coins circle you", 4.0, 1.0, 12.0, 1.0));
   private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Coin size", 1.3, 0.5, 2.5, 0.05));
   private final NumberSetting radius = this.addSetting(new NumberSetting("Radius", "Distance from you in blocks", 1.2, 0.6, 3.0, 0.05));
   private final NumberSetting orbitSpeed = this.addSetting(new NumberSetting("Orbit speed", "How fast the ring turns", 1.0, 0.0, 3.0, 0.05));
   private final BooleanSetting sparkleTrail = this.addSetting(new BooleanSetting("Sparkle trail", "Sparks follow each coin", true));
   private final BooleanSetting inFirstPerson = this.addSetting(new BooleanSetting("In first person", "Show the coins in first person", true));
   private Object lock;
   private Object lock2;
   private final double[] doubles = new double[12];
   private final double[] doubles2 = new double[12];
   private double doubleValue;
   private double doubleValue2 = 1.0;
   private double doubleValue3;
   private double doubleValue4;
   private double doubleValue5;
   private boolean flag;
   private boolean flag2;
   private final ArrayDeque<CryptoPets.Snapshot> snapshots = new ArrayDeque<>();
   private final Random random = new Random(1129470288L);
   private CryptoPets.Snapshot3 snapshot3;

   public CryptoPets() {
      super("Crypto Pets", "Spinning crypto coins that circle you", Category.RENDER, -1);
      cryptoPets = this;

      for (BitcoinPetMesh.Kind kind2 : BitcoinPetMesh.KINDS) {
         this.booleanSettingByKind.put(kind2, this.addSetting(new BooleanSetting(kind2.style(), "Include " + kind2.style() + " coins", true)));
      }
   }

   public static CryptoPets getCryptoPets() {
      return cryptoPets;
   }

   public List<Setting<?>> coinToggles() {
      return List.copyOf(this.booleanSettingByKind.values());
   }

   public List<Setting<?>> getCoinSettings() {
      return List.of(this.count, this.size, this.radius, this.orbitSpeed, this.sparkleTrail, this.inFirstPerson);
   }

   @Override
   public void onEnable() {
      this.reset();
      ClientLog.debug("Pets", "Crypto Pets activated: {} coins", this.count.getValue().intValue());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   public void reset() {
      this.snapshot3 = null;
      this.lock = this.lock2 = null;
      this.snapshots.clear();
      this.doubleValue5 = 0.0;
      this.doubleValue3 = this.doubleValue = 0.0;
      this.doubleValue2 = 1.0;
      this.flag = this.flag2 = false;
      Arrays.fill(this.doubles, 0.0);
      Arrays.fill(this.doubles2, 0.0);
      this.doubleValue4 = RenderClock.getTime();
      this.random.setSeed(1129470288L);
   }

   private List<BitcoinPetMesh.Kind> enabledKinds() {
      ArrayList list = new ArrayList();
      this.booleanSettingByKind.forEach((arg2, arg) -> {
         if (arg.getValue()) {
            list.add(arg2);
         }
      });
      return list;
   }

   public void tick(float f, CameraRenderState cameraRenderState) {
      if (this.isEnabled()) {
         this.snapshot3 = null;
         if (this.isRuntimeActive() && this.isInGame()) {
            MinecraftClient client2 = getMc();
            if (this.lock != client2.world || this.lock2 != client2.player) {
               this.reset();
               this.lock = client2.world;
               this.lock2 = client2.player;
            }

            double d = Math.clamp(RenderClock.getTime() - this.doubleValue4, 0.0, 0.1);
            this.doubleValue4 = RenderClock.getTime();
            this.doubleValue3 += d;
            List list2 = this.enabledKinds();
            int i = list2.isEmpty() ? 0 : this.count.getValue().intValue();
            double d2 = this.flag2 ? 1.0 - Math.exp(-6.0 * d) : 1.0;

            for (int i2 = 0; i2 < 12; i2++) {
               if (i2 < i) {
                  this.doubles[i2] = this.doubles[i2] + ((Math.PI * 2) * i2 / i - this.doubles[i2]) * d2;
               }

               this.doubles2[i2] = this.doubles2[i2] + ((i2 < i ? 1 : 0) - this.doubles2[i2]) * d2;
            }

            this.flag2 = true;
            this.doubleValue = (this.doubleValue + d * this.orbitSpeed.getValue() * 0.9) % (Math.PI * 2);
            if (client2.player.handSwinging && !this.flag) {
               this.doubleValue2 = 0.0;
            }

            this.flag = client2.player.handSwinging;
            this.doubleValue2 = Math.min(1.0, this.doubleValue2 + d / 0.65);
            this.snapshots.removeIf(arg3 -> this.doubleValue3 - arg3.birth > arg3.lifetime);
            if (!this.sparkleTrail.getValue()) {
               this.snapshots.clear();
               this.doubleValue5 = 0.0;
            }

            int i4 = client2.options.getPerspective().isFirstPerson() && !this.inFirstPerson.getValue() ? 0 : 1;
            if (i4 != 0 && !list2.isEmpty()) {
               BitcoinPetMesh.load();
               Vec3d vec = client2.player.getCameraPosVec(f);
               double d3 = this.doubleValue2 < 1.0 ? (1.0 - Math.pow(1.0 - this.doubleValue2, 3.0)) * Math.PI * 2.0 : 0.0;
               ArrayList list3 = new ArrayList();

               for (int i3 = 0; i3 < 12; i3++) {
                  if (!(this.doubles2[i3] < 0.01)) {
                     BitcoinPetMesh.Kind kind3 = (BitcoinPetMesh.Kind)list2.get(i3 % list2.size());
                     double d4 = scale(kind3, this.size.getValue()) * this.doubles2[i3];
                     double d5 = this.doubleValue + this.doubles[i3];
                     Vec3d vec2 = vec.add(
                        Math.cos(d5) * this.radius.getValue(),
                        -0.35 + Math.sin(this.doubleValue3 * 2.1 + i3 * 1.7) * 0.06,
                        Math.sin(d5) * this.radius.getValue()
                     );
                     BlockHitResult blockHitResult = client2.world.raycast(new RaycastContext(vec, vec2, ShapeType.COLLIDER, FluidHandling.NONE, client2.player));
                     if (blockHitResult.getType() == Type.BLOCK) {
                        vec2 = blockHitResult.getPos().subtract(vec2.subtract(vec).normalize().multiply(0.3 * d4));
                     }

                     BlockHitResult blockHitResult2 = client2.world
                        .raycast(new RaycastContext(vec2, vec2.add(0.0, -4.5, 0.0), ShapeType.COLLIDER, FluidHandling.ANY, client2.player));
                     Vec3d vec3 = blockHitResult2.getType() == Type.BLOCK ? blockHitResult2.getPos().add(0.0, 0.012, 0.0) : null;
                     double d6 = vec3 == null ? 0.0 : Math.pow(Math.max(0.0, 1.0 - (vec2.y - vec3.y) / 4.5), 2.0) * 0.4 * this.doubles2[i3];
                     Quaternionf rotation2 = new Quaternionf().rotationY((float)((this.doubleValue3 * 1.6 + i3 * 0.9 + d3) % (Math.PI * 2)));
                     list3.add(new CryptoPets.Snapshot2(kind3, vec2, rotation2, d4, vec3, d6));
                     if (this.sparkleTrail.getValue() && d > 0.0 && this.random.nextDouble() < d * 15.0) {
                        Vec3d vec4 = vec2.add(
                           this.random.nextGaussian() * 0.06 * d4, this.random.nextGaussian() * 0.06 * d4, this.random.nextGaussian() * 0.06 * d4
                        );
                        this.snapshots
                           .addLast(
                              new CryptoPets.Snapshot(
                                 vec4, this.doubleValue3, 0.8 + this.random.nextDouble() * 0.8, 0.8 + this.random.nextDouble() * 0.8, kind3.spark()
                              )
                           );

                        while (this.snapshots.size() > 96) {
                           this.snapshots.removeFirst();
                        }
                     }
                  }
               }

               this.snapshot3 = new CryptoPets.Snapshot3(
                  List.copyOf(list3), this.doubleValue3, this.sparkleTrail.getValue() ? 0.5 : 0.0, List.copyOf(this.snapshots)
               );
            }
         }
      }
   }

   public static double scale(BitcoinPetMesh.Kind kind4, double d7) {
      return d7 * kind4.scale();
   }

   public boolean hasCoins() {
      return this.isEnabled() ? this.snapshot3 != null && this.snapshot3.glowStrength > 0.0 && !this.snapshot3.coins.isEmpty() : false;
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag3) {
      if (this.isEnabled()) {
         CryptoPets.Snapshot3 snapshot32 = this.snapshot3;
         if (snapshot32 != null && (!flag3 || !(snapshot32.glowStrength <= 0.0))) {
            for (CryptoPets.Snapshot2 snapshot2 : snapshot32.coins) {
               if (!flag3) {
                  if (snapshot2.shadow != null) {
                     effectGeometryRenderer.spriteAt(snapshot2.shadow, 0.18 * snapshot2.scale, 0.16 * snapshot2.scale, ColorMath.withAlpha(-16777216, snapshot2.shadowAlpha));
                  }

                  BitcoinPetMesh.renderAt(effectGeometryRenderer, snapshot2.kind, snapshot2.center, snapshot2.rotation, (float)snapshot2.scale);
               }
            }

            for (CryptoPets.Snapshot snapshot : snapshot32.sparks) {
               double d8 = Math.clamp(1.0 - (snapshot32.time - snapshot.birth) / snapshot.lifetime, 0.0, 1.0);
               effectGeometryRenderer.quad(
                  snapshot.point.x,
                  snapshot.point.y + 0.08 * (1.0 - d8),
                  snapshot.point.z,
                  0.035 * this.size.getValue() * d8 * snapshot.scale,
                  snapshot32.time,
                  ColorMath.withAlpha(snapshot.color, d8 * d8 * snapshot32.glowStrength)
               );
            }
         }
      }
   }

   private record Snapshot(Vec3d point, double birth, double lifetime, double scale, int color) {
   }

   public record Snapshot2(BitcoinPetMesh.Kind kind, Vec3d center, Quaternionf rotation, double scale, Vec3d shadow, double shadowAlpha) {
   }

   public record Snapshot3(List<CryptoPets.Snapshot2> coins, double time, double glowStrength, List<CryptoPets.Snapshot> sparks) {
   }
}
