package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.ThemeSettings;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.chunk.WorldChunk;

public class XRay extends Module {
   private static volatile XRay xRay;
   private static final Map<Block, Integer> INTEGER_BY_BLOCK = new HashMap<>();
   private static final Map<Block, String> STRING_BY_BLOCK = new LinkedHashMap<>();
   private static final String TEXT = "Base Blocks";
   private static final int INT_VALUE = 32;
   private static volatile boolean flag = false;
   private static volatile String text = "Both";
   private static volatile Set<Block> blockSet = Set.of();
   private static volatile boolean flag2;
   private final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "XRay rendering mode", "Both", "See Through", "ESP Outline", "Both"));
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Scan radius", 32.0, 8.0, 64.0, 4.0));
   private final Map<String, BooleanSetting> booleanSettingByString = new LinkedHashMap<>();
   private final ThemeSettings themeSettings = new ThemeSettings(var1x -> this.addSetting(var1x));
   private final BooleanSetting oreColors = this.addSetting(new BooleanSetting("Ore Colors", "Color each marker by what it is", true));
   private final BooleanSetting labels = this.addSetting(new BooleanSetting("Labels", "Name, vein size and distance above each vein", true));
   private final ModeSetting overlayStyle = this.addSetting(new ModeSetting("Overlay Style", "Ore marker shape", "Box", "Box", "Corners", "Filled"));
   private final NumberSetting maxOres = this.addSetting(new NumberSetting("Max Ores", "Nearest ore markers retained", 512.0, 64.0, 2048.0, 64.0));
   private final List<XRay.WithVein> withVeins = new ArrayList<>();
   private final PriorityQueue<XRay.WithVein> withVeins2 = new PriorityQueue<>(Comparator.comparingDouble(XRay.WithVein::distanceSquared).reversed());
   private Set<Block> blockSet2 = Set.of();
   private int intValue = -1;
   private boolean flag3;
   private BlockPos blockPos;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private ClientWorld clientWorld;

   private static void register(String text2, int i, Block... var2) {
      for (Block block2 : var2) {
         INTEGER_BY_BLOCK.put(block2, i);
         STRING_BY_BLOCK.put(block2, text2);
      }
   }

   public XRay() {
      super("XRay", "Highlight ores through blocks", Category.RENDER, -1);
      Set set2 = Set.of("Coal", "Copper", "Quartz");

      for (String text3 : new LinkedHashSet<>(STRING_BY_BLOCK.values())) {
         this.booleanSettingByString.put(text3, this.addSetting(new BooleanSetting(text3, "Show " + text3.toLowerCase(Locale.ROOT), !set2.contains(text3))));
      }

      BooleanSupplier condition = () -> !this.mode.is("See Through");
      this.range.visibleWhen(condition);
      this.maxOres.visibleWhen(condition);
      this.overlayStyle.visibleWhen(condition);
      this.oreColors.visibleWhen(condition);
      this.labels.visibleWhen(condition);
      this.themeSettings
         .bindVisibility(() -> condition.getAsBoolean() && !this.oreColors.getValue(), condition, condition, () -> condition.getAsBoolean() && this.overlayStyle.is("Filled"));
      this.refreshBlocks();
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register(this::render);
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)arg -> refreshStatic());
      xRay = this;
   }

   @Override
   public void onEnable() {
      text = this.mode.getValue();
      this.refreshBlocks();
      flag = true;
      refreshStatic();
      this.clearVeins();
      if (isSeeThrough()) {
         this.reloadTerrain();
      }

      String text4 = FabricLoader.getInstance()
         .getModContainer("sodium")
         .map(arg2 -> "Sodium " + arg2.getMetadata().getVersion().getFriendlyString())
         .orElse("vanilla");
      ClientLog.info("XRay", "Enabled in {} mode, {} block types shown, {} terrain", text, blockSet.size(), text4);
   }

   public List<Setting<?>> generalSettings() {
      return List.of(this.mode, this.overlayStyle, this.range);
   }

   public List<Setting<?>> blockSettings() {
      return List.copyOf(this.booleanSettingByString.values());
   }

   public List<Setting<?>> colorSettings() {
      ArrayList list = new ArrayList<>(List.of(this.oreColors, this.labels));
      list.addAll(this.themeSettings.getColor());
      list.addAll(this.themeSettings.getLineWidth());
      list.addAll(this.themeSettings.getFillOpacity());
      return List.copyOf(list);
   }

   public List<Setting<?>> getMaxOres() {
      return List.of(this.maxOres);
   }

   @Override
   public void onDisable() {
      flag = false;
      refreshStatic();
      this.clearVeins();
      this.reloadTerrain();
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         String text5 = this.mode.getValue();
         byte b = (byte)(isSeeThrough() ? 1 : 0);
         boolean flag4 = this.refreshBlocks();
         if (!text5.equals(text)) {
            text = text5;
            this.clearVeins();
         }

         byte b2 = (byte)(isSeeThrough() ? 1 : 0);
         logToggle(b2 != 0);
         if (b != b2 || flag4 && b2 != 0) {
            ClientLog.debug("XRay", "Rebuilding terrain: mode {}, filters changed {}", text, flag4);
            this.reloadTerrain();
         }

         if (isOutline()) {
            this.scan();
         } else if (!this.withVeins.isEmpty() || this.blockPos != null) {
            this.clearVeins();
         }
      }
   }

   private boolean refreshBlocks() {
      int i2 = 0;
      int i3 = 0;

      for (BooleanSetting booleanSetting : this.booleanSettingByString.values()) {
         if (booleanSetting.getValue()) {
            i2 |= 1 << i3;
         }

         i3++;
      }

      if (i2 == this.intValue) {
         return false;
      } else {
         this.intValue = i2;
         HashSet set3 = new HashSet();
         HashSet set4 = new HashSet();

         for (Block block3 : INTEGER_BY_BLOCK.keySet()) {
            String text6 = STRING_BY_BLOCK.get(block3);
            if (text6 == null) {
               set3.add(block3);
            } else if (this.booleanSettingByString.get(text6).getValue()) {
               set3.add(block3);
               set4.add(block3);
            }
         }

         blockSet = Set.copyOf(set3);
         this.blockSet2 = Set.copyOf(set4);
         this.clearVeins();
         return true;
      }
   }

   private void clearVeins() {
      this.withVeins.clear();
      this.withVeins2.clear();
      this.blockPos = null;
      this.clientWorld = null;
      this.intValue3 = this.intValue4 = 0;
      this.flag3 = false;
   }

   private void scan() {
      int i4 = this.range.getValue().intValue();
      BlockPos pos2 = mc.player.getBlockPos();
      if (this.clientWorld != mc.world || this.blockPos == null || this.intValue2 != i4 || this.blockPos.getSquaredDistance(pos2) > 64.0) {
         this.clearVeins();
         this.clientWorld = mc.world;
         this.blockPos = pos2;
         this.intValue2 = i4;
      }

      if (this.intValue4 > 0) {
         this.intValue4--;
      } else {
         int i5 = i4 * 2 + 1;
         int i6 = i5 * i5 * i5;
         Mutable mutable = new Mutable();

         for (int i7 = 0; i7 < 8192 && this.intValue3 < i6; this.intValue3++) {
            int i8 = this.intValue3 % i5;
            int i9 = this.intValue3 / i5 % i5;
            int i10 = this.intValue3 / (i5 * i5);
            int i11 = spiralOffset(i10);
            int i12 = spiralOffset(i8);
            int i13 = spiralOffset(i9);
            if (i11 * i11 + i12 * i12 + i13 * i13 <= i4 * i4) {
               mutable.set(this.blockPos.getX() + i11, this.blockPos.getY() + i12, this.blockPos.getZ() + i13);
               WorldChunk worldChunk = mc.world.getChunkManager().getWorldChunk(mutable.getX() >> 4, mutable.getZ() >> 4);
               if (worldChunk != null && mutable.getY() >= mc.world.getBottomY() && mutable.getY() <= mc.world.getTopYInclusive()) {
                  Block block4 = worldChunk.getBlockState(mutable).getBlock();
                  if (this.blockSet2.contains(block4)) {
                     int i14 = 0xFF000000 | INTEGER_BY_BLOCK.get(block4);
                     this.withVeins2.add(new XRay.WithVein(mutable.toImmutable(), block4, i14, mutable.getSquaredDistance(this.blockPos), 0));

                     while (this.withVeins2.size() > this.maxOres.getValue().intValue()) {
                        this.withVeins2.poll();
                     }
                  }
               }
            }

            i7++;
         }

         if (!this.flag3 || this.intValue3 >= i6) {
            this.withVeins.clear();
            this.withVeins.addAll(this.withVeins2);
            this.withVeins.sort(Comparator.comparingDouble(XRay.WithVein::distanceSquared));
            this.floodVein();
         }

         if (this.intValue3 >= i6) {
            this.flag3 = true;
            this.intValue3 = 0;
            this.withVeins2.clear();
            this.intValue4 = 10;
         }
      }
   }

   private void floodVein() {
      HashMap map2 = new HashMap(this.withVeins.size() * 2);

      for (int i15 = 0; i15 < this.withVeins.size(); i15++) {
         map2.put(this.withVeins.get(i15).pos(), i15);
      }

      boolean[] flags = new boolean[this.withVeins.size()];
      ArrayDeque queue = new ArrayDeque();

      for (int i16 = 0; i16 < this.withVeins.size(); i16++) {
         if (!flags[i16]) {
            flags[i16] = true;
            XRay.WithVein withVein2 = this.withVeins.get(i16);
            String text7 = groupName(withVein2.block());
            int i17 = 0;
            queue.add(i16);

            while (!queue.isEmpty()) {
               BlockPos pos3 = this.withVeins.get((Integer)queue.poll()).pos();
               i17++;

               for (int i18 = -1; i18 <= 1; i18++) {
                  for (int i19 = -1; i19 <= 1; i19++) {
                     for (int i20 = -1; i20 <= 1; i20++) {
                        Integer integer = (Integer)map2.get(pos3.add(i18, i19, i20));
                        if (integer != null && !flags[integer] && groupName(this.withVeins.get(integer).block()).equals(text7)) {
                           flags[integer] = true;
                           queue.add(integer);
                        }
                     }
                  }
               }
            }

            this.withVeins.set(i16, withVein2.withVein(i17));
         }
      }
   }

   private static String groupName(Block block5) {
      String text8 = STRING_BY_BLOCK.get(block5);
      return "Base Blocks".equals(text8) ? block5.getName().getString() : text8;
   }

   private static int spiralOffset(int i21) {
      return i21 == 0 ? 0 : (i21 % 2 == 1 ? (i21 + 1) / 2 : -i21 / 2);
   }

   private void render(WorldRenderContext worldRenderContext) {
      if (this.isOperational() && this.isInGame() && isOutline() && this.clientWorld == mc.world) {
         try {
            int i22 = 0;
            int i23 = 0;
            double d = this.range.getValue();
            Vec3d vec = mc.player.getEntityPos();

            for (XRay.WithVein withVein3 : this.withVeins) {
               BlockPos pos4 = withVein3.pos();
               WorldChunk worldChunk2 = mc.world.getChunkManager().getWorldChunk(pos4.getX() >> 4, pos4.getZ() >> 4);
               if (worldChunk2 != null && worldChunk2.getBlockState(pos4).getBlock() == withVein3.block()) {
                  Vec3d vec2 = Vec3d.ofCenter(pos4);
                  double d2 = vec.distanceTo(vec2);
                  if (!(d2 >= d)) {
                     if (i22++ >= this.maxOres.getValue().intValue()) {
                        break;
                     }

                     int i24 = this.oreColors.getValue()
                        ? ColorMath.fade(withVein3.color(), ThemeSettings.distanceFade(d2, d))
                        : this.themeSettings.colorFor(withVein3.color(), d2, d, 1.0, pos4.hashCode());
                     this.themeSettings.drawBox(new Box(pos4).expand(0.003), this.overlayStyle.getValue(), i24);
                     if (this.labels.getValue() && withVein3.vein() > 0 && i23 < 32 && i24 >>> 24 != 0) {
                        i23++;
                        String text9 = groupName(withVein3.block()) + (withVein3.vein() > 1 ? " x" + withVein3.vein() : "") + " · " + Math.round(d2) + "m";
                        this.themeSettings.label(vec2.add(0.0, 0.85, 0.0), text9, i24);
                     }
                  }
               }
            }
         } catch (RuntimeException e) {
            ClientLog.errorOnce("ESP", "Ore overlay failed", e);
         }
      }
   }

   private void reloadTerrain() {
      if (mc.world != null && mc.worldRenderer != null) {
         mc.worldRenderer.reload();
      }
   }

   private static void refreshStatic() {
      logToggle(isSeeThrough());
   }

   private static void logToggle(boolean flag5) {
      if (flag5 != flag2) {
         flag2 = flag5;
         ClientLog.debug("XRay", "Terrain see-through {} for chunk rebuilds", flag5 ? "admitted" : "withdrawn");
      }
   }

   public static boolean isActive() {
      return xRay != null && xRay.isEnabled() ? flag : false;
   }

   public static boolean isSeeThrough() {
      return xRay != null && xRay.isEnabled() ? flag && (text.equals("See Through") || text.equals("Both")) : false;
   }

   public static boolean isSeeThroughActive() {
      return flag2;
   }

   public static boolean isOutline() {
      return xRay != null && xRay.isEnabled() ? flag && (text.equals("ESP Outline") || text.equals("Both")) : false;
   }

   public static boolean contains(Block block6) {
      return blockSet.contains(block6);
   }

   static {
      register("Diamond", 4910553, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE);
      register("Emerald", 1564002, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE);
      register("Gold", 16570170, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE);
      register("Iron", 14857359, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE);
      register("Redstone", 16724016, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE);
      register("Lapis", 4025343, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE);
      register("Copper", 15764043, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE);
      register("Coal", 10790052, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE);
      register("Ancient Debris", 12607548, Blocks.ANCIENT_DEBRIS);
      register("Quartz", 16052198, Blocks.NETHER_QUARTZ_ORE);
      register("Base Blocks", 4910553, Blocks.DIAMOND_BLOCK);
      register("Base Blocks", 1564002, Blocks.EMERALD_BLOCK);
      register("Base Blocks", 16570170, Blocks.GOLD_BLOCK);
      register("Base Blocks", 15132390, Blocks.IRON_BLOCK);
      register("Base Blocks", 10259596, Blocks.NETHERITE_BLOCK);
      register("Base Blocks", 16757820, Blocks.CHEST);
      register("Base Blocks", 11554047, Blocks.ENDER_CHEST);
      register("Base Blocks", 16727160, Blocks.SPAWNER);
      register("Base Blocks", 16734810, Blocks.TNT);

      for (Block block7 : new Block[]{Blocks.LAVA, Blocks.WATER, Blocks.OBSIDIAN, Blocks.BEDROCK}) {
         INTEGER_BY_BLOCK.put(block7, 16777215);
      }
   }

   private record WithVein(BlockPos pos, Block block, int color, double distanceSquared, int vein) {
      XRay.WithVein withVein(int i25) {
         return new XRay.WithVein(this.pos, this.block, this.color, this.distanceSquared, i25);
      }
   }
}
