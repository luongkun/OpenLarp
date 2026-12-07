package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClientLog;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import com.larpclient.RotationArbiter;
import com.larpclient.ViewController;
import com.larpclient.mixin.ClientPlayerInteractionManagerAccessor;
import com.larpclient.mixin.MinecraftClientAccessor;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.FluidDrainable;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class AutoDrain extends Module {
   public static final long LONG_VALUE = 120000L;
   public static final int INT_VALUE = 2;
   public static final long z = 60000L;
   private static final double DOUBLE_VALUE = 0.4;
   private static final int INT_VALUE2 = 512;
   private static final Map<BlockPos, Long> LONG_BY_BLOCK_POS = new HashMap<>();
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Furthest water to scoop, capped by your reach", 4.5, 2.0, 6.0, 0.5));
   private final NumberSetting x = this.addSetting(new NumberSetting("Delay", "Ticks to wait between scoops", 2.0, 0.0, 20.0, 1.0));
   private final BooleanSetting waterlogged = this.addSetting(
      new BooleanSetting("Waterlogged", "Also drain water inside stairs, slabs and other waterlogged blocks", false)
   );
   private final BooleanSetting ignoreMyWater = this.addSetting(
      new BooleanSetting("Ignore My Water", "Leave water you emptied yourself in the last two minutes", true)
   );
   private final HotbarSwapSession hotbarSwapSession = new HotbarSwapSession(this);
   private final Map<BlockPos, int[]> map = new HashMap<>();
   private final Map<BlockPos, Long> longByBlockPos = new HashMap<>();
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;
   private BlockPos blockPos;
   private Vec3d vec3d;
   private boolean flag;
   private float floatValue;
   private float floatValue2;
   private int intValue;
   private int intValue2;
   private String text = "Ready";

   public AutoDrain() {
      super("Auto Drain", "Scoop up nearby still water with empty buckets", Category.PLAYER, -1);
   }

   public static int compareCandidates(double d, int i, double d2, int i2) {
      int i3 = Double.compare(d2, d);
      return i3 != 0 ? i3 : Integer.compare(i2, i);
   }

   public static boolean shouldRefill(int i4, boolean flag2) {
      return i4 == 1 || flag2;
   }

   public static boolean isFull(int i5) {
      return i5 >= 2;
   }

   public static void onUseBucket(PlayerEntity player2, Hand hand) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (player2 == client2.player && client2.world != null && player2.getStackInHand(hand).isOf(Items.WATER_BUCKET)) {
         Vec3d vec = player2.getEyePos();
         Vec3d vec2 = vec.add(player2.getRotationVector().multiply(player2.getBlockInteractionRange()));
         BlockHitResult blockHitResult = client2.world.raycast(new RaycastContext(vec, vec2, ShapeType.OUTLINE, FluidHandling.NONE, player2));
         if (blockHitResult.getType() == Type.BLOCK) {
            long l = System.currentTimeMillis();
            if (LONG_BY_BLOCK_POS.size() >= 512) {
               LONG_BY_BLOCK_POS.clear();
            }

            LONG_BY_BLOCK_POS.put(blockHitResult.getBlockPos().toImmutable(), l);
            LONG_BY_BLOCK_POS.put(blockHitResult.getBlockPos().offset(blockHitResult.getSide()).toImmutable(), l);
         }
      }
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.INTENT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      return this.isEnabled() ? this.text : "";
   }

   @Override
   public void onEnable() {
      this.reset();
      this.clientPlayerEntity = mc.player;
      this.clientWorld = mc.world;
      this.text = "Ready";
      ClientLog.info(
         "AutoDrain",
         "Enabled; range {}, delay {} ticks, waterlogged={}, ignore own={}",
         this.range.getValue(),
         this.x.getValue().intValue(),
         this.waterlogged.getValue(),
         this.ignoreMyWater.getValue()
      );
   }

   @Override
   public void onDisable() {
      if (this.flag && this.clientPlayerEntity != null && this.clientPlayerEntity == getMc().player) {
         this.hotbarSwapSession.restore(mc, true);
         this.clientPlayerEntity.setYaw(this.floatValue);
         this.clientPlayerEntity.setPitch(this.floatValue2);
      }

      this.reset();
      this.clientPlayerEntity = null;
      this.clientWorld = null;
   }

   private void reset() {
      InteractionCoordinator.cancel(this);
      this.flag = false;
      this.blockPos = null;
      this.vec3d = null;
      this.intValue = 0;
      this.intValue2 = 0;
      this.map.clear();
      this.longByBlockPos.clear();
   }

   private boolean canAct() {
      ViewController.Owner owner = ViewController.getOwner();
      return !InteractionCoordinator.canAct() || mc.currentScreen != null || owner != ViewController.Owner.NONE;
   }

   @Override
   public void onTick() {
      if (this.clientPlayerEntity != mc.player || this.clientWorld != mc.world) {
         this.hotbarSwapSession.restore(getMc(), false);
         this.reset();
         LONG_BY_BLOCK_POS.clear();
         this.clientPlayerEntity = mc.player;
         this.clientWorld = mc.world;
      }

      if (this.clientPlayerEntity != null && this.clientWorld != null) {
         if (this.canAct()) {
            if (this.flag) {
               this.text = "Paused";
            }
         } else {
            this.prune(System.currentTimeMillis());
            if (this.intValue > 0) {
               this.intValue--;
            } else {
               int i6 = BlockPlacementController.slotOf(Items.BUCKET, true);
               if (i6 == -1) {
                  this.finish("No empty buckets");
               } else {
                  ItemStack stack = i6 == -2 ? this.clientPlayerEntity.getOffHandStack() : this.clientPlayerEntity.getInventory().getStack(i6);
                  if (!shouldRefill(stack.getCount(), this.clientPlayerEntity.getInventory().getEmptySlot() != -1)) {
                     this.finish("Inventory full");
                  } else if (!this.findWater()) {
                     this.finish(this.intValue2 > 0 ? "Drained " + this.intValue2 : "No water in reach");
                  } else {
                     if (!this.flag) {
                        this.flag = true;
                        this.intValue2 = 0;
                        this.floatValue = this.clientPlayerEntity.getYaw();
                        this.floatValue2 = this.clientPlayerEntity.getPitch();
                        ClientLog.debug("AutoDrain", "Run started at {}", this.blockPos);
                     }

                     this.text = "Draining";
                     float[] fs = RotationArbiter.anglesBetween(this.clientPlayerEntity.getEyePos(), this.vec3d);
                     RotationArbiter.request(this, RotationArbiter.Owner.AUTODRAIN, fs[0], fs[1], 1.0);
                     InteractionCoordinator.submit(this, this::scoop, this::canScoop);
                  }
               }
            }
         }
      }
   }

   private boolean findWater() {
      double d3 = Math.min(this.range.getValue(), this.clientPlayerEntity.getBlockInteractionRange());
      Vec3d vec3 = this.clientPlayerEntity.getEyePos();
      int i7 = (int)Math.ceil(d3);
      BlockPos pos = BlockPos.ofFloored(vec3);
      long l2 = System.currentTimeMillis();
      BlockPos pos2 = null;
      Vec3d vec4 = null;
      double d4 = 0.0;

      for (BlockPos pos3 : BlockPos.iterate(pos.add(-i7, -i7, -i7), pos.add(i7, i7, i7))) {
         if (this.isScoopable(pos3, l2)) {
            Vec3d vec5 = Vec3d.ofBottomCenter(pos3).add(0.0, 0.4, 0.0);
            double d5 = vec3.distanceTo(vec5);
            if (!(d5 > d3)
               && (pos2 == null || compareCandidates(d5, pos3.getY(), d4, pos2.getY()) < 0)
               && this.isReachable(pos3, vec3, vec5.subtract(vec3), d3)) {
               pos2 = pos3.toImmutable();
               vec4 = vec5;
               d4 = d5;
            }
         }
      }

      this.blockPos = pos2;
      this.vec3d = vec4;
      return pos2 != null;
   }

   private boolean isScoopable(BlockPos pos4, long l3) {
      if (!this.clientWorld.getFluidState(pos4).isEqualAndStill(Fluids.WATER)) {
         return false;
      } else {
         BlockState state = this.clientWorld.getBlockState(pos4);
         if (!(state.getBlock() instanceof FluidDrainable)) {
            return false;
         } else if (!(state.getBlock() instanceof FluidBlock) && !this.waterlogged.getValue()) {
            return false;
         } else if (this.clientPlayerEntity.getBoundingBox().intersects(new Box(pos4))) {
            return false;
         } else {
            if (this.ignoreMyWater.getValue()) {
               Long longValue = LONG_BY_BLOCK_POS.get(pos4);
               if (longValue != null && l3 - longValue < 120000L) {
                  return false;
               }
            }

            int[] is = this.map.get(pos4);
            return is == null || !isFull(is[0]);
         }
      }
   }

   private boolean isReachable(BlockPos pos5, Vec3d vec6, Vec3d vec7, double d6) {
      Vec3d vec8 = vec6.add(vec7.normalize().multiply(d6));
      BlockHitResult blockHitResult2 = this.clientWorld.raycast(new RaycastContext(vec6, vec8, ShapeType.OUTLINE, FluidHandling.SOURCE_ONLY, this.clientPlayerEntity));
      return blockHitResult2.getType() == Type.BLOCK && blockHitResult2.getBlockPos().equals(pos5);
   }

   private boolean canScoop() {
      if (this.flag && this.blockPos != null && !this.clientPlayerEntity.isUsingItem() && this.hasEmptyBucket()) {
         if (!this.clientWorld.getFluidState(this.blockPos).isEqualAndStill(Fluids.WATER)) {
            return false;
         } else {
            double d7 = Math.min(this.range.getValue(), this.clientPlayerEntity.getBlockInteractionRange());
            return this.isReachable(this.blockPos, this.clientPlayerEntity.getEyePos(), this.clientPlayerEntity.getRotationVector(), d7);
         }
      } else {
         return false;
      }
   }

   private boolean hasEmptyBucket() {
      int i8 = BlockPlacementController.slotOf(Items.BUCKET, true);
      return i8 == -2 || i8 >= 0 && (i8 == this.clientPlayerEntity.getInventory().getSelectedSlot() || HotbarSwapSession.isAvailable(this));
   }

   private Hand getHand() {
      int i9 = BlockPlacementController.slotOf(Items.BUCKET, true);
      if (i9 == -2) {
         return Hand.OFF_HAND;
      } else if (i9 < 0) {
         return null;
      } else {
         return i9 != this.clientPlayerEntity.getInventory().getSelectedSlot() && !this.hotbarSwapSession.swapTo(this.clientPlayerEntity, i9)
            ? null
            : Hand.MAIN_HAND;
      }
   }

   private void scoop() {
      if (this.canScoop()) {
         Hand hand2 = this.getHand();
         if (hand2 != null) {
            BlockPos pos6 = this.blockPos;
            boolean flag3 = mc.interactionManager.interactItem(this.clientPlayerEntity, hand2).isAccepted();
            this.intValue = this.x.getValue().intValue();
            if (!flag3) {
               this.text = "Scoop rejected";
               ClientLog.debug("AutoDrain", "Scoop at {} rejected locally", pos6);
            } else {
               this.clientPlayerEntity.swingHand(hand2);
               ((MinecraftClientAccessor)mc).larpUseDelay(4);
               long l4 = System.currentTimeMillis();
               int[] is2 = this.map.computeIfAbsent(pos6, arg -> new int[1]);
               is2[0]++;
               this.longByBlockPos.put(pos6, l4);
               this.intValue2++;
               if (isFull(is2[0])) {
                  ClientLog.debug("AutoDrain", "{} refills; skipped for {} s", pos6, 60L);
               }

               ClientLog.debug("AutoDrain", "Scooped {} ({} this run)", pos6, this.intValue2);
            }
         }
      }
   }

   private void finish(String text2) {
      this.text = text2;
      if (this.flag) {
         int i10 = this.clientPlayerEntity.getInventory().getSelectedSlot();
         this.hotbarSwapSession.restore(mc, true);
         if (mc.interactionManager != null && i10 != this.clientPlayerEntity.getInventory().getSelectedSlot()) {
            ((ClientPlayerInteractionManagerAccessor)mc.interactionManager).larpSyncCarriedItem();
         }

         RotationArbiter.request(this, RotationArbiter.Owner.AUTODRAIN, this.floatValue, this.floatValue2, 1.0);
         ClientLog.debug("AutoDrain", "Run ended after {} scoops: {}", this.intValue2, text2);
         this.flag = false;
         this.blockPos = null;
         this.vec3d = null;
      }
   }

   private void prune(long l5) {
      LONG_BY_BLOCK_POS.values().removeIf(arg2 -> l5 - arg2 >= 120000L);
      this.longByBlockPos.entrySet().removeIf(arg3 -> {
         int i11 = l5 - arg3.getValue() >= 60000L ? 1 : 0;
         if (i11 != 0) {
            this.map.remove(arg3.getKey());
         }

         return i11 != 0;
      });
      if (this.map.size() > 512) {
         this.map.clear();
         this.longByBlockPos.clear();
      }
   }
}
