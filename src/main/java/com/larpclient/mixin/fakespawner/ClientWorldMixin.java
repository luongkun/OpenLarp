package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientWorld.class})
public abstract class ClientWorldMixin {
   @Inject(
      method = {"setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;II)Z"},
      at = {@At("RETURN")}
   )
   private void onSetBlockState(BlockPos pos, BlockState state, int i, int i2, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      if ((Boolean)callbackInfoReturnable.getReturnValue() && fakeSpawnerController.isActive()) {
         fakeSpawnerController.placeSpawner(pos, state);
      }
   }

   @Inject(
      method = {"processPendingUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)V"},
      at = {@At("HEAD")}
   )
   private void onProcessPendingUpdate(BlockPos pos2, BlockState state2, Vec3d vec, CallbackInfo callbackInfo) {
      FakeSpawnerController fakeSpawnerController2 = FakeSpawnerController.getInstance();
      if (fakeSpawnerController2.isActive()) {
         fakeSpawnerController2.onBlockUpdate(pos2, state2);
      }
   }

   @Redirect(
      method = {"setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;II)Z", "processPendingUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/world/ClientWorld;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"
      )}
   )
   private BlockState redirectSetBlockState(ClientWorld world2, BlockPos pos3) {
      if (!FakeSpawnerController.getInstance().isActive()) {
         return world2.getBlockState(pos3);
      } else if (world2.isOutOfHeightLimit(pos3)) {
         return Blocks.AIR.getDefaultState();
      } else {
         WorldChunk worldChunk = world2.getWorldChunk(pos3);
         return worldChunk.getSection(worldChunk.getSectionIndex(pos3.getY())).getBlockState(pos3.getX() & 15, pos3.getY() & 15, pos3.getZ() & 15);
      }
   }

   @Inject(
      method = {"handleBlockUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V"},
      at = {@At("HEAD")}
   )
   private void onHandleBlockUpdate(BlockPos pos4, BlockState state3, int i3, CallbackInfo callbackInfo2) {
      FakeSpawnerController fakeSpawnerController3 = FakeSpawnerController.getInstance();
      if (fakeSpawnerController3.isActive()) {
         fakeSpawnerController3.onBlockUpdate(pos4, state3);
      }
   }

   @ModifyVariable(
      method = {"addBlockBreakParticles(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;)V"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private BlockState modifyVarAddBlockBreakParticles(BlockState state4, BlockPos pos5, BlockState state5) {
      return FakeSpawnerController.getInstance().visibleState(pos5, state4);
   }

   @Redirect(
      method = {"spawnBlockBreakingParticle(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/world/ClientWorld;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"
      )}
   )
   private BlockState redirectSpawnBlockBreakingParticle(ClientWorld world3, BlockPos pos6) {
      return FakeSpawnerController.getInstance().visibleState(pos6, world3.getBlockState(pos6));
   }

   @Inject(
      method = {"playSound(Lnet/minecraft/entity/Entity;DDDLnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/sound/SoundCategory;FFJ)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onPlaySound(
      Entity entity2,
      double d,
      double d2,
      double d3,
      RegistryEntry<SoundEvent> registryEntry,
      SoundCategory soundCategory,
      float f,
      float f2,
      long l,
      CallbackInfo callbackInfo3
   ) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.isOnThread() && soundCategory == SoundCategory.BLOCKS) {
         FakeSpawnerController fakeSpawnerController4 = FakeSpawnerController.getInstance();
         FakeSpawnerController.Snapshot3 snapshot3 = fakeSpawnerController4.breakSound(BlockPos.ofFloored(d, d2, d3), registryEntry.value(), f, f2);
         if (snapshot3 != null) {
            callbackInfo3.cancel();
            ((ClientWorld)((ClientWorld) (Object) this)).playSound(entity2, d, d2, d3, Registries.SOUND_EVENT.getEntry(snapshot3.event()), soundCategory, snapshot3.volume(), snapshot3.pitch(), l);
         }
      }
   }
}
