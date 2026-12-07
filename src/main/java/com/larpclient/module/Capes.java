package com.larpclient.module;

import com.larpclient.CapeCatalog;
import com.larpclient.CapeTextureCache;
import com.larpclient.ClientLog;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo.TextureAsset;

public final class Capes extends Module {
   private static Capes capes;
   private final ModeSetting cape = this.addSetting(
      new ModeSetting("Cape", "Official cape to wear. Only your client shows it", "MineCon 2011", CapeCatalog.getStrings()) {
         @Override
         public boolean isSearchable() {
            return true;
         }

         @Override
         public String getModeLabel(String text2) {
            return CapeCatalog.labelOf(text2);
         }

         @Override
         public int drawModeIcon(DrawContext context, String text3, int i, int i2) {
            CapeCatalog.Snapshot snapshot = CapeCatalog.find(text3);
            if (snapshot == null) {
               return 0;
            } else {
               TextureAsset textureAsset2 = CapeTextureCache.textureFor(snapshot);
               if (textureAsset2 != null) {
                  context.drawTexture(RenderPipelines.GUI_TEXTURED, textureAsset2.texturePath(), i + 4, i2, 1.0F, 1.0F, 10, 16, 10, 16, 64, 32);
               } else {
                  context.fill(i + 4, i2, i + 14, i2 + 16, 822083583);
               }

               return 18;
            }
         }
      }
   );
   private volatile TextureAsset textureAsset;
   private long longValue;
   private long longValue2;
   private volatile String text = "Choose a cape";

   public Capes() {
      super("Capes", "Wear any official cape, like a MineCon cape. Only you see it", Category.VISUALS, -1);
      capes = this;
      this.cape.onChanged(arg -> {
         if (this.isRuntimeActive()) {
            this.loadCape();
         }
      });
   }

   public static Capes getCapes() {
      return capes;
   }

   @Override
   public String getStatus() {
      return this.text;
   }

   @Override
   public void onEnable() {
      this.loadCape();
   }

   @Override
   public void onTick() {
      long l;
      long l2;
      if (((l = this.longValue2 - 0L) == 0L ? 0 : (l < 0L ? -1 : 1)) != 0
         && ((l2 = System.nanoTime() - this.longValue2) == 0L ? 0 : (l2 < 0L ? -1 : 1)) >= 0) {
         this.loadCape();
      }
   }

   @Override
   public void onDisable() {
      this.longValue++;
      this.textureAsset = null;
      this.longValue2 = 0L;
      this.text = "Original cape restored";
      ClientLog.info("Capes", "Disabled; original cape restored");
   }

   private void loadCape() {
      this.longValue2 = 0L;
      long l3 = ++this.longValue;
      CapeCatalog.Snapshot snapshot2 = CapeCatalog.find(this.cape.getValue());
      if (snapshot2 == null) {
         this.textureAsset = null;
         this.text = "Choose a cape";
      } else {
         CompletableFuture future = CapeTextureCache.download(snapshot2);
         if (future.isDone() && !future.isCompletedExceptionally()) {
            this.textureAsset = (TextureAsset)future.join();
            this.text = snapshot2.label();
         } else {
            this.text = "Loading " + snapshot2.label() + "...";
            future.whenCompleteAsync((arg3, arg2) -> {
               if (l3 == this.longValue && this.isRuntimeActive()) {
                  if (arg2 != null) {
                     this.text = "Could not load " + snapshot2.label() + ". Retrying in 30 seconds";
                     this.longValue2 = System.nanoTime() + 30000000000L;
                  } else {
                     this.textureAsset = (TextureAsset)arg3;
                     this.text = snapshot2.label();
                     ClientLog.info("Capes", "Wearing {}", snapshot2.label());
                  }
               }
            }, getMc());
         }
      }
   }

   public SkinTextures applyCape(SkinTextures skinTextures) {
      if (this.isEnabled()) {
         if (skinTextures != null && this.isOperational()) {
            CapeCatalog.Snapshot snapshot3 = CapeCatalog.find(this.cape.getValue());
            TextureAsset textureAsset3 = snapshot3 == null ? null : CapeTextureCache.textureFor(snapshot3);
            return textureAsset3 == null ? skinTextures : new SkinTextures(skinTextures.body(), textureAsset3, null, skinTextures.model(), skinTextures.secure());
         } else {
            return skinTextures;
         }
      } else {
         return skinTextures;
      }
   }

   public SkinTextures skinFor(UUID uuid, SkinTextures skinTextures2) {
      if (!this.isEnabled()) {
         return skinTextures2;
      } else {
         TextureAsset textureAsset4 = this.textureAsset;
         return textureAsset4 != null && skinTextures2 != null && this.isRuntimeActive() && mc.player != null && uuid.equals(mc.player.getUuid())
            ? new SkinTextures(skinTextures2.body(), textureAsset4, null, skinTextures2.model(), skinTextures2.secure())
            : skinTextures2;
      }
   }
}
