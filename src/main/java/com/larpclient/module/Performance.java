package com.larpclient.module;

import com.larpclient.BloomQuality;
import com.larpclient.ClientLog;
import com.larpclient.LarpClient;
import com.larpclient.ProfileManager;
import com.larpclient.RenderQuality;
import com.larpclient.SoftParticlePipeline;
import java.util.List;
import net.minecraft.client.render.ChunkBuilderMode;

public final class Performance extends Module {
   private static Performance performance;
   public final ModeSetting chunkUpdates = this.addSetting(
      new ModeSetting(
         "Chunk Updates",
         "Balanced threads terrain updates but keeps player edits immediate; Threaded may delay visible block updates",
         "Balanced",
         "Balanced",
         "Threaded",
         "Unchanged"
      )
   );
   public final BooleanSetting streamingFpsLimit = this.addSetting(
      new BooleanSetting("Streaming FPS Limit", "Cap gameplay FPS to leave GPU headroom for recording; never raises Minecraft's existing limit", false)
   );
   public final NumberSetting streamingFps = this.addSetting(
      new NumberSetting("Streaming FPS", "Gameplay frame limit while recording or streaming", 120.0, 30.0, 240.0, 1.0)
   );

   public Performance() {
      super(
         "Performance",
         "Render quality for client effects always applies. Turn the module on for smoother chunk updates and an optional recording FPS cap",
         Category.PLAYER,
         -1
      );
      performance = this;
      this.streamingFps.visibleWhen(this.streamingFpsLimit::getValue);
      this.chunkUpdates.onChanged(arg -> this.refresh());
      this.streamingFpsLimit.onChanged(arg -> this.refresh());
      this.streamingFps.onChanged(arg -> this.refresh());
   }

   public List<Setting<?>> chunkSettings() {
      return List.of(this.chunkUpdates, this.streamingFpsLimit, this.streamingFps);
   }

   public List<Setting<?>> qualitySettings() {
      ModeSetting modeSetting = new ModeSetting(
         "Bloom", "Glow quality for effects that request bloom", BloomQuality.level.name(), "Off", "Low", "Medium", "High", "Ultra"
      );
      modeSetting.onChanged(arg2 -> BloomQuality.level = BloomQuality.Level.valueOf(arg2));
      ModeSetting modeSetting2 = new ModeSetting(
         "Blur", "Blur quality behind the ClickGUI window and HUD panels", BloomQuality.level2.name(), "Off", "Low", "Medium", "High", "Ultra"
      );
      modeSetting2.onChanged(arg2 -> BloomQuality.level2 = BloomQuality.Level.valueOf(arg2));
      BloomQuality.Level level3 = RenderQuality.level;
      ModeSetting modeSetting3 = new ModeSetting(
         "Effects",
         "Particle detail, glow and refraction for trails, weather and After Dark",
         level3 == BloomQuality.Level.Medium ? "Balanced" : level3.name(),
         "Off",
         "Low",
         "Balanced",
         "High",
         "Ultra"
      );
      modeSetting3.onChanged(arg3 -> {
         ProfileManager profileManager = LarpClient.getInstance().getProfileManager();
         BloomQuality.Level level4 = arg3.equals("Balanced") ? BloomQuality.Level.Medium : BloomQuality.Level.valueOf(arg3);
         if (!profileManager.setBloom(level4)) {
            BloomQuality.Level level5 = profileManager.getX().level;
            modeSetting3.setValue(level5 == BloomQuality.Level.Medium ? "Balanced" : level5.name());
         }
      });
      BooleanSetting booleanSetting = new BooleanSetting("Soft particles", "Fade glow and smoke where they meet solid surfaces", SoftParticlePipeline.flag);
      booleanSetting.onChanged(arg3 -> {
         ProfileManager profileManager = LarpClient.getInstance().getProfileManager();
         if (!profileManager.setDiscordSharing(arg3)) {
            booleanSetting.setValue(profileManager.getX().flag10);
         }
      });
      return List.of(modeSetting, modeSetting2, modeSetting3, booleanSetting);
   }

   public static ChunkBuilderMode chunkBuilderMode(ChunkBuilderMode chunkBuilderMode2) {
      if (performance != null && performance.isEnabled()) {
         Performance performance2 = performance;
         if (performance2 == null || !performance2.isRuntimeActive()) {
            return chunkBuilderMode2;
         } else if (performance2.chunkUpdates.is("Threaded")) {
            return ChunkBuilderMode.NONE;
         } else {
            return performance2.chunkUpdates.is("Balanced") && chunkBuilderMode2 == ChunkBuilderMode.NEARBY ? ChunkBuilderMode.PLAYER_AFFECTED : chunkBuilderMode2;
         }
      } else {
         return chunkBuilderMode2;
      }
   }

   public static int fpsLimit(int i) {
      if (performance != null && performance.isEnabled()) {
         Performance performance3 = performance;
         return performance3 != null && performance3.isRuntimeActive() && performance3.streamingFpsLimit.getValue() ? Math.min(i, performance3.streamingFps.getValue().intValue()) : i;
      } else {
         return i;
      }
   }

   private void refresh() {
      if (this.isRuntimeActive()) {
         this.apply();
      }
   }

   private void apply() {
      ClientLog.info(
         "Performance",
         "Chunk updates={}; recording FPS limit={}",
         this.chunkUpdates.getValue(),
         this.streamingFpsLimit.getValue() ? this.streamingFps.getValue().intValue() : "off"
      );
   }

   @Override
   public void onEnable() {
      this.apply();
   }

   @Override
   public void onDisable() {
      ClientLog.info("Performance", "Native render policy released; video preferences retained");
   }
}
