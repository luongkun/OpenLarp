package com.larpclient.module;

import com.larpclient.BaseEvidence;
import com.larpclient.ChunkEvidenceStore;
import com.larpclient.ClientLog;
import com.larpclient.GrowthClueSummary;
import com.larpclient.ThemeSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.block.spawner.TrialSpawnerLogic;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

public final class SpawnerFinder extends ChunkFinderModule {
   public static final int INT_VALUE = 64;
   public static final int INT_VALUE2 = 256;
   public static final int INT_VALUE3 = 24;
   public static final int INT_VALUE4 = 16;
   private final BooleanSetting trialSpawners = this.addSetting(new BooleanSetting("Trial Spawners", "Also find received trial spawners", false));
   private final BooleanSetting spawnerBoxes = this.addSetting(new BooleanSetting("Spawner Boxes", "Outline exact received spawner positions", true));
   private final BooleanSetting spawnerLabels = this.addSetting(new BooleanSetting("Spawner Labels", "Received mob type, coordinates and distance", true));
   private final BooleanSetting rangeRings = this.addSetting(
      new BooleanSetting("Range Rings", "16-block reference ring; server activation ranges can differ", true)
   );
   private final BooleanSetting spawnerTracers = this.addSetting(
      new BooleanSetting("Spawner Tracers", "Lines from the camera to exact spawner positions", false)
   );
   private final List<ChunkEvidenceStore.SpawnerHit> spawnerHits = new ArrayList<>();
   private int intValue4;
   private int intValue5;
   private int intValue6;

   public SpawnerFinder() {
      super("SpawnerFinder", "Highlight loaded spawners and their mob types");
      this.trialSpawners.onChanged(arg -> this.cleanup("spawner types changed"));
   }

   @Override
   public List<Setting<?>> detectionSettings() {
      return List.of(this.trialSpawners);
   }

   @Override
   public List<Setting<?>> markerSettings() {
      ArrayList list = new ArrayList<>(super.markerSettings());
      list.addAll(List.of(this.spawnerBoxes, this.spawnerLabels, this.rangeRings, this.spawnerTracers));
      return List.copyOf(list);
   }

   public static boolean isOf(BlockState state) {
      return state.isOf(Blocks.SPAWNER);
   }

   @Override
   protected boolean candidate(BlockState state2) {
      return isOf(state2) || this.trialSpawners.getValue() && state2.isOf(Blocks.TRIAL_SPAWNER);
   }

   @Override
   protected void beginScan() {
      this.spawnerHits.clear();
   }

   @Override
   protected void clearEvidence() {
      this.spawnerHits.clear();
   }

   @Override
   protected void count(BlockState state3, int i) {
      if (this.candidate(state3)) {
         this.countCandidate(i);
      }
   }

   @Override
   protected void scanBlock(WorldChunk worldChunk, BlockState state4, int i2, int i3, int i4) {
      if (this.candidate(state4)) {
         this.countCandidate(i3);
         if (this.spawnerHits.size() < 64) {
            BlockPos pos = new BlockPos(worldChunk.getPos().getStartX() + i2, i3, worldChunk.getPos().getStartZ() + i4);
            boolean flag = state4.isOf(Blocks.TRIAL_SPAWNER);
            String text = flag ? "Trial Spawner" : "Spawner";

            try {
               BlockEntity blockEntity = worldChunk.getBlockEntity(pos);
               Entity entity2 = null;
               if (blockEntity instanceof MobSpawnerBlockEntity mobSpawnerBlockEntity) {
                  entity2 = mobSpawnerBlockEntity.getLogic().getRenderedEntity(getMc().world, pos);
               } else if (blockEntity instanceof TrialSpawnerBlockEntity trialSpawnerBlockEntity) {
                  TrialSpawnerLogic trialSpawnerLogic = trialSpawnerBlockEntity.getSpawner();
                  entity2 = trialSpawnerLogic.getData().setDisplayEntity(trialSpawnerLogic, getMc().world, trialSpawnerBlockEntity.getSpawnerState());
               }

               if (entity2 != null) {
                  text = entity2.getType().getName().getString() + (flag ? " Trial Spawner" : " Spawner");
               }
            } catch (RuntimeException e) {
               ClientLog.errorOnce("BaseFinding", "Spawner mob label unavailable; retaining generic name and exact position", e);
            }

            this.spawnerHits.add(new ChunkEvidenceStore.SpawnerHit(i2, i3, i4, flag, text));
         }
      }
   }

   @Override
   protected ChunkEvidenceStore.Evidence evidence() {
      ChunkEvidenceStore.Evidence evidence2 = super.evidence();
      return new ChunkEvidenceStore.Evidence(0, 0, evidence2.spawners(), evidence2.sampleY(), BaseEvidence.EMPTY, GrowthClueSummary.EMPTY, this.spawnerHits);
   }

   @Override
   protected boolean qualifies(ChunkEvidenceStore.Evidence evidence3) {
      return evidence3.spawners() > 0;
   }

   @Override
   protected String describe(ChunkEvidenceStore.Evidence evidence4) {
      if (!evidence4.hits().isEmpty()) {
         ChunkEvidenceStore.SpawnerHit spawnerHit = evidence4.hits().getFirst();
         return spawnerHit.name() + " · " + evidence4.spawners() + " blocks · Y:" + spawnerHit.y();
      } else {
         return evidence4.spawners() + " spawner blocks; first at Y:" + evidence4.sampleY();
      }
   }

   @Override
   protected void beginDraw() {
      this.intValue4 = this.intValue5 = this.intValue6 = 0;
   }

   @Override
   protected void drawEvidence(ChunkPos chunkPos, ChunkEvidenceStore.Evidence evidence5, ThemeSettings themeSettings, int i5) {
      for (ChunkEvidenceStore.SpawnerHit spawnerHit2 : evidence5.hits()) {
         if (this.intValue4 >= 256) {
            break;
         }

         BlockPos pos2 = new BlockPos(chunkPos.getStartX() + spawnerHit2.x(), spawnerHit2.y(), chunkPos.getStartZ() + spawnerHit2.z());
         BlockState state5 = getMc().world.getBlockState(pos2);
         if (spawnerHit2.trial() ? this.trialSpawners.getValue() && state5.isOf(Blocks.TRIAL_SPAWNER) : isOf(state5)) {
            this.intValue4++;
            Vec3d vec = Vec3d.ofCenter(pos2);
            if (this.spawnerBoxes.getValue()) {
               themeSettings.drawBox(new Box(pos2).expand(0.03), "Box", i5);
            }

            if (this.spawnerLabels.getValue() && this.intValue5++ < 24) {
               themeSettings.label(
                  vec.add(0.0, 1.0, 0.0),
                  spawnerHit2.name()
                     + " · "
                     + Math.round(vec.distanceTo(getMc().player.getEntityPos()))
                     + "m · "
                     + pos2.getX()
                     + ", "
                     + pos2.getY()
                     + ", "
                     + pos2.getZ(),
                  i5
               );
            }

            if (this.spawnerTracers.getValue()) {
               themeSettings.line(getMc().gameRenderer.getCamera().getCameraPos(), vec, i5);
            }

            if (this.rangeRings.getValue() && this.intValue6++ < 16) {
               for (int i6 = 0; i6 < 48; i6++) {
                  double d = i6 * Math.PI * 2.0 / 48.0;
                  double d2 = (i6 + 1) * Math.PI * 2.0 / 48.0;
                  themeSettings.line(vec.add(Math.cos(d) * 16.0, 0.0, Math.sin(d) * 16.0), vec.add(Math.cos(d2) * 16.0, 0.0, Math.sin(d2) * 16.0), i5);
               }
            }
         }
      }
   }

   @Override
   protected int tint() {
      return -943189;
   }
}
