package com.larpclient.module;

import com.larpclient.BloomQuality;
import com.larpclient.ClientLog;
import com.larpclient.CosmeticSubmissionHandler;
import com.larpclient.DebugProfiler;
import com.larpclient.EffectDrawBuffers;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.HalloweenShockwaveGeometry;
import com.larpclient.KillAnimation;
import com.larpclient.KillAnimationEffects;
import com.larpclient.KillAnimationLimbs;
import com.larpclient.KillAnimationModel;
import com.larpclient.KillFadeTracker;
import com.larpclient.PumpkinRenderer;
import com.larpclient.RenderCamera;
import com.larpclient.RenderClock;
import com.larpclient.SahurBatRig;
import com.larpclient.SahurDanceRig;
import com.larpclient.SahurPetRenderer;
import com.larpclient.SharedRenderEffects;
import com.larpclient.WorldRaycast;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public final class KillFX extends Module {
   public static final int INT_VALUE = 4;
   private static KillFX x;
   private final ModeSetting style = this.addSetting(
      new ModeSetting(
         "Style",
         "Choose a finisher or vary each kill",
         "Random",
         "Random",
         "Execution",
         "Singularity",
         "Soul Pyre",
         "Star of David",
         "Tung Tung",
         "Tung Tung Floss"
      )
   );
   private final ModeSetting colors = this.addSetting(
      new ModeSetting("Colors", "Authored palettes, your theme or custom colors", "Style", "Style", "Theme", "Custom")
   );
   private final ColorSetting primaryColor = this.addSetting(new ColorSetting("Primary Color", "Main energy color", -10101505));
   private final ColorSetting secondaryColor = this.addSetting(new ColorSetting("Secondary Color", "Trail and impact color", -32547));
   private final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Use the shared world bloom pass", true));
   private final BooleanSetting sound = this.addSetting(new BooleanSetting("Sound", "Local windup and finishing cues", true));
   private final NumberSetting volume = this.addSetting(new NumberSetting("Volume", "Local sound volume", 0.55, 0.0, 1.0, 0.05));
   private final NumberSetting renderDistance = this.addSetting(new NumberSetting("Render Distance", "Maximum distance in blocks", 48.0, 8.0, 64.0, 4.0));
   private final KillFadeTracker killFadeTracker = new KillFadeTracker();
   private final KillAnimationModel z = new KillAnimationModel();
   private final ArrayList<KillFX.Owner> owners = new ArrayList<>();
   private List<KillFX.Snapshot2> snapshot2s = List.of();
   private Object lock;
   private Object lock2;
   private int intValue = -1;
   private int intValue2 = -1;
   private long longValue;
   private Vec3d vec3d;
   private static final RenderStateDataKey<KillFX.Snapshot> RENDER_STATE_DATA_KEY = RenderStateDataKey.create(() -> "Larp KillFX confirmed victim");

   public KillFX() {
      super("KillFX", "Play cinematic finishers when a player you damaged dies", Category.VISUALS, -1);
      x = this;
      this.primaryColor.visibleWhen(() -> this.colors.is("Custom"));
      this.secondaryColor.visibleWhen(() -> this.colors.is("Custom"));
      this.volume.visibleWhen(() -> this.sound.getValue());
      this.style.onChanged(arg -> {
         this.reset();
         ClientLog.info("KillFX", "Style changed: {}; active finishers cleared", arg);
      });
   }

   public static KillFX getX() {
      return x;
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.style, this.colors, this.primaryColor, this.secondaryColor);
   }

   public Setting<?> getStyle2() {
      return this.style;
   }

   public List<Setting<?>> effectSettings() {
      return List.of(this.bloom, this.sound, this.volume);
   }

   public List<Setting<?>> getRenderDistance() {
      return List.of(this.renderDistance);
   }

   public String styleName() {
      String text = this.style.getValue();

      return switch (text) {
         case "Execution" -> "Lifts the victim into a double helix, slices the body and drops the skinned pieces onto terrain.";
         case "Singularity" -> "Twists the body into a collapsing star vortex, then releases a sharp ring of light.";
         case "Soul Pyre" -> "Burns the skin away in glowing fragments while spiralling soul embers rise from the body.";
         case "Star of David" -> "Lifts the body and turns its six skinned parts into two interlocking triangles facing your view.";
         case "Tung Tung" -> "Summons a towering Tung Tung Sahur, who raises his wooden bat and slams the victim to the ground.";
         case "Tung Tung Floss" -> "Sahur crouches, jumps onto the fallen player and dances the Floss with swinging arms and counter-swaying hips.";
         default -> "Varies between all finishers without repeating the last animation.";
      };
   }

   @Override
   public void onEnable() {
      this.reset();
      ClientLog.info("KillFX", "Enabled: {}; server death events only, four detached finishers maximum", this.style.getValue());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   public void reset() {
      this.killFadeTracker.clear();
      this.owners.clear();
      this.snapshot2s = List.of();
      this.z.reset();
      this.lock = this.lock2 = null;
      this.vec3d = null;
      this.intValue = -1;
   }

   private boolean isReady() {
      MinecraftClient client2 = getMc();
      if (this.isActive() && client2.world != null && client2.player != null) {
         if (this.lock != client2.world
            || this.lock2 != client2.player
            || this.intValue != BloomQuality.intValue
            || this.vec3d != null && this.vec3d.squaredDistanceTo(client2.player.getEntityPos()) > 256.0) {
            this.reset();
            this.lock = client2.world;
            this.lock2 = client2.player;
            this.intValue = BloomQuality.intValue;
         }

         this.vec3d = client2.player.getEntityPos();
         return true;
      } else {
         this.reset();
         return false;
      }
   }

   public void onEntityDamage(EntityDamageS2CPacket entityDamageS2CPacket) {
      if (this.isEnabled() && this.isReady()) {
         MinecraftClient client3 = getMc();
         Entity entity2 = client3.world.getEntityById(entityDamageS2CPacket.entityId());
         if (entity2 instanceof PlayerEntity && entity2 != client3.player) {
            this.killFadeTracker.mark(entity2, entityDamageS2CPacket.sourceCauseId() == client3.player.getId(), RenderClock.tickSeconds());
         }
      }
   }

   public void onEntityStatus(EntityStatusS2CPacket entityStatusS2CPacket) {
      if (this.isEnabled() && this.isReady()) {
         MinecraftClient client4 = getMc();
         if (entityStatusS2CPacket.getEntity(client4.world) instanceof AbstractClientPlayerEntity abstractClientPlayerEntity2 && abstractClientPlayerEntity2 != client4.player) {
            if (entityStatusS2CPacket.getStatus() == 35) {
               this.killFadeTracker.forget(abstractClientPlayerEntity2);
               this.owners.removeIf(arg2 -> arg2.abstractClientPlayerEntity == abstractClientPlayerEntity2);
               this.snapshot2s = this.snapshot2s.stream().filter(arg2 -> arg2.owner.abstractClientPlayerEntity != abstractClientPlayerEntity2).toList();
            } else if (entityStatusS2CPacket.getStatus() == 3
               && this.killFadeTracker.isFading(abstractClientPlayerEntity2, RenderClock.tickSeconds())
               && !(abstractClientPlayerEntity2.getEntityPos().squaredDistanceTo(client4.player.getEntityPos()) > this.renderDistance.getValue() * this.renderDistance.getValue())) {
               KillAnimation.Style style2 = Halloween.isActive() ? KillAnimation.Style.SOUL_PYRE : this.getStyle();
               int i = style2 == KillAnimation.Style.SOUL_PYRE ? -19633 : (style2 == KillAnimation.Style.SINGULARITY ? -5144321 : -10101505);
               int i2 = style2 == KillAnimation.Style.SOUL_PYRE ? -8915729 : (style2 == KillAnimation.Style.SINGULARITY ? -8328705 : -32547);
               if (style2 == KillAnimation.Style.STAR_OF_DAVID) {
                  i = -8474625;
                  i2 = -1444097;
               }

               if (style2 == KillAnimation.Style.TUNG_TUNG || style2 == KillAnimation.Style.TUNG_TUNG_FLOSS) {
                  i = -18594;
                  i2 = -5188;
               }

               if (this.colors.is("Custom")) {
                  i = this.primaryColor.getValue();
                  i2 = this.secondaryColor.getValue();
               } else if (this.colors.is("Theme")) {
                  i = GuiTheme.intValue;
                  i2 = GuiTheme.intValue2;
               }

               long l = abstractClientPlayerEntity2.getUuid().getMostSignificantBits() ^ abstractClientPlayerEntity2.getUuid().getLeastSignificantBits() ^ ++this.longValue;
               double d = Halloween.isActive()
                  ? Math.atan2(client4.player.getX() - abstractClientPlayerEntity2.getX(), client4.player.getZ() - abstractClientPlayerEntity2.getZ())
                  : Math.toRadians(abstractClientPlayerEntity2.bodyYaw);
               KillAnimation killAnimation2 = new KillAnimation(
                  style2, abstractClientPlayerEntity2.getEntityPos(), d, RenderClock.tickSeconds(), l, abstractClientPlayerEntity2.getSkin().model() == PlayerSkinType.SLIM
               );
               if (this.owners.size() >= 4) {
                  this.owners.removeFirst();
               }

               KillFX.Owner owner2 = new KillFX.Owner(abstractClientPlayerEntity2, killAnimation2, i, i2, this.bloom.getValue(), this.sound.getValue(), this.volume.getValue());
               owner2.flag5 = Halloween.isActive();
               this.owners.add(owner2);
               if (!owner2.flag5) {
                  this.playSound(
                     owner2,
                     style2 == KillAnimation.Style.SOUL_PYRE
                        ? SoundEvents.ITEM_FIRECHARGE_USE
                        : (
                           style2 == KillAnimation.Style.TUNG_TUNG_FLOSS
                              ? SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP
                              : (style2 == KillAnimation.Style.TUNG_TUNG ? SoundEvents.ENTITY_IRON_GOLEM_ATTACK : SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE)
                        ),
                     0.8F
                  );
               }

               ClientLog.debug(
                  "KillFX", "Confirmed player death: id={}, style={}, source=recent observed server damage", abstractClientPlayerEntity2.getId(), owner2.flag5 ? "Soul Harvest" : style2
               );
            }
         }
      }
   }

   private KillAnimation.Style getStyle() {
      if (!this.style.is("Random")) {
         String text2 = this.style.getValue();

         return switch (text2) {
            case "Execution" -> KillAnimation.Style.EXECUTION;
            case "Singularity" -> KillAnimation.Style.SINGULARITY;
            case "Star of David" -> KillAnimation.Style.STAR_OF_DAVID;
            case "Tung Tung" -> KillAnimation.Style.TUNG_TUNG;
            case "Tung Tung Floss" -> KillAnimation.Style.TUNG_TUNG_FLOSS;
            default -> KillAnimation.Style.SOUL_PYRE;
         };
      } else {
         int i3 = KillAnimation.Style.values().length;
         int i4 = Math.floorMod(this.longValue * 31L + Double.doubleToLongBits(RenderClock.tickSeconds()), i3);
         if (i4 == this.intValue2) {
            i4 = (i4 + 1) % i3;
         }

         this.intValue2 = i4;
         return KillAnimation.Style.values()[i4];
      }
   }

   public void tick() {
      if (this.isEnabled() && this.isReady()) {
         MinecraftClient client5 = getMc();
         double d2 = RenderClock.tickSeconds();
         this.killFadeTracker.prune(d2, arg4 -> arg4 instanceof Entity entity3 && !entity3.isRemoved() && entity3.getEntityWorld() == client5.world);
         this.owners
            .removeIf(
               arg3 -> (arg3.flag5 ? d2 - arg3.killAnimation.doubleValue2 >= 2.2 : arg3.killAnimation.isFinished(d2))
                  || arg3.flag5 && !Halloween.isActive()
                  || !arg3.flag5 && !this.isRuntimeActive()
                  || arg3.flag4 && !arg3.abstractClientPlayerEntity.isRemoved() && arg3.abstractClientPlayerEntity.isAlive()
            );

         for (KillFX.Owner owner3 : this.owners) {
            owner3.flag4 = owner3.flag4 | !owner3.abstractClientPlayerEntity.isAlive();
            if (owner3.flag5) {
               if (!owner3.flag3 && d2 - owner3.killAnimation.doubleValue2 >= 0.78) {
                  owner3.flag3 = true;
                  ClientLog.debug(
                     "Halloween", "Pumpkin smash impact: victim={}, age={}s", owner3.abstractClientPlayerEntity.getId(), d2 - owner3.killAnimation.doubleValue2
                  );
               }
            } else {
               owner3.killAnimation.tick(d2, (arg4, entity3) -> WorldRaycast.cast(client5.world, arg4, entity3));
               double d3 = owner3.killAnimation.style == KillAnimation.Style.EXECUTION
                  ? 0.85
                  : (
                     owner3.killAnimation.style == KillAnimation.Style.SINGULARITY
                        ? 1.9
                        : (
                           owner3.killAnimation.style == KillAnimation.Style.TUNG_TUNG_FLOSS
                              ? 1.62
                              : (
                                 owner3.killAnimation.style == KillAnimation.Style.TUNG_TUNG
                                    ? 1.56
                                    : (owner3.killAnimation.style == KillAnimation.Style.STAR_OF_DAVID ? 1.85 : 1.25)
                              )
                        )
                  );
               if (!owner3.flag3 && d2 - owner3.killAnimation.doubleValue2 >= d3) {
                  owner3.flag3 = true;
                  this.playSound(
                     owner3,
                     owner3.killAnimation.style == KillAnimation.Style.EXECUTION
                        ? SoundEvents.ITEM_TRIDENT_THUNDER.value()
                        : (
                           owner3.killAnimation.style == KillAnimation.Style.SINGULARITY
                              ? SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value()
                              : (
                                 owner3.killAnimation.style == KillAnimation.Style.TUNG_TUNG_FLOSS
                                    ? SoundEvents.ENTITY_PLAYER_BIG_FALL
                                    : (
                                       owner3.killAnimation.style == KillAnimation.Style.TUNG_TUNG
                                          ? SoundEvents.BLOCK_ANVIL_LAND
                                          : (
                                             owner3.killAnimation.style == KillAnimation.Style.STAR_OF_DAVID
                                                ? SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE
                                                : SoundEvents.BLOCK_BEACON_DEACTIVATE
                                          )
                                    )
                              )
                        ),
                     1.25F
                  );
               }
            }
         }
      }
   }

   private void playSound(KillFX.Owner owner4, SoundEvent soundEvent, float f) {
      if (owner4.flag2 && !(owner4.doubleValue <= 0.0) && getMc().world != null) {
         Vec3d vec = owner4.killAnimation.vec3d;
         float f2 = (float)owner4.doubleValue;
         getMc().world.playSoundClient(vec.x, vec.y, vec.z, soundEvent, SoundCategory.PLAYERS, f2, f, false);
      }
   }

   public void prepare(CameraRenderState cameraRenderState) {
      if (this.isEnabled()) {
         Vec3d vec2 = cameraRenderState.pos;
         this.snapshot2s = List.of();
         if (this.isReady() && !this.owners.isEmpty()) {
            Vector3f vec3 = cameraRenderState.orientation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
            Vector3f vec4 = cameraRenderState.orientation.transform(new Vector3f(0.0F, 1.0F, 0.0F));
            Vec3d vec5 = new Vec3d(vec3.x, vec3.y, vec3.z);
            Vec3d vec6 = new Vec3d(vec4.x, vec4.y, vec4.z);
            this.z.initModel();
            ArrayList list = new ArrayList();

            for (KillFX.Owner owner5 : this.owners) {
               if (!(owner5.killAnimation.vec3d.squaredDistanceTo(vec2) > this.renderDistance.getValue() * this.renderDistance.getValue())) {
                  if (owner5.flag5) {
                     if (Halloween.isActive()) {
                        double d5 = RenderClock.getTime() - owner5.killAnimation.doubleValue2;
                        Vec3d vec7 = owner5.killAnimation.vec3d;
                        if (RenderCamera.getY() == null
                           || RenderCamera.getY().isVisible(new Box(vec7.x - 3.5, vec7.y, vec7.z - 3.5, vec7.x + 3.5, vec7.y + 5.6, vec7.z + 3.5))) {
                           PumpkinRenderer.load();
                           if (owner5.playerEntityRenderState == null) {
                              if (CosmeticSubmissionHandler.renderStateOf(owner5.abstractClientPlayerEntity, 1.0F) instanceof PlayerEntityRenderState playerEntityRenderState3) {
                                 owner5.playerEntityRenderState = playerEntityRenderState3;
                              } else {
                                 ClientLog.errorOnce(
                                    "Halloween", "Victim skin unavailable; keeping native corpse while the intact pumpkin and wave render", null
                                 );
                              }
                           }

                           KillAnimation.LimbPose[] limbPoses3 = owner5.playerEntityRenderState == null
                              ? null
                              : HalloweenShockwaveGeometry.limbPoses(owner5.killAnimation, d5);
                           list.add(
                              new KillFX.Snapshot2(
                                 owner5,
                                 owner5.playerEntityRenderState,
                                 limbPoses3,
                                 d5,
                                 vec2,
                                 null,
                                 null,
                                 null,
                                 HalloweenShockwaveGeometry.soul(vec7, owner5.killAnimation.doubleValue, d5, Halloween.getHalloween().intensity()),
                                 this.intValue
                              )
                           );
                        }
                     }
                  } else {
                     if (owner5.playerEntityRenderState == null) {
                        if (!(CosmeticSubmissionHandler.renderStateOf(owner5.abstractClientPlayerEntity, 1.0F) instanceof PlayerEntityRenderState playerEntityRenderState2)) {
                           ClientLog.errorOnce("KillFX", "Native avatar snapshot unavailable; leaving original corpse visible", null);
                           continue;
                        }

                        owner5.playerEntityRenderState = playerEntityRenderState2;
                     }

                     double d4 = Math.max(0.0, RenderClock.getTime() - owner5.killAnimation.doubleValue2);
                     KillAnimationLimbs.Basis basis2 = owner5.killAnimation.style == KillAnimation.Style.STAR_OF_DAVID
                        ? KillAnimationLimbs.basis(KillAnimationLimbs.bodyCenter(owner5.killAnimation, d4), vec2, vec5, vec6)
                        : KillAnimationLimbs.BASIS;
                     KillAnimation.LimbPose[] limbPoses2 = new KillAnimation.LimbPose[6];

                     for (int i5 = 0; i5 < limbPoses2.length; i5++) {
                        limbPoses2[i5] = owner5.killAnimation.limbPose(i5, d4, RenderClock.getTickDelta(), basis2);
                     }

                     SahurBatRig.Frame frame3 = null;
                     SahurDanceRig.Frame frame2 = null;
                     if (owner5.killAnimation.style == KillAnimation.Style.TUNG_TUNG) {
                        SahurPetRenderer.init();
                        if (owner5.sahurBatRig == null) {
                           owner5.sahurBatRig = new SahurBatRig(SahurPetRenderer.getMesh());
                           ClientLog.debug("KillFX", "Tung Tung ready: shared Sahur mesh, height={} blocks, articulated bat strike at {}s", 3.6, 1.56);
                        }

                        frame3 = owner5.sahurBatRig.frame(owner5.killAnimation, d4, vec2);
                     }

                     if (owner5.killAnimation.style == KillAnimation.Style.TUNG_TUNG_FLOSS) {
                        SahurPetRenderer.init();
                        if (owner5.sahurDanceRig == null) {
                           owner5.sahurDanceRig = new SahurDanceRig(SahurPetRenderer.getMesh());
                           ClientLog.debug("KillFX", "Tung Tung Floss ready: articulated jump, landing at {}s, four Floss cycles, expiry={}s", 1.62, 7.5);
                        }

                        frame2 = owner5.sahurDanceRig.frame(owner5.killAnimation, d4, vec2);
                     }

                     list.add(new KillFX.Snapshot2(owner5, owner5.playerEntityRenderState, limbPoses2, d4, vec2, basis2, frame3, frame2, null, this.intValue));
                  }
               }
            }

            this.snapshot2s = List.copyOf(list);
         }
      }
   }

   public void capture(Entity entity4, EntityRenderState entityRenderState) {
      if (this.isEnabled() && this.isActive() && entity4.getEntityWorld() == this.lock) {
         for (KillFX.Owner owner6 : this.owners) {
            if (owner6.abstractClientPlayerEntity == entity4) {
               entityRenderState.setData(RENDER_STATE_DATA_KEY, new KillFX.Snapshot(entity4, this.lock, this.intValue));
               return;
            }
         }
      }
   }

   public boolean isHidden(EntityRenderState entityRenderState2) {
      if (!this.isEnabled()) {
         return false;
      } else if (this.isActive() && SharedRenderEffects.isEnabled() && SharedRenderEffects.needsInit("KillFX") && !CosmeticSubmissionHandler.isCapturing()) {
         KillFX.Snapshot snapshot2 = (KillFX.Snapshot)entityRenderState2.getData(RENDER_STATE_DATA_KEY);
         if (snapshot2 != null && snapshot2.world == getMc().world && snapshot2.generation == BloomQuality.intValue) {
            for (KillFX.Snapshot2 snapshot22 : this.snapshot2s) {
               if (snapshot22.skin != null
                  && snapshot22.parts != null
                  && snapshot22.owner.abstractClientPlayerEntity == snapshot2.victim
                  && this.owners.contains(snapshot22.owner)
                  && snapshot22.generation == snapshot2.generation
                  && (snapshot22.age < 0.25 || entityRenderState2 instanceof LivingEntityRenderState livingEntityRenderState && livingEntityRenderState.deathTime > 0.0F)) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean isActive() {
      return this.isRuntimeActive() || Halloween.isActive();
   }

   public boolean hasPumpkin() {
      return this.isEnabled()
         ? this.isActive()
            && this.snapshot2s
               .stream()
               .anyMatch(arg5 -> arg5.soul != null ? arg5.soul.pumpkin() != null && Halloween.getHalloween().intensity().isEnabled() : arg5.owner.flag)
         : false;
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, MatrixStack matrices, EffectDrawBuffers effectDrawBuffers, boolean flag6) {
      if (this.isEnabled() && this.isActive()) {
         long l2 = DebugProfiler.startTimer();

         try {
            for (KillFX.Snapshot2 snapshot23 : this.snapshot2s) {
               if (snapshot23.soul != null) {
                  if (Halloween.isActive() && snapshot23.generation == BloomQuality.intValue && (!flag6 || Halloween.getHalloween().intensity().isEnabled())) {
                     if (!flag6 && snapshot23.skin != null && snapshot23.parts != null) {
                        this.z.render(snapshot23.skin, snapshot23.owner.killAnimation, snapshot23.parts, snapshot23.camera, matrices, effectDrawBuffers, -1, false);
                     }

                     HalloweenShockwaveGeometry.render(effectGeometryRenderer, matrices, effectDrawBuffers, snapshot23.soul, snapshot23.camera, flag6);
                  }
               } else if (snapshot23.generation == BloomQuality.intValue && (!flag6 || snapshot23.owner.flag)) {
                  this.z.render(snapshot23.skin, snapshot23.owner.killAnimation, snapshot23.parts, snapshot23.camera, matrices, effectDrawBuffers, snapshot23.owner.intValue, flag6);
                  if (!flag6 && snapshot23.strike != null) {
                     SahurPetRenderer.renderColored(matrices, effectDrawBuffers, snapshot23.strike.transform(), snapshot23.strike.vertices(), snapshot23.strike.colors(), snapshot23.strike.opacity());
                  }

                  if (!flag6 && snapshot23.floss != null) {
                     SahurPetRenderer.renderColored(matrices, effectDrawBuffers, snapshot23.floss.transform(), snapshot23.floss.vertices(), snapshot23.floss.colors(), snapshot23.floss.opacity());
                  }

                  KillAnimationEffects.render(
                     effectGeometryRenderer,
                     snapshot23.owner.killAnimation,
                     snapshot23.parts,
                     snapshot23.age,
                     snapshot23.owner.intValue,
                     snapshot23.owner.intValue2,
                     flag6,
                     snapshot23.starPlane,
                     snapshot23.strike,
                     snapshot23.floss
                  );
               }
            }
         } finally {
            DebugProfiler.addSample("KillFX", l2);
         }
      }
   }

   private static final class Owner {
      final AbstractClientPlayerEntity abstractClientPlayerEntity;
      final KillAnimation killAnimation;
      final int intValue;
      final int intValue2;
      final boolean flag;
      final boolean flag2;
      final double doubleValue;
      PlayerEntityRenderState playerEntityRenderState;
      SahurBatRig sahurBatRig;
      SahurDanceRig sahurDanceRig;
      boolean flag3;
      boolean flag4;
      boolean flag5;

      Owner(AbstractClientPlayerEntity abstractClientPlayerEntity3, KillAnimation killAnimation3, int i6, int i7, boolean flag7, boolean flag8, double d6) {
         this.abstractClientPlayerEntity = abstractClientPlayerEntity3;
         this.killAnimation = killAnimation3;
         this.intValue = i6;
         this.intValue2 = i7;
         this.flag = flag7;
         this.flag2 = flag8;
         this.doubleValue = d6;
      }
   }

   private record Snapshot(Object victim, Object world, int generation) {
   }

   private record Snapshot2(
      KillFX.Owner owner,
      PlayerEntityRenderState skin,
      KillAnimation.LimbPose[] parts,
      double age,
      Vec3d camera,
      KillAnimationLimbs.Basis starPlane,
      SahurBatRig.Frame strike,
      SahurDanceRig.Frame floss,
      HalloweenShockwaveGeometry.Soul soul,
      int generation
   ) {
   }
}
