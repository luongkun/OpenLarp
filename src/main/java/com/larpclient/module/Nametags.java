package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.DebugProfiler;
import com.larpclient.DisplayAppearance;
import com.larpclient.GuiTheme;
import com.larpclient.RenderCamera;
import com.larpclient.ScoreboardHealthResolver;
import com.larpclient.ScreenProjection;
import com.larpclient.TextDrawing;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAttachmentType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Nametags extends Module {
   private final BooleanSetting players = this.addSetting(new BooleanSetting("Players", "Show for players", true));
   private final BooleanSetting selfNametag = this.addSetting(
      new BooleanSetting("Self Nametag", "Show your own tag in third person or a detached camera", false)
   );
   private final BooleanSetting mobs = this.addSetting(new BooleanSetting("Mobs", "Show for hostile mobs", false));
   private final BooleanSetting animals = this.addSetting(new BooleanSetting("Animals", "Show for animals", false));
   private final BooleanSetting health = this.addSetting(new BooleanSetting("Health", "Show current health", true));
   private final BooleanSetting distance = this.addSetting(new BooleanSetting("Distance", "Show distance", true));
   private final BooleanSetting items = this.addSetting(new BooleanSetting("Items", "Show armor and held-item icons above the name", true));
   private final BooleanSetting ping = this.addSetting(new BooleanSetting("Ping", "Show player ping", true));
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Max render range", 128.0, 8.0, 512.0, 8.0));
   private final NumberSetting scale = this.addSetting(new NumberSetting("Scale", "Nametag scale", 1.0, 0.5, 2.0, 0.1));
   private final NumberSetting height = this.addSetting(new NumberSetting("Height", "Gap above the entity", 0.25, 0.1, 1.5, 0.05));
   private final NumberSetting opacity = this.addSetting(new NumberSetting("Opacity", "Background opacity", 0.65, 0.0, 1.0, 0.05));
   private final BooleanSetting z = this.addSetting(new BooleanSetting("Background", "Draw label background", true));
   private final Set<Integer> integerSet = new HashSet<>();

   public Nametags() {
      super("Nametags", "Show names, health and gear above entities", Category.RENDER, -1);
      this.opacity.visibleWhen(this.z::getValue);
      this.ping.visibleWhen(() -> this.players.getValue() || this.selfNametag.getValue());
      HudElementRegistry.addLast(Identifier.of("larp-client", "nametags"), this::render);
      this.selfNametag.onChanged(arg -> ClientLog.debug("Nametags", "Self nametag {} in third person or a detached camera", arg ? "enabled" : "disabled"));
   }

   public boolean isTagged(Entity entity2) {
      return this.isEnabled() ? this.isOperational() && this.integerSet.contains(entity2.getId()) : false;
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.players, this.selfNametag, this.mobs, this.animals);
   }

   public List<Setting<?>> infoSettings() {
      return List.of(this.health, this.distance, this.items, this.ping);
   }

   public List<Setting<?>> layoutSettings() {
      return List.of(this.range, this.scale, this.height, this.z, this.opacity);
   }

   @Override
   public void onEnable() {
      ClientLog.debug("Nametags", "Replacement labels suppress native names and below-name scoreboard text");
   }

   @Override
   public void onDisable() {
      this.integerSet.clear();
   }

   private boolean shouldShow(boolean flag, boolean flag2) {
      return flag ? this.selfNametag.getValue() && flag2 : this.players.getValue();
   }

   private void render(DrawContext context, RenderTickCounter renderTickCounter) {
      this.integerSet.clear();
      if (this.isOperational() && this.isInGame() && !mc.options.hudHidden) {
         long l = DebugProfiler.startTimer();
         Camera camera2 = mc.gameRenderer.getCamera();
         Vec3d vec = camera2.getCameraPos();
         Matrix4f matrix = RenderCamera.viewProjection(new Matrix4f());
         Vector3f vec2 = camera2.getRotation().transform(new Vector3f(0.0F, 0.025F * this.scale.getValue().floatValue(), 0.0F));
         int i = mc.getWindow().getScaledWidth();
         int i2 = mc.getWindow().getScaledHeight();
         byte b = 0;
         float f = renderTickCounter.getTickProgress(false);
         int i3 = 0;

         for (Entity entity3 : mc.world.getEntities()) {
            if (entity3 instanceof LivingEntity living
               && living.isAlive()
               && (
                  entity3 instanceof PlayerEntity
                     ? this.shouldShow(entity3 == mc.player, camera2.isThirdPerson())
                     : (entity3 instanceof Monster ? this.mobs.getValue() : entity3 instanceof AnimalEntity && this.animals.getValue())
               )) {
               double d = mc.player.distanceTo(entity3);
               if (!(d > this.range.getValue())) {
                  Vec3d vec3 = entity3.getLerpedPos(f);
                  Vec3d vec4 = entity3.getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, entity3.getLerpedYaw(f));
                  double d2 = Math.max((double)entity3.getHeight(), vec4 == null ? 0.0 : vec4.y);
                  ScreenProjection.Point point = ScreenProjection.projectPoint(
                     vec3.add(vec4 == null ? 0.0 : vec4.x, d2 + this.height.getValue(), vec4 == null ? 0.0 : vec4.z),
                     vec,
                     matrix,
                     vec2,
                     i,
                     i2,
                     b != 0
                  );
                  if (point != null) {
                     if (++i3 > 128) {
                        break;
                     }

                     ArrayList list = new ArrayList();
                     if (this.health.getValue()) {
                        list.add((int)Math.ceil(ScoreboardHealthResolver.healthOf(living)) + " HP");
                     }

                     if (this.distance.getValue()) {
                        list.add((int)d + "m");
                     }

                     if (this.ping.getValue() && entity3 instanceof PlayerEntity player2 && mc.getNetworkHandler() != null) {
                        PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(player2.getUuid());
                        if (playerListEntry != null) {
                           list.add(playerListEntry.getLatency() + "ms");
                        }
                     }

                     String text3 = String.join(" · ", list);
                     context.getMatrices().pushMatrix();

                     try {
                        context.getMatrices().translate(point.x(), point.y()).scale(point.scale());
                        Text text4 = TextDrawing.styledFont(
                           TextDrawing.truncateFont(DisplayAppearance.displayNameOr(entity3.getUuid(), entity3.getName().getString()), 160, TextDrawing.Font.MEDIUM),
                           TextDrawing.Font.MEDIUM
                        );
                        Text text2 = TextDrawing.styledFont(TextDrawing.truncate(text3.trim(), 180), TextDrawing.Font.REGULAR);
                        int i4 = this.z.getValue() ? ColorMath.withAlpha(GuiTheme.intValue4, this.opacity.getValue()) : 0;
                        int i5 = text3.isEmpty() ? -16 : -30;
                        this.drawTag(context, text4, i5, GuiTheme.intValue6, i4);
                        if (!text3.isEmpty()) {
                           this.drawTag(context, text2, -16, -3090461, i4);
                        }

                        if (this.items.getValue()) {
                           ArrayList list2 = new ArrayList(6);

                           for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{
                              EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND
                           }) {
                              ItemStack stack = living.getEquippedStack(equipmentSlot);
                              if (!stack.isEmpty()) {
                                 list2.add(stack);
                              }
                           }

                           int i6 = i5 - 20;

                           for (int i7 = 0; i7 < list2.size(); i7++) {
                              context.drawItem(
                                 living, (ItemStack)list2.get(i7), Math.round((i7 - (list2.size() - 1) / 2.0F) * 18.0F) - 8, i6, entity3.getId()
                              );
                           }
                        }

                        this.integerSet.add(entity3.getId());
                     } catch (RuntimeException e) {
                        ClientLog.errorOnce("Render", "Nametag submission failed", e);
                     } finally {
                        context.getMatrices().popMatrix();
                     }
                  }
               }
            }
         }

         DebugProfiler.addSample("Nametags", l);
      }
   }

   private void drawTag(DrawContext context2, Text text5, int i8, int i9, int i10) {
      int i11 = mc.textRenderer.getWidth(text5);
      int i12 = -i11 / 2;
      if (i10 != 0) {
         context2.fill(i12 - 1, i8 - 1, i12 + i11 + 1, i8 + 9, i10);
      }

      context2.createNewRootLayer();
      context2.drawText(mc.textRenderer, text5, i12, i8, i9, true);
   }
}
