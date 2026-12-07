package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.CosmeticSubmissionHandler;
import com.larpclient.EntityHaloEffect;
import com.larpclient.EntityMaterialRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.SelfCometsRenderer;
import com.larpclient.SharedRenderEffects;
import java.util.List;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public final class SelfVisuals extends Module {
   private static SelfVisuals selfVisuals;
   public final ModeSetting z = this.addSetting(
      new ModeSetting(
         "Style",
         "Player material",
         "Rainbow Outline",
         "Rainbow Outline",
         "Hologram",
         "Comets",
         "Outline",
         "Liquid Glass",
         "Solid",
         "Glow",
         "Metallic",
         "Camo",
         "Marble",
         "Glitter",
         "Ghost"
      )
   );
   public final NumberSetting rainbowSpeed = this.addSetting(new NumberSetting("Rainbow Speed", "Cycles per second", 0.18, 0.0, 2.0, 0.01));
   public final ModeSetting direction = this.addSetting(new ModeSetting("Direction", "Gradient flow", "Downward", "Downward", "Upward", "Horizontal", "Static"));
   public final NumberSetting gradientScale = this.addSetting(new NumberSetting("Gradient Scale", "Rainbow cycles per block", 0.5, 0.1, 2.0, 0.05));
   public final NumberSetting saturation = this.addSetting(new NumberSetting("Saturation", "Rainbow saturation", 0.62, 0.0, 1.0, 0.02));
   public final NumberSetting brightness = this.addSetting(new NumberSetting("Brightness", "Rainbow brightness", 0.95, 0.1, 1.0, 0.025));
   public final NumberSetting modelOpacity = this.addSetting(new NumberSetting("Model Opacity", "Body opacity", 1.0, 0.05, 1.0, 0.05));
   public final BooleanSetting outline = this.addSetting(new BooleanSetting("Outline", "Screen-space silhouette outline", true));
   public final ColorSetting outlineColor = this.addSetting(new ColorSetting("Outline Color", "Silhouette border", -1));
   public final NumberSetting outlineThickness = this.addSetting(new NumberSetting("Outline Thickness", "Screen pixels", 1.5, 0.5, 5.0, 0.5));
   public final NumberSetting outlineOpacity = this.addSetting(new NumberSetting("Outline Opacity", "Border opacity", 0.7, 0.0, 1.0, 0.05));
   public final BooleanSetting outlineBloom = this.addSetting(new BooleanSetting("Outline Bloom", "Soft halo outside border", false));
   public final BooleanSetting modelBloom = this.addSetting(new BooleanSetting("Model Bloom", "Explicit body glow", false));
   public final BooleanSetting affectCape = this.addSetting(new BooleanSetting("Affect Cape", "Apply Rainbow Outline to your Minecraft cape", false));
   public final NumberSetting cometSize = this.addSetting(new NumberSetting("Comet Size", "Core radius in blocks", 0.055, 0.025, 0.12, 0.005));
   public final NumberSetting orbitSpeed = this.addSetting(new NumberSetting("Orbit Speed", "Orbits per second", 0.32, 0.05, 1.2, 0.01));
   public final NumberSetting orbitRadius = this.addSetting(new NumberSetting("Orbit Radius", "Blocks; kept outside the current body", 0.52, 0.3, 1.0, 0.01));
   public final NumberSetting trailLength = this.addSetting(new NumberSetting("Trail Length", "Seconds of previous orbit positions", 0.24, 0.08, 0.6, 0.01));
   public final NumberSetting glowIntensity = this.addSetting(new NumberSetting("Glow Intensity", "Halo and trail brightness", 1.0, 0.2, 2.0, 0.05));
   public final BooleanSetting cometBloom = this.addSetting(new BooleanSetting("Comet Bloom", "Submit comets to the shared bloom pass", true));
   public final BooleanSetting themeColors = this.addSetting(new BooleanSetting("Theme Colors", "Use current theme accents for comets", true));
   public final ColorSetting cometColor = this.addSetting(new ColorSetting("Comet Color", "Core and trail head", GuiTheme.intValue));
   public final ColorSetting tailColor = this.addSetting(new ColorSetting("Tail Color", "Faded trail end", GuiTheme.intValue2));
   public final NumberSetting glassOpacity = this.addSetting(new NumberSetting("Glass Opacity", "Liquid surface opacity", 0.62, 0.1, 1.0, 0.02));
   public final NumberSetting refractionStrength = this.addSetting(
      new NumberSetting("Refraction Strength", "Screen displacement in pixels", 3.5, 0.0, 12.0, 0.25)
   );
   public final NumberSetting surfaceFlow = this.addSetting(new NumberSetting("Surface Flow", "Fluid surface motion speed", 0.65, 0.0, 2.0, 0.05));
   public final NumberSetting gloss = this.addSetting(new NumberSetting("Gloss", "Broad soft reflections to tight highlights", 0.78, 0.0, 1.0, 0.02));
   public final NumberSetting edgeHighlight = this.addSetting(new NumberSetting("Edge Highlight", "Viewing-angle surface highlights", 0.8, 0.0, 1.0, 0.02));
   public final NumberSetting iridescence = this.addSetting(new NumberSetting("Iridescence", "Mild viewing-angle interference", 0.18, 0.0, 1.0, 0.02));
   public final BooleanSetting enhancedRefraction = this.addSetting(
      new BooleanSetting("Enhanced Refraction", "Local scene refraction where effects quality permits", true)
   );
   public final BooleanSetting themePalette = this.addSetting(new BooleanSetting("Theme Palette", "Use current theme accents for chams colors", false));
   public final ColorSetting primaryColor = this.addSetting(new ColorSetting("Primary Color", "Main chams color", -15814));
   public final ColorSetting secondaryColor = this.addSetting(new ColorSetting("Secondary Color", "Pattern, vein and shadow color", -14018044));
   public final NumberSetting shading = this.addSetting(new NumberSetting("Shading", "Flat color to fully lit faces", 0.6, 0.0, 1.0, 0.05));
   public final NumberSetting patternScale = this.addSetting(new NumberSetting("Pattern Scale", "Pattern cells per skin area", 1.0, 0.25, 4.0, 0.05));
   public final NumberSetting patternSpeed = this.addSetting(
      new NumberSetting("Pattern Speed", "Pattern drift and twinkle cycles per second", 0.25, 0.0, 2.0, 0.05)
   );
   private static final List<String> y = List.of("Solid", "Glow", "Metallic", "Camo", "Marble", "Glitter", "Ghost");
   public final BooleanSetting affectArmor = this.addSetting(new BooleanSetting("Affect Armor", "Apply material to armor", false));
   public final BooleanSetting affectHeldItems = this.addSetting(new BooleanSetting("Affect Held Items", "Apply material to equipped items", false));
   public final BooleanSetting firstPersonArms = this.addSetting(
      new BooleanSetting("First Person Arms", "Apply material to arms independently of held items", false)
   );
   public final BooleanSetting thirdPerson = this.addSetting(new BooleanSetting("Third Person", "Style the local player in third person", true));

   public boolean isZ() {
      return this.z.is("Liquid Glass");
   }

   public boolean isGlassMaterial() {
      return y.contains(this.z.getValue());
   }

   private boolean isTextured() {
      return this.z.is("Camo") || this.z.is("Marble") || this.z.is("Glitter");
   }

   public int primaryColor() {
      return this.themePalette.getValue() ? GuiTheme.intValue : this.primaryColor.getValue();
   }

   public int secondaryColor() {
      return this.themePalette.getValue() ? GuiTheme.intValue2 : this.secondaryColor.getValue();
   }

   public CosmeticSubmissionHandler.Material getMaterial() {
      if (this.isEnabled()) {
         String text = this.z.getValue();

         return switch (text) {
            case "Rainbow Outline" -> CosmeticSubmissionHandler.Material.RAINBOW;
            case "Hologram" -> CosmeticSubmissionHandler.Material.HOLOGRAM;
            case "Liquid Glass" -> CosmeticSubmissionHandler.Material.GLASS;
            case "Solid" -> CosmeticSubmissionHandler.Material.CHAMS_SOLID;
            case "Glow" -> CosmeticSubmissionHandler.Material.CHAMS_GLOW;
            case "Metallic" -> CosmeticSubmissionHandler.Material.CHAMS_METALLIC;
            case "Camo" -> CosmeticSubmissionHandler.Material.CHAMS_CAMO;
            case "Marble" -> CosmeticSubmissionHandler.Material.CHAMS_MARBLE;
            case "Glitter" -> CosmeticSubmissionHandler.Material.CHAMS_GLITTER;
            case "Ghost" -> CosmeticSubmissionHandler.Material.CHAMS_GHOST;
            default -> null;
         };
      } else {
         return null;
      }
   }

   public double opacity() {
      return this.isZ() ? this.glassOpacity.getValue() : this.modelOpacity.getValue();
   }

   public boolean isMaterial() {
      return !this.z.is("Comets") && !this.z.is("Outline");
   }

   public boolean hasOutline() {
      return this.isMaterial() || this.z.is("Outline");
   }

   public boolean isRainbowOutline() {
      return this.isEnabled() ? this.z.is("Rainbow Outline") && this.affectCape.getValue() : false;
   }

   public SelfVisuals() {
      super("SelfVisuals", "Style your player with colors and comets", Category.VISUALS, -1);
      selfVisuals = this;

      for (Setting setting : new Setting[]{this.rainbowSpeed, this.direction, this.gradientScale, this.saturation, this.brightness}) {
         setting.visibleWhen(() -> this.z.is("Rainbow Outline"));
      }

      this.rainbowSpeed.visibleWhen(() -> this.z.is("Rainbow Outline") && !this.direction.is("Static"));

      for (Setting setting2 : new Setting[]{this.outlineColor, this.outlineThickness, this.outlineOpacity, this.outlineBloom}) {
         setting2.visibleWhen(() -> this.hasOutline() && this.outline.getValue());
      }

      this.affectCape.visibleWhen(() -> this.z.is("Rainbow Outline"));
      this.themePalette.visibleWhen(this::isGlassMaterial);
      this.primaryColor.visibleWhen(() -> this.isGlassMaterial() && !this.themePalette.getValue());
      this.secondaryColor.visibleWhen(() -> (this.isTextured() || this.z.is("Metallic")) && !this.themePalette.getValue());
      this.shading.visibleWhen(() -> this.isGlassMaterial() && !this.z.is("Glow") && !this.z.is("Ghost"));
      this.patternScale.visibleWhen(this::isTextured);
      this.patternSpeed.visibleWhen(this::isTextured);

      for (Setting setting3 : new Setting[]{this.modelOpacity, this.outline, this.modelBloom, this.affectArmor, this.affectHeldItems, this.firstPersonArms}) {
         setting3.visibleWhen(this::isMaterial);
      }

      this.modelOpacity.visibleWhen(() -> this.isMaterial() && !this.isZ());
      this.affectHeldItems.visibleWhen(() -> this.isMaterial() && !this.isZ());

      for (Setting setting4 : new Setting[]{this.glassOpacity, this.surfaceFlow, this.gloss, this.edgeHighlight, this.iridescence, this.enhancedRefraction}) {
         setting4.visibleWhen(this::isZ);
      }

      this.refractionStrength.visibleWhen(() -> this.isZ() && this.enhancedRefraction.getValue());
      this.outline.visibleWhen(this::hasOutline);

      for (Setting setting5 : new Setting[]{
         this.cometSize, this.orbitSpeed, this.orbitRadius, this.trailLength, this.glowIntensity, this.cometBloom, this.themeColors
      }) {
         setting5.visibleWhen(() -> this.z.is("Comets"));
      }

      this.cometColor.visibleWhen(() -> this.z.is("Comets") && !this.themeColors.getValue());
      this.tailColor.visibleWhen(() -> this.z.is("Comets") && !this.themeColors.getValue());
      this.z.onChanged(arg -> {
         SelfCometsRenderer.clear();
         ClientLog.info("SelfVisuals", "Style: {}", arg);
      });
   }

   public List<Setting<?>> materialSettings() {
      return List.of(this.z, this.thirdPerson, this.outline, this.affectArmor, this.affectHeldItems, this.firstPersonArms, this.affectCape);
   }

   public List<Setting<?>> colorSettings() {
      return List.of(
         this.gradientScale,
         this.saturation,
         this.brightness,
         this.themePalette,
         this.primaryColor,
         this.secondaryColor,
         this.shading,
         this.patternScale,
         this.modelOpacity,
         this.outlineColor,
         this.outlineThickness,
         this.outlineOpacity,
         this.outlineBloom,
         this.modelBloom,
         this.cometSize,
         this.glowIntensity,
         this.cometBloom,
         this.themeColors,
         this.cometColor,
         this.tailColor,
         this.glassOpacity,
         this.gloss,
         this.edgeHighlight,
         this.iridescence
      );
   }

   public List<Setting<?>> effectSettings() {
      return List.of(this.direction, this.rainbowSpeed, this.patternSpeed, this.orbitSpeed, this.orbitRadius, this.trailLength, this.surfaceFlow);
   }

   public List<Setting<?>> getEnhancedRefraction() {
      return List.of(this.enhancedRefraction, this.refractionStrength);
   }

   public static SelfVisuals getSelfVisuals() {
      return selfVisuals;
   }

   public boolean isActive() {
      return this.isEnabled()
         ? SharedRenderEffects.isEnabled()
            && SharedRenderEffects.needsInit("SelfVisuals")
            && this.isOperational()
            && (!this.isZ() || PlayerModel.getPlayerModel() == null || !PlayerModel.getPlayerModel().isReady())
            && this.thirdPerson.getValue()
            && this.isInGame()
            && !mc.options.getPerspective().isFirstPerson()
         : false;
   }

   public static boolean isStyled(LivingEntityRenderState livingEntityRenderState) {
      if (selfVisuals != null && selfVisuals.isEnabled()) {
         SelfVisuals selfVisuals2 = selfVisuals;
         return selfVisuals2 != null
            && selfVisuals2.isActive()
            && selfVisuals2.isMaterial()
            && SharedRenderEffects.isHidden(livingEntityRenderState)
            && (!selfVisuals2.isZ() || EntityMaterialRenderer.ensureInitialized())
            && livingEntityRenderState instanceof PlayerEntityRenderState playerEntityRenderState
            && playerEntityRenderState.id == getMc().player.getId();
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      SelfCometsRenderer.clear();
      ClientLog.info(
         "SelfVisuals", "Style: {}; third-person: {}; first-person arms: {}", this.z.getValue(), this.thirdPerson.getValue(), this.firstPersonArms.getValue()
      );
   }

   @Override
   public void onDisable() {
      SelfCometsRenderer.clear();
      CosmeticSubmissionHandler.clearCache();
      EntityHaloEffect.close();
   }
}
