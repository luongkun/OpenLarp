package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.ColorSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;

public final class PlacementPreview {
   private static final ShapeOutline SHAPE_OUTLINE = ShapeOutline.build(VoxelShapes.fullCube());
   private final Module x;
   private final BooleanSetting z = new BooleanSetting("Highlight", "Show the next placement with a soft block outline", true);
   private final ModeSetting highlightColorMode = new ModeSetting(
      "Highlight Color Mode", "Follow your theme or choose a custom color", "Theme", "Theme", "Custom"
   );
   private final ColorSetting highlightColor;
   private final NumberSetting highlightOpacity;
   private final NumberSetting highlightThickness;
   private final BooleanSetting highlightFill;
   private final NumberSetting highlightFillOpacity;
   private final NumberSetting highlightGlow;
   private final NumberSetting highlightHold;
   private final NumberSetting highlightFade;
   private final List<Setting<?>> settings;
   private final PlacementFadeQueue placementFadeQueue;
   private final RenderStateDataKey<PlacementPreview.Snapshot> renderStateDataKey;
   private BlockPos blockPos;
   private Object lock;
   private Object lock2;
   private Object lock3;
   private Object lock4;
   private int intValue;
   private int intValue2;
   private Vec3d vec3d;

   public PlacementPreview(Module module2, Consumer<Setting<?>> consumer) {
      this(module2, consumer, -1.0, -1.0);
   }

   public PlacementPreview(Module module3, Consumer<Setting<?>> consumer2, double d, double d2) {
      this.highlightColor = new ColorSetting("Highlight Color", "Custom placement highlight color", GuiTheme.intValue);
      this.highlightOpacity = numberSetting("Highlight Opacity", "Outline visibility", 0.85, 0.1, 1.0, 0.05);
      this.highlightThickness = new NumberSetting("Highlight Thickness", "Outline width in blocks", 0.015, 0.005, 0.04, 0.005) {
         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, "%.3f", this.getValue());
         }
      };
      this.highlightFill = new BooleanSetting("Highlight Fill", "Subtle tint inside the placement box", true);
      this.highlightFillOpacity = numberSetting("Highlight Fill Opacity", "Keep the scene visible through the fill", 0.08, 0.01, 0.3, 0.01);
      this.highlightGlow = numberSetting("Highlight Glow", "Soft edge halo and shared quality-controlled bloom", 0.65, 0.0, 1.5, 0.05);
      this.placementFadeQueue = new PlacementFadeQueue();
      this.intValue2 = -1;
      this.x = module3;
      this.highlightHold = d < 0.0 ? null : secondsSetting("Highlight Hold", "Seconds to retain the previous placement box", d, 0.0, 3.0);
      this.highlightFade = d2 < 0.0 ? null : secondsSetting("Highlight Fade", "Seconds for the previous box to fade out", d2, 0.1, 2.0);
      ArrayList list = new ArrayList<>(
         List.of(
            this.z,
            this.highlightColorMode,
            this.highlightColor,
            this.highlightOpacity,
            this.highlightThickness,
            this.highlightFill,
            this.highlightFillOpacity,
            this.highlightGlow
         )
      );
      if (this.highlightHold != null) {
         list.add(this.highlightHold);
         list.add(this.highlightFade);
      }

      this.settings = List.copyOf(list);
      this.renderStateDataKey = RenderStateDataKey.create(() -> module3.getName() + " placement highlight");
      this.settings.forEach(consumer2);

      for (Setting setting : this.settings) {
         if (setting != this.z) {
            setting.visibleWhen(this.z::getValue);
         }
      }

      this.highlightColor.visibleWhen(() -> this.z.getValue() && this.highlightColorMode.is("Custom"));
      this.highlightFillOpacity.visibleWhen(() -> this.z.getValue() && this.highlightFill.getValue());
      this.z.onChanged(arg -> this.clearFades());
   }

   public boolean isZ() {
      return this.z.getValue();
   }

   public String label() {
      return this.x.getName() + " highlight";
   }

   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   public void setTarget(BlockPos pos2) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      this.blockPos = this.z.getValue() && pos2 != null ? pos2.toImmutable() : null;
      this.lock = client2.world;
      this.lock2 = client2.player;
      this.intValue = client2.player == null ? 0 : client2.player.age;
   }

   public void clearFades() {
      this.blockPos = null;
      this.lock = this.lock2 = this.lock3 = this.lock4 = null;
      this.vec3d = null;
      this.placementFadeQueue.clear();
   }

   public void onToggle() {
      this.clearFades();
      ClientLog.info(
         this.x.getName(),
         "Placement highlight {}; theme/custom color, world-fixed fades, shared depth-tested glow",
         this.z.getValue() ? "enabled" : "disabled"
      );
   }

   public void extract(WorldExtractionContext worldExtractionContext) {
      WorldRenderState worldRenderState = worldExtractionContext.worldState();
      worldRenderState.setData(this.renderStateDataKey, null);
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (this.x.isRuntimeActive()
         && this.z.getValue()
         && client3.player != null
         && client3.player.isAlive()
         && client3.currentScreen == null
         && !client3.options.hudHidden
         && client3.isWindowFocused()) {
         Vec3d vec = worldExtractionContext.camera().getCameraPos();
         int i = this.vec3d != null && this.vec3d.distanceTo(vec) > 8.0 ? 1 : 0;
         if (this.lock3 != worldExtractionContext.world() || this.lock4 != client3.player || this.intValue2 != BloomQuality.intValue || i != 0) {
            this.placementFadeQueue.clear();
            if (i != 0) {
               this.blockPos = null;
            }

            this.lock3 = worldExtractionContext.world();
            this.lock4 = client3.player;
            this.intValue2 = BloomQuality.intValue;
         }

         this.vec3d = vec;
         BlockPos pos3 = BlockPlacementController.isSameContext(this.lock, client3.world, this.lock2, client3.player, this.intValue, client3.player.age)
            ? this.blockPos
            : null;
         List list2 = this.placementFadeQueue
            .fadingWith(
               pos3,
               RenderClock.getTime(),
               this.highlightHold == null ? 0.06 : this.highlightHold.getValue(),
               this.highlightFade == null ? 0.18 : this.highlightFade.getValue()
            );
         if (!list2.isEmpty()) {
            worldRenderState.setData(
               this.renderStateDataKey,
               new PlacementPreview.Snapshot(
                  list2,
                  this.highlightColorMode.is("Theme") ? GuiTheme.intValue : this.highlightColor.getValue(),
                  this.highlightOpacity.getValue(),
                  this.highlightThickness.getValue(),
                  this.highlightFill.getValue() ? this.highlightFillOpacity.getValue() : 0.0,
                  this.highlightGlow.getValue()
               )
            );
         }
      } else {
         this.clearFades();
      }
   }

   private PlacementPreview.Snapshot snapshotOf(WorldRenderState worldRenderState2) {
      return (PlacementPreview.Snapshot)worldRenderState2.getData(this.renderStateDataKey);
   }

   public boolean hasPreview(WorldRenderState worldRenderState3) {
      PlacementPreview.Snapshot snapshot = this.snapshotOf(worldRenderState3);
      return this.x.isRuntimeActive() && this.z.getValue() && snapshot != null && snapshot.glow > 0.0;
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag, WorldRenderState worldRenderState4) {
      PlacementPreview.Snapshot snapshot2 = this.snapshotOf(worldRenderState4);
      if (this.x.isRuntimeActive() && this.z.getValue() && snapshot2 != null && (!flag || !(snapshot2.glow <= 0.0))) {
         long l = DebugProfiler.startTimer();

         for (PlacementFadeQueue.Fade fade2 : snapshot2.boxes) {
            ShapeOutlineRenderer.render(
               effectGeometryRenderer, flag, SHAPE_OUTLINE, new Box(fade2.pos()).expand(0.002), fade2.alpha(), snapshot2.color, snapshot2.opacity, snapshot2.width, snapshot2.fillOpacity, snapshot2.glow
            );
         }

         DebugProfiler.addSample(this.x.getName() + (flag ? " highlight glow" : " highlight base"), l);
      }
   }

   private static NumberSetting secondsSetting(String text, String text2, double d3, double d4, double d5) {
      return new NumberSetting(text, text2, d3, d4, d5, 0.05) {
         @Override
         public String getValueAsString() {
            return this.getEditValueAsString() + " s";
         }
      };
   }

   private static NumberSetting numberSetting(String text3, String text4, double d6, double d7, double d8, double d9) {
      return new NumberSetting(text3, text4, d6, d7, d8, d9) {
         @Override
         public String getValueAsString() {
            return this.getEditValueAsString() + "%";
         }

         @Override
         public String getEditValueAsString() {
            return Long.toString(Math.round(this.getValue() * 100.0));
         }

         @Override
         public void setFromEditString(String text4) {
            this.setClampedValue(Double.parseDouble(text4) / 100.0);
         }
      };
   }

   public interface Callback {
      PlacementPreview placementHighlight();
   }

   private record Snapshot(List<PlacementFadeQueue.Fade> boxes, int color, double opacity, double width, double fillOpacity, double glow) {
   }
}
