package com.larpclient.module;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class MCFriend extends Module {
   private final Set<String> stringSet = new HashSet<>();
   private boolean x = false;

   public MCFriend() {
      super("MCFriend", "Add friends with middle click", Category.PLAYER, -1);
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         long l = mc.getWindow().getHandle();
         int i = GLFW.glfwGetMouseButton(l, 2) == 1 ? 1 : 0;
         if (i != 0
            && !this.x
            && mc.currentScreen == null
            && mc.crosshairTarget instanceof EntityHitResult entityHitResult
            && entityHitResult.getEntity() instanceof PlayerEntity player2) {
            String text2 = player2.getName().getString();
            if (this.stringSet.contains(text2)) {
               this.stringSet.remove(text2);
               mc.player.sendMessage(Text.literal("§8[§d§lLarp§8] §cRemoved friend: §f" + text2), true);
            } else {
               this.stringSet.add(text2);
               mc.player.sendMessage(Text.literal("§8[§d§lLarp§8] §aAdded friend: §f" + text2), true);
            }
         }

         this.x = i != 0;
      }
   }

   public boolean contains(String text3) {
      return this.stringSet.contains(text3);
   }

   public Set<String> getStringSet() {
      return this.stringSet;
   }
}
