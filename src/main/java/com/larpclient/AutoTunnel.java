package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class AutoTunnel extends AutomationModule {
   private static AutoTunnel autoTunnel;
   private final BooleanSetting legit = this.bool("Legit", "Select the best hotbar tool while smoothly aiming at each block", false);
   private final ModeSetting width = this.addSetting(
      new ModeSetting("Width", "Tunnel cross section; 1x1 is a crawl tunnel that needs a crawling start", "1x2", "1x1", "1x2", "3x3")
   );
   private final NumberSetting reach = this.number("Reach", "How far ahead to mine", 4.0, 2.0, 6.0, 1.0);
   private final BooleanSetting baseFinder = this.bool("Base finder", "Walk a fixed heading, avoid hazards and stop at nearby storage clusters", false);
   private final NumberSetting hazardScan = this.number("Hazard scan", "Distance ahead to inspect lava, water and drops", 6.0, 3.0, 12.0, 1.0);
   private final BooleanSetting avoidLava = this.bool("Avoid lava", "Avoid lava beside, above and below the tunnel", true);
   private final BooleanSetting avoidWater = this.bool("Avoid water", "Avoid water that would flood the tunnel", true);
   private final BooleanSetting avoidDrops = this.bool("Avoid drops", "Avoid drops of two or more blocks", true);
   private final BooleanSetting avoidGravel = this.bool("Avoid gravel", "Avoid falling sand and gravel above the tunnel", false);
   private final NumberSetting detour = this.number("Detour", "Maximum sideways distance for a safe return to the main heading", 4.0, 2.0, 12.0, 1.0);
   private final BooleanSetting chests = this.storageToggle("Chests", "Include chests and trapped chests", true);
   private final BooleanSetting barrels = this.storageToggle("Barrels", "Include barrels", true);
   private final BooleanSetting enderChests = this.storageToggle("Ender Chests", "Include ender chests", true);
   private final BooleanSetting z = this.storageToggle("Hoppers", "Include hoppers", true);
   private final BooleanSetting spawners = this.storageToggle("Spawners", "Include mob spawners", true);
   private final BooleanSetting shulkerBoxes = this.storageToggle("Shulker Boxes", "Include uncolored and all colored shulker boxes", true);
   private final NumberSetting blocksToFlag = this.number(
      "Blocks to flag", "Selected storage blocks within 12 blocks of each other needed for a find", 5.0, 1.0, 64.0, 1.0
   );
   private final BooleanSetting skipDungeons = this.bool("Skip dungeons", "Ignore spawners on cobblestone floors or near cobwebs", true);
   private final NumberSetting x = this.number("Ignore near start", "Ignore finds this close to the starting point", 48.0, 0.0, 256.0, 8.0);
   private final ModeSetting onFind = this.addSetting(
      new ModeSetting("On find", "Report and stop, or disconnect after reporting", "Notify and stop", "Notify and stop", "Leave") {
         @Override
         public String getModeLabel(String text2) {
            return text2.equals("Notify and stop") ? "Notify & stop" : text2;
         }

         @Override
         public String getValueAsString() {
            return this.getModeLabel(this.getValue());
         }
      }
   );
   private final BooleanSetting logFinds = this.bool("Log finds", "Append time, server, dimension and coordinates to config/larp-client/bases.txt", true);
   private final NumberSetting saveToolAt = this.number(
      "Save tool at", "Stop before the selected tool has fewer remaining uses; zero allows breaking", 30.0, 0.0, 200.0, 5.0
   );
   private final NumberSetting stopAtHealth = this.number("Stop at health", "Stop when health reaches this value; zero disables the limit", 8.0, 0.0, 20.0, 1.0);
   private final ChunkScanBudget<WorldChunk> chunkScanBudget = new ChunkScanBudget<>();
   private final Map<Long, AutoTunnel.PositionsTick> positionsTickByLong = new HashMap<>();
   private final List<BlockPos> blockPoss = new ArrayList<>();
   private final ArrayDeque<BlockPos> blockPoss2 = new ArrayDeque<>();
   private ClientWorld clientWorld;
   private BlockPos blockPos;
   private Vec3d vec3d;
   private Direction direction;
   private Direction direction2;
   private BlockPos blockPos2;
   private BlockPos blockPos3;
   private final HumanizedMovement humanizedMovement = new HumanizedMovement();
   private final SplittableRandom splittableRandom = new SplittableRandom();
   private Vec3d vec3d2 = Vec3d.ZERO;
   private boolean flag;
   private boolean flag2;
   private int intValue;
   private BlockPos blockPos4;
   private Vec3d vec3d3 = Vec3d.ZERO;
   private double doubleValue = 0.6;
   private final ChunkScanBudget.Callback<WorldChunk> callback = new ChunkScanBudget.Callback<WorldChunk>() {
      public WorldChunk loaded(int i, int i2) {
         return AutoTunnel.this.clientWorld.getChunkManager().getWorldChunk(i, i2);
      }

      @Override
      public boolean due(int i6, int i2) {
         AutoTunnel.PositionsTick positionsTick = AutoTunnel.this.positionsTickByLong.get(ChunkPos.toLong(i6, i2));
         return positionsTick == null || AutoTunnel.mc.player.age - positionsTick.tick >= 80L;
      }

      public int sections(WorldChunk worldChunk) {
         return worldChunk.getSectionArray().length;
      }

      public boolean candidate(WorldChunk worldChunk2, int i2) {
         ChunkSection chunkSection = worldChunk2.getSectionArray()[i2];
         return !chunkSection.isEmpty() && chunkSection.hasAny(AutoTunnel.this::isProtectedBlock);
      }

      @Override
      public void begin() {
         AutoTunnel.this.blockPoss.clear();
      }

      public void scan(WorldChunk worldChunk3, int i2) {
         ChunkSection chunkSection2 = worldChunk3.getSectionArray()[i2];

         for (int i3 = 0; i3 < 16; i3++) {
            for (int i4 = 0; i4 < 16; i4++) {
               for (int i5 = 0; i5 < 16; i5++) {
                  BlockState state = chunkSection2.getBlockState(i5, i3, i4);
                  if (AutoTunnel.this.isProtectedBlock(state) && AutoTunnel.this.blockPoss.size() < 256) {
                     BlockPos pos = new BlockPos(worldChunk3.getPos().getStartX() + i5, worldChunk3.getBottomY() + i2 * 16 + i3, worldChunk3.getPos().getStartZ() + i4);
                     if (!(AutoTunnel.this.blockPos.getSquaredDistance(pos) < AutoTunnel.this.x.getValue() * AutoTunnel.this.x.getValue())
                        && (!AutoTunnel.this.skipDungeons.getValue() || !state.isOf(Blocks.SPAWNER) || !AutoTunnel.this.hasFloor(pos))) {
                        AutoTunnel.this.blockPoss.add(pos);
                     }
                  }
               }
            }
         }
      }

      @Override
      public void finish(int i7, int i2) {
         AutoTunnel.this.positionsTickByLong
            .put(ChunkPos.toLong(i7, i2), new AutoTunnel.PositionsTick(List.copyOf(AutoTunnel.this.blockPoss), (long)AutoTunnel.mc.player.age));
      }
   };

   private BooleanSetting storageToggle(String text3, String text4, boolean flag3) {
      return this.addSetting(new BooleanSetting("Storage " + text3, text4, flag3) {
         @Override
         public String getDisplayName() {
            return "Storage: " + text3;
         }
      });
   }

   public AutoTunnel() {
      super("Auto Tunnel", "Mine and walk a centered 1x1, 1x2 or 3x3 tunnel, including while menus are open");
      autoTunnel = this;

      for (Setting setting : List.of(
         this.hazardScan,
         this.detour,
         this.chests,
         this.barrels,
         this.enderChests,
         this.z,
         this.spawners,
         this.shulkerBoxes,
         this.blocksToFlag,
         this.x,
         this.onFind,
         this.logFinds
      )) {
         setting.visibleWhen(this.baseFinder::getValue);
      }

      this.skipDungeons.visibleWhen(() -> this.baseFinder.getValue() && this.spawners.getValue());
      this.baseFinder.onChanged(arg -> this.resetState());
      this.width.onChanged(arg -> this.resetState());

      for (BooleanSetting booleanSetting : List.of(this.chests, this.barrels, this.enderChests, this.z, this.spawners, this.shulkerBoxes, this.skipDungeons)) {
         booleanSetting.onChanged(arg -> {
            this.chunkScanBudget.reset();
            this.positionsTickByLong.clear();
            this.blockPoss.clear();
         });
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.resetState();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.resetState();
   }

   @Override
   public boolean allowsScreenInteractions() {
      return true;
   }

   public static boolean isActiveTunnel() {
      if (autoTunnel != null && autoTunnel.isEnabled()) {
         AutoTunnel autoTunnel2 = autoTunnel;
         MinecraftClient client2 = MinecraftClient.getInstance();
         return autoTunnel2 != null
            && autoTunnel2.isRuntimeActive()
            && InteractionCoordinator.mayAct(autoTunnel2)
            && client2.getOverlay() == null
            && client2.player.networkHandler.isLoaded();
      } else {
         return false;
      }
   }

   @Override
   void aimAt(Vec3d vec, float f) {
      if (this.isEnabled() && !this.flag2) {
         double d = Math.min(this.reach.getValue(), mc.player.getBlockInteractionRange());
         Vec3d vec2 = vec;
         if (this.blockPos3 != null) {
            if (!this.blockPos3.equals(this.blockPos4)) {
               this.blockPos4 = this.blockPos3;
               this.vec3d3 = new Vec3d(
                  this.splittableRandom.nextDouble(-0.22, 0.22), this.splittableRandom.nextDouble(-0.22, 0.22), this.splittableRandom.nextDouble(-0.22, 0.22)
               );
            }

            Vec3d vec3 = vec.add(this.vec3d3);
            if (MiningProgress.isReachable(this.blockPos3, vec3, d)) {
               vec2 = vec3;
            }
         }

         float[] fs2 = RotationArbiter.anglesBetween(mc.player.getEyePos(), vec2);
         int i8 = this.blockPos3 != null && MiningProgress.rayHit(this.blockPos3, d) == null ? 0 : 1;
         float[] fs = this.humanizedMovement.smoothLook(mc.player.getYaw(), mc.player.getPitch(), fs2[0], fs2[1], i8 != 0);
         RotationArbiter.request(this, RotationArbiter.Owner.TUNNEL, fs[0], fs[1], 1.0);
      }
   }

   private void resetState() {
      InteractionCoordinator.cancel(this);
      MiningProgress.stop(this);
      this.flag = this.flag2 = false;
      this.direction2 = this.direction = null;
      this.blockPos = null;
      this.vec3d = null;
      this.blockPos2 = this.blockPos3 = this.blockPos4 = null;
      this.vec3d2 = Vec3d.ZERO;
      this.humanizedMovement.reset();
      this.doubleValue = this.splittableRandom.nextDouble(0.35, 1.1);
      this.blockPoss2.clear();
      this.chunkScanBudget.reset();
      this.positionsTickByLong.clear();
      this.blockPoss.clear();
      this.clientWorld = null;
      this.intValue = 0;
   }

   @Override
   public void onTick() {
      this.flag = false;
      this.vec3d2 = Vec3d.ZERO;
      if (this.canAct() && !this.isManualInput()) {
         byte b = (byte)(this.isContainerOpen() ? 1 : 0);
         if ((b != 0) != this.flag2) {
            this.flag2 = b != 0;
            ClientLog.info(
               this.getName(),
               b != 0
                  ? "Inventory menu open; holding position and facing, mining only the block under the crosshair"
                  : "Inventory menu closed; resuming walking and aiming"
            );
            if (b == 0) {
               this.humanizedMovement.reset();
            }
         }

         double d3;
         if (this.clientWorld != mc.world
            || this.vec3d != null && ((d3 = mc.player.getEntityPos().squaredDistanceTo(this.vec3d) - 64.0) == 0.0 ? 0 : (d3 < 0.0 ? -1 : 1)) > 0) {
            this.resetState();
            this.clientWorld = mc.world;
            this.blockPos = mc.player.getBlockPos();
            this.direction = Direction.fromHorizontalDegrees(mc.player.getYaw());
         }

         Direction direction3 = this.direction;
         double d4;
         if (((d4 = this.stopAtHealth.getValue() - 0.0) == 0.0 ? 0 : (d4 < 0.0 ? -1 : 1)) > 0 && mc.player.getHealth() <= this.stopAtHealth.getValue()) {
            this.stop("Low health");
         } else if (this.width.is("1x1") && !mc.player.isCrawling()) {
            MiningProgress.stop(this);
            this.humanizedMovement.reset();
            this.blockPos3 = null;
            this.setState("Waiting: 1x1 needs a crawling start, such as under a trapdoor");
         } else {
            if (this.baseFinder.getValue()) {
               this.pruneVisited();
               if (!this.isRuntimeActive()) {
                  return;
               }

               direction3 = this.getDirection();
               if (direction3 == null) {
                  return;
               }
            }

            if (this.direction2 != direction3 || this.blockPos2 == null) {
               this.direction2 = direction3;
               this.blockPos2 = mc.player.getBlockPos().offset(direction3);
               this.blockPos3 = null;
               this.humanizedMovement.reset();
               ClientLog.info(
                  this.getName(),
                  "Following {} through lane {}, {} at Y {} ({})",
                  direction3,
                  this.blockPos2.getX(),
                  this.blockPos2.getZ(),
                  this.blockPos2.getY(),
                  this.width.getValue()
               );
            }

            this.blockPos2 = tunnelCenter(this.blockPos2, mc.player.getEntityPos(), direction3, this.isSliceClear(this.blockPos2, direction3));
            String text5 = this.blockerReason(this.blockPos2, direction3);
            if (text5 != null) {
               MiningProgress.stop(this);
               this.humanizedMovement.reset();
               this.blockPos3 = null;
               this.setState("Waiting: " + text5);
            } else {
               double d2 = Math.min(this.reach.getValue(), mc.player.getBlockInteractionRange());
               BlockPos pos2 = this.nextTarget(direction3, d2);
               if (pos2 != null) {
                  if (this.canBreakWithHand(pos2)) {
                     this.stop("Tool nearly broken");
                     return;
                  }

                  Direction direction4 = direction3;
                  BlockPos pos3 = this.blockPos2;
                  boolean flag4 = MiningProgress.mine(
                     this,
                     pos2,
                     d2,
                     true,
                     12.0F,
                     this.legit.getValue() || this.baseFinder.getValue(),
                     () -> !this.isManualInput()
                        && this.blockerReason(pos3, direction4) == null
                        && (!this.baseFinder.getValue() || !mc.world.getBlockState(pos2).hasBlockEntity())
                  );
                  if (!flag4) {
                     this.setState("Waiting for a reachable tunnel face");
                  }
               } else {
                  MiningProgress.stop(this);
               }

               this.walkTowards(direction3, pos2);
            }
         }
      } else {
         MiningProgress.stop(this);
         this.humanizedMovement.reset();
         this.blockPos3 = null;
         this.setState(this.isManualInput() ? "Paused for manual movement" : "Waiting for world or interaction control");
      }
   }

   private void walkTowards(Direction direction5, BlockPos pos4) {
      Vec3d vec4 = Vec3d.ofBottomCenter(this.blockPos2);
      boolean flag5 = this.isSliceClear(this.blockPos2, direction5);
      double d5 = HumanizedMovement.forwardOffset(mc.player.getEntityPos(), vec4, direction5) - (flag5 ? -0.5 : 0.85);
      Vec3d vec5 = mc.player.getVelocity();
      double d6 = vec5.x * direction5.getOffsetX() + vec5.z * direction5.getOffsetZ();
      Vec3d vec6 = HumanizedMovement.projectOnLane(mc.player.getEntityPos(), vec4, direction5);
      boolean flag6 = this.humanizedMovement.isZ();
      int i9 = InteractionCoordinator.isTurnOf(this) && !this.flag2 && !MovementInput.isAuraSilent() && this.canMoveTo(scaledDirection(vec6)) ? 1 : 0;
      this.flag = this.humanizedMovement.shouldStrafe(d5, d6, i9 != 0);
      this.vec3d2 = this.flag ? vec6 : Vec3d.ZERO;
      if (this.flag != flag6) {
         ClientLog.debug(
            this.getName(), this.flag ? "Walk keys pressed; {} clear ahead" : "Walk keys released; {} clear ahead", String.format(Locale.ROOT, "%.2f", d5)
         );
      }

      if (pos4 == null && InteractionCoordinator.isTurnOf(this)) {
         Vec3d vec7 = vec4.add(direction5.getOffsetX() * 6, 0.0, direction5.getOffsetZ() * 6);
         if (mc.player.age % 60 == 0 && this.splittableRandom.nextInt(4) == 0) {
            this.doubleValue = this.splittableRandom.nextDouble(0.35, 1.1);
         }

         this.aimAt(new Vec3d(vec7.x, mc.player.getEyeY() - this.doubleValue, vec7.z), 12.0F);
      }

      if (this.vec3d != null && mc.player.getEntityPos().squaredDistanceTo(this.vec3d) < 1.0E-4 && this.flag && pos4 == null) {
         this.intValue++;
      } else {
         this.intValue = 0;
      }

      this.vec3d = mc.player.getEntityPos();
      if (pos4 == null) {
         this.setState(
            this.flag2
               ? "Holding still while an inventory menu is open"
               : (
                  this.flag
                     ? (this.baseFinder.getValue() ? "Searching for bases" : "Following the cleared tunnel")
                     : "Waiting at a protected or unreachable obstruction"
               )
         );
      }

      if (this.intValue > 160) {
         this.stop("Movement blocked; clear the route or choose a new heading");
      }
   }

   public static BlockPos tunnelCenter(BlockPos pos5, Vec3d vec8, Direction direction6, boolean flag7) {
      return flag7 && HumanizedMovement.forwardOffset(vec8, Vec3d.ofBottomCenter(pos5), direction6) < 0.12 ? pos5.offset(direction6) : pos5;
   }

   private boolean isContainerOpen() {
      return mc.currentScreen instanceof HandledScreen;
   }

   private boolean isManualInput() {
      return mc != null
         && mc.player != null
         && mc.isWindowFocused()
         && mc.currentScreen == null
         && (
            InputUtil.isKeyHeld(mc.options.forwardKey)
               || InputUtil.isKeyHeld(mc.options.backKey)
               || InputUtil.isKeyHeld(mc.options.leftKey)
               || InputUtil.isKeyHeld(mc.options.rightKey)
               || InputUtil.isKeyHeld(mc.options.jumpKey)
               || InputUtil.isKeyHeld(mc.options.sneakKey)
         );
   }

   private List<BlockPos> sliceAhead(BlockPos pos6, Direction direction7) {
      return tunnelSlice(pos6, direction7, this.width.getValue());
   }

   public static int tunnelWidth(String text6) {
      return switch (text6) {
         case "1x1" -> 1;
         case "3x3" -> 3;
         default -> 2;
      };
   }

   public static List<BlockPos> tunnelSlice(BlockPos pos7, Direction direction8, String text7) {
      boolean flag8 = text7.equals("3x3");
      int i10 = tunnelWidth(text7);
      ArrayList list = new ArrayList(flag8 ? 9 : i10);

      for (int i11 = 0; i11 < i10; i11++) {
         list.add(pos7.up(i11));
         if (flag8) {
            list.add(pos7.offset(direction8.rotateYClockwise()).up(i11));
            list.add(pos7.offset(direction8.rotateYCounterclockwise()).up(i11));
         }
      }

      return list;
   }

   private BlockPos nextTarget(Direction direction9, double d7) {
      for (int i12 = 0; i12 < Math.ceil(d7); i12++) {
         BlockPos pos8 = this.blockPos2.offset(direction9, i12);
         if (!this.blockPoss2.isEmpty()
               && HumanizedMovement.forwardOffset(Vec3d.ofBottomCenter(pos8), Vec3d.ofBottomCenter(this.blockPoss2.peekFirst()), direction9) < -0.01
            || this.blockerReason(pos8, direction9) != null) {
            break;
         }

         List<BlockPos> list2 = this.sliceAhead(pos8, direction9).stream().filter(arg2 -> this.isMineable(arg2, d7)).toList();
         if (!list2.isEmpty()) {
            if (this.blockPos3 != null && list2.contains(this.blockPos3)) {
               return this.blockPos3;
            }

            this.blockPos3 = list2.stream().min(Comparator.comparingDouble(this::aimError)).orElseThrow();
            return this.blockPos3;
         }

         if (!this.isSliceClear(pos8, direction9)) {
            break;
         }
      }

      this.blockPos3 = null;
      return null;
   }

   private boolean isMineable(BlockPos pos9, double d8) {
      return MiningProgress.isBreakable(pos9)
         && mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos9)) <= d8 * d8
         && (!this.baseFinder.getValue() || !mc.world.getBlockState(pos9).hasBlockEntity())
         && MiningProgress.rayHitFor(this, pos9, d8) != null;
   }

   private double aimError(BlockPos pos10) {
      float[] fs3 = RotationArbiter.anglesBetween(mc.player.getEyePos(), Vec3d.ofCenter(pos10));
      return Math.hypot(MathHelper.wrapDegrees(fs3[0] - mc.player.getYaw()), fs3[1] - mc.player.getPitch());
   }

   private boolean isSliceClear(BlockPos pos11, Direction direction10) {
      for (BlockPos pos12 : this.sliceAhead(pos11, direction10)) {
         if (!mc.world.isChunkLoaded(pos12) || !mc.world.getBlockState(pos12).getCollisionShape(mc.world, pos12).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private static Vec3d scaledDirection(Vec3d vec9) {
      return vec9.normalize().multiply(0.55);
   }

   private boolean canMoveTo(Vec3d vec10) {
      Vec3d vec11 = vec10.multiply(0.65);
      Box box = mc.player.getBoundingBox().stretch(vec11);
      if (!mc.world.isSpaceEmpty(mc.player, box)) {
         return false;
      } else {
         BlockPos pos13 = BlockPos.ofFloored(mc.player.getEntityPos().add(vec11));
         return this.isWalkable(pos13) && this.blockerReason(pos13, this.direction2) == null;
      }
   }

   private boolean canBreakWithHand(BlockPos pos14) {
      if (this.saveToolAt.getValue() <= 0.0) {
         return false;
      } else {
         BlockState state2 = mc.world.getBlockState(pos14);
         ItemStack stack = mc.player.getMainHandStack();
         float f2 = stack.getMiningSpeedMultiplier(state2) + (stack.isSuitableFor(state2) ? 1000 : 0);

         for (int i13 = 0; (this.legit.getValue() || this.baseFinder.getValue()) && i13 < 9; i13++) {
            ItemStack stack2 = mc.player.getInventory().getStack(i13);
            float f3 = stack2.getMiningSpeedMultiplier(state2) + (stack2.isSuitableFor(state2) ? 1000 : 0);
            if (f3 > f2) {
               stack = stack2;
               f2 = f3;
            }
         }

         return stack.isDamageable() && stack.getMaxDamage() - stack.getDamage() <= this.saveToolAt.getValue();
      }
   }

   private boolean isWalkable(BlockPos pos15) {
      if (!mc.world.isChunkLoaded(pos15)) {
         return false;
      } else {
         int i14 = Math.min(tunnelWidth(this.width.getValue()), 2);

         for (int i15 = 0; i15 < i14; i15++) {
            if (!mc.world.getBlockState(pos15.up(i15)).getCollisionShape(mc.world, pos15.up(i15)).isEmpty()) {
               return false;
            }
         }

         return true;
      }
   }

   private String blockerReason(BlockPos pos16, Direction direction11) {
      if (!mc.world.isChunkLoaded(pos16)) {
         return "Waiting for loaded terrain";
      } else {
         for (BlockPos pos17 : this.sliceAhead(pos16, direction11)) {
            for (Direction direction12 : Direction.values()) {
               BlockPos pos18 = pos17.offset(direction12);
               if (!mc.world.isChunkLoaded(pos18)) {
                  return "Waiting for loaded terrain";
               }

               FluidState fluidState = mc.world.getFluidState(pos18);
               if (this.avoidLava.getValue() && fluidState.isIn(FluidTags.LAVA)) {
                  return "Lava";
               }

               if (this.avoidWater.getValue() && fluidState.isIn(FluidTags.WATER)) {
                  return "Water";
               }
            }

            FluidState fluidState2 = mc.world.getFluidState(pos17);
            if (this.avoidLava.getValue() && fluidState2.isIn(FluidTags.LAVA)) {
               return "Lava";
            }

            if (this.avoidWater.getValue() && fluidState2.isIn(FluidTags.WATER)) {
               return "Water";
            }
         }

         if (this.avoidDrops.getValue()
            && bothTrue(
               mc.world.getBlockState(pos16.down()).getCollisionShape(mc.world, pos16.down()).isEmpty(),
               mc.world.getBlockState(pos16.down(2)).getCollisionShape(mc.world, pos16.down(2)).isEmpty()
            )) {
            return "Deep drop";
         } else {
            if (this.avoidGravel.getValue()) {
               for (BlockPos pos19 : this.sliceAhead(pos16, direction11)) {
                  if (mc.world.getBlockState(pos19.up()).getBlock() instanceof FallingBlock) {
                     return "Falling sand or gravel";
                  }
               }
            }

            return null;
         }
      }
   }

   private Direction getDirection() {
      BlockPos pos20 = mc.player.getBlockPos();

      while (
         !this.blockPoss2.isEmpty()
            && mc.player.getEntityPos().multiply(1.0, 0.0, 1.0).squaredDistanceTo(Vec3d.ofBottomCenter(this.blockPoss2.peekFirst()).multiply(1.0, 0.0, 1.0))
               < 0.08
      ) {
         this.blockPoss2.removeFirst();
      }

      if (!this.blockPoss2.isEmpty()) {
         Direction direction14 = pos20.equals(this.blockPoss2.peekFirst()) ? this.direction2 : directionBetween(pos20, this.blockPoss2.peekFirst());
         String text9 = this.blockerReason(pos20.offset(direction14), direction14);
         if (text9 != null) {
            this.stop("Detour blocked by " + text9.toLowerCase(Locale.ROOT));
            return null;
         } else {
            return direction14;
         }
      } else {
         String text8 = null;

         for (int i16 = 1; i16 <= this.hazardScan.getValue().intValue(); i16++) {
            text8 = this.blockerReason(pos20.offset(this.direction, i16), this.direction);
            if (text8 != null) {
               break;
            }
         }

         if (text8 == null) {
            return this.direction;
         } else if (text8.equals("Waiting for loaded terrain")) {
            MiningProgress.stop(this);
            this.setState(text8);
            return null;
         } else {
            for (int i18 = 1; i18 <= this.detour.getValue().intValue(); i18++) {
               for (Direction direction13 : List.of(this.direction.rotateYClockwise(), this.direction.rotateYCounterclockwise())) {
                  int i17 = this.hazardScan.getValue().intValue() + 2;
                  BlockPos pos21 = pos20.offset(direction13, i18);
                  BlockPos pos22 = pos21.offset(this.direction, i17);
                  if (this.isPathClear(pos20, direction13, i18) && this.isPathClear(pos21, this.direction, i17) && this.isPathClear(pos22, direction13.getOpposite(), i18)) {
                     this.blockPoss2.add(pos21);
                     this.blockPoss2.add(pos22);
                     this.blockPoss2.add(pos20.offset(this.direction, i17));
                     ClientLog.info(this.getName(), "Routing {} blocks around {} using {}", i18, text8, direction13);
                     this.setState("Detouring around " + text8.toLowerCase(Locale.ROOT));
                     return direction13;
                  }
               }
            }

            this.stop("No safe detour around " + text8.toLowerCase(Locale.ROOT));
            return null;
         }
      }
   }

   private boolean isPathClear(BlockPos pos23, Direction direction15, int i19) {
      for (int i20 = 1; i20 <= i19; i20++) {
         if (this.blockerReason(pos23.offset(direction15, i20), direction15) != null) {
            return false;
         }
      }

      return true;
   }

   private static Direction directionBetween(BlockPos pos24, BlockPos pos25) {
      int i21 = pos25.getX() - pos24.getX();
      int i22 = pos25.getZ() - pos24.getZ();
      return Math.abs(i21) > Math.abs(i22) ? (i21 > 0 ? Direction.EAST : Direction.WEST) : (i22 > 0 ? Direction.SOUTH : Direction.NORTH);
   }

   public static PlayerInput getPlayerInput() {
      AutoTunnel autoTunnel3 = autoTunnel;
      if (autoTunnel3 != null
         && autoTunnel3.canAct()
         && autoTunnel3.flag
         && !autoTunnel3.flag2
         && autoTunnel3.direction2 != null
         && !ViewController.isFreecam()
         && !MovementInput.isAuraSilent()
         && !autoTunnel3.isManualInput()) {
         MinecraftClient client3 = MinecraftClient.getInstance();
         if (autoTunnel3.clientWorld == client3.world
            && !(autoTunnel3.vec3d2.lengthSquared() < 1.0E-6)
            && autoTunnel3.canMoveTo(scaledDirection(autoTunnel3.vec3d2))
            && (!RotationArbiter.isActive() || RotationArbiter.isOwnedBy(RotationArbiter.Owner.TUNNEL))) {
            PlayerInput playerInput = autoTunnel3.humanizedMovement.inputToward(client3.player.getYaw(), autoTunnel3.vec3d2);
            return playerInput.backward() ? null : playerInput;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static Vec2f getVec2f() {
      PlayerInput playerInput2 = getPlayerInput();
      return playerInput2 == null ? null : HumanizedMovement.movementOf(playerInput2);
   }

   public static boolean bothTrue(boolean flag9, boolean flag10) {
      return flag9 && flag10;
   }

   public static boolean isAdjacent(BlockPos pos26, BlockPos pos27) {
      return Math.abs((long)pos27.getX() - pos26.getX()) <= 12L
         && Math.abs((long)pos27.getY() - pos26.getY()) <= 12L
         && Math.abs((long)pos27.getZ() - pos26.getZ()) <= 12L;
   }

   public static Vec2f walkVector(float f4, Direction direction16) {
      double d9 = Math.toRadians(f4 - direction16.getPositiveHorizontalDegrees());
      return new Vec2f((float)Math.sin(d9), (float)Math.cos(d9));
   }

   private boolean isProtectedBlock(BlockState state3) {
      Block block2 = state3.getBlock();
      return this.chests.getValue() && (block2 == Blocks.CHEST || block2 == Blocks.TRAPPED_CHEST)
         || this.barrels.getValue() && block2 == Blocks.BARREL
         || this.enderChests.getValue() && block2 == Blocks.ENDER_CHEST
         || this.z.getValue() && block2 == Blocks.HOPPER
         || this.spawners.getValue() && block2 == Blocks.SPAWNER
         || this.shulkerBoxes.getValue() && block2 instanceof ShulkerBoxBlock;
   }

   private boolean hasFloor(BlockPos pos28) {
      BlockState state4 = mc.world.getBlockState(pos28.down());
      if (!state4.isOf(Blocks.COBBLESTONE) && !state4.isOf(Blocks.MOSSY_COBBLESTONE)) {
         for (BlockPos pos29 : BlockPos.iterate(pos28.add(-2, -1, -2), pos28.add(2, 1, 2))) {
            if (mc.world.isChunkLoaded(pos29) && mc.world.getBlockState(pos29).isOf(Blocks.COBWEB)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private void pruneVisited() {
      ChunkPos chunkPos = mc.player.getChunkPos();
      int i23 = Math.clamp((long)mc.options.getClampedViewDistance(), 1, 12);
      this.positionsTickByLong
         .entrySet()
         .removeIf(
            arg4 -> {
               ChunkPos chunkPos2 = new ChunkPos(arg4.getKey());
               return Math.abs(chunkPos2.x - chunkPos.x) > i23
                  || Math.abs(chunkPos2.z - chunkPos.z) > i23
                  || this.clientWorld.getChunkManager().getWorldChunk(chunkPos2.x, chunkPos2.z) == null;
            }
         );
      this.chunkScanBudget.schedule(this.callback, chunkPos.x, chunkPos.z, i23, 2);
      if (mc.player.age % 10 == 0) {
         ArrayList list3 = new ArrayList();

         for (AutoTunnel.PositionsTick positionsTick2 : this.positionsTickByLong.values()) {
            for (BlockPos pos30 : positionsTick2.positions) {
               if (list3.size() >= 4096) {
                  break;
               }

               if (mc.world.isChunkLoaded(pos30)
                  && this.isProtectedBlock(mc.world.getBlockState(pos30))
                  && this.blockPos.getSquaredDistance(pos30) >= this.x.getValue() * this.x.getValue()
                  && (!this.skipDungeons.getValue() || !mc.world.getBlockState(pos30).isOf(Blocks.SPAWNER) || !this.hasFloor(pos30))) {
                  list3.add(pos30);
               }
            }
         }

         HashMap<String, List<BlockPos>> map2 = new HashMap<>();

         for (BlockPos pos32 : (Iterable<BlockPos>) (Iterable<?>) list3) {
            map2.computeIfAbsent(formatCoords(pos32.getX(), pos32.getY(), pos32.getZ()), arg3 -> new ArrayList<>()).add(pos32);
         }

         for (BlockPos pos33 : (Iterable<BlockPos>) (Iterable<?>) list3) {
            ArrayList list4 = new ArrayList();
            int i24 = Math.floorDiv(pos33.getX(), 12);
            int i25 = Math.floorDiv(pos33.getY(), 12);
            int i26 = Math.floorDiv(pos33.getZ(), 12);

            for (int i27 = i24 - 1; i27 <= i24 + 1; i27++) {
               for (int i28 = i25 - 1; i28 <= i25 + 1; i28++) {
                  for (int i29 = i26 - 1; i29 <= i26 + 1; i29++) {
                     for (BlockPos pos31 : map2.getOrDefault(i27 + ":" + i28 + ":" + i29, List.of())) {
                        if (isAdjacent(pos33, pos31)) {
                           list4.add(pos31);
                        }
                     }
                  }
               }
            }

            if (list4.size() >= this.blocksToFlag.getValue()) {
               this.reportBase(pos33, list4);
               return;
            }
         }
      }
   }

   private static String formatCoords(int i30, int i31, int i32) {
      return Math.floorDiv(i30, 12) + ":" + Math.floorDiv(i31, 12) + ":" + Math.floorDiv(i32, 12);
   }

   private void reportBase(BlockPos pos34, List<BlockPos> list5) {
      TreeMap<String, Integer> treeMap = new TreeMap<>();

      for (BlockPos pos35 : list5) {
         treeMap.merge(Registries.BLOCK.getId(mc.world.getBlockState(pos35).getBlock()).getPath(), 1, Integer::sum);
      }

      String text11 = pos34.getX() + ", " + pos34.getY() + ", " + pos34.getZ();
      String text12 = text11 + " (" + treeMap.entrySet().stream().map(arg5 -> arg5.getValue() + " " + arg5.getKey()).collect(Collectors.joining(", ")) + ")";
      mc.player.sendMessage(Text.literal("Larp Auto Tunnel: base found at " + text12), false);
      NotificationHud.getInstance().showFor("Base found", text12, NotificationHud.Severity.SUCCESS, 10000L);
      mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.4F));
      ClientLog.info(this.getName(), "Base found at {}", text12);
      if (this.logFinds.getValue()) {
         Path path = FabricLoader.getInstance().getConfigDir().resolve("larp-client/bases.txt");
         ServerInfo serverInfo = mc.getCurrentServerEntry();
         String text10 = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            + "  "
            + (serverInfo == null ? "singleplayer" : serverInfo.address)
            + "  "
            + mc.world.getRegistryKey().getValue()
            + "  "
            + text12
            + System.lineSeparator();

         try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, text10, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
         } catch (IOException e) {
            ClientLog.error(this.getName(), "Could not append base find to " + path, e);
         }
      }

      boolean flag11 = this.onFind.is("Leave");
      this.disable();
      if (flag11) {
         mc.disconnect(Text.literal("Larp Auto Tunnel found a base at " + text12));
      }
   }

   private void stop(String text13) {
      ClientLog.info(this.getName(), "Stopped: {}", text13);
      mc.player.sendMessage(Text.literal("Larp Auto Tunnel stopped: " + text13), false);
      NotificationHud.getInstance().show("Auto Tunnel stopped", text13, NotificationHud.Severity.WARNING);
      this.disable();
      this.setState(text13);
   }

   private record PositionsTick(List<BlockPos> positions, long tick) {
   }
}
