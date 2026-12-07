package com.larpclient.mixin;

import com.larpclient.ProxyRoute;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import java.util.UUID;
import net.minecraft.client.network.ClientLoginNetworkHandler;
import net.minecraft.network.ClientConnection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({ClientLoginNetworkHandler.class})
public abstract class ClientLoginNetworkHandlerMixin {
   @Shadow
   @Final
   private ClientConnection connection;

   @Redirect(
      method = {"joinServerSession(Ljava/lang/String;)Lnet/minecraft/text/Text;"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/authlib/minecraft/MinecraftSessionService;joinServer(Ljava/util/UUID;Ljava/lang/String;Ljava/lang/String;)V"
      )}
   )
   private void redirectJoinServerSession(MinecraftSessionService minecraftSessionService, UUID uuid, String text2, String text3) throws AuthenticationException {
      ProxyRoute.joinServer(minecraftSessionService, ((ClientConnectionAccessor)this.connection).larpProxyChannel(), uuid, text2, text3);
   }
}
