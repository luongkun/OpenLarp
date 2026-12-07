package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.IslandLyricsPreview;
import com.larpclient.LyricsController;
import net.minecraft.client.gui.DrawContext;

public final class IslandLyrics extends Module {
   private static IslandLyrics islandLyrics;
   private final IslandLyricsPreview islandLyricsPreview = new IslandLyricsPreview();
   private LyricsController lyricsController;

   public IslandLyrics() {
      super(
         "Island Lyrics",
         "The current Spotify lyric line in a movable pill. Song title, artist, album and duration are sent to LRCLIB to find lyrics.",
         Category.RENDER,
         -1
      );
      islandLyrics = this;
   }

   public static IslandLyrics getIslandLyrics() {
      return islandLyrics;
   }

   public static boolean isActive() {
      return islandLyrics != null && islandLyrics.isOperational();
   }

   public static boolean isVisible() {
      return islandLyrics != null && islandLyrics.isEnabled() ? islandLyrics != null && islandLyrics.hasLyrics() : false;
   }

   @Override
   public String getStatus() {
      return this.lyricsController == null ? "Play a song in Spotify desktop" : this.lyricsController.getSnapshot().status();
   }

   @Override
   public void onEnable() {
      this.reset();
      this.lyricsController = LyricsController.acquire(this);
      ClientLog.info("IslandLyrics", "Island Lyrics enabled; whole cue lines in the HUD element, shared Spotify worker");
   }

   @Override
   public void onDisable() {
      this.reset();
      ClientLog.debug("IslandLyrics", "Released the shared Spotify worker and reset the pill");
   }

   private void reset() {
      if (this.lyricsController != null) {
         LyricsController.release(this);
         this.lyricsController = null;
      }

      this.islandLyricsPreview.reset();
   }

   public boolean hasLyrics() {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && this.lyricsController != null
            && this.islandLyricsPreview.hasContent(this.lyricsController.getSnapshot(), System.nanoTime())
         : false;
   }

   public void render(DrawContext context, int i, int i2, int i3, boolean flag) {
      long l = System.nanoTime();
      if (flag) {
         this.islandLyricsPreview.renderIdle(context, i, i2, i3, l);
      } else if (this.isRuntimeActive() && this.lyricsController != null) {
         this.islandLyricsPreview.render(context, i, i2, i3, this.lyricsController.getSnapshot(), l);
      }
   }
}
