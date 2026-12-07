package com.larpclient;

import com.larpclient.module.Module;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public final class InputUtil {
   public static boolean isModuleActive(String text) {
      LarpClient larpClient = LarpClient.getInstance();
      if (larpClient != null && larpClient.getModuleManager() != null) {
         Module module2 = larpClient.getModuleManager().getModule(text);
         return module2 != null && module2.isRuntimeActive();
      } else {
         return false;
      }
   }

   public static boolean canControl() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      return client2.world != null && client2.player != null && client2.player.isAlive() && !ViewController.isFreecam();
   }

   public static boolean isPlayerControllable() {
      return canControl();
   }

   public static boolean isKeyHeld(KeyBinding keyBinding) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      Key key = KeyBindingHelper.getBoundKeyOf(keyBinding);
      if (key.getCode() < 0) {
         return false;
      } else {
         return switch (key.getCategory()) {
            case KEYSYM -> GLFW.glfwGetKey(client3.getWindow().getHandle(), key.getCode()) == 1;
            case MOUSE -> GLFW.glfwGetMouseButton(client3.getWindow().getHandle(), key.getCode()) == 1;
            default -> false;
         };
      }
   }

   public static Vec3d movementVector() {
      MinecraftClient client4 = MinecraftClient.getInstance();
      double d = (client4.options.forwardKey.isPressed() ? 1 : 0) - (client4.options.backKey.isPressed() ? 1 : 0);
      double d2 = (client4.options.leftKey.isPressed() ? 1 : 0) - (client4.options.rightKey.isPressed() ? 1 : 0);
      float f = MovementInput.isAuraSilent() ? ViewController.yawOffset() : client4.player.getYaw();
      double d3 = Math.toRadians(f);
      return new Vec3d(-Math.sin(d3) * d + Math.cos(d3) * d2, 0.0, Math.cos(d3) * d + Math.sin(d3) * d2).normalize();
   }

   public static Vec3d limitDistance(Vec3d vec, Vec3d vec2, double d4) {
      Vec3d vec3 = vec2.subtract(vec);
      return vec.add(vec3.length() > d4 ? vec3.normalize().multiply(d4) : vec3);
   }

   private InputUtil() {
   }
}
