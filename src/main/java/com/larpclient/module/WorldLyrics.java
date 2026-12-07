package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.GuiTheme;
import com.larpclient.LyricsController;
import com.larpclient.LyricsTextLayout;
import com.larpclient.LyricsTextSource;
import com.larpclient.RenderCamera;
import com.larpclient.WorldRaycast;
import com.larpclient.WorldTextRenderer;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class WorldLyrics extends Module {
   private static final double x = 0.75;
   private static WorldLyrics worldLyrics;
   private final ModeSetting style = this.addSetting(new ModeSetting("Style", "Fixed plane tilt for new lyric lines", "Calm", "Calm", "Floating", "Dreamy"));
   private final ModeSetting motion = this.addSetting(new ModeSetting("Motion", "How letters enter, move while sung and leave", "Pop", "Pop", "Wave", "Fade"));
   private final NumberSetting density = this.addSetting(new NumberSetting("Density", "Length and amount of fading lyric trail", 16.0, 4.0, 32.0, 1.0));
   private final NumberSetting size = this.addSetting(new NumberSetting("Size", "World text size", 1.0, 0.5, 2.0, 0.1));
   private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Lyric tint", -724993));
   private final BooleanSetting z = this.addSetting(new BooleanSetting("Gradient", "Flow the lyric tint into the client accent color", true));
   private final BooleanSetting glow = this.addSetting(new BooleanSetting("Glow", "Soft text bloom", true));
   private final BooleanSetting throughWalls = this.addSetting(new BooleanSetting("Through Walls", "Keep lyrics visible behind blocks and entities", true));
   private final LyricsTextSource lyricsTextSource = new LyricsTextSource();
   private final LyricsTextLayout lyricsTextLayout = new LyricsTextLayout();
   private final Quaterniond quaterniond = new Quaterniond();
   private LyricsController lyricsController;
   private WorldTextRenderer worldTextRenderer;
   private Object lock;
   private Object lock2;
   private boolean flag;
   private boolean flag2;
   private long longValue;
   private double doubleValue;

   public WorldLyrics() {
      super(
         "WorldLyrics",
         "Whole Spotify lyric lines spawn near your crosshair, travel with you and animate letter by letter. Song title, artist, album and duration are sent to LRCLIB to find lyrics.",
         Category.VISUALS,
         -1
      );
      worldLyrics = this;
   }

   public static WorldLyrics getWorldLyrics() {
      return worldLyrics;
   }

   @Override
   public String getDisplayName() {
      return "Spotify World Lyrics";
   }

   @Override
   public String getStatus() {
      return this.lyricsController == null ? "Play a song in Spotify desktop" : this.lyricsController.getSnapshot().status();
   }

   @Override
   public void onEnable() {
      this.stop();
      this.lyricsController = LyricsController.acquire(this);
      ClientLog.info(
         "WorldLyrics",
         "Spotify World Lyrics enabled; motion="
            + this.motion.getValue()
            + ", throughWalls="
            + this.throughWalls.getValue()
            + ", lines follow the player with fixed birth orientation"
      );
   }

   @Override
   public void onDisable() {
      this.stop();
   }

   public void stop() {
      if (this.lyricsController != null) {
         LyricsController.release(this);
         this.lyricsController = null;
      }

      this.reset();
      ClientLog.debug("WorldLyrics", "Stopped playback worker and released world text resources");
   }

   public void reset() {
      this.lyricsTextSource.reset();
      this.lyricsTextLayout.clear();
      if (this.worldTextRenderer != null) {
         this.worldTextRenderer.close();
         this.worldTextRenderer = null;
      }

      this.lock = this.lock2 = null;
      this.flag2 = this.flag = false;
      this.longValue = 0L;
      this.doubleValue = 0.0;
   }

   public void tick(CameraRenderState cameraRenderState) {
      if (this.isEnabled()) {
         this.flag2 = this.flag = false;
         MinecraftClient client2 = getMc();
         if (this.isRuntimeActive() && this.isInGame() && this.getPlayer().isAlive()) {
            if (this.lock != client2.world || this.lock2 != client2.player) {
               this.reset();
               this.lock = client2.world;
               this.lock2 = client2.player;
               ClientLog.info(
                  "WorldLyrics",
                  "Lyric planes initialized; player-following placement, per-letter motion, "
                     + (this.throughWalls.getValue() ? "drawn through blocks" : "native scene depth with surface-aware birth")
               );
            }

            long l = System.nanoTime();
            double d = this.longValue == 0L ? 0.0 : Math.clamp((l - this.longValue) / 1.0E9, 0.0, 0.1);
            this.longValue = l;
            if (client2.isPaused()) {
               d = 0.0;
            }

            this.doubleValue += d;
            this.lyricsTextLayout.setMaxLines(this.density.getValue().intValue());
            if (!client2.isPaused() && this.lyricsController != null) {
               boolean flag3 = this.lyricsTextSource.tick(this.lyricsController.getSnapshot(), l);
               if (this.lyricsTextSource.isPlaying()) {
                  this.lyricsTextLayout.clear();
               }

               if (flag3 || this.lyricsTextSource.isPlaying()) {
                  if (!this.lyricsTextSource.getStrings().isEmpty()) {
                     this.lyricsTextLayout.setScale(this.throughWalls.getValue() ? 8.0 : this.surfaceDistance(cameraRenderState));
                  }

                  this.lyricsTextLayout.pushLine(this.lyricsTextSource.getStrings(), this.lyricsTextSource.getLineIndex());
               }
            }

            if (this.worldTextRenderer == null) {
               this.worldTextRenderer = new WorldTextRenderer();
            }

            double d2 = this.style.is("Floating") ? 1.5 : (this.style.is("Dreamy") ? 2.2 : 0.65);
            List<LyricsTextLayout.Glyph> list = this.lyricsTextLayout
               .layout(
                  cameraRenderState.pos.x,
                  cameraRenderState.pos.y,
                  cameraRenderState.pos.z,
                  this.quaterniond.set(cameraRenderState.orientation),
                  1.0F / RenderCamera.getProjection().m00(),
                  1.0F / RenderCamera.getProjection().m11(),
                  this.size.getValue(),
                  d2,
                  d,
                  this.worldTextRenderer::width
               );
            int i = this.motion.is("Pop") ? 1 : (this.motion.is("Wave") ? 2 : 0);
            int i2 = this.z.getValue() ? GuiTheme.intValue | 0xFF000000 : 0;
            List list2 = list.stream()
               .map(
                  arg -> new WorldTextRenderer.Snapshot(
                     arg.text(),
                     arg.x(),
                     arg.y(),
                     arg.z(),
                     arg.scale(),
                     ColorMath.fade(this.color.getValue(), i == 0 ? arg.opacity() : 1.0),
                     (float)arg.qx(),
                     (float)arg.qy(),
                     (float)arg.qz(),
                     (float)arg.qw(),
                     true,
                     i == 0 && i2 == 0
                        ? null
                        : new WorldTextRenderer.Motion(i, Math.min(1.0, arg.age() / 0.75), arg.exit(), this.doubleValue, i2)
                  )
               )
               .toList();
            this.worldTextRenderer.renderLabels(list2, cameraRenderState);
            this.flag2 = !list2.isEmpty();
            this.flag = this.flag2 && this.glow.getValue();
         }
      }
   }

   private double surfaceDistance(CameraRenderState cameraRenderState2) {
      Vector3d vector3d = new Vector3d(0.0, 0.0, -1.0).rotate(this.quaterniond.set(cameraRenderState2.orientation)).normalize();
      Vec3d vec = cameraRenderState2.pos.add(vector3d.x * 7.99, vector3d.y * 7.99, vector3d.z * 7.99);
      WorldRaycast.Hit hit = WorldRaycast.cast(getMc().world, cameraRenderState2.pos, vec);
      return hit == null ? 8.0 : Math.max(0.6, cameraRenderState2.pos.distanceTo(hit.point()) - 0.35);
   }

   public boolean isReady() {
      return this.isEnabled() ? this.isRuntimeActive() && this.flag && this.worldTextRenderer != null && this.worldTextRenderer.isReady() : false;
   }

   public void render(MatrixStack matrices, CameraRenderState cameraRenderState3, boolean flag4) {
      if (this.isEnabled() && this.isRuntimeActive() && this.flag2 && this.worldTextRenderer != null && this.lock == getMc().world && (!flag4 || this.flag)) {
         this.worldTextRenderer.render(matrices, cameraRenderState3, this.throughWalls.getValue(), !flag4, flag4 ? 0.3 : 1.0);
      }
   }

   public void close() {
      if (this.worldTextRenderer != null) {
         this.worldTextRenderer.close2();
      }
   }
}
