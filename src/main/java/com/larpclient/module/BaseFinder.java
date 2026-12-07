package com.larpclient.module;

import com.larpclient.BaseBlockClassifier;
import com.larpclient.BaseEvidence;
import com.larpclient.BlockChangeEvidence;
import com.larpclient.ChunkEvidenceStore;
import com.larpclient.ClientLog;
import com.larpclient.ThemeSettings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class BaseFinder extends ChunkFinderModule {
   private final ModeSetting detection = this.addSetting(
      new ModeSetting(
         "Detection",
         "Conservative: dedicated blocks. Balanced: storage plus utilities. Broad: more possible structures",
         "Balanced",
         "Conservative",
         "Balanced",
         "Broad"
      )
   );
   private final NumberSetting minStorage = this.addSetting(
      new NumberSetting("Min Storage", "Ordinary storage required in one 16-block height band; dedicated clues bypass this", 4.0, 1.0, 64.0, 1.0)
   );
   private final NumberSetting minUtilities = this.addSetting(
      new NumberSetting("Min Utilities", "Crafting/workstation blocks supporting ordinary storage in Balanced detection", 2.0, 1.0, 32.0, 1.0)
   );
   private final NumberSetting minEnderChests = this.addSetting(
      new NumberSetting("Min Ender Chests", "Ender chests needed in one 16-block height band outside the End", 1.0, 1.0, 64.0, 1.0)
   );
   private final NumberSetting minScanY = this.addSetting(new NumberSetting("Min Scan Y", "Lowest received block height to inspect", -64.0, -64.0, 60.0, 1.0));
   private final NumberSetting maxScanY = this.addSetting(
      new NumberSetting("Max Scan Y", "Highest block height to inspect, capped at Y60", 60.0, -64.0, 60.0, 1.0)
   );
   private final BooleanSetting terrainClues = this.addSetting(
      new BooleanSetting("Terrain Clues", "Include deepslate placement evidence in Broad detection; never proof on its own", true)
   );
   private final BooleanSetting baseBoxes = this.addSetting(
      new BooleanSetting("Base Boxes", "Outline the detected building evidence as well as its chunk", true)
   );
   private final ModeSetting baseStyle = this.addSetting(
      new ModeSetting("Base Style", "Box style for the detected building evidence", "Box", "Box", "Corners", "Filled")
   );
   private final BaseBlockClassifier.ChunkTally chunkTally = new BaseBlockClassifier.ChunkTally();
   private final BooleanSetting visibilityDiagnostic = this.addSetting(
      new BooleanSetting("Visibility Diagnostic", "Experimental received-data observations in latest.log; does not recover hidden blocks", false)
   );
   private final BlockChangeEvidence blockChangeEvidence = new BlockChangeEvidence();
   private ClientWorld clientWorld2;
   private long longValue2;
   private boolean flag;
   private static BaseFinder baseFinder;
   private boolean flag2;
   private final BooleanSetting honeyClues = this.addSetting(
      new BooleanSetting("Honey Clues", "Full hives or nests after 10 seconds loaded; natural bee activity can qualify", true)
   );
   private final Map<Long, Long> longByLong2 = new HashMap<>();
   private boolean flag3;

   public BaseFinder() {
      super("Base Finder", "Find base clues in loaded blocks");

      for (Setting setting2 : this.detectionSettings()) {
         setting2.onChanged(arg -> this.cleanup("detection changed"));
      }

      this.minStorage.visibleWhen(() -> !this.detection.getValue().equals("Conservative"));
      this.minUtilities.visibleWhen(() -> this.detection.getValue().equals("Balanced"));
      this.terrainClues.visibleWhen(() -> this.detection.getValue().equals("Broad"));
      this.baseStyle.visibleWhen(this.baseBoxes::getValue);
      baseFinder = this;
      this.visibilityDiagnostic.onChanged(arg -> {
         if (this.clientWorld2 != null) {
            this.logDiagnostic("setting changed");
         }

         this.reset();
      });
      ClientChunkEvents.CHUNK_LOAD.register((Load)(arg, arg2) -> this.onChunkLoad(arg, arg2));
      ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(arg, arg2) -> {
         if (arg == this.clientWorld2) {
            this.blockChangeEvidence.removeChunk(arg2.getPos().toLong());
         }

         if (getMc() != null && arg == getMc().world) {
            this.longByLong2.remove(arg2.getPos().toLong());
         }
      });
   }

   @Override
   public List<Setting<?>> detectionSettings() {
      return List.of(this.detection, this.minStorage, this.minUtilities, this.minEnderChests, this.minScanY, this.maxScanY, this.terrainClues, this.honeyClues);
   }

   @Override
   public List<Setting<?>> markerSettings() {
      ArrayList list = new ArrayList<>(super.markerSettings());
      list.add(this.baseBoxes);
      list.add(this.baseStyle);
      return List.copyOf(list);
   }

   public static Box markerBox(ChunkPos chunkPos, ChunkEvidenceStore.Evidence evidence2) {
      Box box = evidence2.base().bounds();
      return box == null ? null : box.offset(chunkPos.getStartX(), 0.0, chunkPos.getStartZ()).expand(0.08);
   }

   @Override
   protected void drawEvidence(ChunkPos chunkPos2, ChunkEvidenceStore.Evidence evidence3, ThemeSettings themeSettings, int i) {
      if (this.baseBoxes.getValue()) {
         Box box2 = markerBox(chunkPos2, evidence3);
         if (box2 != null) {
            themeSettings.drawBox(box2, this.baseStyle.getValue(), i);
         }
      }
   }

   @Override
   protected boolean candidate(BlockState state) {
      if (BaseBlockClassifier.isBaseBlock(state)) {
         return this.honeyClues.getValue();
      } else {
         BaseBlockClassifier.Kind kind = BaseBlockClassifier.classify(state, 16, this.flag2);
         if (kind == BaseBlockClassifier.Kind.DEDICATED) {
            return true;
         } else {
            return this.detection.getValue().equals("Conservative")
               ? false
               : kind == BaseBlockClassifier.Kind.STORAGE
                  || kind == BaseBlockClassifier.Kind.UTILITY
                  || this.detection.getValue().equals("Broad")
                     && (kind == BaseBlockClassifier.Kind.CRAFTED || kind == BaseBlockClassifier.Kind.ALTERED && this.terrainClues.getValue());
         }
      }
   }

   @Override
   protected int minimumY() {
      return Math.min(this.minScanY.getValue().intValue(), this.maxScanY.getValue().intValue());
   }

   @Override
   protected int maximumY() {
      return Math.min(60, Math.max(this.minScanY.getValue().intValue(), this.maxScanY.getValue().intValue()));
   }

   @Override
   protected void beforeScan() {
      ChunkPos chunkPos3 = getMc().player.getChunkPos();
      this.longByLong2
         .keySet()
         .removeIf(
            arg3 -> {
               ChunkPos chunkPos4 = new ChunkPos(arg3);
               return Math.abs((long)chunkPos4.x - chunkPos3.x) > this.getScanRadius()
                  || Math.abs((long)chunkPos4.z - chunkPos3.z) > this.getScanRadius()
                  || getMc().world.getChunkManager().getWorldChunk(chunkPos4.x, chunkPos4.z) == null;
            }
         );
   }

   @Override
   protected void beginChunk(WorldChunk worldChunk) {
      long l = this.longByLong2.computeIfAbsent(worldChunk.getPos().toLong(), arg4 -> this.getScanTick());
      this.flag3 = this.getScanTick() - l >= 200L;
   }

   @Override
   protected void beginScan() {
      this.chunkTally.clear();
      this.flag3 = false;
      this.flag2 = getMc() != null && getMc().world != null && getMc().world.getRegistryKey().equals(World.END);
   }

   @Override
   protected void count(BlockState state2, int i2) {
      this.count(state2, 0, i2, 0);
   }

   @Override
   protected void count(BlockState state3, int i3, int i4, int i5) {
      if (i4 >= this.minimumY() && i4 <= this.maximumY() && (!BaseBlockClassifier.isBaseBlock(state3) || this.honeyClues.getValue() && this.flag3)) {
         this.chunkTally.count(state3, i3, i4, i5, this.flag2, this.detection.getValue().equals("Broad") && this.terrainClues.getValue());
      }
   }

   @Override
   protected ChunkEvidenceStore.Evidence evidence() {
      BaseEvidence baseEvidence = this.chunkTally
         .evidence(
            this.detection.getValue(),
            this.minStorage.getValue().intValue(),
            this.minUtilities.getValue().intValue(),
            this.minEnderChests.getValue().intValue()
         );
      return new ChunkEvidenceStore.Evidence(0, 0, 0, baseEvidence.sampleY(), baseEvidence);
   }

   @Override
   protected boolean qualifies(ChunkEvidenceStore.Evidence evidence4) {
      return evidence4.base()
         .qualifies(
            this.detection.getValue(),
            this.minStorage.getValue().intValue(),
            this.minUtilities.getValue().intValue(),
            this.minEnderChests.getValue().intValue()
         );
   }

   @Override
   protected String describe(ChunkEvidenceStore.Evidence evidence5) {
      return evidence5.base().describe();
   }

   @Override
   protected int tint() {
      return -6629451;
   }

   @Override
   protected void clearEvidence() {
      this.chunkTally.clear();
      this.longByLong2.clear();
      this.flag3 = false;
      if (this.clientWorld2 != null) {
         this.logDiagnostic("scan reset or lifecycle cleanup");
      }

      this.reset();
   }

   public List<Setting<?>> getVisibilityDiagnostic() {
      return List.of(this.visibilityDiagnostic);
   }

   private void reset() {
      this.blockChangeEvidence.clear();
      this.clientWorld2 = null;
      this.longValue2 = 0L;
      this.flag = false;
   }

   private boolean isWorldReady(ClientWorld world2) {
      if (this.visibilityDiagnostic.getValue() && !this.flag && this.isRuntimeActive() && this.isInGame() && getMc().world == world2 && getMc().isOnThread()) {
         if (this.clientWorld2 != world2) {
            if (this.clientWorld2 != null) {
               this.logDiagnostic("world changed");
            }

            this.reset();
            this.clientWorld2 = world2;
            ClientLog.info(
               "BaseFinding", "Visibility diagnostic active: received block-entity chunk snapshots and server-verified updates only; no bypass assumed"
            );
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean isInScanRange(BlockPos pos) {
      if (pos.getY() >= this.minimumY() && pos.getY() <= this.maximumY()) {
         ChunkPos chunkPos5 = getMc().player.getChunkPos();
         return Math.abs((long)(pos.getX() >> 4) - chunkPos5.x) <= this.getScanRadius() && Math.abs((long)(pos.getZ() >> 4) - chunkPos5.z) <= this.getScanRadius();
      } else {
         return false;
      }
   }

   public static boolean isEvidence(BlockState state4, int i6, boolean flag4) {
      BaseBlockClassifier.Kind kind2 = BaseBlockClassifier.classify(state4, i6, flag4);
      return kind2 != BaseBlockClassifier.Kind.NONE && kind2 != BaseBlockClassifier.Kind.ALTERED || state4.isOf(Blocks.SPAWNER);
   }

   public static boolean isStorage(BlockState state5) {
      return state5.isOf(Blocks.DEEPSLATE) || state5.isOf(Blocks.STONE) || state5.isOf(Blocks.NETHERRACK) || state5.isOf(Blocks.END_STONE);
   }

   private void recordChange(BlockPos pos2, BlockState state6, BlockChangeEvidence.Source source2) {
      if (this.isInScanRange(pos2)) {
         if (!this.blockChangeEvidence.hasChunk(this.longValue2)) {
            this.blockChangeEvidence.setSource(source2, 1L);
         } else {
            this.blockChangeEvidence
               .recordValue(
                  pos2.asLong(),
                  ChunkPos.toLong(pos2.getX() >> 4, pos2.getZ() >> 4),
                  state6.toString(),
                  isEvidence(state6, pos2.getY(), this.clientWorld2.getRegistryKey().equals(World.END)),
                  isStorage(state6),
                  source2,
                  this.longValue2
               );
         }
      }
   }

   private void onChunkLoad(ClientWorld world3, WorldChunk worldChunk2) {
      try {
         if (!this.isWorldReady(world3)) {
            return;
         }

         ChunkPos chunkPos6 = getMc().player.getChunkPos();
         ChunkPos chunkPos7 = worldChunk2.getPos();
         if (Math.abs((long)chunkPos7.x - chunkPos6.x) > this.getScanRadius() || Math.abs((long)chunkPos7.z - chunkPos6.z) > this.getScanRadius()) {
            return;
         }

         this.blockChangeEvidence.nextTick();

         for (long l2 : this.blockChangeEvidence.forChunk(chunkPos7.toLong())) {
            BlockPos pos3 = BlockPos.fromLong(l2);
            this.recordChange(pos3, worldChunk2.getBlockState(pos3), BlockChangeEvidence.Source.CHUNK);
         }

         int i7 = 0;

         for (BlockEntity blockEntity : worldChunk2.getBlockEntities().values()) {
            if (i7 == 256) {
               this.blockChangeEvidence.setSource(BlockChangeEvidence.Source.CHUNK, worldChunk2.getBlockEntities().size() - i7);
               break;
            }

            i7++;
            if (!blockEntity.isRemoved()) {
               this.recordChange(blockEntity.getPos(), blockEntity.getCachedState(), BlockChangeEvidence.Source.CHUNK);
            }
         }
      } catch (RuntimeException e) {
         this.logError(e);
      }
   }

   public static void onBlockUpdate(ClientWorld world4, BlockPos pos4, BlockState state7) {
      if (baseFinder != null && baseFinder.isEnabled()) {
         BaseFinder baseFinder2 = baseFinder;
         if (baseFinder2 != null) {
            try {
               if (!baseFinder2.isWorldReady(world4)) {
                  return;
               }

               if (world4.getChunkManager().getWorldChunk(pos4.getX() >> 4, pos4.getZ() >> 4) == null) {
                  return;
               }

               baseFinder2.recordChange(pos4, state7, BlockChangeEvidence.Source.UPDATE);
            } catch (RuntimeException e2) {
               baseFinder2.logError(e2);
            }
         }
      }
   }

   private void logError(RuntimeException e3) {
      this.flag = true;
      ClientLog.errorOnce("BaseFinding", "Visibility diagnostic failed; observations paused until reset, native updates and Base Finder remain active", e3);
   }

   private void logDiagnostic(String text) {
      ClientLog.info("BaseFinding", "Visibility diagnostic [{}]: {}", text, this.blockChangeEvidence.snapshot());

      for (BlockChangeEvidence.Snapshot snapshot2 : this.blockChangeEvidence.recent(8)) {
         BlockPos pos5 = BlockPos.fromLong(snapshot2.position());
         ClientLog.info(
            "BaseFinding",
            "Visibility observation [{}, {}, {}] {} tick {}: {} -> {} ({})",
            pos5.getX(),
            pos5.getY(),
            pos5.getZ(),
            snapshot2.source(),
            snapshot2.tick(),
            snapshot2.before(),
            snapshot2.after(),
            snapshot2.transition()
         );
      }
   }

   @Override
   public void onTick() {
      super.onTick();
      if (this.isWorldReady(getMc().world)) {
         this.longValue2++;
         long l3;
         if (((l3 = this.longValue2 % 20L - 0L) == 0L ? 0 : (l3 < 0L ? -1 : 1)) == 0) {
            this.blockChangeEvidence.pruneBefore(this.longValue2);
         }

         long l4;
         if (((l4 = this.longValue2 % 200L - 0L) == 0L ? 0 : (l4 < 0L ? -1 : 1)) == 0) {
            this.logDiagnostic("10 seconds");
         }
      }
   }

   @Override
   public String getStatus() {
      return super.getStatus()
         + (
            !this.visibilityDiagnostic.getValue()
               ? ""
               : (this.flag ? " · diagnostic paused" : " · diagnostic: " + this.blockChangeEvidence.snapshot().tracked() + " observations")
         );
   }
}
