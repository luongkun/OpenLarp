package com.larpclient.module;

import com.larpclient.LarpClient;
import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class TargetSelector {
   private LivingEntity livingEntity;
   private Integer integer;

   public LivingEntity select(TargetSelector.Filter filter) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.player != null && client2.world != null) {
         double d = client2.player.getVelocity().length() * 2.0;
         double d2 = filter.searchRange() + Math.min(3.0, d);
         if (filter.focus() && this.integer != null) {
            if (client2.world.getEntityById(this.integer) instanceof LivingEntity living
               && living.isAlive()
               && this.isValid(living, filter)
               && distanceTo(living) <= d2
               && isWithinFov(living, filter.fov())
               && (filter.ignoreWalls() || client2.player.canSee(living))) {
               this.livingEntity = living;
               return this.livingEntity;
            }

            this.integer = null;
         }

         ArrayList list = new ArrayList();

         for (Entity entity2 : client2.world.getEntities()) {
            if (entity2 instanceof LivingEntity living2
               && this.isValid(living2, filter)
               && distanceTo(living2) <= d2
               && isWithinFov(living2, filter.fov())
               && (filter.ignoreWalls() || client2.player.canSee(living2))) {
               list.add(living2);
            }
         }

         if (list.isEmpty()) {
            this.reset();
            return null;
         } else {
            list.sort(comparator(filter.sort()));
            this.livingEntity = (LivingEntity)list.getFirst();
            if (filter.focus()) {
               this.integer = this.livingEntity.getId();
            }

            return this.livingEntity;
         }
      } else {
         this.reset();
         return null;
      }
   }

   public boolean isValid(LivingEntity living3, TargetSelector.Filter filter2) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (living3 == client3.player) {
         return false;
      } else if (!living3.isAlive() || living3.getHealth() <= 0.0F || living3.isRemoved()) {
         return false;
      } else if (living3 == client3.player.getControllingVehicle()) {
         return false;
      } else if (living3 instanceof PlayerEntity player2) {
         if (player2.isSpectator()) {
            return false;
         } else if (isFriend(player2)) {
            return false;
         } else if (!filter2.players()) {
            return false;
         } else {
            return !filter2.invisibles() && player2.isInvisible() ? false : filter2.naked() || !hasArmor(player2);
         }
      } else if (living3 instanceof AnimalEntity) {
         return filter2.animals();
      } else {
         return living3 instanceof MobEntity && !(living3 instanceof ArmorStandEntity) ? filter2.mobs() : false;
      }
   }

   private static boolean isFriend(PlayerEntity player3) {
      MCFriend mCFriend = LarpClient.getInstance().getModuleManager().get(MCFriend.class);
      return mCFriend != null && mCFriend.contains(player3.getName().getString());
   }

   private static boolean hasArmor(PlayerEntity player4) {
      for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         if (!player4.getEquippedStack(equipmentSlot).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private static double distanceTo(LivingEntity living4) {
      return PlayerRaycast.eyePoint(living4).subtract(MinecraftClient.getInstance().player.getEyePos()).length();
   }

   private static double angleTo(LivingEntity living5) {
      ClientPlayerEntity player5 = MinecraftClient.getInstance().player;
      Vec3d vec = player5.getEyePos();
      Vec3d vec2 = Aura.cameraDirection();
      Vec3d vec3 = PlayerRaycast.eyePoint(living5).subtract(vec).normalize();
      return Math.acos(MathHelper.clamp(vec2.dotProduct(vec3), -1.0, 1.0)) * (180.0 / Math.PI);
   }

   private static boolean isWithinFov(LivingEntity living6, double d3) {
      return d3 >= 360.0 || angleTo(living6) <= Math.max(0.0, d3) * 0.5;
   }

   private static Comparator<LivingEntity> comparator(String text) {
      ClientPlayerEntity player6 = MinecraftClient.getInstance().player;
      Comparator comparator2 = Comparator.comparingDouble((LivingEntity entity) -> player6.squaredDistanceTo(entity));

      return switch (text) {
         case "Health" -> Comparator.<LivingEntity>comparingDouble(arg -> arg.getHealth() + arg.getAbsorptionAmount()).thenComparing(comparator2);
         case "FOV" -> Comparator.comparingDouble(TargetSelector::angleTo).thenComparing(comparator2);
         case "Armor" -> Comparator.comparingDouble(LivingEntity::getArmor).thenComparingDouble(arg -> arg.getHealth() + arg.getAbsorptionAmount());
         default -> comparator2;
      };
   }

   public LivingEntity getLivingEntity() {
      return this.livingEntity;
   }

   public void reset() {
      this.livingEntity = null;
      this.integer = null;
   }

   public record Filter(
      double searchRange,
      boolean players,
      boolean mobs,
      boolean animals,
      boolean invisibles,
      boolean naked,
      boolean focus,
      boolean ignoreWalls,
      String sort,
      double fov
   ) {
   }
}
