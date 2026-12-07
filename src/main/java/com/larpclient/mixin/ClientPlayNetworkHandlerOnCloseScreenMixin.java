package com.larpclient.mixin;

import com.larpclient.ActivityReporter;
import com.larpclient.CriticalHitState;
import com.larpclient.SelfCometsRenderer;
import com.larpclient.VecUtil;
import com.larpclient.module.AimAssist;
import com.larpclient.module.AutoCart;
import com.larpclient.module.AutoCrystal;
import com.larpclient.module.AutoSell;
import com.larpclient.module.BoatFly;
import com.larpclient.module.DamageMarkers;
import com.larpclient.module.FakeLag;
import com.larpclient.module.Fly;
import com.larpclient.module.Freecam;
import com.larpclient.module.GrimSpeed;
import com.larpclient.module.Halloween;
import com.larpclient.module.JumpFX;
import com.larpclient.module.KillFX;
import com.larpclient.module.Reach;
import com.larpclient.module.Speed;
import com.larpclient.module.TargetStrafe;
import com.larpclient.module.TickRateMonitor;
import com.larpclient.module.WTap;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPosition;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.network.packet.s2c.play.VehicleMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayNetworkHandler.class})
public class ClientPlayNetworkHandlerOnCloseScreenMixin {
   @Inject(
      method = {"onCloseScreen(Lnet/minecraft/network/packet/s2c/play/CloseScreenS2CPacket;)V"},
      at = {@At("RETURN")}
   )
   private void onOnCloseScreen(CloseScreenS2CPacket closeScreenS2CPacket, CallbackInfo callbackInfo) {
      AutoSell.onKey(closeScreenS2CPacket.getSyncId());
   }

   @Inject(
      method = {"onWorldTimeUpdate(Lnet/minecraft/network/packet/s2c/play/WorldTimeUpdateS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void onOnWorldTimeUpdate(WorldTimeUpdateS2CPacket worldTimeUpdateS2CPacket, CallbackInfo callbackInfo2) {
      TickRateMonitor.onTimeUpdate();
   }

   @Inject(
      method = {"onEntityDamage(Lnet/minecraft/network/packet/s2c/play/EntityDamageS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void onOnEntityDamage(EntityDamageS2CPacket entityDamageS2CPacket, CallbackInfo callbackInfo3) {
      ActivityReporter.onEntityDamage(entityDamageS2CPacket);
      DamageMarkers damageMarkers = DamageMarkers.getDamageMarkers();
      if (damageMarkers != null) {
         damageMarkers.onEntityDamage(entityDamageS2CPacket);
      }

      KillFX killFX = KillFX.getX();
      if (killFX != null) {
         killFX.onEntityDamage(entityDamageS2CPacket);
      }

      Halloween halloween = Halloween.getHalloween();
      if (halloween != null) {
         halloween.onEntityDamage(entityDamageS2CPacket);
      }
   }

   @Inject(
      method = {"onEntityStatus(Lnet/minecraft/network/packet/s2c/play/EntityStatusS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void onOnEntityStatus(EntityStatusS2CPacket entityStatusS2CPacket, CallbackInfo callbackInfo4) {
      ActivityReporter.onEntityStatus(entityStatusS2CPacket);
      KillFX killFX2 = KillFX.getX();
      if (killFX2 != null) {
         killFX2.onEntityStatus(entityStatusS2CPacket);
      }

      AutoCrystal autoCrystal = AutoCrystal.getAutoCrystal();
      if (autoCrystal != null) {
         autoCrystal.onEntityStatus(entityStatusS2CPacket);
      }
   }

   @Inject(
      method = {"onVehicleMove(Lnet/minecraft/network/packet/s2c/play/VehicleMoveS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;updatePositionAndAngles(DDDFF)V",
         shift = Shift.AFTER
      )}
   )
   private void onOnVehicleMove(VehicleMoveS2CPacket vehicleMoveS2CPacket, CallbackInfo callbackInfo5) {
      BoatFly.reset();
   }

   @Inject(
      method = {"onEntityAnimation(Lnet/minecraft/network/packet/s2c/play/EntityAnimationS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void onOnEntityAnimation(EntityAnimationS2CPacket entityAnimationS2CPacket, CallbackInfo callbackInfo6) {
      DamageMarkers damageMarkers2 = DamageMarkers.getDamageMarkers();
      if (damageMarkers2 != null) {
         damageMarkers2.onEntityAnimation(entityAnimationS2CPacket);
      }
   }

   @Inject(
      method = {"setPosition(Lnet/minecraft/entity/EntityPosition;Ljava/util/Set;Lnet/minecraft/entity/Entity;Z)Z"},
      at = {@At("RETURN")}
   )
   private static void onSetPosition(EntityPosition entityPosition, Set<PositionFlag> set, Entity entity2, boolean flag, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (entity2 instanceof ClientPlayerEntity player2) {
         CriticalHitState.reset();
         FakeLag.onCorrection(player2);
         Speed.onCorrection(player2);
         TargetStrafe.onCorrection(player2);
         GrimSpeed.onCorrection(player2);
         AimAssist.reset(player2);
         WTap.onCorrection(player2);
         SelfCometsRenderer.clear();
         JumpFX jumpFX = JumpFX.getJumpFX();
         if (jumpFX != null) {
            jumpFX.reset();
         }
      }
   }

   @Redirect(
      method = {"onExplosion(Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;playerKnockback()Ljava/util/Optional;"
      )}
   )
   private Optional<Vec3d> redirectOnExplosion(ExplosionS2CPacket explosionS2CPacket) {
      return explosionS2CPacket.playerKnockback().map(arg -> VecUtil.applyKnockback(arg, true));
   }

   @Inject(
      method = {"onExplosion(Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;)V"},
      at = {@At("RETURN")}
   )
   private void onOnExplosion(ExplosionS2CPacket explosionS2CPacket2, CallbackInfo callbackInfo7) {
      AutoCart.onArrowFired(explosionS2CPacket2.center(), explosionS2CPacket2.radius());
   }

   @Redirect(
      method = {"onEntityAttributes(Lnet/minecraft/network/packet/s2c/play/EntityAttributesS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/attribute/EntityAttributeInstance;setBaseValue(D)V"
      )}
   )
   private void redirectOnEntityAttributes(EntityAttributeInstance entityAttributeInstance, double d) {
      Reach reach = Reach.getReach();
      if (reach != null) {
         reach.apply(entityAttributeInstance);
      }

      entityAttributeInstance.setBaseValue(d);
   }

   @Inject(
      method = {"onPlayerAbilities(Lnet/minecraft/network/packet/s2c/play/PlayerAbilitiesS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;getAbilities()Lnet/minecraft/entity/player/PlayerAbilities;",
         ordinal = 0
      )}
   )
   private void onOnPlayerAbilities(PlayerAbilitiesS2CPacket playerAbilitiesS2CPacket, CallbackInfo callbackInfo8) {
      Fly fly = Fly.getFly();
      if (fly != null) {
         fly.clearPlayer();
      }

      Freecam.clearHeld();
   }
}
