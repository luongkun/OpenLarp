package com.larpclient.module;

import com.larpclient.ChamsOutlineEffect;
import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.CosmeticSubmissionHandler;
import com.larpclient.EffectDrawBuffers;
import com.larpclient.GradientOutlineSettings;
import com.larpclient.ThemeSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class Chams extends Module {
   private final BooleanSetting players = this.addSetting(new BooleanSetting("Players", "Apply to players", true));
   private final BooleanSetting mobs = this.addSetting(new BooleanSetting("Mobs", "Apply to mobs", false));
   private final NumberSetting red = this.addSetting(new NumberSetting("Red", "Red color component", 1.0, 0.0, 1.0, 0.05));
   private final NumberSetting green = this.addSetting(new NumberSetting("Green", "Green color component", 0.3, 0.0, 1.0, 0.05));
   private final NumberSetting blue = this.addSetting(new NumberSetting("Blue", "Blue color component", 0.3, 0.0, 1.0, 0.05));
   private final BooleanSetting themeColors = this.addSetting(new BooleanSetting("Theme Colors", "Use the live Larp accent instead of RGB", true));
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Maximum material distance", 128.0, 16.0, 512.0, 16.0));
   private final NumberSetting visibleOpacity = this.addSetting(
      new NumberSetting("Visible Opacity", "Material strength on visible surfaces", 0.3, 0.0, 1.0, 0.05)
   );
   private final NumberSetting hiddenOpacity = this.addSetting(new NumberSetting("Hidden Opacity", "Material strength behind walls", 0.55, 0.0, 1.0, 0.05));
   private final ColorSetting hiddenColor = this.addSetting(new ColorSetting("Hidden Color", "Color of occluded surfaces", -1077331));
   private final BooleanSetting x = this.addSetting(new BooleanSetting("Through Walls", "Draw the occluded material pass", true));
   private final BooleanSetting outline = this.addSetting(new BooleanSetting("Outline", "Add a vanilla silhouette outline", false));
   private final NumberSetting maxEntities = this.addSetting(new NumberSetting("Max Entities", "Nearest models drawn", 32.0, 8.0, 128.0, 8.0));
   public final GradientOutlineSettings gradientOutlineSettings = new GradientOutlineSettings(var1x -> this.addSetting(var1x));
   private final BooleanSetting renderSelf = this.addSetting(new BooleanSetting("Render Self", "Include your model in third person", false));
   private final BooleanSetting teamColors = this.addSetting(new BooleanSetting("Team Colors", "Use entity team colors instead of the gradient", false));
   private final ChamsOutlineEffect chamsOutlineEffect = new ChamsOutlineEffect("Chams");
   private static Chams chams;
   private List<ChamsOutlineEffect.StateColor> stateColors = List.of();
   private GradientOutlineSettings.Snapshot snapshot;
   private Object lock;
   private Object lock2;
   private boolean z;

   public Chams() {
      super("Chams", "Animated gradient outlines, fill and glow on entities", Category.RENDER, -1);
      chams = this;

      for (Setting setting : List.of(this.red, this.green, this.blue, this.themeColors, this.visibleOpacity, this.hiddenOpacity, this.hiddenColor, this.outline)) {
         setting.visibleWhen(() -> false);
      }

      this.gradientOutlineSettings.z.visibleWhen(() -> !this.teamColors.getValue());
      this.gradientOutlineSettings.color2.visibleWhen(() -> !this.teamColors.getValue());
   }

   public static Chams getChams() {
      return chams;
   }

   @Override
   public void onEnable() {
      ClientLog.info("Chams", "Echo gradient enabled; nearest model surfaces, stable wall visibility and native skin retained");
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.players, this.mobs, this.renderSelf);
   }

   public List<Setting<?>> outlineSettings() {
      return List.of(this.teamColors, this.gradientOutlineSettings.z, this.gradientOutlineSettings.color2);
   }

   public List<Setting<?>> getX() {
      return List.of(this.x);
   }

   public List<Setting<?>> getRange() {
      return List.of(this.range, this.maxEntities);
   }

   public boolean isPlayersEnabled() {
      return this.isEnabled() ? this.isOperational() && this.players.getValue() : false;
   }

   public boolean isMobsEnabled() {
      return this.isEnabled() ? this.isOperational() && this.mobs.getValue() : false;
   }

   public float getRed() {
      return this.red.getValue().floatValue();
   }

   public float getGreen() {
      return this.green.getValue().floatValue();
   }

   public float getBlue() {
      return this.blue.getValue().floatValue();
   }

   public int colorOverride(LivingEntity living) {
      return this.isEnabled() ? 0 : 0;
   }

   public void prepare(float f) {
      if (this.isEnabled()) {
         this.stateColors = List.of();
         this.snapshot = null;
         if (this.isRuntimeActive() && this.isInGame()) {
            this.lock = mc.world;
            this.lock2 = mc.player;
            this.z = this.x.getValue();
            this.snapshot = this.gradientOutlineSettings.snapshot(this.teamColors.getValue());
            ArrayList list = new ArrayList();
            if (this.renderSelf.getValue() && !mc.options.getPerspective().isFirstPerson() && mc.player.isAlive()) {
               list.add(new ChamsOutlineEffect.StateColor(CosmeticSubmissionHandler.renderStateOf(mc.player, f), this.teamColor(mc.player)));
            }

            for (Entity entity2 : ThemeSettings.nearby(
               mc.world.getEntities(),
               mc.player,
               this.range.getValue(),
               this.maxEntities.getValue().intValue() - list.size(),
               arg -> arg instanceof LivingEntity living2 && living2.isAlive() && arg instanceof PlayerEntity
                  ? this.players.getValue()
                  : this.mobs.getValue()
            )) {
               list.add(
                  new ChamsOutlineEffect.StateColor(
                     CosmeticSubmissionHandler.renderStateOf(entity2, f),
                     ColorMath.fade(this.teamColor(entity2), ThemeSettings.distanceFade(mc.player.distanceTo(entity2), this.range.getValue()))
                  )
               );
            }

            this.stateColors = List.copyOf(list);
         }
      }
   }

   public void render(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers, float f2) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && this.isInGame() && this.lock == mc.world && this.lock2 == mc.player && this.snapshot != null) {
            effectDrawBuffers.flush();
            this.chamsOutlineEffect.renderEntities(this.stateColors, matrices, this.snapshot, this.z);
         } else {
            this.close();
         }
      }
   }

   private int teamColor(Entity entity3) {
      return this.teamColors.getValue() ? 0xFF000000 | entity3.getTeamColorValue() : -1;
   }

   public void close() {
      this.stateColors = List.of();
      this.snapshot = null;
      this.lock = this.lock2 = null;
      this.chamsOutlineEffect.close();
      this.gradientOutlineSettings.tick();
   }

   @Override
   public void onDisable() {
      this.close();
   }

   @Override
   public void onTick() {
      if (!this.isInGame() || this.lock != null && (this.lock != mc.world || this.lock2 != mc.player)) {
         this.close();
      }
   }
}
