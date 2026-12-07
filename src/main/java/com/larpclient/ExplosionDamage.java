package com.larpclient;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.explosion.ExplosionImpl;

public final class ExplosionDamage {
   public static final double DOUBLE_VALUE = 6.0;

   public static float rawCrystalDamage(double d, double d2) {
      return rawDamage(d, d2, 6.0);
   }

   public static float rawDamage(double d3, double d4, double d5) {
      if (Double.isFinite(d3) && Double.isFinite(d4) && Double.isFinite(d5) && !(d5 <= 0.0)) {
         double d6 = d5 * 2.0;
         if (d3 > d6) {
            return 0.0F;
         } else {
            double d7 = (1.0 - Math.clamp(d3 / d6, 0.0, 1.0)) * Math.clamp(d4, 0.0, 1.0);
            return (float)((d7 * d7 + d7) / 2.0 * 7.0 * d6 + 1.0);
         }
      } else {
         return 0.0F;
      }
   }

   public static boolean isLethal(double d8, double d9, double d10) {
      return Double.isFinite(d8) && d8 <= d9 && d8 < d10;
   }

   public static float crystalDamage(LivingEntity living, Vec3d vec) {
      return explosionDamage(living, vec, 6.0);
   }

   public static float explosionDamage(LivingEntity living2, Vec3d vec2, double d11) {
      return damageProfileAt(living2, vec2, d11)[0];
   }

   public static float crystalDamageAt(LivingEntity living3, Vec3d vec3, BlockPos pos) {
      return crystalDamageAtBlock(living3, vec3, pos, Vec3d.ZERO);
   }

   public static float crystalDamageAtBlock(LivingEntity living4, Vec3d vec4, BlockPos pos2, Vec3d vec5) {
      return damageProfile(living4, vec4, pos2, vec5, 6.0)[0];
   }

   public static float[] damageProfileAt(LivingEntity living5, Vec3d vec6, double... var2) {
      return damageProfile(living5, vec6, null, Vec3d.ZERO, var2);
   }

   private static float[] damageProfile(LivingEntity living6, Vec3d vec7, BlockPos pos3, Vec3d vec8, double... var4) {
      float[] fs = new float[var4.length];
      if (living6 instanceof PlayerEntity player2 && player2.getAbilities().invulnerable) {
         return fs;
      } else {
         double d14 = living6.getEntityPos().add(vec8).distanceTo(vec7);
         double d12 = 0.0;

         for (double d13 : var4) {
            if (Double.isFinite(d13)) {
               d12 = Math.max(d12, d13 * 2.0);
            }
         }

         if (d14 > d12) {
            return fs;
         } else {
            float f = exposureDamageOffset(vec7, living6, pos3, vec8);

            for (int i = 0; i < var4.length; i++) {
               fs[i] = applyArmor(living6, rawDamage(d14, f, var4[i]));
            }

            return fs;
         }
      }
   }

   public static float exposureDamage(Vec3d vec9, Entity entity2, BlockPos pos4) {
      return exposureDamageOffset(vec9, entity2, pos4, Vec3d.ZERO);
   }

   public static float exposureDamageOffset(Vec3d vec10, Entity entity3, BlockPos pos5, Vec3d vec11) {
      if (pos5 == null && vec11.equals(Vec3d.ZERO)) {
         return ExplosionImpl.calculateReceivedDamage(vec10, entity3);
      } else {
         Box box = entity3.getBoundingBox().offset(vec11);
         Box box2 = pos5 == null ? null : new Box(pos5);
         double d15 = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
         double d16 = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
         double d17 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
         double d18 = (1.0 - Math.floor(1.0 / d15) * d15) / 2.0;
         double d19 = (1.0 - Math.floor(1.0 / d17) * d17) / 2.0;
         if (!(d15 < 0.0) && !(d16 < 0.0) && !(d17 < 0.0)) {
            int i2 = 0;
            int i3 = 0;

            for (double d20 = 0.0; d20 <= 1.0; d20 += d15) {
               for (double d21 = 0.0; d21 <= 1.0; d21 += d16) {
                  for (double d22 = 0.0; d22 <= 1.0; d22 += d17) {
                     Vec3d vec12 = new Vec3d(
                        MathHelper.lerp(d20, box.minX, box.maxX) + d18,
                        MathHelper.lerp(d21, box.minY, box.maxY),
                        MathHelper.lerp(d22, box.minZ, box.maxZ) + d19
                     );
                     if ((box2 == null || box2.raycast(vec12, vec10).isEmpty())
                        && entity3.getEntityWorld().raycast(new RaycastContext(vec12, vec10, ShapeType.COLLIDER, FluidHandling.NONE, entity3)).getType() == Type.MISS) {
                        i2++;
                     }

                     i3++;
                  }
               }
            }

            return (float)i2 / i3;
         } else {
            return 0.0F;
         }
      }
   }

   public static float applyArmor(LivingEntity living7, float f2) {
      if (f2 <= 0.0F) {
         return 0.0F;
      } else {
         if (living7 instanceof PlayerEntity) {
            f2 = switch (living7.getEntityWorld().getDifficulty()) {
               case PEACEFUL -> 0.0F;
               case EASY -> Math.min(f2 / 2.0F + 1.0F, f2);
               case NORMAL -> f2;
               case HARD -> f2 * 1.5F;
            };
         }

         DamageSource damageSource = living7.getEntityWorld().getDamageSources().explosion(null);
         f2 = DamageUtil.getDamageLeft(living7, f2, damageSource, living7.getArmor(), (float)living7.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS));
         StatusEffectInstance statusEffectInstance = living7.getStatusEffect(StatusEffects.RESISTANCE);
         if (statusEffectInstance != null) {
            f2 *= Math.max(0.0F, 1.0F - 0.2F * (statusEffectInstance.getAmplifier() + 1));
         }

         int i4 = 0;

         for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemEnchantmentsComponent itemEnchantmentsComponent = living7.getEquippedStack(equipmentSlot).get(DataComponentTypes.ENCHANTMENTS);
            if (itemEnchantmentsComponent != null) {
               for (Entry entry2 : itemEnchantmentsComponent.getEnchantmentEntries()) {
                  if (((RegistryEntry)entry2.getKey()).matchesKey(Enchantments.PROTECTION)) {
                     i4 += entry2.getIntValue();
                  }

                  if (((RegistryEntry)entry2.getKey()).matchesKey(Enchantments.BLAST_PROTECTION)) {
                     i4 += 2 * entry2.getIntValue();
                  }
               }
            }
         }

         return DamageUtil.getInflictedDamage(f2, Math.min(20, i4));
      }
   }

   private ExplosionDamage() {
   }
}
