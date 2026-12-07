package com.larpclient.module;

import com.larpclient.ChunkEvidenceStore;
import com.larpclient.ChunkScanBudget;
import com.larpclient.ClientLog;
import com.larpclient.FindingZoneBounds;
import com.larpclient.NotificationHud;
import com.larpclient.ThemeSettings;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public abstract class ChunkFinderModule extends Module {
   private final NumberSetting scanRadius = this.addSetting(new NumberSetting("Scan Radius", "Loaded chunks around the player", 4.0, 1.0, 12.0, 1.0));
   private final NumberSetting sectionsPerTick = this.addSetting(
      new NumberSetting("Sections Per Tick", "At most 4096 block reads per matching section", 2.0, 1.0, 8.0, 1.0)
   );
   private final NumberSetting rescanSeconds = this.addSetting(
      new NumberSetting("Rescan Seconds", "Minimum interval between complete scans of a chunk", 2.0, 1.0, 30.0, 1.0)
   );
   private final NumberSetting markerY = this.addSetting(new NumberSetting("Marker Y", "Height of the thin chunk markers", 64.0, -64.0, 320.0, 1.0));
   private final NumberSetting maxMarkers = this.addSetting(new NumberSetting("Max Markers", "Nearest qualifying chunks drawn", 64.0, 1.0, 256.0, 1.0));
   private final ModeSetting markerStyle = this.addSetting(
      new ModeSetting("Marker Style", "Chunk outline or translucent slab", "Filled", "Box", "Corners", "Filled")
   );
   private final BooleanSetting labels = this.addSetting(new BooleanSetting("Labels", "Evidence labels on the nearest 24 chunk markers", true));
   private final BooleanSetting tracers = this.addSetting(new BooleanSetting("Tracers", "Lines from the camera to chunk markers", false));
   private final BooleanSetting notifications = this.addSetting(
      new BooleanSetting("Notifications", "Deduplicated discoveries, at most one alert per second", true)
   );
   private final BooleanSetting chatAlerts = this.addSetting(new BooleanSetting("Chat Alerts", "Include coordinates and observed evidence in local chat", true));
   private final BooleanSetting alertSound = this.addSetting(new BooleanSetting("Alert Sound", "Play a local chime for each delivered discovery alert", false));
   private final ThemeSettings themeSettings = new ThemeSettings(var1x -> this.addSetting(var1x));
   private final ChunkScanBudget<WorldChunk> chunkScanBudget = new ChunkScanBudget<>();
   private final ChunkEvidenceStore chunkEvidenceStore = new ChunkEvidenceStore();
   private final ArrayDeque<ChunkFinderModule.Discovery> z = new ArrayDeque<>();
   private List<Long> longs = List.of();
   private final Map<Long, Long> longByLong = new HashMap<>();
   private ClientWorld clientWorld;
   private long longValue;
   private int intValue;
   private int y;
   private int intValue2;
   private int intValue3;
   private int x;
   private final ChunkScanBudget.Callback<WorldChunk> callback = new ChunkScanBudget.Callback<WorldChunk>() {
      public WorldChunk loaded(int i, int i2) {
         return ChunkFinderModule.this.clientWorld.getChunkManager().getWorldChunk(i, i2);
      }

      @Override
      public boolean due(int i9, int i2) {
         return ChunkFinderModule.this.chunkEvidenceStore
            .isCoolingDown(ChunkPos.toLong(i9, i2), ChunkFinderModule.this.longValue, ChunkFinderModule.this.rescanSeconds.getValue().longValue() * 20L);
      }

      public int sections(WorldChunk worldChunk) {
         return worldChunk.getSectionArray().length;
      }

      @Override
      public void begin() {
         ChunkFinderModule.this.intValue = ChunkFinderModule.this.y = ChunkFinderModule.this.intValue2 = 0;
         ChunkFinderModule.this.intValue3 = Integer.MIN_VALUE;
         ChunkFinderModule.this.beginScan();
      }

      public void begin(WorldChunk worldChunk2) {
         this.begin();
         ChunkFinderModule.this.beginChunk(worldChunk2);
      }

      public boolean candidate(WorldChunk worldChunk3, int i2) {
         int i3 = worldChunk3.getBottomY() + i2 * 16;
         return i3 + 15L >= ChunkFinderModule.this.minimumY()
            && i3 <= ChunkFinderModule.this.maximumY()
            && ChunkFinderModule.this.sectionCandidate(worldChunk3, i2);
      }

      public void scan(WorldChunk worldChunk4, int i2) {
         int i11 = worldChunk4.getBottomY() + i2 * 16;
         ChunkSection chunkSection = worldChunk4.getSectionArray()[i2];
         int i4 = (int)Math.min(15L, (long)ChunkFinderModule.this.maximumY() - i11);
         int i5 = (int)Math.max(0L, (long)ChunkFinderModule.this.minimumY() - i11);

         for (int i6 = i5; i6 <= i4; i6++) {
            for (int i7 = 0; i7 < 16; i7++) {
               for (int i8 = 0; i8 < 16; i8++) {
                  ChunkFinderModule.this.scanBlock(worldChunk4, chunkSection.getBlockState(i7, i6, i8), i7, i11 + i6, i8);
               }
            }
         }
      }

      @Override
      public void finish(int i10, int i2) {
         ChunkEvidenceStore.Evidence evidence2 = ChunkFinderModule.this.evidence();
         long l = ChunkPos.toLong(i10, i2);
         if (ChunkFinderModule.this.chunkEvidenceStore.offer(l, evidence2, ChunkFinderModule.this.qualifies(evidence2), ChunkFinderModule.this.longValue)) {
            ChunkFinderModule.this.report(l, evidence2);
         }
      }
   };

   protected ChunkFinderModule(String text2, String text3) {
      super(text2, text3, Category.RENDER, -1);
      this.themeSettings.bindVisibility(() -> true, () -> true, () -> true, () -> this.markerStyle.is("Filled"));
      this.scanRadius.onChanged(arg -> this.cleanup("radius changed"));
      this.rescanSeconds.onChanged(arg -> this.cleanup("rescan interval changed"));
      this.notifications.onChanged(arg -> {
         this.z.clear();
         this.x = 0;
      });
      this.chatAlerts.visibleWhen(this.notifications::getValue);
      this.alertSound.visibleWhen(this.notifications::getValue);
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)arg -> this.render());
      ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(arg, arg2) -> {
         if (arg == this.clientWorld) {
            ChunkPos chunkPos = arg2.getPos();
            this.chunkEvidenceStore.remove(chunkPos.toLong());
            this.chunkScanBudget.complete(chunkPos.x, chunkPos.z);
            this.z.removeIf(arg3 -> arg3.key() == chunkPos.toLong());
         }
      });
   }

   protected abstract boolean candidate(BlockState var1);

   protected abstract boolean qualifies(ChunkEvidenceStore.Evidence var1);

   protected abstract String describe(ChunkEvidenceStore.Evidence var1);

   protected abstract int tint();

   protected int minimumY() {
      return Integer.MIN_VALUE;
   }

   protected void beginScan() {
   }

   protected void beginChunk(WorldChunk worldChunk5) {
   }

   protected void beforeScan() {
   }

   protected void afterScan() {
   }

   protected void beginDraw() {
   }

   protected int zoneRadius() {
      return 0;
   }

   protected final ChunkEvidenceStore getChunkEvidenceStore() {
      return this.chunkEvidenceStore;
   }

   protected final long getScanTick() {
      return this.longValue;
   }

   protected final void rescanChunk(long l2) {
      ChunkPos chunkPos2 = new ChunkPos(l2);
      this.chunkScanBudget.complete(chunkPos2.x, chunkPos2.z);
      this.chunkEvidenceStore.forget(l2);
   }

   protected final void offer(long l3, ChunkEvidenceStore.Evidence evidence3, boolean flag) {
      if (this.chunkEvidenceStore.offerFresh(l3, evidence3, flag, this.longValue)) {
         this.report(l3, evidence3);
      }
   }

   protected boolean sectionCandidate(WorldChunk worldChunk6, int i12) {
      ChunkSection chunkSection2 = worldChunk6.getSectionArray()[i12];
      return !chunkSection2.isEmpty() && chunkSection2.hasAny(this::candidate);
   }

   protected void scanBlock(WorldChunk worldChunk7, BlockState state2, int i13, int i14, int i15) {
      this.count(state2, i13, i14, i15);
   }

   protected void clearEvidence() {
   }

   protected ChunkEvidenceStore.Evidence evidence() {
      return new ChunkEvidenceStore.Evidence(this.intValue, this.y, this.intValue2, this.intValue3);
   }

   public List<Setting<?>> detectionSettings() {
      return List.of();
   }

   protected final int getScanRadius() {
      return this.scanRadius.getValue().intValue();
   }

   public List<Setting<?>> scanSettings() {
      return List.of(this.scanRadius, this.sectionsPerTick, this.rescanSeconds);
   }

   public List<Setting<?>> markerSettings() {
      return List.of(this.markerY, this.maxMarkers, this.markerStyle, this.labels, this.tracers);
   }

   public List<Setting<?>> alertSettings() {
      return List.of(this.notifications, this.chatAlerts, this.alertSound);
   }

   protected int maximumY() {
      return Integer.MAX_VALUE;
   }

   protected abstract void count(BlockState var1, int var2);

   protected void count(BlockState state3, int i16, int i17, int i18) {
      this.count(state3, i17);
   }

   protected void drawEvidence(ChunkPos chunkPos3, ChunkEvidenceStore.Evidence evidence4, ThemeSettings themeSettings2, int i19) {
   }

   protected final void countHit(int i20) {
      this.intValue++;
      if (this.intValue3 == Integer.MIN_VALUE) {
         this.intValue3 = i20;
      }
   }

   protected final void bumpGeneration() {
      this.y++;
   }

   protected final void countCandidate(int i21) {
      this.intValue2++;
      if (this.intValue3 == Integer.MIN_VALUE) {
         this.intValue3 = i21;
      }
   }

   protected final void cleanup(String text4) {
      if (this.chunkEvidenceStore.size3() > 0 || !this.z.isEmpty()) {
         ClientLog.debug("BaseFinding", "{} cleanup: {} ({} flags)", this.getName(), text4, this.chunkEvidenceStore.size2());
      }

      this.chunkScanBudget.reset();
      this.clearEvidence();
      this.chunkEvidenceStore.clear();
      this.z.clear();
      this.longByLong.clear();
      NotificationHud.getInstance().dismiss(this.getName());
      this.longs = List.of();
      this.x = 0;
      this.longValue = 0L;
   }

   @Override
   public void onEnable() {
      this.cleanup("activation");
      this.clientWorld = getMc().world;
      ClientLog.info("BaseFinding", "{} active: received-data scan, radius {}", this.getName(), this.scanRadius.getValue().intValue());
   }

   @Override
   public void onDisable() {
      this.cleanup("disable or world suspension");
      this.clientWorld = null;
      ClientLog.debug("BaseFinding", "{} released world scan state", this.getName());
   }

   private void report(long l4, ChunkEvidenceStore.Evidence evidence5) {
      ChunkPos chunkPos4 = new ChunkPos(l4);
      ClientLog.debug("BaseFinding", "{} found chunk [{}, {}]: {}", this.getName(), chunkPos4.x, chunkPos4.z, this.describe(evidence5));
      if (this.notifications.getValue()) {
         if (this.z.size() < 64) {
            this.z.addLast(new ChunkFinderModule.Discovery(l4, this.describe(evidence5)));
         } else {
            this.x++;
         }
      }
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         if (this.clientWorld != mc.world) {
            this.cleanup("world changed");
            this.clientWorld = mc.world;
         }

         this.longValue++;
         this.longByLong.values().removeIf(arg4 -> this.longValue - arg4 >= 1200L);
         ChunkPos chunkPos5 = mc.player.getChunkPos();
         int i22 = this.scanRadius.getValue().intValue();
         this.chunkEvidenceStore
            .retain(
               arg5 -> {
                  ChunkPos chunkPos6 = new ChunkPos(arg5);
                  return Math.abs((long)chunkPos6.x - chunkPos5.x) <= i22
                     && Math.abs((long)chunkPos6.z - chunkPos5.z) <= i22
                     && this.clientWorld.getChunkManager().getWorldChunk(chunkPos6.x, chunkPos6.z) != null;
               },
               this.longValue
            );
         this.beforeScan();
         this.chunkScanBudget.schedule(this.callback, chunkPos5.x, chunkPos5.z, i22, this.sectionsPerTick.getValue().intValue());
         this.afterScan();
         this.longs = this.chunkEvidenceStore
            .copyOf()
            .keySet()
            .stream()
            .sorted(Comparator.comparingDouble(this::distanceTo))
            .limit(this.maxMarkers.getValue().intValue())
            .toList();
         long l5;
         if (((l5 = this.longValue % 20L - 0L) == 0L ? 0 : (l5 < 0L ? -1 : 1)) == 0) {
            this.announceZones();
         }
      }
   }

   private double distanceTo(long l6) {
      ChunkPos chunkPos7 = new ChunkPos(l6);
      double d = chunkPos7.getStartX() + 8.0 - mc.player.getX();
      double d2 = chunkPos7.getStartZ() + 8.0 - mc.player.getZ();
      return d * d + d2 * d2;
   }

   private void announceZones() {
      if (this.notifications.getValue()) {
         Map<Long, ChunkEvidenceStore.Evidence> map = this.chunkEvidenceStore.copyOf();

         while (!this.z.isEmpty()) {
            ChunkFinderModule.Discovery discovery2 = this.z.removeFirst();
            if (map.containsKey(discovery2.key())) {
               ChunkPos chunkPos8 = new ChunkPos(discovery2.key());
               FindingZoneBounds.Snapshot snapshot = FindingZoneBounds.split(map.keySet(), this.zoneRadius())
                  .stream()
                  .filter(arg6 -> arg6.members().contains(discovery2.key()))
                  .findFirst()
                  .orElseThrow();
               this.z.removeIf(arg6 -> snapshot.members().contains(arg6.key()));
               boolean flag2 = snapshot.members().stream().anyMatch(this.longByLong::containsKey);
               if (this.longByLong.size() + snapshot.members().size() > 1024) {
                  this.longByLong.entrySet().stream().min(Entry.comparingByValue()).ifPresent(arg6 -> this.longByLong.remove(arg6.getKey()));
               }

               for (long l7 : snapshot.members()) {
                  if (this.longByLong.size() < 1024) {
                     this.longByLong.put(l7, this.longValue);
                  }
               }

               if (!flag2) {
                  String text5 = snapshot.members().size() > 1
                     ? "Zone ("
                        + snapshot.members().size()
                        + " chunks) at X:"
                        + Math.round(snapshot.x())
                        + " Z:"
                        + Math.round(snapshot.z())
                        + " · "
                        + Math.round(Math.hypot(snapshot.x() - mc.player.getX(), snapshot.z() - mc.player.getZ()))
                        + "m"
                     : "Chunk [" + chunkPos8.x + ", " + chunkPos8.z + "] at X:" + chunkPos8.getStartX() + " Z:" + chunkPos8.getStartZ();
                  NotificationHud.getInstance().show(this.getName(), text5, NotificationHud.Severity.INFO);
                  if (this.chatAlerts.getValue()) {
                     mc.getMessageHandler().onGameMessage(Text.literal("[Larp/" + this.getName() + "] " + text5 + ": " + discovery2.evidence()), false);
                  }

                  if (this.alertSound.getValue()) {
                     mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
                  }

                  return;
               }
            }
         }

         if (this.x > 0) {
            NotificationHud.getInstance().show(this.getName(), this.x + " additional discoveries; see chunk markers", NotificationHud.Severity.INFO);
            this.x = 0;
         }
      }
   }

   private void render() {
      if (this.isRuntimeActive() && this.isInGame() && this.clientWorld == mc.world) {
         try {
            Map<Long, ChunkEvidenceStore.Evidence> map2 = this.chunkEvidenceStore.copyOf();
            double d3 = Math.clamp(this.markerY.getValue(), (double)this.clientWorld.getBottomY(), (double)(this.clientWorld.getTopYInclusive() - 1));
            double d4 = Math.sqrt(2.0) * (this.scanRadius.getValue() + 1.0) * 16.0;
            Vec3d vec = mc.gameRenderer.getCamera().getCameraPos();
            int i23 = 0;
            this.beginDraw();

            for (long l8 : this.longs) {
               ChunkEvidenceStore.Evidence evidence6 = map2.get(l8);
               ChunkPos chunkPos9 = new ChunkPos(l8);
               if (evidence6 != null && this.clientWorld.getChunkManager().getWorldChunk(chunkPos9.x, chunkPos9.z) != null) {
                  double d5 = Math.sqrt(this.distanceTo(l8));
                  int i24 = this.themeSettings.colorFor(this.tint(), d5, d4, 1.0, chunkPos9.hashCode());
                  Box box = new Box(chunkPos9.getStartX(), d3, chunkPos9.getStartZ(), chunkPos9.getStartX() + 16, d3 + 0.35, chunkPos9.getStartZ() + 16);
                  this.drawEvidence(chunkPos9, evidence6, this.themeSettings, i24);
                  this.themeSettings.drawBox(box, this.markerStyle.getValue(), i24);
                  Vec3d vec2 = new Vec3d(chunkPos9.getStartX() + 8, d3 + 0.4, chunkPos9.getStartZ() + 8);
                  if (this.tracers.getValue()) {
                     this.themeSettings.line(vec, vec2, i24);
                  }

                  if (this.labels.getValue() && i23++ < 24) {
                     this.themeSettings.label(vec2.add(0.0, 0.8, 0.0), this.describe(evidence6), i24);
                  }
               }
            }
         } catch (RuntimeException e) {
            ClientLog.errorOnce("BaseFinding", this.getName() + " marker rendering failed; scan remains active", e);
         }
      }
   }

   @Override
   public String getStatus() {
      return this.chunkEvidenceStore.size2() + " chunks";
   }

   private record Discovery(long key, String evidence) {
   }
}
