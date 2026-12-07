package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.CosmeticSubmissionHandler;
import com.larpclient.DebugProfiler;
import com.larpclient.DragonWingMesh;
import com.larpclient.DragonWingRenderer;
import com.larpclient.EffectDrawBuffers;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.LarpClient;
import com.larpclient.RenderClock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class Wings extends Module {
   public static final String TEXT = "Luminous";
   public static final String TEXT2 = "Ender Dragon";
   private static Wings wings;
   private final BooleanSetting self = this.addSetting(new BooleanSetting("Self", "Show your wings in third person", true));
   private final BooleanSetting friends = this.addSetting(new BooleanSetting("Friends", "Show wings on friends", true));
   private final BooleanSetting others = this.addSetting(new BooleanSetting("Others", "Show wings on other players", false));
   private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Wing size", 1.0, 0.75, 1.35, 0.05));
   private final BooleanSetting customColors = this.addSetting(new BooleanSetting("Custom Colors", "Cycle between your two colors", true));
   private final ColorSetting color1 = this.addSetting(new ColorSetting("Color 1", "First wing color", -52586));
   private final ColorSetting color2 = this.addSetting(new ColorSetting("Color 2", "Second wing color", -13461761));
   private final ModeSetting style = this.addSetting(new ModeSetting("Style", "Wing design", "Luminous", "Luminous", "Ender Dragon"));
   private final ColorSetting dragonColor = this.addSetting(
      new ColorSetting("Dragon Color", "Tints the Ender Dragon texture; white keeps it vanilla and alpha sets opacity", -1)
   );
   public static final int INT_VALUE = 32;
   private List<Wings.LeftRight> leftRights = List.of();
   private List<Wings.Snapshot> snapshots = List.of();
   private final IdentityHashMap<Object, DragonWingMesh.FlapState> flapStateByObject = new IdentityHashMap<>();
   private ClientWorld clientWorld;
   private ClientWorld clientWorld2;
   private DragonWingRenderer.ModelParts modelParts;
   private final MatrixStack matrixStack = new MatrixStack();
   private final MatrixStack matrixStack2 = new MatrixStack();

   public Wings() {
      super("Wings", "Wear luminous membrane wings or Ender Dragon wings", Category.VISUALS, -1);
      wings = this;
      this.customColors.visibleWhen(() -> this.style.is("Luminous"));
      this.color1.visibleWhen(() -> this.style.is("Luminous") && this.customColors.getValue());
      this.color2.visibleWhen(() -> this.style.is("Luminous") && this.customColors.getValue());
      this.dragonColor.visibleWhen(() -> this.style.is("Ender Dragon"));
      this.style.onChanged(arg -> ClientLog.info("Wings", "Style={}", arg));
   }

   public static Wings getWings() {
      return wings;
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.self, this.friends, this.others);
   }

   public List<Setting<?>> appearanceSettings() {
      return List.of(this.style, this.size, this.customColors, this.color1, this.color2, this.dragonColor);
   }

   public boolean isDragon() {
      return this.isEnabled() ? this.style.is("Ender Dragon") : false;
   }

   public Wings.WingsData getWingsData() {
      if (this.isEnabled()) {
         if (!this.isOperational() || !this.self.getValue()) {
            return null;
         } else if (this.isDragon()) {
            return this.dragonColor.getValue() >>> 24 == 0
               ? null
               : new Wings.WingsData(true, this.size.getValue().floatValue(), 0, 0, this.dragonColor.getValue());
         } else {
            return new Wings.WingsData(
               false,
               this.size.getValue().floatValue(),
               this.customColors.getValue() ? this.color1.getValue() : GuiTheme.intValue,
               this.customColors.getValue() ? this.color2.getValue() : GuiTheme.intValue2,
               0
            );
         }
      } else {
         return null;
      }
   }

   public static int pulseColor(int i, int i2, double d) {
      return ColorMath.lerpColor(i, i2, (Math.sin(d * 2.0) + 1.0) / 2.0);
   }

   public static int shimmerColor(int i3, int i4, double d2) {
      return ColorMath.lerpColor(i3, i4, (Math.sin(d2 * 2.0 + 2.1) + 1.0) / 2.0);
   }

   @Override
   public void onEnable() {
      ClientLog.info(
         "Wings",
         this.isDragon()
            ? "Ender Dragon wings enabled; vanilla dragon wing parts on the native torso, 48 quads per wearer, 32 nearby previews"
            : "Articulated membrane wings enabled on the native torso; shared bloom, 146 base quads per wearer, 32 nearby previews"
      );
   }

   @Override
   public void onDisable() {
      this.leftRights = List.of();
      this.snapshots = List.of();
      this.clientWorld = null;
      this.flapStateByObject.clear();
      this.clientWorld2 = null;
   }

   public void tick(float f) {
      if (this.isEnabled()) {
         this.leftRights = List.of();
         this.snapshots = List.of();
         this.clientWorld = null;
         if (this.isOperational() && this.isInGame()) {
            if (this.clientWorld2 != mc.world) {
               this.flapStateByObject.clear();
               this.clientWorld2 = mc.world;
            }

            MCFriend mCFriend = LarpClient.getInstance().getModuleManager().get(MCFriend.class);
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();
            Set set = Collections.newSetFromMap(new IdentityHashMap());
            int i5 = 0;
            float f2 = this.size.getValue().floatValue();
            boolean flag = this.isDragon();
            int i6 = this.dragonColor.getValue();
            int i7 = this.customColors.getValue() ? this.color1.getValue() : GuiTheme.intValue;
            int i8 = this.customColors.getValue() ? this.color2.getValue() : GuiTheme.intValue2;
            int i9 = pulseColor(i7, i8, RenderClock.getTime());
            int i10 = shimmerColor(i7, i8, RenderClock.getTime());

            for (AbstractClientPlayerEntity abstractClientPlayerEntity : mc.world.getPlayers()) {
               if (abstractClientPlayerEntity == mc.player) {
                  if (!this.self.getValue() || mc.options.getPerspective().isFirstPerson()) {
                     continue;
                  }
               } else {
                  int i11 = mCFriend != null && mCFriend.contains(abstractClientPlayerEntity.getName().getString()) ? 1 : 0;
                  if (i11 == 0 ? this.friends.getValue() : this.others.getValue() || i5 >= 32) {
                     continue;
                  }
               }

               if (abstractClientPlayerEntity.isAlive()
                  && !abstractClientPlayerEntity.isInvisible()
                  && !abstractClientPlayerEntity.isSpectator()
                  && !abstractClientPlayerEntity.isSleeping()
                  && !abstractClientPlayerEntity.isTouchingWater()
                  && !abstractClientPlayerEntity.isCrawling()
                  && !abstractClientPlayerEntity.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                  && !(abstractClientPlayerEntity.squaredDistanceTo(mc.player) > 9216.0)) {
                  if (abstractClientPlayerEntity != mc.player) {
                     i5++;
                  }

                  float f5 = Module3DUI.bodyYaw(abstractClientPlayerEntity, MathHelper.lerpAngleDegrees(f, abstractClientPlayerEntity.lastBodyYaw, abstractClientPlayerEntity.bodyYaw), f);
                  float f3 = abstractClientPlayerEntity.age + f;
                  float f4 = abstractClientPlayerEntity.limbAnimator.getAmplitude(f);
                  Vec3d vec = abstractClientPlayerEntity.getLerpedPos(f);
                  DragonWingMesh.FlapState flapState = this.flapStateByObject.computeIfAbsent(abstractClientPlayerEntity, arg2 -> new DragonWingMesh.FlapState());
                  flapState.tickFull(f3, abstractClientPlayerEntity.isInSneakingPose(), f4, abstractClientPlayerEntity.isGliding(), isFolded(abstractClientPlayerEntity), vec);
                  set.add(abstractClientPlayerEntity);
                  if (flag) {
                     float f6 = DragonWingRenderer.sprintScale(flapState.getSpread(), abstractClientPlayerEntity.isGliding(), abstractClientPlayerEntity.getGlidingTicks() + f);
                     flapState.advancePhase(DragonWingRenderer.interpolateAngle(flapState.getOpen(), flapState.getFlap(), flapState.getTilt(), f6));
                     if (i6 >>> 24 != 0) {
                        DragonWingRenderer.Angles angles2 = DragonWingRenderer.angles(
                           flapState.getPhase() + DragonWingRenderer.segmentLength(abstractClientPlayerEntity.getId()), flapState.getOpen(), flapState.getFlap(), flapState.getTilt(), f6
                        );
                        list2.add(new Wings.Snapshot(CosmeticSubmissionHandler.renderStateOf(abstractClientPlayerEntity, f), angles2, f2, i6));
                     }
                  } else {
                     EntityRenderState entityRenderState = CosmeticSubmissionHandler.renderStateOf(abstractClientPlayerEntity, f);
                     Entry entry = CosmeticSubmissionHandler.entryFor(entityRenderState, this.matrixStack2);
                     int i12 = entityRenderState instanceof BipedEntityRenderState bipedEntityRenderState && bipedEntityRenderState.isInSneakingPose ? 1 : 0;
                     float f7 = entry == null
                        ? flapState.getSpread()
                        : DragonWingRenderer.sprintScale(flapState.getSpread(), abstractClientPlayerEntity.isGliding(), abstractClientPlayerEntity.getGlidingTicks() + f);
                     DragonWingMesh.WingPose wingPose = DragonWingMesh.pose(flapState.getFlap(), f7, abstractClientPlayerEntity.getGlidingTicks() + f, abstractClientPlayerEntity.getPitch(f));
                     DragonWingMesh.Outline outline2 = DragonWingMesh.outline(f3, flapState.getOpen(), flapState.getFlap(), f7);
                     Vec3d vec2 = entry == null ? vec : mc.gameRenderer.getCamera().getCameraPos();
                     Matrix4f matrix = entry == null
                        ? DragonWingMesh.tipTransform(wingPose, f5, f3, flapState.getOpen(), f2, -1)
                        : new Matrix4f(entry.getPositionMatrix()).mul(DragonWingMesh.wingTransform(wingPose, f3, flapState.getOpen(), f2, -1, i12 != 0));
                     Matrix4f matrix2 = entry == null
                        ? DragonWingMesh.tipTransform(wingPose, f5, f3, flapState.getOpen(), f2, 1)
                        : new Matrix4f(entry.getPositionMatrix()).mul(DragonWingMesh.wingTransform(wingPose, f3, flapState.getOpen(), f2, 1, i12 != 0));
                     list.add(
                        new Wings.LeftRight(
                           DragonWingMesh.buildMembrane(vec2, matrix, -1, outline2, i9, i10, f2),
                           DragonWingMesh.buildMembrane(vec2, matrix2, 1, outline2, i9, i10, f2)
                        )
                     );
                  }
               }
            }

            this.flapStateByObject.keySet().removeIf(arg3 -> !set.contains(arg3));
            this.clientWorld = mc.world;
            this.leftRights = List.copyOf(list);
            this.snapshots = List.copyOf(list2);
         } else {
            this.flapStateByObject.clear();
            this.clientWorld2 = null;
         }
      }
   }

   private static boolean isFolded(PlayerEntity player2) {
      return !player2.isOnGround() && !player2.hasVehicle() && !player2.isClimbing() && !player2.isGliding();
   }

   public boolean renderModel(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers) {
      if (!this.isEnabled()) {
         return false;
      } else if (this.isOperational() && this.clientWorld == mc.world && !this.snapshots.isEmpty()) {
         if (this.modelParts == null) {
            this.modelParts = DragonWingRenderer.ModelParts.getModelParts();
            ClientLog.info("Wings", "Ender Dragon wing parts ready from the vanilla layer definition; texture={}", DragonWingRenderer.IDENTIFIER);
         }

         long l = DebugProfiler.startTimer();
         byte b = 0;

         for (Wings.Snapshot snapshot : this.snapshots) {
            Entry entry2 = CosmeticSubmissionHandler.entryFor(snapshot.state, matrices);
            if (entry2 != null) {
               this.matrixStack.peek().copy(entry2);
               this.modelParts.setAngles(snapshot.angles);
               int i13 = snapshot.state instanceof BipedEntityRenderState bipedEntityRenderState2 && bipedEntityRenderState2.isInSneakingPose ? 1 : 0;
               this.modelParts
                  .render(this.matrixStack, effectDrawBuffers.consumerFor(DragonWingRenderer.renderLayer(snapshot.color)), snapshot.size, i13 != 0, snapshot.state.light, snapshot.color);
               b = 1;
            }
         }

         DebugProfiler.addSample("Wings Ender Dragon attachment and submission", l);
         return b != 0;
      } else {
         return false;
      }
   }

   public void renderMembrane(EffectGeometryRenderer effectGeometryRenderer, EffectDrawBuffers effectDrawBuffers2) {
      if (this.isEnabled() && this.isOperational() && this.clientWorld == mc.world) {
         for (DragonWingMesh.Layer layer2 : DragonWingMesh.Layer.values()) {
            for (Wings.LeftRight leftRight : this.leftRights) {
               DragonWingMesh.render(effectGeometryRenderer, leftRight.left, layer2);
               DragonWingMesh.render(effectGeometryRenderer, leftRight.right, layer2);
            }

            effectDrawBuffers2.flush();
         }
      }
   }

   public boolean hasVisibleWings() {
      return this.isEnabled()
         ? this.isOperational() && this.clientWorld == mc.world && this.leftRights.stream().anyMatch(arg4 -> DragonWingMesh.isVisible(arg4.left))
         : false;
   }

   public void renderDragon(EffectGeometryRenderer effectGeometryRenderer2, EffectDrawBuffers effectDrawBuffers3) {
      if (this.isEnabled() && this.hasVisibleWings()) {
         for (Wings.LeftRight leftRight2 : this.leftRights) {
            DragonWingMesh.renderMembrane(effectGeometryRenderer2, leftRight2.left);
            DragonWingMesh.renderMembrane(effectGeometryRenderer2, leftRight2.right);
         }

         effectDrawBuffers3.flush();
      }
   }

   private record LeftRight(DragonWingMesh.Membrane left, DragonWingMesh.Membrane right) {
   }

   private record Snapshot(EntityRenderState state, DragonWingRenderer.Angles angles, float size, int color) {
   }

   public record WingsData(boolean dragon, float size, int first, int second, int dragonColor) {
   }
}
