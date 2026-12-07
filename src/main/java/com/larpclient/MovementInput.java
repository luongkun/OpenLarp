package com.larpclient;

import com.larpclient.module.Aura;
import com.larpclient.module.TargetStrafe;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;

public final class MovementInput {
   public static Vec2f rotate(Vec2f vec2f, float f, float f2) {
      double d = Math.toRadians(f - f2);
      double d2 = Math.cos(d);
      double d3 = Math.sin(d);
      return new Vec2f((float)(vec2f.x * d2 - vec2f.y * d3), (float)(vec2f.x * d3 + vec2f.y * d2));
   }

   public static Vec2f movementVector(Vec2f vec2f2) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      return client2.player != null && !TargetStrafe.isOrbiting() && isAuraSilent() && !isStrafing()
         ? rotate(vec2f2, ViewController.yawOffset(), client2.player.getYaw())
         : vec2f2;
   }

   public static boolean isAuraSilent() {
      ViewController.Owner owner = ViewController.getOwner();
      if (owner != ViewController.Owner.AUTOTRAP
         && owner != ViewController.Owner.AUTOWEB
         && owner != ViewController.Owner.SCAFFOLD
         && owner != ViewController.Owner.AUTOANCHOR
         && owner != ViewController.Owner.MACE
         && owner != ViewController.Owner.AUTOCRYSTAL
         && owner != ViewController.Owner.PEARLCATCH
         && owner != ViewController.Owner.WINDHOP) {
         Aura aura = Aura.getAura();
         return aura != null && aura.usesMoveFix();
      } else {
         return true;
      }
   }

   public static boolean isStrafing() {
      ViewController.Owner owner2 = ViewController.getOwner();
      return (
            owner2 == ViewController.Owner.MACE
               || owner2 == ViewController.Owner.AUTOTRAP
               || owner2 == ViewController.Owner.AUTOWEB
               || owner2 == ViewController.Owner.SCAFFOLD
               || owner2 == ViewController.Owner.AUTOANCHOR
               || owner2 == ViewController.Owner.AUTOCRYSTAL
               || owner2 == ViewController.Owner.PEARLCATCH
               || owner2 == ViewController.Owner.WINDHOP
         )
         && !TargetStrafe.isOrbiting();
   }

   public static PlayerInput strafeInput(ClientPlayerEntity player2, PlayerInput playerInput) {
      if (player2 != null && isStrafing()) {
         float f3 = playerInput.forward() == playerInput.backward() ? 0.0F : (playerInput.forward() ? 1.0F : -1.0F);
         float f4 = playerInput.left() == playerInput.right() ? 0.0F : (playerInput.left() ? 1.0F : -1.0F);
         if (f3 == 0.0F && f4 == 0.0F) {
            return playerInput;
         } else {
            double d4 = MathHelper.wrapDegrees(Math.toDegrees(Aura.yawDifference(ViewController.yawOffset(), f3, f4)));
            float[] fs = Aura.sinCos(d4, player2.getYaw());
            player2.input.movementVector = new Vec2f(fs[1], fs[0]).normalize();
            return new PlayerInput(fs[0] > 0.0F, fs[0] < 0.0F, fs[1] > 0.0F, fs[1] < 0.0F, playerInput.jump(), playerInput.sneak(), playerInput.sprint());
         }
      } else {
         return playerInput;
      }
   }

   private MovementInput() {
   }
}
