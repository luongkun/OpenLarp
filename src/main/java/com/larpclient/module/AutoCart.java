package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClickTiming;
import com.larpclient.ClientLog;
import com.larpclient.CriticalHitState;
import com.larpclient.ExplosionDamage;
import com.larpclient.InteractionCoordinator;
import com.larpclient.LarpClient;
import com.larpclient.MinecartMath;
import com.larpclient.PlacementPreview;
import com.larpclient.RotationArbiter;
import com.larpclient.ViewController;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class AutoCart extends Module implements PlacementPreview.Callback {
   private static final Item[] ITEMS = new Item[]{Items.RAIL, Items.POWERED_RAIL, Items.DETECTOR_RAIL, Items.ACTIVATOR_RAIL};
   private static final int INT_VALUE = 20;
   private static final int INT_VALUE2 = 40;
   private static AutoCart autoCart;
   private final ModeSetting rotation = this.addSetting(
      new ModeSetting(
         "Rotation", "Visible picks a rail spot by an opponent and turns the real view; Crosshair uses the block you aim at", "Visible", "Visible", "Crosshair"
      )
   );
   private final NumberSetting turnSpeed = this.number("Turn Speed", "Maximum visible turn in degrees per tick", 60.0, 5.0, 180.0, 5.0);
   private final NumberSetting charge = this.number("Charge", "Bow draw ticks before release; 20 is full power", 20.0, 3.0, 20.0, 1.0);
   private final NumberSetting range = this.number("Range", "Rail and cart reach, capped by native block interaction distance", 4.5, 2.0, 6.0, 0.1);
   private final BooleanSetting x = this.bool("Players", "Target other survival players", true);
   private final BooleanSetting mobs = this.bool("Mobs", "Also target hostile mobs for combat or testing", false);
   private final NumberSetting targetRange = this.number("Target Range", "Search distance for opponents", 7.0, 2.0, 12.0, 0.5);
   private final NumberSetting minDamage = this.number("Min Damage", "Minimum expected target damage in HP", 6.0, 0.0, 36.0, 0.5);
   private final BooleanSetting y = this.bool("Anti Self", "Reject shots whose strongest possible blast is excessive or lethal for you", true);
   private final NumberSetting maxSelfDamage = this.number(
      "Max Self Damage", "Maximum self damage from the strongest possible blast, in HP", 10.0, 0.0, 36.0, 0.5
   );
   private final PlacementPreview placementPreview;
   private AutoCart.Stage stage = AutoCart.Stage.IDLE;
   private AutoCart.Snapshot2 snapshot2;
   private AutoCart.Snapshot2 snapshot22;
   private AutoCart.Snapshot snapshot;
   private double[] doubles;
   private BlockPos blockPos;
   private Vec3d vec3d;
   private long longValue;
   private long longValue2 = Long.MIN_VALUE;
   private float floatValue = -1.0F;
   private Object lock;
   private Object lock2;
   private String text = "Draw a Flame bow to arm";
   private String text2 = "";

   public AutoCart() {
      super("AutoCart", "Release a drawn Flame bow into a freshly placed TNT cart", Category.COMBAT, -1);
      autoCart = this;
      this.turnSpeed.visibleWhen(this::isRotation);

      for (Setting setting : List.of(this.x, this.mobs, this.targetRange, this.minDamage)) {
         setting.visibleWhen(this::isRotation);
      }

      this.maxSelfDamage.visibleWhen(this.y::getValue);
      this.rotation.onChanged(arg -> this.cancel("Rotation changed"));
      this.placementPreview = new PlacementPreview(this, arg -> this.addSetting(arg));
   }

   private NumberSetting number(String text3, String text4, double d2, double d3, double d4, double d5) {
      return this.addSetting(new NumberSetting(text3, text4, d2, d3, d4, d5));
   }

   private BooleanSetting bool(String text5, String text6, boolean flag) {
      return this.addSetting(new BooleanSetting(text5, text6, flag));
   }

   public List<Setting<?>> getRotation() {
      return List.of(this.rotation, this.turnSpeed);
   }

   public List<Setting<?>> getCharge() {
      return List.of(this.charge, this.range);
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.x, this.mobs, this.targetRange, this.minDamage);
   }

   public List<Setting<?>> getY() {
      return List.of(this.y, this.maxSelfDamage);
   }

   @Override
   public PlacementPreview placementHighlight() {
      return this.placementPreview;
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

   public static void onArrowFired(Vec3d vec, float f) {
      if (autoCart != null && autoCart.isEnabled()) {
         AutoCart autoCart2 = autoCart;
         if (autoCart2 != null && autoCart2.stage == AutoCart.Stage.CONFIRM && autoCart2.vec3d != null && vec.squaredDistanceTo(autoCart2.vec3d) < 1.0) {
            autoCart2.floatValue = f;
         }
      }
   }

   @Override
   public void onTick() {
      this.placementPreview.setTarget(null);
      if (!this.isInGame()) {
         this.cancel("Waiting for a world");
      } else {
         if (this.lock != mc.player || this.lock2 != mc.world) {
            this.cancel("Draw a Flame bow to arm");
            this.lock = mc.player;
            this.lock2 = mc.world;
         }

         long l = mc.world.getTime();
         if (this.stage != AutoCart.Stage.CONFIRM || !this.detonate(l)) {
            if (InteractionCoordinator.canAct() && mc.isWindowFocused() && ViewController.getOwner() == ViewController.Owner.NONE) {
               int i = this.pullTicks();
               if (i < 0) {
                  this.debug("Draw a Flame bow to arm");
               } else {
                  Item item2 = getItem();
                  if (item2 == null || BlockPlacementController.slotOf(Items.TNT_MINECART, true) == -1) {
                     this.debug("Rails and TNT carts must be in your hotbar or hands");
                  } else if (Aura.isActiveStatic()) {
                     this.debug("Paused while Kill Aura lowers your shield");
                  } else {
                     double[] ds = MinecartMath.launchAngles(MinecartMath.arrowSpeed(Math.max(i, this.charge.getValue().intValue())));
                     this.snapshot2 = this.isRotation() ? this.plan(item2, ds) : this.planAt(item2, ds);
                     if (this.snapshot2 == null) {
                        this.stage = AutoCart.Stage.IDLE;
                        this.snapshot = null;
                        this.debugStatus(this.text2);
                     } else {
                        this.stage = AutoCart.Stage.AIM;
                        this.placementPreview.setTarget(this.snapshot2.rail());
                        if (this.isRotation() && InteractionCoordinator.isTurnOf(this)) {
                           float[] fs = RotationArbiter.anglesBetween(mc.player.getEyePos(), this.snapshot2.aim());
                           float[] fs2 = ClickTiming.jitterAngles(mc.player.getYaw(), mc.player.getPitch(), fs[0], fs[1], this.turnSpeed.getValue());
                           RotationArbiter.request(this, RotationArbiter.Owner.AUTOCART, fs2[0], fs2[1], 1.0);
                        }

                        double d6;
                        if (((d6 = i - this.charge.getValue()) == 0.0 ? 0 : (d6 < 0.0 ? -1 : 1)) < 0) {
                           this.text = String.format(
                              Locale.ROOT, "Drawing %d/%d; expected %.1f HP", i, this.charge.getValue().intValue(), this.snapshot2.damage()
                           );
                        } else {
                           this.text = String.format(Locale.ROOT, "Armed; expected %.1f HP, worst self %.1f HP", this.snapshot2.damage(), this.snapshot2.self());
                           AutoCart.Snapshot2 snapshot23 = this.snapshot2;
                           InteractionCoordinator.submit(
                              this, this::execute, () -> this.snapshot2 == snapshot23 && this.stage == AutoCart.Stage.AIM && this.isAimReady()
                           );
                        }
                     }
                  }
               }
            } else {
               this.debug("Paused: screen, focus or another camera owner");
            }
         }
      }
   }

   private AutoCart.Snapshot2 plan(Item item3, double[] ds2) {
      List list = this.targets();
      if (list.isEmpty()) {
         return this.reject(this.mobs.getValue() ? "No target in range" : "No target (enable Mobs to test on hostile mobs)");
      } else {
         if (this.snapshot2 != null && this.snapshot2.target() != null && list.contains(this.snapshot2.target())) {
            AutoCart.Snapshot2 snapshot24 = this.planRail(this.snapshot2.rail(), this.snapshot2.aim(), item3, ds2, list);
            if (snapshot24 != null) {
               return snapshot24;
            }
         }

         AutoCart.Snapshot2 snapshot26 = null;
         HashSet set = new HashSet();

         for (LivingEntity living : (Iterable<LivingEntity>) (Iterable<?>) list) {
            for (int i2 = -1; i2 <= 0; i2++) {
               for (int i3 = -1; i3 <= 1; i3++) {
                  for (int i4 = -1; i4 <= 1; i4++) {
                     BlockPos pos = living.getBlockPos().add(i3, i2, i4);
                     if (set.add(pos)) {
                        AutoCart.Snapshot2 snapshot25 = this.planRail(pos, null, item3, ds2, list);
                        if (snapshot25 != null && (snapshot26 == null || score(snapshot25) > score(snapshot26))) {
                           snapshot26 = snapshot25;
                        }
                     }
                  }
               }
            }
         }

         return snapshot26 != null ? snapshot26 : this.reject("No reachable rail spot meets the damage limits");
      }
   }

   private static double score(AutoCart.Snapshot2 snapshot27) {
      return snapshot27.damage() - snapshot27.self() * 0.25;
   }

   private AutoCart.Snapshot2 planRail(BlockPos pos2, Vec3d vec2, Item item4, double[] ds3, List<LivingEntity> list2) {
      if (!mc.world.isChunkLoaded(pos2)) {
         return null;
      } else if (!mc.world.getBlockState(pos2).isIn(BlockTags.RAILS) && !BlockPlacementController.isPlaceable2(pos2)) {
         return null;
      } else {
         Vec3d vec3 = mc.player.getEyePos();
         double d7 = this.reach();
         if (vec3.squaredDistanceTo(Vec3d.ofCenter(pos2)) > (d7 + 1.0) * (d7 + 1.0)) {
            return null;
         } else {
            for (Vec3d vec4 : vec2 != null ? List.of(vec2) : railSpots(pos2)) {
               Vec3d vec5 = vec4.subtract(vec3);
               AutoCart.Snapshot snapshot3 = this.aimedRail(vec5, vec5, pos2, item4);
               if (snapshot3 != null) {
                  return this.evaluate(snapshot3, vec4, ds3, list2, true);
               }
            }

            return null;
         }
      }
   }

   private static List<Vec3d> railSpots(BlockPos pos3) {
      ArrayList list3 = new ArrayList(9);

      for (double d8 : new double[]{0.0, -0.42, 0.42}) {
         for (double d9 : new double[]{0.0, -0.42, 0.42}) {
            list3.add(new Vec3d(pos3.getX() + 0.5 + d8, pos3.getY() + 0.0625, pos3.getZ() + 0.5 + d9));
         }
      }

      return list3;
   }

   private AutoCart.Snapshot2 planAt(Item item5, double[] ds4) {
      Vec3d vec6 = mc.player.getRotationVector();
      AutoCart.Snapshot snapshot4 = this.aimedRail(vec6, vec6, null, item5);
      return snapshot4 == null ? null : this.evaluate(snapshot4, snapshot4.center(), ds4, this.targets(), false);
   }

   private AutoCart.Snapshot2 evaluate(AutoCart.Snapshot snapshot5, Vec3d vec7, double[] ds5, List<LivingEntity> list4, boolean flag2) {
      double d10 = ExplosionDamage.explosionDamage(mc.player, snapshot5.center(), ds5[2]);
      if (this.y.getValue() && !ExplosionDamage.isLethal(d10, this.maxSelfDamage.getValue(), mc.player.getHealth() + mc.player.getAbsorptionAmount())) {
         return this.reject(String.format(Locale.ROOT, "Worst-case self damage %.1f HP is over the limit", d10));
      } else {
         LivingEntity living2 = null;
         double d11 = 0.0;

         for (LivingEntity living3 : list4) {
            double d12 = MinecartMath.averagePull(ExplosionDamage.damageProfileAt(living3, snapshot5.center(), ds5));
            if (d12 > d11) {
               d11 = d12;
               living2 = living3;
            }
         }

         return !flag2 || living2 != null && !(d11 < this.minDamage.getValue())
            ? new AutoCart.Snapshot2(snapshot5.rail(), vec7, living2, d11, d10)
            : this.reject(String.format(Locale.ROOT, "Expected %.1f HP is below Min Damage", d11));
      }
   }

   private AutoCart.Snapshot aimedRail(Vec3d vec8, Vec3d vec9, BlockPos pos4, Item item6) {
      Vec3d vec10 = mc.player.getEyePos();
      double d13 = this.reach();
      Vec3d vec11 = vec10.add(vec8.normalize().multiply(d13));
      BlockHitResult blockHitResult = mc.world.raycast(new RaycastContext(vec10, vec11, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
      if (blockHitResult.getType() != Type.BLOCK) {
         return this.reject("Aim at the top of a block within reach");
      } else {
         BlockHitResult blockHitResult2 = null;
         BlockState state3 = mc.world.getBlockState(blockHitResult.getBlockPos());
         BlockPos pos5;
         BlockState state2;
         if (state3.isIn(BlockTags.RAILS)) {
            if (BlockPlacementController.rayHit(blockHitResult.getBlockPos(), vec8, d13) == null) {
               return this.reject("That rail is outside native reach");
            }

            pos5 = blockHitResult.getBlockPos();
            state2 = state3;
         } else {
            blockHitResult2 = BlockPlacementController.rayHit(blockHitResult.getBlockPos(), vec8, d13);
            BlockPlacementController.TargetState targetState2 = blockHitResult2 == null ? null : BlockPlacementController.targetState(blockHitResult2, item6, true);
            if (targetState2 == null) {
               return this.reject("A rail cannot be placed on that support");
            }

            pos5 = targetState2.target();
            state2 = targetState2.state();
         }

         if (pos4 != null && !pos5.equals(pos4)) {
            return this.reject("Aim does not reach the planned rail");
         } else if (blockHitResult2 != null && state2.getOutlineShape(mc.world, pos5).raycast(vec10, vec11, pos5) == null) {
            return this.reject("Aim at a top face so the cart lands on the new rail");
         } else {
            int i5 = state2.getBlock() instanceof AbstractRailBlock abstractRailBlock && state2.get(abstractRailBlock.getShapeProperty()).isAscending() ? 1 : 0;
            Vec3d vec14 = new Vec3d(pos5.getX() + 0.5, pos5.getY() + 0.0625 + (i5 != 0 ? 0.5 : 0.0), pos5.getZ() + 0.5);
            Box box = EntityType.TNT_MINECART.getDimensions().getBoxAt(vec14);
            if (!mc.world.getOtherEntities((Entity)null, box, arg2 -> arg2 instanceof AbstractMinecartEntity).isEmpty()) {
               return this.reject("A minecart already occupies that rail");
            } else {
               Vec3d vec12 = vec10.subtract(0.0, 0.1, 0.0);
               Vec3d vec13 = vec12.add(vec9.normalize().multiply(vec12.distanceTo(vec14) + 2.0));
               BlockHitResult blockHitResult3 = mc.world.raycast(new RaycastContext(vec12, vec13, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
               if (blockHitResult3.getType() != Type.MISS) {
                  vec13 = blockHitResult3.getPos();
               }

               ArrayList list5 = new ArrayList();

               for (Entity entity2 : mc.world
                  .getOtherEntities(mc.player, new Box(vec12, vec13).expand(1.0), arg2 -> arg2.canBeHitByProjectile() && !arg2.isSpectator())) {
                  list5.add(entity2.getBoundingBox());
               }

               if (!MinecartMath.isClearShot(vec12, vec13, box, list5)) {
                  return this.reject("The arrow would hit something before the cart");
               } else {
                  return !this.isWet(vec12) && !this.isWet(vec14)
                     ? new AutoCart.Snapshot(pos5, blockHitResult2, item6, vec14)
                     : this.reject("Rain or water would put out the Flame arrow");
               }
            }
         }
      }
   }

   private boolean isWet(Vec3d vec15) {
      BlockPos pos6 = BlockPos.ofFloored(vec15);
      return mc.world.hasRain(pos6) || mc.world.getFluidState(pos6).isIn(FluidTags.WATER);
   }

   private boolean isAimReady() {
      this.snapshot = null;
      int i6 = this.pullTicks();
      if (this.isRuntimeActive()
         && this.snapshot2 != null
         && !(i6 < this.charge.getValue())
         && !Aura.isActiveStatic()
         && (this.snapshot2.target() == null || !this.isRotation() || this.isValidTarget(this.snapshot2.target()))) {
         Item item7 = getItem();
         if (item7 != null && BlockPlacementController.slotOf(Items.TNT_MINECART, true) != -1) {
            Vec3d vec16 = mc.player.getRotationVector();
            Vec3d vec17 = CriticalHitState.lookVector(vec16);
            AutoCart.Snapshot snapshot6 = this.aimedRail(vec16, vec17, this.snapshot2.rail(), item7);
            if (snapshot6 == null) {
               this.debugStatus(vec17.dotProduct(vec16) < Math.cos(Math.toRadians(0.5)) ? "Waiting for the aim to reach the server" : this.text2);
               return false;
            } else {
               double[] ds6 = MinecartMath.launchAngles(MinecartMath.arrowSpeed(i6));
               AutoCart.Snapshot2 snapshot28 = this.evaluate(
                  snapshot6, this.snapshot2.aim(), ds6, this.snapshot2.target() == null ? List.of() : List.of(this.snapshot2.target()), this.isRotation()
               );
               if (snapshot28 == null) {
                  this.debugStatus(this.text2);
                  return false;
               } else {
                  this.snapshot = snapshot6;
                  this.snapshot22 = snapshot28;
                  this.doubles = ds6;
                  return true;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void execute() {
      AutoCart.Snapshot snapshot7 = this.snapshot;
      this.snapshot = null;
      if (snapshot7 != null) {
         PlayerInventory playerInventory = mc.player.getInventory();
         int i7 = playerInventory.getSelectedSlot();
         int i8 = snapshot7.railHit() == null ? i7 : BlockPlacementController.slotOf(snapshot7.railItem(), true);
         int i9 = BlockPlacementController.slotOf(Items.TNT_MINECART, true);
         if (i8 != -1 && i9 != -1) {
            int i10 = this.pullTicks();

            try {
               mc.interactionManager.stopUsingItem(mc.player);
               if (snapshot7.railHit() != null && !this.placeRail(i8, snapshot7.railHit())) {
                  this.log("Rail placement rejected; the arrow flew without a cart");
                  return;
               }

               BlockHitResult blockHitResult4 = BlockPlacementController.rayHit(snapshot7.rail(), mc.player.getRotationVector(), this.reach());
               if (blockHitResult4 == null || !mc.world.getBlockState(snapshot7.rail()).isIn(BlockTags.RAILS)) {
                  this.log("Placed rail is off the look; the arrow flew without a cart");
                  return;
               }

               if (!this.placeRail(i9, blockHitResult4)) {
                  this.log("Cart use rejected; the arrow flew without a cart");
                  return;
               }
            } finally {
               playerInventory.setSelectedSlot(i7);
            }

            this.stage = AutoCart.Stage.CONFIRM;
            this.blockPos = snapshot7.rail();
            this.vec3d = snapshot7.center();
            this.longValue = mc.world.getTime();
            this.floatValue = -1.0F;
            this.text = "Released; waiting for detonation";
            ClientLog.info(
               "AutoCart",
               "Released after {} draw ticks into a cart on {}{}; power {} to {}, expected {} HP{}, worst self {} HP",
               i10,
               snapshot7.rail(),
               snapshot7.railHit() == null ? " (existing rail)" : "",
               format(this.doubles[0]),
               format(this.doubles[2]),
               format(this.snapshot22.damage()),
               this.snapshot22.target() == null ? "" : " to " + this.snapshot22.target().getName().getString(),
               format(this.snapshot22.self())
            );
            return;
         }
      }
   }

   private boolean placeRail(int i11, BlockHitResult blockHitResult5) {
      if (i11 >= 0) {
         mc.player.getInventory().setSelectedSlot(i11);
      }

      Hand hand = i11 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
      boolean flag3 = mc.interactionManager.interactBlock(mc.player, hand, blockHitResult5).isAccepted();
      if (flag3) {
         mc.player.swingHand(hand);
      }

      return flag3;
   }

   private boolean detonate(long l2) {
      if (this.floatValue >= 0.0F) {
         ClientLog.info(
            "AutoCart", "Cart on {} detonated {} ticks after release with server power {}", this.blockPos, l2 - this.longValue, format(this.floatValue)
         );
         this.setStatus(String.format(Locale.ROOT, "Detonated with power %.2f", this.floatValue));
         return false;
      } else if (l2 - this.longValue <= 20L) {
         return true;
      } else {
         BlockPos pos7 = this.blockPos;
         int i12 = !mc.world.getOtherEntities((Entity)null, new Box(pos7), arg3 -> arg3 instanceof TntMinecartEntity).isEmpty() ? 1 : 0;
         this.log(
            (i12 != 0 ? "No detonation; the cart remains, so the arrow missed or was put out" : "No detonation observed within one second")
               + " at "
               + pos7.toShortString()
         );
         return false;
      }
   }

   private boolean isValidTarget(LivingEntity living4) {
      if (living4 == mc.player
         || !living4.isAlive()
         || living4.isRemoved()
         || living4.isSpectator()
         || living4.getEntityWorld() != mc.world
         || mc.player.distanceTo(living4) > this.targetRange.getValue()
         || mc.player.isTeammate(living4)) {
         return false;
      } else if (living4 instanceof PlayerEntity player2) {
         if (this.x.getValue() && !player2.getAbilities().invulnerable) {
            MCFriend mCFriend = LarpClient.getInstance().getModuleManager().get(MCFriend.class);
            return mCFriend == null || !mCFriend.contains(player2.getName().getString());
         } else {
            return false;
         }
      } else {
         return this.mobs.getValue() && living4 instanceof Monster;
      }
   }

   private List<LivingEntity> targets() {
      ArrayList list6 = new ArrayList();

      for (Entity entity3 : mc.world.getEntities()) {
         if (entity3 instanceof LivingEntity living5 && this.isValidTarget(living5)) {
            list6.add(living5);
         }
      }

      list6.sort(Comparator.comparingDouble((net.minecraft.entity.Entity entity) -> mc.player.squaredDistanceTo(entity)));
      return list6.size() > 4 ? new ArrayList<>(list6.subList(0, 4)) : list6;
   }

   private int pullTicks() {
      ClientPlayerEntity player3 = mc.player;
      if (player3 != null && player3.isUsingItem()) {
         ItemStack stack = player3.getActiveItem();
         return stack.isOf(Items.BOW) && hasFlame(stack) ? player3.getItemUseTime() : -1;
      } else {
         return -1;
      }
   }

   private static boolean hasFlame(ItemStack stack2) {
      ItemEnchantmentsComponent itemEnchantmentsComponent = stack2.get(DataComponentTypes.ENCHANTMENTS);
      if (itemEnchantmentsComponent == null) {
         return false;
      } else {
         for (Entry entry2 : itemEnchantmentsComponent.getEnchantmentEntries()) {
            if (((RegistryEntry)entry2.getKey()).matchesKey(Enchantments.FLAME)) {
               return true;
            }
         }

         return false;
      }
   }

   private static Item getItem() {
      for (Item item8 : ITEMS) {
         if (BlockPlacementController.slotOf(item8, true) != -1) {
            return item8;
         }
      }

      return null;
   }

   private boolean isRotation() {
      return this.rotation.is("Visible");
   }

   private double reach() {
      return Math.min(this.range.getValue(), mc.player.getBlockInteractionRange());
   }

   private static String format(double d14) {
      return String.format(Locale.ROOT, "%.2f", d14);
   }

   private <T> T reject(String text7) {
      this.text2 = text7;
      return null;
   }

   private void debugStatus(String text8) {
      long l3 = mc.world == null ? 0L : mc.world.getTime();
      if (!text8.equals(this.text) && (this.longValue2 == Long.MIN_VALUE || l3 < this.longValue2 || l3 - this.longValue2 >= 40L)) {
         ClientLog.debug("AutoCart", "{}", text8);
         this.longValue2 = l3;
      }

      this.text = text8;
   }

   private void debug(String text9) {
      this.stage = AutoCart.Stage.IDLE;
      this.snapshot2 = null;
      this.snapshot = null;
      this.debugStatus(text9);
   }

   private void log(String text10) {
      ClientLog.info("AutoCart", "{}", text10);
      this.setStatus(text10);
   }

   private void setStatus(String text11) {
      this.stage = AutoCart.Stage.IDLE;
      this.snapshot2 = null;
      this.snapshot = null;
      this.blockPos = null;
      this.vec3d = null;
      this.floatValue = -1.0F;
      this.text = text11;
   }

   private void cancel(String text12) {
      InteractionCoordinator.cancel(this);
      this.placementPreview.clearFades();
      this.setStatus(text12);
   }

   @Override
   public void onEnable() {
      this.lock = this.lock2 = null;
      this.longValue2 = Long.MIN_VALUE;
      this.cancel("Draw a Flame bow to arm");
      this.placementPreview.onToggle();
      ClientLog.info(
         "AutoCart",
         "Insta-cart armed; rotation={}, charge={} ticks, range={}",
         this.rotation.getValue(),
         this.charge.getValue().intValue(),
         this.range.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.cancel("Draw a Flame bow to arm");
      this.lock = this.lock2 = null;
      ClientLog.info("AutoCart", "Insta-cart disarmed; aim, pending release and detonation wait cleared");
   }

   private record Snapshot(BlockPos rail, BlockHitResult railHit, Item railItem, Vec3d center) {
   }

   private record Snapshot2(BlockPos rail, Vec3d aim, LivingEntity target, double damage, double self) {
   }

   private static enum Stage {
      IDLE,
      AIM,
      CONFIRM;
   }
}
