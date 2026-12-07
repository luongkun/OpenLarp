package com.larpclient;

import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ChatCommandSignedC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandExecutionC2SPacket;

public final class PacketDescriber {
   private PacketDescriber() {
   }

   public static String describe(Packet<?> packet2) {
      String text = switch (packet2) {
         case CommandExecutionC2SPacket commandExecutionC2SPacket -> commandExecutionC2SPacket.command();
         case ChatCommandSignedC2SPacket chatCommandSignedC2SPacket -> chatCommandSignedC2SPacket.command();
         case ChatMessageC2SPacket chatMessageC2SPacket -> chatMessageC2SPacket.chatMessage().strip().startsWith("/") ? chatMessageC2SPacket.chatMessage() : null;
         default -> null;
      };
      return PayCommandParser.isPayCommand(text) ? text : null;
   }
}
