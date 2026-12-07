package com.larpclient.module;

import com.larpclient.BlockOverlayAnimator;
import com.larpclient.BloomQuality;
import com.larpclient.ClientLog;
import com.larpclient.DebugProfiler;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.RenderClock;
import com.larpclient.ShapeOutline;
import com.larpclient.ShapeOutlineRenderer;
import com.larpclient.SharedRenderEffects;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.OutlineRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

public final class BlockOverlay extends Module {
   private static BlockOverlay blockOverlay;
   private final NumberSetting transition = this.addSetting(
      new NumberSetting("Transition", "Time to glide to another block, in milliseconds; 0 is instant", 240.0, 0.0, 300.0, 10.0)
   );
   private final ModeSetting colorMode = this.addSetting(
      new ModeSetting("Color Mode", "Use your interface accent or a custom color", "Theme", "Theme", "Custom")
   );
   private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Custom highlight color", -1381654));
   private final NumberSetting outlineOpacity = this.addSetting(numberSetting("Outline Opacity", "Outline visibility", 0.85, 0.1, 1.0, 0.05));
   private final NumberSetting outlineThickness = this.addSetting(new NumberSetting("Outline Thickness", "Stroke width in blocks", 0.015, 0.005, 0.05, 0.005) {
      @Override
      public String getValueAsString() {
         return String.format(Locale.ROOT, "%.3f", this.getValue());
      }
   });
   private final BooleanSetting fill = this.addSetting(new BooleanSetting("Fill", "Subtle tint over the selected shape", true));
   private final NumberSetting fillOpacity = this.addSetting(numberSetting("Fill Opacity", "Keep the block texture visible", 0.15, 0.01, 0.3, 0.01));
   private final NumberSetting glow = this.addSetting(numberSetting("Glow", "Soft edge halo and shared quality-controlled bloom", 1.5, 0.0, 1.5, 0.05));
   private final BlockOverlayAnimator blockOverlayAnimator = new BlockOverlayAnimator();
   private Object lock;
   private Object lock2;
   private Vec3d vec3d;
   private VoxelShape voxelShape;
   private ShapeOutline shapeOutline;
   private BlockPos blockPos;
   private int intValue = -1;
   private boolean y;
   private boolean flag;
   private static final RenderStateDataKey<BlockOverlay.Snapshot> RENDER_STATE_DATA_KEY = RenderStateDataKey.create(() -> "Larp block overlay");

   public BlockOverlay() {
      super("Block Overlay", "Highlight the block you aim at", Category.VISUALS, -1);
      blockOverlay = this;
      this.color.visibleWhen(() -> this.colorMode.is("Custom"));
      this.fillOpacity.visibleWhen(this.fill::getValue);
   }

   private static NumberSetting numberSetting(String text, String text2, double d, double d2, double d3, double d4) {
      return new NumberSetting(text, text2, d, d2, d3, d4) {
         @Override
         public String getValueAsString() {
            return this.getEditValueAsString() + "%";
         }

         @Override
         public String getEditValueAsString() {
            return Long.toString(Math.round(this.getValue() * 100.0));
         }

         @Override
         public void setFromEditString(String text2) {
            this.setClampedValue(Double.parseDouble(text2) / 100.0);
         }
      };
   }

   public static BlockOverlay getBlockOverlay() {
      return blockOverlay;
   }

   public List<Setting<?>> renderSettings() {
      return List.of(this.colorMode, this.color, this.outlineOpacity, this.outlineThickness, this.fill, this.fillOpacity, this.glow);
   }

   public List<Setting<?>> getTransition() {
      return List.of(this.transition);
   }

   @Override
   public void onEnable() {
      this.reset();
      ClientLog.info("BlockOverlay", "Selection overlay enabled; cached native shapes, interruptible {} ms transition, shared glow", this.transition.getValue());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   public void reset() {
      this.blockOverlayAnimator.reset();
      this.shapeOutline = null;
      this.voxelShape = null;
      this.blockPos = null;
      this.lock = this.lock2 = null;
      this.vec3d = null;
      this.y = this.flag = false;
   }

   public void extract(WorldExtractionContext worldExtractionContext, HitResult hitResult) {
      if (this.isEnabled()) {
         WorldRenderState worldRenderState = worldExtractionContext.worldState();
         worldRenderState.setData(RENDER_STATE_DATA_KEY, null);
         if (!this.isRuntimeActive()) {
            this.reset();
         } else {
            MinecraftClient client2 = getMc();
            if (client2.currentScreen == null && !client2.options.hudHidden && client2.isWindowFocused() && client2.player != null && client2.player.isAlive()) {
               Vec3d vec = worldExtractionContext.camera().getCameraPos();
               if (this.lock != worldExtractionContext.world()
                  || this.lock2 != client2.player
                  || this.intValue != BloomQuality.intValue
                  || this.vec3d != null && this.vec3d.distanceTo(vec) > 8.0) {
                  this.reset();
                  this.lock = worldExtractionContext.world();
                  this.lock2 = client2.player;
                  this.intValue = BloomQuality.intValue;
               }

               this.vec3d = vec;
               if (!this.y) {
                  try {
                     OutlineRenderState outlineRenderState2 = worldExtractionContext.worldState().outlineRenderState;
                     Box box = null;
                     this.blockPos = null;
                     if (outlineRenderState2 != null && hitResult != null && hitResult.getType() == Type.BLOCK) {
                        VoxelShape voxelShape2 = outlineRenderState2.shape();
                        this.shapeOutline = this.outlineOf(voxelShape2);
                        if (this.shapeOutline != null) {
                           this.blockPos = outlineRenderState2.pos();
                           box = this.shapeOutline.bounds().offset(this.blockPos);
                        } else if (!this.flag) {
                           this.flag = true;
                           ClientLog.info("BlockOverlay", "Empty or complex selection shape; keeping native outline (limits: {} edges, {} boxes)", 128, 32);
                        }
                     }

                     BlockOverlayAnimator.Frame frame = this.blockOverlayAnimator.frameFor(box, RenderClock.getTime(), this.transition.getValue() / 1000.0);
                     BlockOverlay.Snapshot snapshot = this.shapeOutline != null && frame.bounds() != null
                        ? new BlockOverlay.Snapshot(
                           this.blockPos,
                           this.shapeOutline,
                           frame.bounds().expand(0.002),
                           frame.alpha(),
                           this.colorMode.is("Theme") ? GuiTheme.intValue : this.color.getValue(),
                           this.outlineOpacity.getValue(),
                           this.outlineThickness.getValue(),
                           this.fill.getValue() ? this.fillOpacity.getValue() : 0.0,
                           this.glow.getValue()
                        )
                        : null;
                     worldRenderState.setData(RENDER_STATE_DATA_KEY, snapshot);
                  } catch (RuntimeException e) {
                     this.y = true;
                     this.blockPos = null;
                     ClientLog.error("BlockOverlay", "Selection extraction failed; native outline retained, retry on resource reload", e);
                  }
               }
            } else {
               this.reset();
            }
         }
      }
   }

   private ShapeOutline outlineOf(VoxelShape voxelShape3) {
      if (voxelShape3 != this.voxelShape) {
         this.shapeOutline = ShapeOutline.build(voxelShape3);
         this.voxelShape = voxelShape3;
      }

      return this.shapeOutline;
   }

   private static BlockOverlay.Snapshot getData(WorldRenderState worldRenderState2) {
      return (BlockOverlay.Snapshot)worldRenderState2.getData(RENDER_STATE_DATA_KEY);
   }

   public boolean isTargeted(BlockPos pos2, WorldRenderState worldRenderState3) {
      if (!this.isEnabled()) {
         return false;
      } else {
         BlockOverlay.Snapshot snapshot2 = getData(worldRenderState3);
         return this.isRuntimeActive() && !this.y && SharedRenderEffects.isEnabled() && snapshot2 != null && pos2.equals(snapshot2.selected);
      }
   }

   public boolean hasTarget(WorldRenderState worldRenderState4) {
      if (!this.isEnabled()) {
         return false;
      } else {
         BlockOverlay.Snapshot snapshot3 = getData(worldRenderState4);
         return this.isRuntimeActive() && snapshot3 != null && snapshot3.alpha > 0.001 && snapshot3.glow > 0.0;
      }
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag2, WorldRenderState worldRenderState5) {
      if (this.isEnabled()) {
         BlockOverlay.Snapshot snapshot4 = getData(worldRenderState5);
         if (this.isRuntimeActive() && snapshot4 != null && !(snapshot4.alpha < 0.001) && (!flag2 || !(snapshot4.glow <= 0.0))) {
            long l = DebugProfiler.startTimer();
            ShapeOutlineRenderer.render(effectGeometryRenderer, flag2, snapshot4.geometry, snapshot4.bounds, snapshot4.alpha, snapshot4.color, snapshot4.opacity, snapshot4.width, snapshot4.fillOpacity, snapshot4.glow);
            DebugProfiler.addSample(flag2 ? "BlockOverlay glow" : "BlockOverlay base", l);
         }
      }
   }

   private record Snapshot(
      BlockPos selected, ShapeOutline geometry, Box bounds, double alpha, int color, double opacity, double width, double fillOpacity, double glow
   ) {
   }
}
