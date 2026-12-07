package com.larpclient.mixin;

import com.larpclient.module.NoFall;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({ClientPlayerEntity.class})
public class ClientPlayerEntitySendMovementPacketsMixin2 {
   @ModifyArg(
      method = {"sendMovementPackets()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/packet/c2s/play/PlayerMoveC2SPacket$Full;<init>(Lnet/minecraft/util/math/Vec3d;FFZZ)V"
      )},
      index = 3,
      require = 1
   )
   private boolean modifyArgSendMovementPackets2(boolean flag) {
      return NoFall.shouldPrevent(flag);
   }

   @ModifyArg(
      method = {"sendMovementPackets()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/packet/c2s/play/PlayerMoveC2SPacket$PositionAndOnGround;<init>(Lnet/minecraft/util/math/Vec3d;ZZ)V"
      )},
      index = 1,
      require = 1
   )
   private boolean modifyArgSendMovementPackets(boolean flag2) {
      return NoFall.shouldPrevent(flag2);
   }

   @ModifyArg(
      method = {"sendMovementPackets()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/packet/c2s/play/PlayerMoveC2SPacket$LookAndOnGround;<init>(FFZZ)V"
      )},
      index = 2,
      require = 1
   )
   private boolean modifyArgSendMovementPackets3(boolean flag3) {
      return NoFall.shouldPrevent(flag3);
   }

   @ModifyArg(
      method = {"sendMovementPackets()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/packet/c2s/play/PlayerMoveC2SPacket$OnGroundOnly;<init>(ZZ)V"
      )},
      index = 0,
      require = 1
   )
   private boolean modifyArgSendMovementPackets4(boolean flag4) {
      return NoFall.shouldPrevent(flag4);
   }
}
