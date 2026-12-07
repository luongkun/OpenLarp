package com.larpclient;

import com.larpclient.module.Aura;
import com.larpclient.module.AutoAnchor;
import com.larpclient.module.AutoCrystal;
import com.larpclient.module.AutoPearlCatch;
import com.larpclient.module.AutoTrap;
import com.larpclient.module.AutoWeb;
import com.larpclient.module.Freecam;
import com.larpclient.module.Mace;
import com.larpclient.module.Scaffold;
import com.larpclient.module.WindChargeHop;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class ViewController {
   private static final ViewController.Lease LEASE = new ViewController.Lease();
   private static Perspective perspective;
   private static Perspective perspective2;
   private static float floatValue;
   private static float y;
   private static Vec3d vec3d = Vec3d.ZERO;
   private static Vec3d vec3d2 = Vec3d.ZERO;

   public static boolean isOwner(ViewController.Owner owner2) {
      getOwner();
      return LEASE.isHeldBy(owner2);
   }

   public static void acquire(ViewController.Owner owner3) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      getOwner();
      if (LEASE.isHeldBy(owner3)) {
         if (LEASE.owner == owner3) {
            if (!isIndependent(owner3)) {
               applyPerspective(owner3);
            }
         } else {
            if (isIndependent(LEASE.owner)) {
               tick(LEASE.owner);
            }

            if (LEASE.owner == ViewController.Owner.NONE && !isIndependent(owner3)) {
               perspective = client2.options.getPerspective();
            }

            if (LEASE.claim(owner3, client2.player, client2.world)) {
               floatValue = client2.player.getYaw();
               y = client2.player.getPitch();
               perspective2 = client2.options.getPerspective();
               if (isIndependent(owner3) && perspective2.isFrontView()) {
                  floatValue += 180.0F;
                  y = -y;
               }

               vec3d2 = vec3d = owner3 == ViewController.Owner.FREECAM
                  ? client2.player.getEntityPos().add(0.0, client2.player.getEyeHeight(EntityPose.STANDING), 0.0)
                  : client2.player.getEyePos();
               if (!isIndependent(owner3)) {
                  applyPerspective(owner3);
               } else {
                  announce("acquired");
               }
            }
         }
      }
   }

   public static void tick(ViewController.Owner owner4) {
      if (LEASE.owner == owner4) {
         MinecraftClient client3 = MinecraftClient.getInstance();
         if (isIndependent(owner4) && LEASE.isValid(client3.player, client3.world, client3.player != null && client3.player.isAlive())) {
            trackPerspective();
            float[] fs = mirrored(floatValue, y, client3.options.getPerspective().isFrontView());
            client3.player.setYaw(fs[0]);
            client3.player.setPitch(fs[1]);
            if (owner4 == ViewController.Owner.SCAFFOLD) {
               client3.player.setHeadYaw(fs[0]);
            }

            client3.player.lastYaw = fs[0];
            client3.player.lastPitch = fs[1];
         }

         release();
      }
   }

   private static boolean isLeaseValid() {
      MinecraftClient client4 = MinecraftClient.getInstance();
      return LEASE.isValid(client4.player, client4.world, client4.player != null && client4.player.isAlive())
         && client4.currentScreen == null
         && client4.isWindowFocused()
         && !client4.player.isSpectator();
   }

   public static void release() {
      if (isIndependent(LEASE.owner)) {
         announce("released");
      }

      if (perspective != null) {
         MinecraftClient.getInstance().options.setPerspective(perspective);
      }

      perspective = null;
      perspective2 = null;
      LEASE.release(LEASE.owner);
      vec3d2 = vec3d = Vec3d.ZERO;
      y = 0.0F;
      floatValue = 0.0F;
   }

   public static ViewController.Owner getOwner() {
      if (LEASE.owner == ViewController.Owner.SCAFFOLD) {
         Scaffold scaffold = Scaffold.getScaffold();
         if (!isLeaseValid() || scaffold == null || !scaffold.isActive()) {
            tick(ViewController.Owner.SCAFFOLD);
         }
      }

      if (LEASE.owner == ViewController.Owner.AUTOTRAP) {
         AutoTrap autoTrap = AutoTrap.getAutoTrap();
         if (!isLeaseValid() || autoTrap == null || !autoTrap.isTrapping()) {
            tick(ViewController.Owner.AUTOTRAP);
         }
      }

      if (LEASE.owner == ViewController.Owner.AUTOWEB) {
         AutoWeb autoWeb = AutoWeb.getAutoWeb();
         if (!isLeaseValid() || autoWeb == null || !autoWeb.isVisibleMode()) {
            tick(ViewController.Owner.AUTOWEB);
         }
      }

      if (LEASE.owner == ViewController.Owner.AUTOANCHOR) {
         AutoAnchor autoAnchor = AutoAnchor.getAutoAnchor();
         if (!isLeaseValid() || autoAnchor == null || !autoAnchor.isVisibleMode()) {
            tick(ViewController.Owner.AUTOANCHOR);
         }
      }

      if (LEASE.owner == ViewController.Owner.AURA) {
         Aura aura = Aura.getAura();
         if (!isLeaseValid() || aura == null || !aura.isActive()) {
            tick(ViewController.Owner.AURA);
         }
      }

      if (LEASE.owner == ViewController.Owner.MACE) {
         Mace mace = Mace.getMace();
         if (!isLeaseValid() || mace == null || !mace.hasTarget()) {
            tick(ViewController.Owner.MACE);
         }
      }

      if (LEASE.owner == ViewController.Owner.AUTOCRYSTAL) {
         AutoCrystal autoCrystal = AutoCrystal.getAutoCrystal();
         if (!isLeaseValid() || autoCrystal == null || !autoCrystal.isRendering()) {
            tick(ViewController.Owner.AUTOCRYSTAL);
         }
      }

      if (LEASE.owner == ViewController.Owner.PEARLCATCH) {
         AutoPearlCatch autoPearlCatch = AutoPearlCatch.getAutoPearlCatch();
         if (!isLeaseValid() || autoPearlCatch == null || !autoPearlCatch.isCatching()) {
            tick(ViewController.Owner.PEARLCATCH);
         }
      }

      if (LEASE.owner == ViewController.Owner.WINDHOP) {
         WindChargeHop windChargeHop = WindChargeHop.getWindChargeHop();
         if (!isLeaseValid() || windChargeHop == null || !windChargeHop.isActive()) {
            tick(ViewController.Owner.WINDHOP);
         }
      }

      MinecraftClient client5 = MinecraftClient.getInstance();
      if (LEASE.owner != ViewController.Owner.NONE && !LEASE.isValid(client5.player, client5.world, client5.player != null && client5.player.isAlive())) {
         release();
      }

      if (isIndependent(LEASE.owner)) {
         trackPerspective();
      }

      return LEASE.owner;
   }

   private static boolean isIndependent(ViewController.Owner owner5) {
      return owner5 == ViewController.Owner.AURA
         || owner5 == ViewController.Owner.MACE
         || owner5 == ViewController.Owner.AUTOTRAP
         || owner5 == ViewController.Owner.AUTOWEB
         || owner5 == ViewController.Owner.AUTOANCHOR
         || owner5 == ViewController.Owner.AUTOCRYSTAL
         || owner5 == ViewController.Owner.SCAFFOLD
         || owner5 == ViewController.Owner.PEARLCATCH
         || owner5 == ViewController.Owner.WINDHOP;
   }

   public static boolean isIndependentView() {
      return isIndependent(getOwner());
   }

   private static void trackPerspective() {
      Perspective perspective3 = MinecraftClient.getInstance().options.getPerspective();
      if (perspective2 != null && perspective2.isFrontView() != perspective3.isFrontView()) {
         floatValue = floatValue + (perspective3.isFrontView() ? 180.0F : -180.0F);
         y = -y;
      }

      perspective2 = perspective3;
   }

   public static boolean isFreecam() {
      return getOwner() == ViewController.Owner.FREECAM;
   }

   public static void rotateFreecam(double d, double d2) {
      floatValue += (float)d * 0.15F;
      float f = isFreecam() ? 90.0F : 89.0F;
      y = MathHelper.clamp(y + (float)d2 * 0.15F, -f, f);
   }

   public static float getYawOffset() {
      return floatValue;
   }

   public static float yawOffset() {
      return MinecraftClient.getInstance().options.getPerspective().isFrontView() ? floatValue - 180.0F : floatValue;
   }

   public static float getY() {
      return y;
   }

   public static Vec3d cameraPos(float f2) {
      return vec3d2.lerp(vec3d, f2);
   }

   public static void moveFreecam(double d3, double d4, boolean flag) {
      MinecraftClient client6 = MinecraftClient.getInstance();
      vec3d2 = vec3d;
      if (isFreecam() && client6.currentScreen == null && client6.isWindowFocused()) {
         vec3d = vec3d.add(FreecamMotion.velocity(floatValue, Freecam.getPlayerInput(), d3, d4, flag));
      }
   }

   private static void applyPerspective(ViewController.Owner owner6) {
      MinecraftClient client7 = MinecraftClient.getInstance();
      Perspective perspective4 = perspective == null ? client7.options.getPerspective() : perspective;
      Perspective perspective5 = owner6 == ViewController.Owner.FREECAM
         ? (Freecam.isActive() && perspective4.isFirstPerson() ? Perspective.THIRD_PERSON_BACK : perspective4)
         : Perspective.THIRD_PERSON_BACK;
      if (client7.options.getPerspective() != perspective5) {
         client7.options.setPerspective(perspective5);
      }
   }

   public static float[] mirrored(float f3, float f4, boolean flag2) {
      return new float[]{flag2 ? f3 - 180.0F : f3, flag2 ? -f4 : f4};
   }

   private static void announce(String text) {
      if (LEASE.owner == ViewController.Owner.SCAFFOLD) {
         ClientLog.debug("Scaffold", "Independent view {}", text);
      } else if (LEASE.owner == ViewController.Owner.AUTOTRAP) {
         ClientLog.info("AutoTrap", "Independent view {}", text);
      } else if (LEASE.owner == ViewController.Owner.AUTOWEB) {
         ClientLog.info("AutoWeb", "Independent view {}", text);
      } else if (LEASE.owner == ViewController.Owner.AUTOANCHOR) {
         ClientLog.info("AutoAnchor", "Independent view {}", text);
      } else if (LEASE.owner == ViewController.Owner.AUTOCRYSTAL) {
         ClientLog.debug("AutoCrystal", "Independent view {}", text);
      } else if (LEASE.owner == ViewController.Owner.PEARLCATCH) {
         ClientLog.info("PearlCatch", "Silent view {}", text);
      } else if (LEASE.owner == ViewController.Owner.WINDHOP) {
         ClientLog.info("WindHop", "Silent view {}", text);
      } else {
         if (LEASE.owner == ViewController.Owner.AURA) {
            ClientLog.debug("Aura", "Independent view {}", text);
         }

         if (LEASE.owner == ViewController.Owner.MACE) {
            ClientLog.debug("Mace", "Independent view {}", text);
         }
      }
   }

   private ViewController() {
   }

   public static final class Lease {
      private ViewController.Owner owner = ViewController.Owner.NONE;
      private Object lock;
      private Object lock2;

      public ViewController.Owner getOwner() {
         return this.owner;
      }

      public boolean isHeldBy(ViewController.Owner owner7) {
         if (owner7 == ViewController.Owner.SCAFFOLD) {
            return this.owner == ViewController.Owner.NONE || this.owner == owner7;
         } else if (isOwner(owner7)) {
            return this.owner == ViewController.Owner.NONE || this.owner == ViewController.Owner.SCAFFOLD || isOwner(this.owner);
         } else if (owner7 == ViewController.Owner.AURA) {
            return this.owner == ViewController.Owner.NONE || this.owner == ViewController.Owner.SCAFFOLD || isOwner(this.owner) || this.owner == owner7;
         } else if (owner7 == ViewController.Owner.MACE) {
            return this.owner == ViewController.Owner.NONE
               || this.owner == ViewController.Owner.SCAFFOLD
               || isOwner(this.owner)
               || this.owner == ViewController.Owner.AURA
               || this.owner == owner7;
         } else if (owner7 == ViewController.Owner.AUTOCRYSTAL) {
            return this.owner == ViewController.Owner.NONE
               || this.owner == ViewController.Owner.SCAFFOLD
               || isOwner(this.owner)
               || this.owner == ViewController.Owner.AURA
               || this.owner == owner7;
         } else if (owner7 == ViewController.Owner.WINDHOP) {
            return this.owner != ViewController.Owner.FREELOOK && this.owner != ViewController.Owner.FREECAM && this.owner != ViewController.Owner.PEARLCATCH;
         } else if (owner7 != ViewController.Owner.PEARLCATCH) {
            return owner7 == ViewController.Owner.FREELOOK ? this.owner != ViewController.Owner.FREECAM : true;
         } else {
            return this.owner != ViewController.Owner.FREELOOK && this.owner != ViewController.Owner.FREECAM;
         }
      }

      private static boolean isOwner(ViewController.Owner owner8) {
         return owner8 == ViewController.Owner.AUTOTRAP || owner8 == ViewController.Owner.AUTOWEB || owner8 == ViewController.Owner.AUTOANCHOR;
      }

      public boolean claim(ViewController.Owner owner9, Object obj, Object obj2) {
         if (!this.isHeldBy(owner9)) {
            return false;
         } else {
            this.owner = owner9;
            this.lock = obj;
            this.lock2 = obj2;
            return true;
         }
      }

      public boolean isValid(Object obj3, Object obj4, boolean flag3) {
         return obj3 != null && flag3 && this.lock == obj3 && this.lock2 == obj4;
      }

      public boolean release(ViewController.Owner owner10) {
         if (this.owner != owner10) {
            return false;
         } else {
            this.owner = ViewController.Owner.NONE;
            this.lock = this.lock2 = null;
            return true;
         }
      }
   }

   public static enum Owner {
      NONE,
      SCAFFOLD,
      AUTOTRAP,
      AUTOWEB,
      AUTOANCHOR,
      AURA,
      MACE,
      AUTOCRYSTAL,
      WINDHOP,
      PEARLCATCH,
      FREELOOK,
      FREECAM;
   }
}
