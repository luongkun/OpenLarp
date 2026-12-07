package com.larpclient.module;

import com.larpclient.ChunkChangeTracker;
import com.larpclient.ClientLog;
import com.larpclient.NotificationHud;
import com.larpclient.ThemeSettings;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.block.AbstractPressurePlateBlock;
import net.minecraft.block.AbstractRedstoneGateBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.ObserverBlock;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.RedstoneTorchBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.LightData;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.light.LightingProvider;

public final class PrimeChunkFinder extends Module {
   private static PrimeChunkFinder primeChunkFinder;
   private final NumberSetting scanRadius = this.addSetting(new NumberSetting("Scan Radius", "Loaded chunk radius", 8.0, 1.0, 12.0, 1.0));
   private final BooleanSetting tracers = this.addSetting(new BooleanSetting("Tracers", "Draw lines to detected chunks", true));
   private final BooleanSetting labels = this.addSetting(new BooleanSetting("Labels", "Show the received activity signal", true));
   private final BooleanSetting notifications = this.addSetting(new BooleanSetting("Notifications", "Notify once per discovered chunk", true));
   private final BooleanSetting chatAlerts = this.addSetting(new BooleanSetting("Chat Alerts", "Report discovery coordinates in local chat", true));
   private final ThemeSettings themeSettings = new ThemeSettings(var1 -> this.addSetting(var1));
   private final ChunkChangeTracker chunkChangeTracker = new ChunkChangeTracker();
   private final LinkedHashMap<Long, String> stringByLong = new LinkedHashMap<>();
   private final Set<Long> longSet = new HashSet<>();
   private final LinkedHashMap<Long, Long> longByLong = new LinkedHashMap<>();
   private final ArrayDeque<ChunkPos> chunkPoss = new ArrayDeque<>();
   private ClientWorld clientWorld;
   private long longValue;
   private long longValue2 = -20L;
   private final ArrayDeque<Long> longs = new ArrayDeque<>();

   public PrimeChunkFinder() {
      super("Prime Chunk Finder", "Detect underground light and redstone activity", Category.RENDER, -1);
      primeChunkFinder = this;
      this.scanRadius.onChanged(arg -> {
         if (this.clientWorld != null) {
            this.reset(getMc().world);
         }
      });
      this.chatAlerts.visibleWhen(this.notifications::getValue);
      this.notifications.onChanged(arg -> this.longs.clear());
      ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(arg, arg2) -> {
         if (arg == this.clientWorld) {
            long l = arg2.getPos().toLong();
            this.chunkChangeTracker.removeChunk(l);
            this.stringByLong.remove(l);
            this.longSet.remove(l);
            this.longs.remove(l);
         }
      });
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)arg -> this.render());
   }

   private void reset(ClientWorld world2) {
      this.chunkChangeTracker.clear();
      this.stringByLong.clear();
      this.longSet.clear();
      this.longByLong.clear();
      this.chunkPoss.clear();
      this.longs.clear();
      this.clientWorld = world2;
      this.longValue = 0L;
      this.longValue2 = -20L;
      NotificationHud.getInstance().dismiss(this.getName());
      if (world2 != null && getMc().player != null) {
         ChunkPos chunkPos = mc.player.getChunkPos();
         int i = this.scanRadius.getValue().intValue();
         ArrayList<ChunkPos> list = new ArrayList<>();

         for (int i2 = -i; i2 <= i; i2++) {
            for (int i3 = -i; i3 <= i; i3++) {
               list.add(new ChunkPos(chunkPos.x + i2, chunkPos.z + i3));
            }
         }

         list.sort(Comparator.comparingLong(arg3 -> (long)(arg3.x - chunkPos.x) * (arg3.x - chunkPos.x) + (long)(arg3.z - chunkPos.z) * (arg3.z - chunkPos.z)));
         this.chunkPoss.addAll(list);
      }
   }

   @Override
   public void onEnable() {
      this.reset(getMc().world);
      ClientLog.info(
         "BaseFinding",
         "Prime Chunk Finder active: received light/redstone changes below Y0, loaded radius {}, initial light is baseline",
         this.scanRadius.getValue()
      );
   }

   @Override
   public void onDisable() {
      ClientLog.debug("BaseFinding", "Prime Chunk Finder cleanup: {} light histories, {} findings", this.chunkChangeTracker.size2(), this.stringByLong.size());
      this.reset(null);
   }

   private boolean isInRange(int i4, int i5) {
      if (this.clientWorld != null && mc.player != null) {
         ChunkPos chunkPos2 = mc.player.getChunkPos();
         int i6 = this.scanRadius.getValue().intValue();
         return Math.abs((long)i4 - chunkPos2.x) <= i6
            && Math.abs((long)i5 - chunkPos2.z) <= i6
            && this.clientWorld.getChunkManager().getWorldChunk(i4, i5) != null;
      } else {
         return false;
      }
   }

   public static void onLightUpdate(ClientWorld world3, int i7, int i8, LightData lightData, boolean flag) {
      if (primeChunkFinder != null && primeChunkFinder.isEnabled()) {
         PrimeChunkFinder primeChunkFinder2 = primeChunkFinder;
         if (primeChunkFinder2 != null && primeChunkFinder2.isRuntimeActive() && world3 != null && world3 == getMc().world && mc.isOnThread() && mc.player != null) {
            if (primeChunkFinder2.clientWorld != world3) {
               primeChunkFinder2.reset(world3);
            }

            if (primeChunkFinder2.isInRange(i7, i8)) {
               try {
                  primeChunkFinder2.chunkChangeTracker
                     .recordSection(
                        i7,
                        i8,
                        world3.getChunkManager().getLightingProvider().getBottomY(),
                        lightData.getInitedBlock(),
                        lightData.getUninitedBlock(),
                        lightData.getBlockNibbles(),
                        flag
                     );
               } catch (RuntimeException e) {
                  ClientLog.errorOnce("BaseFinding", "Prime light capture failed; later received packets can recover", e);
               }
            }
         }
      }
   }

   public static boolean isRedstone(BlockState state) {
      return state.getBlock() instanceof RedstoneWireBlock
         || state.getBlock() instanceof AbstractRedstoneGateBlock
         || state.getBlock() instanceof PistonBlock
         || state.getBlock() instanceof ObserverBlock
         || state.getBlock() instanceof LeverBlock
         || state.getBlock() instanceof ButtonBlock
         || state.getBlock() instanceof AbstractPressurePlateBlock
         || state.getBlock() instanceof HopperBlock
         || state.getBlock() instanceof DispenserBlock
         || state.getBlock() instanceof RedstoneTorchBlock
         || state.isOf(Blocks.REDSTONE_LAMP)
         || state.isOf(Blocks.TRIPWIRE)
         || state.isOf(Blocks.TRIPWIRE_HOOK);
   }

   public static void onBlockUpdate(ClientWorld world4, BlockPos pos2, BlockState state2) {
      if (primeChunkFinder != null && primeChunkFinder.isEnabled()) {
         PrimeChunkFinder primeChunkFinder3 = primeChunkFinder;
         if (primeChunkFinder3 != null
            && primeChunkFinder3.isRuntimeActive()
            && primeChunkFinder3.clientWorld == world4
            && world4 == getMc().world
            && mc.isOnThread()
            && pos2.getY() < 0
            && primeChunkFinder3.isInRange(pos2.getX() >> 4, pos2.getZ() >> 4)) {
            BlockState state3 = world4.getBlockState(pos2);
            if (!state3.equals(state2)) {
               if (state3.getLuminance() > state2.getLuminance()) {
                  primeChunkFinder3.longByLong.put(pos2.asLong(), primeChunkFinder3.longValue + 100L);

                  while (primeChunkFinder3.longByLong.size() > 256) {
                     primeChunkFinder3.longByLong.remove(primeChunkFinder3.longByLong.keySet().iterator().next());
                  }
               }

               if (isRedstone(state3) || isRedstone(state2)) {
                  primeChunkFinder3.report(pos2, "Redstone activity");
               }
            }
         }
      }
   }

   private boolean isKnown(long l2) {
      return this.longSet.contains(l2) || mc.player != null && mc.player.getChunkPos().toLong() == l2;
   }

   private void report(BlockPos pos3, String text2) {
      long l3 = ChunkPos.toLong(pos3.getX() >> 4, pos3.getZ() >> 4);
      if (!this.isKnown(l3) && !this.stringByLong.containsKey(l3)) {
         this.stringByLong.put(l3, text2);

         while (this.stringByLong.size() > 256) {
            long l4 = this.stringByLong.keySet().iterator().next();
            this.stringByLong.remove(l4);
            this.longs.remove(l4);
         }

         ClientLog.debug("BaseFinding", "Prime discovery: chunk [{}, {}], {}", pos3.getX() >> 4, pos3.getZ() >> 4, text2);
         if (this.notifications.getValue()) {
            this.longs.add(l3);
         }
      }
   }

   private BlockState blockAt(BlockPos pos4) {
      WorldChunk worldChunk = this.clientWorld.getChunkManager().getWorldChunk(pos4.getX() >> 4, pos4.getZ() >> 4);
      return worldChunk == null ? Blocks.AIR.getDefaultState() : worldChunk.getBlockState(pos4);
   }

   private boolean isSignificant(ChunkChangeTracker.Change change) {
      int i9 = Math.max(change.before(), change.after());
      BlockPos pos5 = change.pos();
      int i10 = Math.max(5, 15 - i9);

      for (int i11 = -i10; i11 <= i10; i11++) {
         for (int i12 = -i10 + Math.abs(i11); i12 <= i10 - Math.abs(i11); i12++) {
            int i13 = i10 - Math.abs(i11) - Math.abs(i12);

            for (int i14 = -i13; i14 <= i13; i14++) {
               int i15 = Math.abs(i11) + Math.abs(i12) + Math.abs(i14);
               BlockState state4 = this.blockAt(pos5.add(i11, i12, i14));
               if (state4.getLuminance() >= i9 + i15) {
                  return true;
               }

               if (i9 <= 5
                  && i15 <= 5
                  && (
                     state4.isOf(Blocks.AMETHYST_BLOCK)
                        || state4.isOf(Blocks.BUDDING_AMETHYST)
                        || state4.isOf(Blocks.AMETHYST_CLUSTER)
                        || state4.isOf(Blocks.SMALL_AMETHYST_BUD)
                        || state4.isOf(Blocks.MEDIUM_AMETHYST_BUD)
                        || state4.isOf(Blocks.LARGE_AMETHYST_BUD)
                  )) {
                  return true;
               }

               if (i9 <= 9 && i15 <= 9 - i9 && (state4.isOf(Blocks.REDSTONE_ORE) || state4.isOf(Blocks.DEEPSLATE_REDSTONE_ORE))) {
                  return true;
               }
            }
         }
      }

      for (Entry entry : this.longByLong.entrySet()) {
         if (pos5.getManhattanDistance(BlockPos.fromLong((Long)entry.getKey())) <= 15 - i9) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         if (this.clientWorld != mc.world) {
            this.reset(mc.world);
         }

         this.longValue++;
         ChunkPos chunkPos3 = mc.player.getChunkPos();
         double d;
         if (((d = mc.player.getY() - 0.0) == 0.0 ? 0 : (d < 0.0 ? -1 : 1)) < 0) {
            this.longSet.add(chunkPos3.toLong());
            this.stringByLong.remove(chunkPos3.toLong());
            this.longs.remove(chunkPos3.toLong());
         }

         if (this.longValue % 20L == 0L) {
            this.chunkChangeTracker.retain(arg4 -> {
               ChunkPos chunkPos7 = new ChunkPos(arg4);
               return this.isInRange(chunkPos7.x, chunkPos7.z);
            });
            this.stringByLong.keySet().removeIf(arg4 -> {
               ChunkPos chunkPos6 = new ChunkPos(arg4);
               return !this.isInRange(chunkPos6.x, chunkPos6.z);
            });
            this.longSet.removeIf(arg4 -> {
               ChunkPos chunkPos6 = new ChunkPos(arg4);
               return !this.isInRange(chunkPos6.x, chunkPos6.z);
            });
            this.longByLong.values().removeIf(arg4 -> arg4 < this.longValue);
         }

         for (int i16 = 0; i16 < 8 && !this.chunkPoss.isEmpty(); i16++) {
            ChunkPos chunkPos4 = this.chunkPoss.remove();
            if (this.isInRange(chunkPos4.x, chunkPos4.z) && !this.chunkChangeTracker.hasChunk(chunkPos4.toLong())) {
               LightingProvider lightingProvider = this.clientWorld.getChunkManager().getLightingProvider();
               BitSet bitSet = new BitSet();
               ArrayList list2 = new ArrayList();

               for (int i17 = Math.max(-4, this.clientWorld.getBottomSectionCoord()); i17 < 0; i17++) {
                  ChunkNibbleArray chunkNibbleArray = lightingProvider.get(LightType.BLOCK).getLightSection(ChunkSectionPos.from(chunkPos4.x, i17, chunkPos4.z));
                  if (chunkNibbleArray != null) {
                     bitSet.set(i17 - lightingProvider.getBottomY());
                     list2.add(chunkNibbleArray.asByteArray());
                  }
               }

               this.chunkChangeTracker.recordSection(chunkPos4.x, chunkPos4.z, lightingProvider.getBottomY(), bitSet, new BitSet(), list2, true);
            }
         }

         for (ChunkChangeTracker.Change change2 : this.chunkChangeTracker.drain(8)) {
            BlockPos pos6 = change2.pos();
            long l6 = ChunkPos.toLong(pos6.getX() >> 4, pos6.getZ() >> 4);
            if (!this.isKnown(l6)
               && !this.stringByLong.containsKey(l6)
               && this.isInRange(pos6.getX() >> 4, pos6.getZ() >> 4)
               && !this.isSignificant(change2)) {
               this.report(pos6, "Underground light changed");
            }
         }

         long l7;
         if (((l7 = this.longValue - this.longValue2 - 20L) == 0L ? 0 : (l7 < 0L ? -1 : 1)) >= 0 && !this.longs.isEmpty()) {
            long l5 = this.longs.remove();
            String text3 = this.stringByLong.get(l5);
            if (text3 != null && this.notifications.getValue()) {
               ChunkPos chunkPos5 = new ChunkPos(l5);
               String text4 = text3 + ": " + (chunkPos5.getStartX() + 8) + ", " + (chunkPos5.getStartZ() + 8);
               NotificationHud.getInstance().show(this.getName(), text4, NotificationHud.Severity.INFO);
               if (this.chatAlerts.getValue()) {
                  mc.getMessageHandler().onGameMessage(Text.literal("(Prime Chunk Finder) " + text4), false);
               }

               this.longValue2 = this.longValue;
            }
         }
      }
   }

   private void render() {
      if (this.isRuntimeActive() && this.isInGame() && this.clientWorld == mc.world) {
         int i18 = 0;

         for (Entry entry2 : this.stringByLong.entrySet()) {
            ChunkPos chunkPos8 = new ChunkPos((Long)entry2.getKey());
            if (this.isInRange(chunkPos8.x, chunkPos8.z)) {
               Vec3d vec = new Vec3d(chunkPos8.getStartX() + 8, 63.0, chunkPos8.getStartZ() + 8);
               int i19 = this.themeSettings
                  .colorFor(-10101600, vec.distanceTo(mc.player.getEntityPos()), (this.scanRadius.getValue() + 1.0) * 16.0, 1.0, chunkPos8.hashCode());
               this.themeSettings
                  .drawBox(new Box(chunkPos8.getStartX(), 62.9, chunkPos8.getStartZ(), chunkPos8.getStartX() + 16, 63.1, chunkPos8.getStartZ() + 16), "Filled", i19);
               if (this.tracers.getValue()) {
                  this.themeSettings.line(mc.gameRenderer.getCamera().getCameraPos(), vec, i19);
               }

               if (this.labels.getValue() && i18++ < 24) {
                  this.themeSettings.label(vec.add(0.0, 1.0, 0.0), (String)entry2.getValue(), i19);
               }
            }
         }
      }
   }

   @Override
   public String getStatus() {
      return this.stringByLong.size() + " activity chunks";
   }
}
