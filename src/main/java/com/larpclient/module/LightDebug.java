package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.LightLayerDecoder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.LightType;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

public final class LightDebug extends Module {
   private final NumberSetting maxY = this.addSetting(new NumberSetting("Max Y", "Highest layer to inspect, starting at Y -64", -50.0, -64.0, 16.0, 1.0));
   private final NumberSetting y = this.addSetting(new NumberSetting("Chunk Radius", "Loaded square radius around your current chunk", 8.0, 1.0, 12.0, 1.0));
   private final NumberSetting alpha = this.addSetting(new NumberSetting("Alpha", "Opacity of light-strength colored block volumes", 160.0, 0.0, 255.0, 1.0));
   private final NumberSetting renderLimit = this.addSetting(
      new NumberSetting("Render Limit", "Nearest chunk light runs drawn per frame; all scan data is retained", 16384.0, 1024.0, 65536.0, 1024.0)
   );
   private final Map<Long, List<LightLayerDecoder.LightRun>> listByLong = new HashMap<>();
   private List<LightDebug.KeyRuns> keyRunss = List.of();
   private ClientWorld clientWorld;
   private ChunkPos chunkPos;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private List<ChunkPos> chunkPoss = List.of();
   private byte[] bytes;
   private int intValue4;
   private int intValue5;
   private boolean flag;
   private final Mutable mutable = new Mutable();
   private static final int INT_VALUE = 32768;

   public LightDebug() {
      super("Light Debug", "Show underground block light brighter than the sky", Category.RENDER, -1);
      this.maxY.onChanged(arg -> this.clear());
      this.y.onChanged(arg -> this.clear());
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)arg -> this.tick());
      ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(arg, arg2) -> {
         if (arg == this.clientWorld) {
            this.listByLong.remove(arg2.getPos().toLong());
            this.rebuild();
         }
      });
   }

   public List<Setting<?>> getMaxY() {
      return List.of(this.maxY, this.y);
   }

   public List<Setting<?>> getAlpha() {
      return List.of(this.alpha, this.renderLimit);
   }

   private void clear() {
      this.listByLong.clear();
      this.keyRunss = List.of();
      this.chunkPoss = List.of();
      this.bytes = null;
      this.chunkPos = null;
      this.intValue2 = this.intValue3 = this.intValue = 0;
      this.flag = true;
   }

   @Override
   public void onEnable() {
      this.clear();
      this.clientWorld = getMc().world;
      ClientLog.info("BaseFinding", "Light Debug active: block light above sky, Y -64..{}, radius {}", this.maxY.getValue(), this.y.getValue());
   }

   @Override
   public void onDisable() {
      ClientLog.debug("BaseFinding", "Light Debug cleanup: {} lit chunks", this.listByLong.size());
      this.clear();
      this.clientWorld = null;
   }

   private void scanChunk(ChunkPos chunkPos2) {
      this.chunkPos = chunkPos2;
      this.intValue4 = Math.max(-64, this.clientWorld.getBottomY());
      this.intValue5 = Math.min(this.maxY.getValue().intValue(), this.clientWorld.getTopYInclusive());
      int i = this.y.getValue().intValue();
      ArrayList<ChunkPos> list = new ArrayList<>();
      this.listByLong
         .keySet()
         .removeIf(
            arg4 -> {
               ChunkPos chunkPos4 = new ChunkPos(arg4);
               return Math.abs((long)chunkPos4.x - this.chunkPos.x) > i
                  || Math.abs((long)chunkPos4.z - this.chunkPos.z) > i
                  || this.clientWorld.getChunkManager().getWorldChunk(chunkPos4.x, chunkPos4.z) == null;
            }
         );

      for (int i2 = -i; i2 <= i; i2++) {
         for (int i3 = -i; i3 <= i; i3++) {
            ChunkPos chunkPos3 = new ChunkPos(chunkPos2.x + i2, chunkPos2.z + i3);
            if (this.clientWorld.getChunkManager().getWorldChunk(chunkPos3.x, chunkPos3.z) != null) {
               list.add(chunkPos3);
            }
         }
      }

      list.sort(Comparator.comparingLong(arg3 -> (long)(arg3.x - chunkPos2.x) * (arg3.x - chunkPos2.x) + (long)(arg3.z - chunkPos2.z) * (arg3.z - chunkPos2.z)));
      this.chunkPoss = List.copyOf(list);
      this.intValue2 = this.intValue3 = 0;
      this.bytes = null;
      this.flag = false;
      this.rebuild();
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         if (this.clientWorld != mc.world) {
            this.clear();
            this.clientWorld = mc.world;
         }

         ChunkPos chunkPos5 = mc.player.getChunkPos();
         if (++this.intValue % 16 == 0) {
            this.flag = true;
         }

         if (!chunkPos5.equals(this.chunkPos)) {
            this.chunkPoss = List.of();
            this.bytes = null;
            this.scanChunk(chunkPos5);
         } else if (this.intValue2 >= this.chunkPoss.size() && this.flag) {
            this.scanChunk(chunkPos5);
         }

         byte b = 0;
         int i4 = 32768;

         while (i4 > 0 && this.intValue2 < this.chunkPoss.size()) {
            ChunkPos chunkPos6 = this.chunkPoss.get(this.intValue2);
            if (this.intValue5 >= this.intValue4 && this.clientWorld.getChunkManager().getWorldChunk(chunkPos6.x, chunkPos6.z) != null) {
               if (this.bytes == null) {
                  this.bytes = new byte[(this.intValue5 - this.intValue4 + 1) * 256];
               }

               int i5 = Math.min(this.bytes.length, this.intValue3 + i4);

               for (i4 -= i5 - this.intValue3; this.intValue3 < i5; this.intValue3++) {
                  this.mutable
                     .set(chunkPos6.getStartX() + (this.intValue3 & 15), this.intValue4 + (this.intValue3 >> 8), chunkPos6.getStartZ() + (this.intValue3 >> 4 & 15));
                  int i6 = this.clientWorld.getLightLevel(LightType.BLOCK, this.mutable);
                  if (i6 > 0 && LightLayerDecoder.isBrighter(i6, this.clientWorld.getLightLevel(LightType.SKY, this.mutable))) {
                     this.bytes[this.intValue3] = (byte)i6;
                  }
               }

               if (this.intValue3 == this.bytes.length) {
                  List list2 = LightLayerDecoder.decode(this.bytes, chunkPos6.x, chunkPos6.z, this.intValue4);
                  if (list2.isEmpty()) {
                     this.listByLong.remove(chunkPos6.toLong());
                  } else {
                     this.listByLong.put(chunkPos6.toLong(), list2);
                  }

                  this.intValue2++;
                  this.intValue3 = 0;
                  this.bytes = null;
                  b = 1;
               }
            } else {
               this.listByLong.remove(chunkPos6.toLong());
               this.intValue2++;
               this.intValue3 = 0;
               this.bytes = null;
               b = 1;
            }
         }

         if (b != 0) {
            this.rebuild();
         }
      }
   }

   private void rebuild() {
      if (this.chunkPos == null) {
         this.keyRunss = List.of();
      } else {
         this.keyRunss = this.listByLong.entrySet().stream().sorted(Comparator.<Entry<Long, List<LightLayerDecoder.LightRun>>>comparingDouble(arg6 -> {
            ChunkPos chunkPos7 = new ChunkPos(arg6.getKey());
            double d = (double)chunkPos7.x - this.chunkPos.x;
            double d2 = (double)chunkPos7.z - this.chunkPos.z;
            return d * d + d2 * d2;
         }).thenComparingLong(Entry::getKey)).map(arg5 -> new LightDebug.KeyRuns(arg5.getKey(), arg5.getValue())).toList();
      }
   }

   private void tick() {
      if (this.isRuntimeActive() && this.isInGame() && this.clientWorld == mc.world && !(this.alpha.getValue() <= 0.0)) {
         try {
            int i7 = 0;
            int i8 = this.renderLimit.getValue().intValue();

            for (LightDebug.KeyRuns keyRuns : this.keyRunss) {
               ChunkPos chunkPos8 = new ChunkPos(keyRuns.key());
               if (this.clientWorld.getChunkManager().getWorldChunk(chunkPos8.x, chunkPos8.z) != null) {
                  for (LightLayerDecoder.LightRun lightRun : keyRuns.runs()) {
                     if (i7++ >= i8) {
                        return;
                     }

                     int i9 = LightLayerDecoder.lightAt(lightRun.light(), this.alpha.getValue().intValue());
                     GizmoDrawing.box(new Box(lightRun.x(), lightRun.y(), lightRun.z(), lightRun.x() + lightRun.length(), lightRun.y() + 1, lightRun.z() + 1), DrawStyle.filled(i9))
                        .ignoreOcclusion();
                  }
               }
            }
         } catch (RuntimeException e) {
            ClientLog.errorOnce("BaseFinding", "Light Debug render failed; scan continues", e);
         }
      }
   }

   @Override
   public String getStatus() {
      return this.keyRunss.size() + " lit chunks";
   }

   private record KeyRuns(long key, List<LightLayerDecoder.LightRun> runs) {
   }
}
