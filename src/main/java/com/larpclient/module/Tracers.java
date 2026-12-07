package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ThemeSettings;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public class Tracers extends Module {
   private final BooleanSetting players = this.addSetting(new BooleanSetting("Players", "Trace players", true));
   private final BooleanSetting y = this.addSetting(new BooleanSetting("Mobs", "Trace hostile mobs", false));
   private final BooleanSetting animals = this.addSetting(new BooleanSetting("Animals", "Trace animals", false));
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Max tracer range", 96.0, 16.0, 256.0, 8.0));
   private final NumberSetting maxEntities = this.addSetting(new NumberSetting("Max Entities", "Nearest targets drawn", 64.0, 8.0, 256.0, 8.0));
   private final ThemeSettings themeSettings = new ThemeSettings(var1 -> this.addSetting(var1), false);

   public Tracers() {
      super("Tracers", "Draw lines to entities", Category.RENDER, -1);
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)arg -> this.render());
   }

   private void render() {
      if (this.isEnabled() && this.isOperational() && this.isInGame()) {
         Camera camera = mc.gameRenderer.getCamera();
         Vector3f vec = new Vector3f(0.0F, 0.0F, -1.0F).rotate(camera.getRotation());
         Vec3d vec2 = camera.getCameraPos().add(vec.x * 0.5, vec.y * 0.5, vec.z * 0.5);
         float f = mc.getRenderTickCounter().getTickProgress(false);

         try {
            for (Entity entity2 : ThemeSettings.nearby(
               mc.world.getEntities(),
               mc.player,
               this.range.getValue(),
               this.maxEntities.getValue().intValue(),
               arg2 -> arg2 instanceof LivingEntity
                  && (
                     arg2 instanceof PlayerEntity
                        ? this.players.getValue()
                        : (arg2 instanceof Monster ? this.y.getValue() : arg2 instanceof AnimalEntity && this.animals.getValue())
                  )
            )) {
               int i = entity2 instanceof PlayerEntity ? -4221441 : (entity2 instanceof Monster ? -943189 : -7677757);
               int i2 = this.themeSettings
                  .colorFor(i, mc.player.distanceTo(entity2), this.range.getValue(), ThemeSettings.healthFraction((LivingEntity)entity2), entity2.getId());
               this.themeSettings.line(vec2, entity2.getLerpedPos(f).add(0.0, entity2.getHeight() * 0.5, 0.0), i2);
            }
         } catch (RuntimeException e) {
            ClientLog.errorOnce("ESP", "Tracer overlay failed", e);
         }
      }
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.players, this.y, this.animals);
   }

   public List<Setting<?>> colorSettings() {
      ArrayList list = new ArrayList<>(List.of(this.range));
      list.addAll(this.themeSettings.getColor());
      list.addAll(this.themeSettings.getLineWidth());
      return List.copyOf(list);
   }

   public List<Setting<?>> getMaxEntities() {
      return List.of(this.maxEntities);
   }
}
