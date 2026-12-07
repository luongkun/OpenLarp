package com.larpclient;

import com.larpclient.module.AntiTrap;
import com.larpclient.module.AutoAnchor;
import com.larpclient.module.AutoTrap;
import com.larpclient.module.AutoWeb;
import com.larpclient.module.BooleanSetting;
import com.larpclient.module.Category;
import com.larpclient.module.IgnoreEntity;
import com.larpclient.module.MCFriend;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.NetworkImpact;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Scaffold;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class BlockPlacementController {
   private static final Map<Module, BlockPlacementController.Snapshot> SNAPSHOT_BY_MODULE = new LinkedHashMap<>();
   private static final Map<Module, String> STRING_BY_MODULE = new HashMap<>();
   private static final Map<Module, Long> LONG_BY_MODULE = new HashMap<>();
   private static final Direction[] DIRECTIONS = new Direction[]{
      Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN
   };

   public static boolean isSameContext(Object obj, Object obj2, Object obj3, Object obj4, int i, int i2) {
      int i3 = i2 - i;
      return obj != null && obj == obj2 && obj3 != null && obj3 == obj4 && i3 >= 0 && i3 <= 1;
   }

   public static String statusOf(Module module2) {
      return STRING_BY_MODULE.getOrDefault(module2, "No supported face within native reach");
   }

   private static void put(Module module3, String text2) {
      STRING_BY_MODULE.put(module3, text2);
   }

   private static void pause(Module module4, String text3) {
      put(module4, text3);
      long l = System.nanoTime();
      long l2 = LONG_BY_MODULE.getOrDefault(module4, Long.MIN_VALUE);
      if (l2 == Long.MIN_VALUE || l - l2 >= 2000000000L) {
         LONG_BY_MODULE.put(module4, l);
         ClientLog.info(module4.getName(), "Placement paused: {}", text3);
      }
   }

   public static void cancel(Module module5) {
      SNAPSHOT_BY_MODULE.remove(module5);
      InteractionCoordinator.cancel(module5);
   }

   public static void reset() {
      SNAPSHOT_BY_MODULE.clear();
      STRING_BY_MODULE.clear();
      LONG_BY_MODULE.clear();
   }

   public static boolean isContextValid(Module module6) {
      BlockPlacementController.Snapshot snapshot = SNAPSHOT_BY_MODULE.get(module6);
      MinecraftClient client2 = MinecraftClient.getInstance();
      return snapshot != null && client2.player != null && isSameContext(snapshot.world, client2.world, snapshot.player, client2.player, snapshot.tick, client2.player.age);
   }

   public static int slotOf(Item item2, boolean flag) {
      ClientPlayerEntity player2 = MinecraftClient.getInstance().player;
      if (player2 == null) {
         return -1;
      } else {
         int i4 = player2.getInventory().getSelectedSlot();
         if (matchesItem(player2.getMainHandStack(), item2)) {
            return i4;
         } else if (matchesItem(player2.getOffHandStack(), item2)) {
            return -2;
         } else {
            if (flag) {
               for (int i5 = 0; i5 < 9; i5++) {
                  if (matchesItem(player2.getInventory().getStack(i5), item2)) {
                     return i5;
                  }
               }
            }

            return -1;
         }
      }
   }

   private static boolean matchesItem(ItemStack stack, Item item3) {
      return item3 == Items.AIR ? stack.isEmpty() : stack.isOf(item3);
   }

   public static boolean isPlaceable2(BlockPos pos) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      return client3.world != null
         && client3.world.isChunkLoaded(pos)
         && !client3.world.isOutOfHeightLimit(pos)
         && client3.world.getWorldBorder().contains(pos)
         && client3.world.getBlockState(pos).isReplaceable();
   }

   private static BlockHitResult rayHitChecked(BlockPos pos2, Vec3d vec, double d, boolean flag2) {
      if (!InteractionCoordinator.canAct()) {
         return null;
      } else {
         MinecraftClient client4 = MinecraftClient.getInstance();
         Vec3d vec2 = client4.player.getEyePos();
         double d2 = Math.min(d, client4.player.getBlockInteractionRange());
         Vec3d vec3 = vec2.add(vec.normalize().multiply(d2));
         BlockHitResult blockHitResult = client4.world.raycast(new RaycastContext(vec2, vec3, ShapeType.OUTLINE, FluidHandling.NONE, client4.player));
         if (blockHitResult.getType() == Type.BLOCK && blockHitResult.getBlockPos().equals(pos2) && !AntiTrap.ignoresBlock(client4.world.getBlockState(pos2))) {
            if (flag2) {
               return blockHitResult;
            } else {
               for (Entity entity2 : client4.world.getOtherEntities(client4.player, new Box(vec2, blockHitResult.getPos()).expand(1.0))) {
                  if (entity2.canHit()
                     && !entity2.isSpectator()
                     && !AntiTrap.ignoresEntity(entity2)
                     && !IgnoreEntity.isIgnored(entity2)
                     && RayBoxMath.intersects(vec2, blockHitResult.getPos(), entity2.getBoundingBox())) {
                     return null;
                  }
               }

               return blockHitResult;
            }
         } else {
            return null;
         }
      }
   }

   public static BlockHitResult searchSupport(BlockPos pos3, Vec3d vec4, Vec3d vec5, double d3, boolean flag3, BlockPlacementController.Callback2 callback2) {
      if (!callback2.replaceable(pos3)) {
         return null;
      } else {
         for (Direction direction : Direction.values()) {
            BlockPos pos4 = pos3.offset(direction);
            if (callback2.usableSupport(pos4)) {
               Direction direction2 = direction.getOpposite();

               for (Vec3d vec6 : facePoints(pos4, direction2)) {
                  BlockHitResult blockHitResult2 = callback2.ray(pos4, flag3 ? vec6.subtract(vec4) : vec5, d3);
                  if (blockHitResult2 != null && blockHitResult2.getSide() == direction2 && callback2.contextMatches(blockHitResult2, pos3)) {
                     return blockHitResult2;
                  }

                  if (!flag3) {
                     break;
                  }
               }
            }
         }

         return null;
      }
   }

   public static List<Vec3d> facePoints(BlockPos pos5, Direction direction3) {
      Vec3d vec7 = Vec3d.ofCenter(pos5).add(new Vec3d(direction3.getOffsetX(), direction3.getOffsetY(), direction3.getOffsetZ()).multiply(0.499));
      ArrayList list = new ArrayList(9);

      for (double d4 : new double[]{0.0, -0.42, 0.42}) {
         for (double d5 : new double[]{0.0, -0.42, 0.42}) {
            list.add(switch (direction3.getAxis()) {
               case X -> vec7.add(0.0, d4, d5);
               case Y -> vec7.add(d4, 0.0, d5);
               case Z -> vec7.add(d4, d5, 0.0);
            });
         }
      }

      return list;
   }

   public static boolean isPlaceable(BlockPos pos6) {
      MinecraftClient client5 = MinecraftClient.getInstance();
      if (!client5.world.isChunkLoaded(pos6)) {
         return false;
      } else {
         BlockState state2 = client5.world.getBlockState(pos6);
         return !state2.isReplaceable()
            && (
               client5.player.isSneaking()
                  || !state2.hasBlockEntity() && !(state2.getBlock() instanceof RespawnAnchorBlock) && !(state2.getBlock() instanceof CraftingTableBlock)
            );
      }
   }

   public static BlockHitResult findHitStrict(BlockPos pos7, Item item4, double d6, boolean flag4) {
      return findHit(pos7, item4, d6, flag4, true);
   }

   public static BlockHitResult findHit(BlockPos pos8, Item item5, double d7, boolean flag5, boolean flag6) {
      if (item5 instanceof BlockItem && InteractionCoordinator.canAct()) {
         MinecraftClient client6 = MinecraftClient.getInstance();
         return searchSupport(
            pos8,
            client6.player.getEyePos(),
            client6.player.getRotationVector(),
            Math.min(d7, client6.player.getBlockInteractionRange()),
            flag5,
            new BlockPlacementController.Callback2() {
               @Override
               public boolean replaceable(BlockPos pos9) {
                  return BlockPlacementController.isPlaceable2(pos9);
               }

               @Override
               public boolean usableSupport(BlockPos pos10) {
                  return BlockPlacementController.isPlaceable(pos10);
               }

               @Override
               public BlockHitResult ray(BlockPos pos11, Vec3d vec8, double d8) {
                  return BlockPlacementController.rayHitChecked(pos11, vec8, d8, true);
               }

               @Override
               public boolean contextMatches(BlockHitResult blockHitResult3, BlockPos pos12) {
                  return BlockPlacementController.canPlace(blockHitResult3, pos12, item5, flag6);
               }
            }
         );
      } else {
         return null;
      }
   }

   private static boolean canPlace(BlockHitResult blockHitResult4, BlockPos pos13, Item item6, boolean flag7) {
      return targetStateOf(blockHitResult4, item6, flag7, pos13) != null;
   }

   public static BlockPlacementController.TargetState targetState(BlockHitResult blockHitResult5, Item item7, boolean flag8) {
      return targetStateOf(blockHitResult5, item7, flag8, null);
   }

   private static BlockPlacementController.TargetState targetStateOf(BlockHitResult blockHitResult6, Item item8, boolean flag9, BlockPos pos14) {
      MinecraftClient client7 = MinecraftClient.getInstance();
      int i6 = slotOf(item8, flag9);
      if (i6 != -1 && item8 instanceof BlockItem blockItem) {
         ItemStack stack2 = i6 == -2 ? client7.player.getOffHandStack() : client7.player.getInventory().getStack(i6);
         Hand hand = i6 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
         ItemPlacementContext itemPlacementContext = new ItemPlacementContext(client7.player, hand, stack2, blockHitResult6);
         if (!itemPlacementContext.canPlace()) {
            return null;
         } else {
            BlockPos pos15 = itemPlacementContext.getBlockPos();
            if (pos14 != null && !pos15.equals(pos14)) {
               return null;
            } else {
               BlockState state3 = blockItem.getBlock().getPlacementState(itemPlacementContext);
               return state3 != null && state3.canPlaceAt(client7.world, pos15) && client7.world.canPlace(state3, pos15, ShapeContext.ofPlacement(client7.player))
                  ? new BlockPlacementController.TargetState(pos15, state3)
                  : null;
            }
         }
      } else {
         return null;
      }
   }

   public static BlockHitResult rayHit(BlockPos pos16, Vec3d vec9, double d9) {
      return rayHitChecked(pos16, vec9, d9, true);
   }

   public static boolean place(Module module7, BlockPos pos17, Item item9, double d10, boolean flag10, boolean flag11, BooleanSupplier condition2, Consumer<Boolean> consumer) {
      return placeWithReady(module7, pos17, item9, d10, flag10, flag11, condition2, () -> true, consumer);
   }

   public static boolean placeWithReady(
      Module module8, BlockPos pos18, Item item10, double d11, boolean flag12, boolean flag13, BooleanSupplier condition3, BooleanSupplier condition4, Consumer<Boolean> consumer2
   ) {
      if (slotOf(item10, flag13) == -1) {
         put(module8, "Required item missing from held hands or hotbar");
         return false;
      } else {
         BlockHitResult blockHitResult7 = findHit(pos18, item10, d11, flag12, flag13);
         if (blockHitResult7 == null) {
            put(module8, "No valid supported face, collision-free position or aim within native reach");
            return false;
         } else {
            return schedule(module8, pos18, blockHitResult7, item10, d11, true, flag12, flag13, condition3, condition4, consumer2);
         }
      }
   }

   public static boolean placeFacing(
      Module module9, BlockPos pos19, Item item11, double d12, boolean flag14, boolean flag15, BooleanSupplier condition5, Consumer<Boolean> consumer3
   ) {
      if (InteractionCoordinator.canAct() && slotOf(item11, flag15) != -1) {
         MinecraftClient client8 = MinecraftClient.getInstance();
         Vec3d vec10 = flag14 ? Vec3d.ofCenter(pos19).subtract(client8.player.getEyePos()) : client8.player.getRotationVector();
         BlockHitResult blockHitResult8 = rayHitChecked(pos19, vec10, d12, false);
         if (blockHitResult8 == null && flag14) {
            blockHitResult8 = centerHit(pos19, client8.player.getEyePos(), d12);
         }

         return blockHitResult8 == null ? false : schedule(module9, pos19, blockHitResult8, item11, d12, false, flag14, flag15, condition5, () -> true, consumer3);
      } else {
         return false;
      }
   }

   private static BlockHitResult centerHit(BlockPos pos20, Vec3d vec11, double d13) {
      Vec3d vec12 = Vec3d.ofCenter(pos20);

      for (Direction direction4 : DIRECTIONS) {
         Vec3d vec13 = new Vec3d(direction4.getOffsetX(), direction4.getOffsetY(), direction4.getOffsetZ());
         if (!(vec11.subtract(vec12.add(vec13.multiply(0.5))).dotProduct(vec13) <= 0.0)) {
            for (Vec3d vec14 : facePoints(pos20, direction4)) {
               BlockHitResult blockHitResult9 = rayHitChecked(pos20, vec14.subtract(vec11), d13, false);
               if (blockHitResult9 != null && blockHitResult9.getSide() == direction4) {
                  return blockHitResult9;
               }
            }
         }
      }

      return null;
   }

   private static boolean schedule(
      Module module10,
      BlockPos pos21,
      BlockHitResult blockHitResult10,
      Item item12,
      double d14,
      boolean flag16,
      boolean flag17,
      boolean flag18,
      BooleanSupplier condition6,
      BooleanSupplier condition7,
      Consumer<Boolean> consumer4
   ) {
      MinecraftClient client9 = MinecraftClient.getInstance();
      BlockPlacementController.Snapshot snapshot2 = new BlockPlacementController.Snapshot(
         module10, pos21.toImmutable(), blockHitResult10, item12, d14, flag16, flag17, condition6, condition7, consumer4, client9.world, client9.player, client9.player.age
      );
      SNAPSHOT_BY_MODULE.put(module10, snapshot2);
      InteractionCoordinator.submit(
         module10,
         () -> execute(snapshot2, flag18),
         () -> isValid(snapshot2) && snapshot2.actionReady.getAsBoolean() && slotOf(item12, flag18) != -1 && currentHit(snapshot2, flag18) != null
      );
      return true;
   }

   private static boolean isValid(BlockPlacementController.Snapshot snapshot3) {
      MinecraftClient client10 = MinecraftClient.getInstance();
      return SNAPSHOT_BY_MODULE.get(snapshot3.source) == snapshot3
         && isSameContext(snapshot3.world, client10.world, snapshot3.player, client10.player, snapshot3.tick, client10.player == null ? 0 : client10.player.age)
         && snapshot3.source.isRuntimeActive()
         && InteractionCoordinator.canAct()
         && client10.isWindowFocused()
         && snapshot3.valid.getAsBoolean();
   }

   private static BlockHitResult currentHit(BlockPlacementController.Snapshot snapshot4, boolean flag19) {
      if (!isValid(snapshot4)) {
         return null;
      } else {
         MinecraftClient client11 = MinecraftClient.getInstance();
         BlockHitResult blockHitResult11 = rayHitChecked(snapshot4.hit.getBlockPos(), client11.player.getRotationVector(), snapshot4.range, snapshot4.place);
         if (blockHitResult11 != null && blockHitResult11.getSide() == snapshot4.hit.getSide()) {
            if (snapshot4.place && !client11.player.isSneaking()) {
               BlockState state4 = client11.world.getBlockState(blockHitResult11.getBlockPos());
               if (state4.hasBlockEntity() || state4.getBlock() instanceof RespawnAnchorBlock || state4.getBlock() instanceof CraftingTableBlock) {
                  return null;
               }
            }

            if (snapshot4.place && (!isPlaceable2(snapshot4.target) || !canPlace(blockHitResult11, snapshot4.target, snapshot4.item, flag19))) {
               pause(snapshot4.source, "Native placement context rejects the current block position, support or entity collision");
               return null;
            } else {
               return blockHitResult11;
            }
         } else {
            pause(snapshot4.source, "Current look does not reach the planned support face; check competing rotations or Crosshair aim");
            return null;
         }
      }
   }

   public static void tick() {
      SNAPSHOT_BY_MODULE.values().removeIf(arg -> {
         if (isValid(arg)) {
            return false;
         } else {
            pause(arg.source, "Intent expired or its target, player, world, focus or pause condition changed");
            return true;
         }
      });
      Optional optional = SNAPSHOT_BY_MODULE.values()
         .stream()
         .filter(arg -> arg.visible && isValid(arg) && InteractionCoordinator.isTurnOf(arg.source))
         .max(Comparator.comparingInt(arg -> InteractionCoordinator.priorityOf(arg.source.getName())));
      if (optional.isEmpty() || !(((BlockPlacementController.Snapshot)optional.get()).source instanceof AutoTrap)) {
         ViewController.tick(ViewController.Owner.AUTOTRAP);
      }

      if (optional.isEmpty() || !(((BlockPlacementController.Snapshot)optional.get()).source instanceof AutoWeb)) {
         ViewController.tick(ViewController.Owner.AUTOWEB);
      }

      if (optional.isEmpty() || !(((BlockPlacementController.Snapshot)optional.get()).source instanceof AutoAnchor)) {
         ViewController.tick(ViewController.Owner.AUTOANCHOR);
      }

      if (optional.isPresent() && !(((BlockPlacementController.Snapshot)optional.get()).source instanceof Scaffold)) {
         ViewController.tick(ViewController.Owner.SCAFFOLD);
      }

      if (!optional.isEmpty()) {
         BlockPlacementController.Snapshot snapshot5 = (BlockPlacementController.Snapshot)optional.get();
         MinecraftClient client12 = MinecraftClient.getInstance();
         float[] fs = RotationArbiter.anglesBetween(client12.player.getEyePos(), snapshot5.hit.getPos());
         if (snapshot5.source instanceof BlockPlacementController.Callback callback) {
            callback.aimPlacement(fs[0], fs[1]);
         } else {
            RotationArbiter.apply(RotationArbiter.Owner.PLACEMENT, fs[0], fs[1], 1.0);
         }

         RotationArbiter.release();
      }
   }

   private static void execute(BlockPlacementController.Snapshot snapshot6, boolean flag20) {
      if (snapshot6.actionReady.getAsBoolean()) {
         BlockHitResult blockHitResult12 = currentHit(snapshot6, flag20);
         int i7 = slotOf(snapshot6.item, flag20);
         if (blockHitResult12 != null && i7 != -1) {
            MinecraftClient client13 = MinecraftClient.getInstance();
            int i8 = client13.player.getInventory().getSelectedSlot();

            try {
               if (i7 >= 0) {
                  client13.player.getInventory().setSelectedSlot(i7);
               }

               Hand hand2 = i7 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
               boolean flag21 = client13.interactionManager.interactBlock(client13.player, hand2, blockHitResult12).isAccepted();
               if (flag21) {
                  client13.player.swingHand(hand2);
               }

               snapshot6.completed.accept(flag21);
            } finally {
               client13.player.getInventory().setSelectedSlot(i8);
               SNAPSHOT_BY_MODULE.remove(snapshot6.source, snapshot6);
            }
         } else {
            pause(snapshot6.source, "Execution lost its valid support ray or inventory item");
         }
      }
   }

   private BlockPlacementController() {
   }

   public interface Callback {
      void aimPlacement(float var1, float var2);
   }

   public interface Callback2 {
      boolean replaceable(BlockPos var1);

      boolean usableSupport(BlockPos var1);

      BlockHitResult ray(BlockPos var1, Vec3d var2, double var3);

      boolean contextMatches(BlockHitResult var1, BlockPos var2);
   }

   public abstract static class PlacementModule extends Module implements BlockPlacementController.Callback {
      protected final NumberSetting range = this.number("Range", "Placement reach capped by native block reach", 4.1, 1.0, 6.0, 0.1);
      protected final NumberSetting targetRange = this.number("Target Range", "Search distance for survival opponents", 6.0, 1.0, 12.0, 0.5);
      protected final NumberSetting delayPerAction;
      protected final ModeSetting rotation;
      protected final BooleanSetting autoSwitch;
      protected final BooleanSetting pauseUsingItem;
      protected final BooleanSetting pauseMining;
      private long longValue;
      private String text = "Waiting for a target";

      protected PlacementModule(String text4, String text5) {
         this(text4, text5, 0);
      }

      protected PlacementModule(String text6, String text7, int i9) {
         super(text6, text7, Category.COMBAT, -1);
         this.delayPerAction = this.number("Delay Per Action", "Ticks between native placement attempts", i9, 0.0, 20.0, 1.0);
         this.rotation = this.addSetting(
            new ModeSetting("Rotation", "Visible turns the player; Crosshair waits for your aim", "Visible", "Visible", "Crosshair")
         );
         this.autoSwitch = this.bool("Auto Switch", "Use hotbar blocks and restore the selected slot", true);
         this.pauseUsingItem = this.bool("Pause Using Item", "Pause while eating or using an item", true);
         this.pauseMining = this.bool("Pause Mining", "Pause while the attack key is held", true);
      }

      protected void aim(float f, float f2) {
         if (this.isEnabled()) {
            RotationArbiter.apply(RotationArbiter.Owner.PLACEMENT, f, f2, 1.0);
         }
      }

      @Override
      public final void aimPlacement(float f3, float f4) {
         if (this.isEnabled()) {
            this.aim(f3, f4);
         }
      }

      protected final void setPlacing(boolean flag22) {
         this.longValue = mc.world.getTime() + Math.max(1, this.delayPerAction.getValue().intValue());
         this.setState(flag22 ? "Waiting for world update" : "Placement rejected; retrying");
      }

      protected final NumberSetting number(String text8, String text9, double d15, double d16, double d17, double d18) {
         return this.addSetting(new NumberSetting(text8, text9, d15, d16, d17, d18));
      }

      protected final BooleanSetting bool(String text10, String text11, boolean flag23) {
         return this.addSetting(new BooleanSetting(text10, text11, flag23));
      }

      @Override
      public Module.TickPhase getTickPhase() {
         return Module.TickPhase.INTENT;
      }

      @Override
      public Set<NetworkImpact> getNetworkImpacts() {
         return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
      }

      protected final void setState(String text12) {
         if (!text12.equals(this.text) && !text12.startsWith("Preparing") && !text12.equals("Waiting for world update")) {
            BlockPlacementController.pause(this, text12);
         }

         this.text = text12;
      }

      @Override
      public String getStatus() {
         return this.text;
      }

      protected final boolean isReady() {
         return this.isEnabled() ? this.isInputFree() && mc.world.getTime() >= this.longValue : false;
      }

      protected final boolean isInputFree() {
         return this.isEnabled()
            ? InteractionCoordinator.canAct()
               && mc.isWindowFocused()
               && (!this.pauseUsingItem.getValue() || !mc.player.isUsingItem())
               && (!this.pauseMining.getValue() || !mc.options.attackKey.isPressed())
            : false;
      }

      protected final boolean canPlaceAt(BlockPos pos22, Item item13) {
         return this.isEnabled()
            ? BlockPlacementController.slotOf(item13, this.autoSwitch.getValue()) != -1
               && BlockPlacementController.findHit(pos22, item13, this.range.getValue(), this.rotation.is("Visible"), this.autoSwitch.getValue()) != null
            : false;
      }

      protected final boolean isValidOpponent(PlayerEntity player3) {
         if (player3 != null
            && player3 != mc.player
            && player3.getEntityWorld() == mc.world
            && player3.isAlive()
            && !player3.isSpectator()
            && !player3.isCreative()
            && !player3.isRemoved()
            && !(mc.player.squaredDistanceTo(player3) > this.targetRange.getValue() * this.targetRange.getValue())) {
            MCFriend mCFriend = LarpClient.getInstance().getModuleManager().get(MCFriend.class);
            return mCFriend == null || !mCFriend.contains(player3.getName().getString());
         } else {
            return false;
         }
      }

      protected final PlayerEntity getPlayerEntity() {
         return mc.world.getPlayers().stream().filter(this::isValidOpponent).min(Comparator.comparingDouble(mc.player::squaredDistanceTo)).orElse(null);
      }

      protected final boolean placeVisible(BlockPos pos23, Item item14, PlayerEntity player4) {
         return this.isEnabled()
            ? BlockPlacementController.place(
               this,
               pos23,
               item14,
               this.range.getValue(),
               this.rotation.is("Visible"),
               this.autoSwitch.getValue(),
               () -> this.isReady() && this.isValidOpponent(player4),
               this::setPlacing
            )
            : false;
      }

      @Override
      public void onEnable() {
         this.longValue = 0L;
         BlockPlacementController.LONG_BY_MODULE.remove(this);
         BlockPlacementController.STRING_BY_MODULE.remove(this);
         ClientLog.info(
            this.getName(),
            "Native placement enabled; rotation={}, range={}, autoSwitch={}",
            this.rotation.getValue(),
            this.range.getValue(),
            this.autoSwitch.getValue()
         );
      }

      @Override
      public void onDisable() {
         BlockPlacementController.cancel(this);
         this.longValue = 0L;
         this.text = "Waiting for a target";
         ClientLog.debug(this.getName(), "Placement intents cleared");
      }
   }

   private record Snapshot(
      Module source,
      BlockPos target,
      BlockHitResult hit,
      Item item,
      double range,
      boolean place,
      boolean visible,
      BooleanSupplier valid,
      BooleanSupplier actionReady,
      Consumer<Boolean> completed,
      Object world,
      Object player,
      int tick
   ) {
   }

   public record TargetState(BlockPos target, BlockState state) {
   }
}
