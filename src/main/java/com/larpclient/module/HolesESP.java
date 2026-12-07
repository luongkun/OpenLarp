package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.HoleDetector;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

public final class HolesESP extends Module {
   public static final int INT_VALUE = 8192;
   public static final int y = 2048;
   public static final int INT_VALUE2 = 65536;
   private static final int INT_VALUE3 = 8192;
   private final NumberSetting opacity = this.addSetting(new NumberSetting("Opacity", "Fill alpha of passage boxes, from 0 to 255", 60.0, 0.0, 255.0, 1.0));
   private final ColorSetting v1x1Color = this.addSetting(new ColorSetting("1x1 Color", "One-block-wide enclosed passages", -6283024));
   private final ColorSetting v3x1Color = this.addSetting(new ColorSetting("3x1 Color", "Three-block-wide enclosed passages", -12058494));
   private final NumberSetting markerLimit = this.addSetting(
      new NumberSetting("Marker Limit", "Nearest boxes submitted in dense terrain", 4096.0, 256.0, 16384.0, 256.0)
   );
   private final Map<Long, Map<BlockPos, Integer>> mapByLong = new HashMap<>();
   private final Set<Long> longSet = new HashSet<>();
   private final ArrayDeque<Long> longs = new ArrayDeque<>();
   private final Map<Long, HoleDetector.CellState> z = new HashMap<>();
   private final Set<Long> longSet2 = new HashSet<>();
   private Map<BlockPos, Integer> integerByBlockPos;
   private List<HolesESP.PosKind> posKinds = List.of();
   private ClientWorld clientWorld;
   private WorldChunk worldChunk;
   private long longValue;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private boolean flag;
   private static HolesESP holesESP;

   public HolesESP() {
      super("Holes ESP", "Find enclosed vertical passages in received terrain", Category.RENDER, -1);
      holesESP = this;
      this.markerLimit.onChanged(arg -> this.rebuildHoles());
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)arg -> this.tick());
      ClientChunkEvents.CHUNK_LOAD.register((Load)(arg, arg2) -> {
         if (this.isRuntimeActive() && this.clientWorld == arg) {
            this.scanChunk(arg2.getPos());
         }
      });
      ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(arg, arg2) -> {
         if (this.clientWorld == arg) {
            if (!this.isInGame()) {
               this.reset();
               this.clientWorld = null;
            } else {
               long l = arg2.getPos().toLong();
               this.forgetChunk(l);
               this.longSet.remove(l);
               this.longs.remove(l);
               if (this.worldChunk != null && this.longValue == l) {
                  this.clearCache();
               }

               this.scanChunk(arg2.getPos());
               this.rebuildHoles();
            }
         }
      });
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.opacity, this.v1x1Color, this.v3x1Color);
   }

   public List<Setting<?>> getMarkerLimit() {
      return List.of(this.markerLimit);
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.RENDER_ONLY);
   }

   @Override
   public void onEnable() {
      this.reset();
      this.clientWorld = getMc().world;
      ClientLog.info("BaseFinding", "Holes ESP active: four-level collision passages, {} reads/tick", 8192);
   }

   @Override
   public void onDisable() {
      this.reset();
      this.clientWorld = null;
      ClientLog.debug("BaseFinding", "Holes ESP released scan and marker state");
   }

   private void reset() {
      this.mapByLong.clear();
      this.longSet.clear();
      this.longs.clear();
      this.z.clear();
      this.longSet2.clear();
      this.posKinds = List.of();
      this.intValue4 = this.intValue3 = 0;
      this.flag = false;
      this.clearCache();
   }

   private void clearCache() {
      this.worldChunk = null;
      this.integerByBlockPos = null;
      this.intValue = 0;
   }

   private void forgetChunk(long l2) {
      Map map2 = this.mapByLong.remove(l2);
      if (map2 != null) {
         this.intValue4 = this.intValue4 - map2.size();
      }
   }

   private int viewDistance() {
      return Math.clamp((long)getMc().options.getViewDistance().getValue().intValue(), 1, 32);
   }

   private boolean isInRange(ChunkPos chunkPos) {
      ChunkPos chunkPos2 = getMc().player.getChunkPos();
      int i = this.viewDistance();
      return Math.abs((long)chunkPos.x - chunkPos2.x) <= i && Math.abs((long)chunkPos.z - chunkPos2.z) <= i;
   }

   private void queueChunk(long l3) {
      ChunkPos chunkPos3 = new ChunkPos(Long.valueOf(l3));
      if (this.isInRange(chunkPos3) && this.clientWorld.getChunkManager().getWorldChunk(chunkPos3.x, chunkPos3.z) != null && this.longSet.add(l3)) {
         this.longs.addLast(l3);
      }
   }

   private void scanChunk(ChunkPos chunkPos4) {
      for (int i2 = -1; i2 <= 1; i2++) {
         for (int i3 = -1; i3 <= 1; i3++) {
            long l4 = ChunkPos.toLong(chunkPos4.x + i2, chunkPos4.z + i3);
            if (this.worldChunk != null && this.longValue == l4) {
               this.clearCache();
            }

            this.forgetChunk(l4);
            this.queueChunk(l4);
         }
      }
   }

   public static void onBlockUpdate(ClientWorld world2, BlockPos pos2) {
      if (holesESP != null && holesESP.isEnabled()) {
         HolesESP holesESP2 = holesESP;
         if (holesESP2 != null && holesESP2.isRuntimeActive() && holesESP2.clientWorld == world2 && getMc().isOnThread()) {
            if (holesESP2.longSet2.size() < 4096) {
               holesESP2.longSet2.add(ChunkPos.toLong(pos2.getX() >> 4, pos2.getZ() >> 4));
            } else {
               holesESP2.mapByLong.clear();
               holesESP2.intValue4 = 0;
               holesESP2.intValue3 = 0;
            }
         }
      }
   }

   private HoleDetector.CellState cellAt(BlockPos pos3) {
      if (this.clientWorld.isOutOfHeightLimit(pos3)) {
         return HoleDetector.CellState.UNKNOWN;
      } else {
         HoleDetector.CellState cellState = this.z.get(pos3.asLong());
         if (cellState != null) {
            return cellState;
         } else {
            WorldChunk worldChunk2 = this.clientWorld.getChunkManager().getWorldChunk(pos3.getX() >> 4, pos3.getZ() >> 4);
            if (worldChunk2 == null) {
               return HoleDetector.CellState.UNKNOWN;
            } else {
               this.intValue2++;
               VoxelShape voxelShape = worldChunk2.getBlockState(pos3).getCollisionShape(this.clientWorld, pos3);
               HoleDetector.CellState cellState2 = voxelShape.equals(VoxelShapes.fullCube()) ? HoleDetector.CellState.FULL : HoleDetector.CellState.OPEN;
               this.z.put(pos3.asLong(), cellState2);
               return cellState2;
            }
         }
      }
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         if (this.clientWorld != mc.world) {
            this.reset();
            this.clientWorld = mc.world;
         }

         int i11 = this.intValue3++;
         if (i11 % 20 == 0) {
            this.rescan();
         }

         if (!this.longSet2.isEmpty()) {
            for (long l5 : this.longSet2) {
               this.scanChunk(new ChunkPos(l5));
            }

            this.longSet2.clear();
            this.rebuildHoles();
         }

         this.z.clear();
         this.intValue2 = 0;
         byte b = 0;

         for (int i8 = 0; i8 < 2048 && this.intValue2 < 8064; i8++) {
            if (this.worldChunk == null) {
               Long longValue2 = this.longs.pollFirst();
               if (longValue2 == null) {
                  break;
               }

               this.longSet.remove(longValue2);
               ChunkPos chunkPos5 = new ChunkPos(longValue2);
               this.worldChunk = this.clientWorld.getChunkManager().getWorldChunk(chunkPos5.x, chunkPos5.z);
               if (this.worldChunk == null || !this.isInRange(chunkPos5)) {
                  this.worldChunk = null;
                  continue;
               }

               this.longValue = longValue2;
               this.integerByBlockPos = new HashMap<>();
               this.intValue = 0;
            }

            int i9 = this.clientWorld.getHeight();
            if (this.intValue >= 256 * i9) {
               this.forgetChunk(this.longValue);
               this.mapByLong.put(this.longValue, this.integerByBlockPos);
               this.intValue4 = this.intValue4 + this.integerByBlockPos.size();
               this.clearCache();
               b = 1;
            } else {
               int i10 = this.intValue;
               int i4 = this.clientWorld.getBottomY() + i10 % i9;
               int i5 = this.worldChunk.getSectionIndex(i4);
               if (this.worldChunk.getSectionArray()[i5].isEmpty()) {
                  this.intValue = this.intValue + Math.min(16 - (i4 & 15), i9 - i10 % i9);
               } else {
                  this.intValue++;
                  int i6 = i10 / i9;
                  BlockPos pos4 = new BlockPos(this.worldChunk.getPos().getStartX() + i6 / 16, i4, this.worldChunk.getPos().getStartZ() + i6 % 16);
                  int i7 = HoleDetector.depth(pos4, this.clientWorld.getTopYInclusive(), this::cellAt);
                  if (i7 >= 0) {
                     if (this.integerByBlockPos.size() < 8192 && this.intValue4 + this.integerByBlockPos.size() < 65536) {
                        this.integerByBlockPos.put(pos4, i7);
                     } else if (!this.flag) {
                        this.flag = true;
                        ClientLog.info("BaseFinding", "Holes ESP dense-result ceiling reached; nearest retained markers remain visible");
                     }
                  }
               }
            }
         }

         this.z.clear();
         if (b != 0 || this.intValue3 % 20 == 0) {
            this.rebuildHoles();
         }
      }
   }

   private void rescan() {
      for (long l6 : new ArrayList<>(this.mapByLong.keySet())) {
         ChunkPos chunkPos6 = new ChunkPos(l6);
         if (!this.isInRange(chunkPos6) || this.clientWorld.getChunkManager().getWorldChunk(chunkPos6.x, chunkPos6.z) == null) {
            this.forgetChunk(l6);
         }
      }

      if (this.worldChunk != null
         && (
            !this.isInRange(this.worldChunk.getPos())
               || this.clientWorld.getChunkManager().getWorldChunk(this.worldChunk.getPos().x, this.worldChunk.getPos().z) != this.worldChunk
         )) {
         this.clearCache();
      }

      this.longs.removeIf(arg3 -> {
         ChunkPos chunkPos8 = new ChunkPos(arg3);
         int i15 = this.isInRange(chunkPos8) && this.clientWorld.getChunkManager().getWorldChunk(chunkPos8.x, chunkPos8.z) != null ? 0 : 1;
         if (i15 != 0) {
            this.longSet.remove(arg3);
         }

         return i15 != 0;
      });
      ChunkPos chunkPos7 = mc.player.getChunkPos();
      int i13 = this.viewDistance();
      ArrayList list = new ArrayList();

      for (int i14 = chunkPos7.x - i13; i14 <= chunkPos7.x + i13; i14++) {
         for (int i12 = chunkPos7.z - i13; i12 <= chunkPos7.z + i13; i12++) {
            long l7 = ChunkPos.toLong(i14, i12);
            if (!this.mapByLong.containsKey(l7)
               && (this.worldChunk == null || this.longValue != l7)
               && this.clientWorld.getChunkManager().getWorldChunk(i14, i12) != null
               && !this.longSet.contains(l7)) {
               list.add(l7);
            }
         }
      }

      list.sort(Comparator.comparingDouble(arg3 -> {
         ChunkPos chunkPos8 = new ChunkPos((Long)arg3);
         return Math.pow(chunkPos8.x - chunkPos7.x, 2.0) + Math.pow(chunkPos8.z - chunkPos7.z, 2.0);
      }));

      for (long l8 : (Iterable<Long>) (Iterable<?>) list) {
         this.queueChunk(l8);
      }
   }

   private void rebuildHoles() {
      if (this.clientWorld != null && getMc().player != null) {
         Vec3d vec = mc.player.getEntityPos();
         this.posKinds = this.mapByLong
            .values()
            .stream()
            .flatMap(arg4 -> arg4.entrySet().stream())
            .map(arg4 -> new HolesESP.PosKind(arg4.getKey(), arg4.getValue()))
            .sorted(Comparator.comparingDouble(arg5 -> arg5.pos().getSquaredDistance(vec)))
            .limit(this.markerLimit.getValue().longValue())
            .toList();
      } else {
         this.posKinds = List.of();
      }
   }

   private void tick() {
      if (this.isEnabled() && this.isRuntimeActive() && this.isInGame() && this.clientWorld == mc.world) {
         int i16 = Math.clamp((long)this.opacity.getValue().intValue(), 0, 255);
         if (i16 != 0) {
            ChunkPos chunkPos9 = mc.player.getChunkPos();
            int i17 = this.viewDistance();

            for (HolesESP.PosKind posKind : this.posKinds) {
               if (Math.abs((long)(posKind.pos().getX() >> 4) - chunkPos9.x) <= i17 && Math.abs((long)(posKind.pos().getZ() >> 4) - chunkPos9.z) <= i17) {
                  int i18 = posKind.kind() == 0 ? this.v1x1Color.getValue() : this.v3x1Color.getValue();
                  GizmoDrawing.box(HoleDetector.holeBox(posKind.pos(), posKind.kind()), DrawStyle.filled(i16 << 24 | i18 & 16777215)).ignoreOcclusion();
               }
            }
         }
      }
   }

   @Override
   public String getStatus() {
      return this.intValue4 + " passages";
   }

   private record PosKind(BlockPos pos, int kind) {
   }
}
