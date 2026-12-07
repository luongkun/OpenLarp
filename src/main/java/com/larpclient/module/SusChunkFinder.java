package com.larpclient.module;

import com.larpclient.BaseEvidence;
import com.larpclient.ChunkEvidenceStore;
import com.larpclient.ChunkLightCapture;
import com.larpclient.ChunkSectionCache;
import com.larpclient.FindingZoneBounds;
import com.larpclient.GrowableBlocks;
import com.larpclient.GrowthClueSummary;
import com.larpclient.TerrainAlterationCheck;
import com.larpclient.ThemeSettings;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

public final class SusChunkFinder extends ChunkFinderModule {
   private final NumberSetting maxScanY = this.addSetting(
      new NumberSetting("Max Scan Y", "Highest growth/light height to inspect, capped at Y60", 48.0, -64.0, 60.0, 1.0)
   );
   private final NumberSetting minMatureClusters = this.addSetting(
      new NumberSetting("Min Mature Clusters", "Visible mature amethyst required per chunk; natural geodes can match", 8.0, 1.0, 128.0, 1.0)
   );
   private final NumberSetting minMaturePercent = this.addSetting(
      new NumberSetting("Min Mature Percent", "Mature clusters as a share of clusters plus buds", 80.0, 50.0, 100.0, 5.0)
   );
   private final NumberSetting sensitivity = this.addSetting(
      new NumberSetting("Sensitivity", "Higher requires more evidence: 5 points per step", 3.0, 1.0, 10.0, 1.0)
   );
   private final NumberSetting minScanY = this.addSetting(new NumberSetting("Min Scan Y", "Lowest growth/light height", -64.0, -64.0, 60.0, 1.0));
   private final BooleanSetting amethystLight = this.addSetting(
      new BooleanSetting("Amethyst Light", "Received amethyst light and low-light peaks, including hidden block clues", true)
   );
   private final BooleanSetting kelp = this.addSetting(new BooleanSetting("Kelp", "Tall or max-age kelp columns", true));
   private final BooleanSetting bamboo = this.addSetting(new BooleanSetting("Bamboo", "Bamboo columns at least 12 blocks tall", true));
   private final BooleanSetting berries = this.addSetting(new BooleanSetting("Berries", "Fully mature sweet berry bushes", true));
   private final BooleanSetting vines = this.addSetting(new BooleanSetting("Vines", "Hanging vines at least 7 blocks long", true));
   private final BooleanSetting dripstone = this.addSetting(new BooleanSetting("Dripstone", "Downward spikes at least 5 blocks long", true));
   private final BooleanSetting smartMode = this.addSetting(new BooleanSetting("Smart Mode", "Combine neighbouring clue chunks into scored zones", true));
   private final NumberSetting mergeRadius = this.addSetting(new NumberSetting("Merge Radius", "Chunk distance linking clues into zones", 1.0, 1.0, 4.0, 1.0));
   private final BooleanSetting centroidMarker = this.addSetting(new BooleanSetting("Centroid Marker", "Show the centre of qualifying zones", true));
   private GrowthClueSummary growthClueSummary = GrowthClueSummary.EMPTY;
   private List<FindingZoneBounds.Snapshot> snapshots = List.of();
   private final Set<Long> longSet = new HashSet<>();
   private ChunkSectionCache chunkSectionCache;
   private int intValue4;
   private WorldChunk worldChunk;

   public SusChunkFinder() {
      super("SusChunkFinder", "Mark possible player activity from growth and light clues");
      ChunkLightCapture.register();

      for (Setting setting : this.detectionSettings()) {
         setting.onChanged(arg -> this.cleanup("detection changed"));
      }

      this.mergeRadius.visibleWhen(this.smartMode::getValue);
      this.centroidMarker.visibleWhen(this.smartMode::getValue);
   }

   @Override
   public List<Setting<?>> detectionSettings() {
      return List.of(
         this.maxScanY,
         this.minMatureClusters,
         this.minMaturePercent,
         this.sensitivity,
         this.minScanY,
         this.amethystLight,
         this.kelp,
         this.bamboo,
         this.berries,
         this.vines,
         this.dripstone,
         this.smartMode,
         this.mergeRadius
      );
   }

   @Override
   public List<Setting<?>> markerSettings() {
      ArrayList list = new ArrayList<>(super.markerSettings());
      list.add(this.centroidMarker);
      return List.copyOf(list);
   }

   public static boolean isGrowthClue(BlockState state) {
      return state.isOf(Blocks.AMETHYST_CLUSTER)
         || state.isOf(Blocks.SMALL_AMETHYST_BUD)
         || state.isOf(Blocks.MEDIUM_AMETHYST_BUD)
         || state.isOf(Blocks.LARGE_AMETHYST_BUD);
   }

   private boolean isCounted(GrowableBlocks.Kind kind) {
      return switch (kind) {
         case KELP -> this.kelp.getValue();
         case BAMBOO -> this.bamboo.getValue();
         case BERRIES -> this.berries.getValue();
         case VINES -> this.vines.getValue();
         case DRIPSTONE -> this.dripstone.getValue();
      };
   }

   @Override
   protected boolean candidate(BlockState state2) {
      return isGrowthClue(state2) || GrowableBlocks.isCrop(state2);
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
   protected void beginScan() {
      this.growthClueSummary = GrowthClueSummary.EMPTY;
      this.intValue4 = Integer.MIN_VALUE;
   }

   @Override
   protected void clearEvidence() {
      this.beginScan();
      this.snapshots = List.of();
      this.longSet.clear();
      this.chunkSectionCache = null;
      this.worldChunk = null;
   }

   @Override
   protected void beforeScan() {
      this.chunkSectionCache = ChunkLightCapture.cacheFor(getMc().world);

      for (long l : this.chunkSectionCache.drainDirty()) {
         this.rescanChunk(l);
      }
   }

   @Override
   protected boolean sectionCandidate(WorldChunk worldChunk2, int i) {
      ChunkPos chunkPos = worldChunk2.getPos();
      return super.sectionCandidate(worldChunk2, i)
         || this.amethystLight.getValue()
            && this.chunkSectionCache != null
            && this.chunkSectionCache.hasSection(chunkPos.x, (worldChunk2.getBottomY() >> 4) + i, chunkPos.z);
   }

   @Override
   protected void beginChunk(WorldChunk worldChunk3) {
      this.worldChunk = worldChunk3;
   }

   @Override
   protected void count(BlockState state3, int i2) {
      if (i2 >= this.minimumY() && i2 <= this.maximumY()) {
         if (state3.isOf(Blocks.AMETHYST_CLUSTER)) {
            this.countHit(i2);
         } else if (isGrowthClue(state3)) {
            this.bumpGeneration();
         }
      }
   }

   private BlockState blockAt(BlockPos pos) {
      if (pos.getY() < this.minimumY() || pos.getY() > this.maximumY()) {
         return Blocks.AIR.getDefaultState();
      } else if (this.worldChunk != null && pos.getX() >> 4 == this.worldChunk.getPos().x && pos.getZ() >> 4 == this.worldChunk.getPos().z) {
         return this.worldChunk.getBlockState(pos);
      } else {
         WorldChunk worldChunk4 = getMc().world.getChunkManager().getWorldChunk(pos.getX() >> 4, pos.getZ() >> 4);
         return worldChunk4 == null ? Blocks.AIR.getDefaultState() : worldChunk4.getBlockState(pos);
      }
   }

   @Override
   protected void scanBlock(WorldChunk worldChunk5, BlockState state4, int i3, int i4, int i5) {
      if (i4 >= this.minimumY() && i4 <= this.maximumY()) {
         this.count(state4, i4);
         if (GrowableBlocks.isCrop(state4) || this.amethystLight.getValue() && this.growthClueSummary.light() < 16) {
            BlockPos pos2 = new BlockPos(worldChunk5.getPos().getStartX() + i3, i4, worldChunk5.getPos().getStartZ() + i5);
            if (this.amethystLight.getValue()
               && this.growthClueSummary.light() < 16
               && this.chunkSectionCache != null
               && (
                  GrowableBlocks.isGrowable(state4, this.chunkSectionCache.lightAt(pos2.getX(), i4, pos2.getZ()), pos2, this::blockAt)
                     || TerrainAlterationCheck.isAltered(pos2, arg2 -> this.chunkSectionCache.lightAt(arg2.getX(), arg2.getY(), arg2.getZ()), this::blockAt)
               )) {
               this.growthClueSummary = this.growthClueSummary.plus(new GrowthClueSummary(1, 0, 0, 0, 0, 0));
               this.intValue4 = i4;
            }

            if (GrowableBlocks.isCrop(state4)) {
               GrowableBlocks.Kind kind2 = GrowableBlocks.classify(state4, pos2, this::blockAt);
               if (kind2 != null && this.isCounted(kind2)) {
                  this.growthClueSummary = this.growthClueSummary.plus(switch (kind2) {
                     case KELP -> new GrowthClueSummary(0, 1, 0, 0, 0, 0);
                     case BAMBOO -> new GrowthClueSummary(0, 0, 1, 0, 0, 0);
                     case BERRIES -> new GrowthClueSummary(0, 0, 0, 1, 0, 0);
                     case VINES -> new GrowthClueSummary(0, 0, 0, 0, 1, 0);
                     case DRIPSTONE -> new GrowthClueSummary(0, 0, 0, 0, 0, 1);
                  });
                  this.intValue4 = i4;
               }
            }
         }
      }
   }

   @Override
   protected ChunkEvidenceStore.Evidence evidence() {
      ChunkEvidenceStore.Evidence evidence2 = super.evidence();
      return new ChunkEvidenceStore.Evidence(
         evidence2.mature(),
         evidence2.buds(),
         0,
         this.intValue4 == Integer.MIN_VALUE ? evidence2.sampleY() : this.intValue4,
         BaseEvidence.EMPTY,
         this.growthClueSummary,
         List.of()
      );
   }

   @Override
   protected boolean qualifies(ChunkEvidenceStore.Evidence evidence3) {
      return evidence3.matureAmethyst(this.minMatureClusters.getValue().intValue(), this.minMaturePercent.getValue().intValue())
         || evidence3.sus().score() >= this.threshold();
   }

   private int threshold() {
      return this.sensitivity.getValue().intValue() * 5;
   }

   @Override
   protected int zoneRadius() {
      return this.smartMode.getValue() ? this.mergeRadius.getValue().intValue() : 0;
   }

   @Override
   protected void afterScan() {
      Map<Long, ChunkEvidenceStore.Evidence> map = this.getChunkEvidenceStore().copyOf2();
      HashSet set = new HashSet();
      map.forEach((arg4, arg3) -> {
         if (arg3.sus().score() > 0 || this.qualifies(arg3)) {
            set.add(arg4);
         }
      });
      ArrayList list2 = new ArrayList();

      for (FindingZoneBounds.Snapshot snapshot : (Iterable<FindingZoneBounds.Snapshot>) (Iterable<?>) FindingZoneBounds.split(set, this.zoneRadius())) {
         GrowthClueSummary growthClueSummary2 = GrowthClueSummary.EMPTY;
         byte b = 0;

         for (long l2 : snapshot.members()) {
            ChunkEvidenceStore.Evidence evidence4 = map.get(l2);
            growthClueSummary2 = growthClueSummary2.plus(evidence4.sus());
            b |= (byte)(this.qualifies(evidence4) ? 1 : 0);
         }

         int i6 = b == 0 && growthClueSummary2.score() < this.threshold() ? 0 : 1;

         for (long l3 : snapshot.members()) {
            this.offer(l3, map.get(l3), i6 != 0);
         }

         if (i6 != 0) {
            list2.add(snapshot);
         }
      }

      this.snapshots = List.copyOf(list2);
   }

   @Override
   protected void beginDraw() {
      this.longSet.clear();
   }

   @Override
   protected void drawEvidence(ChunkPos chunkPos2, ChunkEvidenceStore.Evidence evidence5, ThemeSettings themeSettings, int i7) {
      if (this.smartMode.getValue() && this.centroidMarker.getValue()) {
         for (FindingZoneBounds.Snapshot snapshot2 : this.snapshots) {
            if (snapshot2.members().contains(chunkPos2.toLong())) {
               long l4 = snapshot2.members().stream().min(Long::compare).orElseThrow();
               if (this.longSet.size() < 24 && this.longSet.add(l4)) {
                  themeSettings.label(new Vec3d(snapshot2.x(), evidence5.sampleY() + 2, snapshot2.z()), "Possible activity · " + snapshot2.members().size() + " chunks", i7);
               }
               break;
            }
         }
      }
   }

   @Override
   protected String describe(ChunkEvidenceStore.Evidence evidence6) {
      return evidence6.sus().score() > 0 ? evidence6.sus().describe() : evidence6.mature() + " mature, " + evidence6.buds() + " buds (" + evidence6.maturePercent() + "% mature)";
   }

   @Override
   protected int tint() {
      return -3498764;
   }
}
