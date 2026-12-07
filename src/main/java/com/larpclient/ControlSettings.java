package com.larpclient;

import com.larpclient.module.AmbientParticles;
import com.larpclient.module.Animations;
import com.larpclient.module.AstralWeaponTrails;
import com.larpclient.module.Aura;
import com.larpclient.module.AutoAnchor;
import com.larpclient.module.AutoArmor;
import com.larpclient.module.AutoCart;
import com.larpclient.module.AutoClicker;
import com.larpclient.module.AutoCrystal;
import com.larpclient.module.AutoPearlCatch;
import com.larpclient.module.AutoSell;
import com.larpclient.module.AutoTrap;
import com.larpclient.module.BaseFinder;
import com.larpclient.module.BlockOverlay;
import com.larpclient.module.CelestialWeather;
import com.larpclient.module.Chams;
import com.larpclient.module.ChinaHat;
import com.larpclient.module.ChunkFinderModule;
import com.larpclient.module.CustomCrosshair;
import com.larpclient.module.CustomSky;
import com.larpclient.module.DamageMarkers;
import com.larpclient.module.ESP;
import com.larpclient.module.EchoHand;
import com.larpclient.module.FakeSpawner;
import com.larpclient.module.FlameHands;
import com.larpclient.module.GUIAnimation;
import com.larpclient.module.HUD;
import com.larpclient.module.Halloween;
import com.larpclient.module.HandChams;
import com.larpclient.module.HeadlessKorblox;
import com.larpclient.module.HitFX;
import com.larpclient.module.HitSounds;
import com.larpclient.module.HolesESP;
import com.larpclient.module.HomeMacro;
import com.larpclient.module.ItemESP;
import com.larpclient.module.JumpFX;
import com.larpclient.module.KillFX;
import com.larpclient.module.LightDebug;
import com.larpclient.module.Module;
import com.larpclient.module.MotionBlur;
import com.larpclient.module.MotionScanner;
import com.larpclient.module.Nametags;
import com.larpclient.module.PearlParticles;
import com.larpclient.module.Performance;
import com.larpclient.module.PlayerModel;
import com.larpclient.module.PlayerTrail;
import com.larpclient.module.Removals;
import com.larpclient.module.RodSwap;
import com.larpclient.module.Scaffold;
import com.larpclient.module.SelfVisuals;
import com.larpclient.module.Setting;
import com.larpclient.module.SkyShader;
import com.larpclient.module.StorageESP;
import com.larpclient.module.SwordModels;
import com.larpclient.module.TargetAura;
import com.larpclient.module.Tracers;
import com.larpclient.module.ViewModel;
import com.larpclient.module.Wings;
import com.larpclient.module.WorldColor;
import com.larpclient.module.XRay;
import com.larpclient.module.Zoom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class ControlSettings {
   public static List<ControlSettings.Advanced> sectionsFor(Module module2) {
      if (module2 instanceof SkySelector skySelector) {
         ArrayList list2 = new ArrayList();
         list2.add(new ControlSettings.Advanced("Sky", List.of(skySelector.getStyle())));
         if (skySelector.getModule() instanceof CustomSky customSky2) {
            list2.addAll(skySections(customSky2));
         } else if (skySelector.getModule() instanceof SkyShader skyShader2) {
            list2.addAll(shaderSections(skyShader2));
         }

         list2.add(ControlSettings.Advanced.advanced("Existing keybinds", skySelector.keybinds()));
         return List.copyOf(list2);
      } else {
         ArrayList list = new ArrayList();
         Set set = Collections.newSetFromMap(new IdentityHashMap());
         if (module2.keybindMode() != null) {
            set.add(module2.keybindMode());
         }

         if (module2 instanceof AutoClicker autoClicker) {
            list.add(new ControlSettings.Advanced("Click controls", autoClicker.generalSettings()));
            list.add(new ControlSettings.Advanced("Timing", autoClicker.timingSettings()));
            list.add(new ControlSettings.Advanced("Targets and mining", autoClicker.getOnlyEntities()));
         }

         if (module2 instanceof RodSwap rodSwap) {
            list.add(new ControlSettings.Advanced("Rod controls", rodSwap.generalSettings()));
            list.add(new ControlSettings.Advanced("Range and timing", rodSwap.timingSettings()));
         }

         if (module2 instanceof Halloween halloween) {
            list.add(new ControlSettings.Advanced("After Dark", halloween.getIntensity()));
            list.add(ControlSettings.Advanced.advanced("Customize Effects", halloween.effectSettings()));
         }

         if (module2 instanceof Zoom zoom) {
            list.add(new ControlSettings.Advanced("Zoom controls", zoom.smoothSettings()));
            list.add(new ControlSettings.Advanced("View", zoom.controlSettings()));
         }

         if (module2 instanceof Removals removals) {
            list.add(new ControlSettings.Advanced("Effects", removals.overlaySettings(), true));
            list.add(new ControlSettings.Advanced("Sounds", removals.soundSettings(), true));
         }

         if (module2 instanceof AutoCrystal autoCrystal) {
            list.add(new ControlSettings.Advanced("Actions", autoCrystal.placeSettings()));
            list.add(new ControlSettings.Advanced("Obsidian bases", autoCrystal.breakSettings()));
            list.add(new ControlSettings.Advanced("Targets", autoCrystal.targetSettings()));
            list.add(new ControlSettings.Advanced("Aim", autoCrystal.rotationSettings()));
            list.add(new ControlSettings.Advanced("Damage and pauses", autoCrystal.damageSettings()));
         }

         if (module2 instanceof AutoAnchor autoAnchor) {
            list.add(new ControlSettings.Advanced("Actions", autoAnchor.placementSettings()));
            list.add(new ControlSettings.Advanced("Targets", autoAnchor.targetSettings()));
            list.add(new ControlSettings.Advanced("Aim", autoAnchor.getRotation()));
            list.add(new ControlSettings.Advanced("Damage and pauses", autoAnchor.damageSettings()));
         }

         if (module2 instanceof AutoCart autoCart) {
            list.add(new ControlSettings.Advanced("Aim", autoCart.getRotation()));
            list.add(new ControlSettings.Advanced("Shot", autoCart.getCharge()));
            list.add(new ControlSettings.Advanced("Targets", autoCart.targetSettings()));
            list.add(new ControlSettings.Advanced("Damage", autoCart.getY()));
         }

         if (module2 instanceof AutoPearlCatch autoPearlCatch) {
            list.add(new ControlSettings.Advanced("Catch", autoPearlCatch.generalSettings()));
            list.add(new ControlSettings.Advanced("Aim", autoPearlCatch.getTurnSpeed()));
         }

         if (module2 instanceof Performance performance) {
            list.add(new ControlSettings.Advanced("Render quality", performance.qualitySettings()));
            list.add(new ControlSettings.Advanced("Chunks and frame rate", performance.chunkSettings()));
         }

         if (module2 instanceof AutoArmor autoArmor) {
            list.add(new ControlSettings.Advanced("Armor materials", autoArmor.materialSettings()));
         }

         if (module2 instanceof Aura aura) {
            list.add(new ControlSettings.Advanced("Rotation", aura.visualSettings()));
            list.add(new ControlSettings.Advanced("Attack", aura.renderSettings()));
            list.add(new ControlSettings.Advanced("Targets", aura.targetSettings(), true));
            list.add(new ControlSettings.Advanced("Selection", aura.selectionSettings()));
            list.add(new ControlSettings.Advanced("Utils", aura.rotationSettings(), true));
            list.add(new ControlSettings.Advanced("No Attack When", aura.extraSettings(), true));
            list.add(new ControlSettings.Advanced("Indicators", aura.timingSettings()));
         }

         if (module2 instanceof HitSounds hitSounds) {
            list.add(new ControlSettings.Advanced("Custom sound", hitSounds.soundSettings()));
            list.add(new ControlSettings.Advanced("Behavior", hitSounds.filterSettings()));
         }

         if (module2 instanceof HitFX hitFX) {
            list.add(new ControlSettings.Advanced("Impact style", hitFX.particleSettings()));
            list.add(new ControlSettings.Advanced("Hit rings", hitFX.ringSettings()));
            list.add(new ControlSettings.Advanced("Colors", hitFX.styleSettings()));
            list.add(ControlSettings.Advanced.advanced("Advanced", hitFX.colorSettings()));
         }

         if (module2 instanceof KillFX killFX) {
            list.add(new ControlSettings.Advanced("Finisher", killFX.colorSettings()));
            list.add(new ControlSettings.Advanced("Feedback", killFX.effectSettings()));
            list.add(ControlSettings.Advanced.advanced("Distance", killFX.getRenderDistance()));
         }

         if (module2 instanceof CustomSky customSky) {
            list.add(new ControlSettings.Advanced("Sky", List.of(customSky.getSkyStyle())));
            list.addAll(skySections(customSky));
         }

         if (module2 instanceof SkyShader skyShader) {
            list.add(new ControlSettings.Advanced("Sky", List.of(skyShader.getMode())));
            list.addAll(shaderSections(skyShader));
         }

         if (module2 instanceof WorldColor worldColor) {
            list.add(new ControlSettings.Advanced("World ambience", List.of(worldColor.ambientStrength, worldColor.ambientColor)));
            list.add(new ControlSettings.Advanced("Color grading", List.of(worldColor.saturation, worldColor.exposure, worldColor.tint)));
            list.add(
               ControlSettings.Advanced.advanced("Fine grading", List.of(worldColor.contrast, worldColor.gamma, worldColor.shadowTint, worldColor.highlightTint, worldColor.vignette))
            );
         }

         if (module2 instanceof MotionBlur motionBlur) {
            list.add(new ControlSettings.Advanced("Motion blur", List.of(motionBlur.mode, motionBlur.strength)));
            list.add(ControlSettings.Advanced.advanced("Streaks", List.of(motionBlur.quality, motionBlur.maxLength)));
         }

         if (module2 instanceof AmbientParticles ambientParticles) {
            list.add(new ControlSettings.Advanced("World particles", List.of(ambientParticles.style, ambientParticles.radius, ambientParticles.x, ambientParticles.size, ambientParticles.density, ambientParticles.lifetime)));
            list.add(new ControlSettings.Advanced("Floating motion", List.of(ambientParticles.speed, ambientParticles.verticalTravel, ambientParticles.sidewaysTravel, ambientParticles.z)));
            list.add(new ControlSettings.Advanced("Flying comets", List.of(ambientParticles.cometCount, ambientParticles.trailLength, ambientParticles.trailWidth)));
            list.add(new ControlSettings.Advanced("Appearance", List.of(ambientParticles.themeColors, ambientParticles.color, ambientParticles.tailColor, ambientParticles.opacity, ambientParticles.bloom)));
            list.add(ControlSettings.Advanced.advanced("Particle limit", List.of(ambientParticles.maximumParticles)));
         }

         if (module2 instanceof Wings wings) {
            list.add(new ControlSettings.Advanced("Wearers", wings.targetSettings(), true));
            list.add(new ControlSettings.Advanced("Appearance", wings.appearanceSettings()));
         }

         if (module2 instanceof HeadlessKorblox headlessKorblox) {
            list.add(new ControlSettings.Advanced("Wearers", List.of(headlessKorblox.self, headlessKorblox.otherPlayers), true));
            list.add(new ControlSettings.Advanced("Headless head", List.of(headlessKorblox.headless, headlessKorblox.hideHelmets)));
            list.add(new ControlSettings.Advanced("Korblox leg", List.of(headlessKorblox.korblox, headlessKorblox.leg, headlessKorblox.length, headlessKorblox.thickness)));
            list.add(new ControlSettings.Advanced("Spike colors", List.of(headlessKorblox.hipColor, headlessKorblox.tipColor, headlessKorblox.tipGlow)));
         }

         if (module2 instanceof ChinaHat chinaHat) {
            list.add(new ControlSettings.Advanced("Wearers", chinaHat.visibilitySettings(), true));
            list.add(new ControlSettings.Advanced("Appearance", chinaHat.hatSettings()));
            list.add(ControlSettings.Advanced.advanced("Shape", chinaHat.colorSettings()));
         }

         if (module2 instanceof PlayerTrail playerTrail) {
            list.add(new ControlSettings.Advanced("Trail", playerTrail.ghostSettings()));
            list.add(new ControlSettings.Advanced("Appearance", playerTrail.appearanceSettings()));
            list.add(new ControlSettings.Advanced("Motion", playerTrail.styleSettings()));
            list.add(ControlSettings.Advanced.advanced("History and limits", playerTrail.getMaximumGhosts()));
         }

         if (module2 instanceof AstralWeaponTrails astralWeaponTrails) {
            list.add(new ControlSettings.Advanced("Effect", astralWeaponTrails.styleSettings()));
            list.add(new ControlSettings.Advanced("Appearance", astralWeaponTrails.colorSettings()));
            list.add(ControlSettings.Advanced.advanced("Advanced", astralWeaponTrails.motionSettings()));
         }

         if (module2 instanceof CelestialWeather celestialWeather) {
            list.add(new ControlSettings.Advanced("Effect", celestialWeather.styleSettings()));
            list.add(new ControlSettings.Advanced("Appearance", celestialWeather.colorSettings()));
            list.add(ControlSettings.Advanced.advanced("Advanced", celestialWeather.motionSettings()));
         }

         if (module2 instanceof SelfVisuals selfVisuals) {
            list.add(new ControlSettings.Advanced("Body effect", selfVisuals.materialSettings()));
            list.add(new ControlSettings.Advanced("Appearance", selfVisuals.colorSettings()));
            list.add(new ControlSettings.Advanced("Motion", selfVisuals.effectSettings()));
            list.add(ControlSettings.Advanced.advanced("Refraction", selfVisuals.getEnhancedRefraction()));
         }

         if (module2 instanceof JumpFX jumpFX) {
            list.add(new ControlSettings.Advanced("Jump effect", jumpFX.generalSettings()));
            list.add(new ControlSettings.Advanced("Shape and timing", jumpFX.particleSettings()));
            list.add(new ControlSettings.Advanced("Appearance", jumpFX.colorSettings()));
         }

         if (module2 instanceof TargetAura targetAura) {
            list.add(new ControlSettings.Advanced("Target effect", targetAura.styleSettings()));
            list.add(new ControlSettings.Advanced("Colors", targetAura.colorSettings()));
         }

         if (module2 instanceof CustomCrosshair customCrosshair) {
            list.add(new ControlSettings.Advanced("Shape", customCrosshair.shapeSettings()));
            list.add(new ControlSettings.Advanced("Appearance", customCrosshair.styleSettings()));
         }

         if (module2 instanceof EchoHand echoHand) {
            list.add(new ControlSettings.Advanced("Hand effect", echoHand.modeSettings()));
            list.add(new ControlSettings.Advanced("Appearance", echoHand.colorSettings()));
            list.add(ControlSettings.Advanced.advanced("History and motion", echoHand.trailSettings()));
         }

         if (module2 instanceof FlameHands flameHands) {
            list.add(new ControlSettings.Advanced("Hand flames", flameHands.colorSettings()));
            list.add(new ControlSettings.Advanced("Colors", flameHands.paletteSettings()));
            list.add(new ControlSettings.Advanced("Motion", flameHands.motionSettings()));
         }

         if (module2 instanceof PearlParticles pearlParticles) {
            list.add(new ControlSettings.Advanced("Pearl trail", pearlParticles.particleSettings()));
            list.add(new ControlSettings.Advanced("Colors", pearlParticles.getColorAnimation()));
            list.add(ControlSettings.Advanced.advanced("Drift and fade", pearlParticles.motionSettings()));
         }

         if (module2 instanceof DamageMarkers damageMarkers) {
            list.add(new ControlSettings.Advanced("Damage sources", damageMarkers.getSelfDamage(), true));
            list.add(new ControlSettings.Advanced("Labels", damageMarkers.displaySettings()));
         }

         if (module2 instanceof PlayerModel playerModel) {
            list.add(new ControlSettings.Advanced("Character", playerModel.getScale()));
            list.add(ControlSettings.Advanced.advanced("Diagnostics", playerModel.getShowTiming()));
         }

         if (module2 instanceof GUIAnimation gUIAnimation) {
            list.add(new ControlSettings.Advanced("Interface", gUIAnimation.screenSettings(), true));
            list.add(new ControlSettings.Advanced("Camera", gUIAnimation.getCameraZoom(), true));
            list.add(new ControlSettings.Advanced("World and timing", gUIAnimation.chunkSettings()));
         }

         if (module2 instanceof Chams chams) {
            list.add(new ControlSettings.Advanced("Entities", chams.targetSettings(), true));
            list.add(new ControlSettings.Advanced("Colors", chams.outlineSettings()));
            list.add(new ControlSettings.Advanced("Outline and fill", chams.gradientOutlineSettings.outlineSettings()));
            list.add(new ControlSettings.Advanced("Glow", chams.gradientOutlineSettings.getGlowRadius()));
            list.add(new ControlSettings.Advanced("Gradient motion", chams.gradientOutlineSettings.getSpeed()));
            list.add(new ControlSettings.Advanced("Occlusion", chams.getX()));
            list.add(ControlSettings.Advanced.advanced("Distance and limits", chams.getRange()));
         }

         if (module2 instanceof HandChams handChams) {
            list.add(new ControlSettings.Advanced("Colors", handChams.gradientOutlineSettings.getZ()));
            list.add(new ControlSettings.Advanced("Outline and fill", handChams.gradientOutlineSettings.outlineSettings()));
            list.add(new ControlSettings.Advanced("Glow", handChams.gradientOutlineSettings.getGlowRadius()));
            list.add(new ControlSettings.Advanced("Gradient motion", handChams.gradientOutlineSettings.getSpeed()));
         }

         if (module2 instanceof ESP eSP) {
            list.add(new ControlSettings.Advanced("Entities", eSP.targetSettings(), true));
            list.add(new ControlSettings.Advanced("Highlight", eSP.modeSettings()));
            list.add(new ControlSettings.Advanced("Colors", eSP.colorSettings()));
            list.add(new ControlSettings.Advanced("Stroke", eSP.styleSettings()));
            list.add(new ControlSettings.Advanced("Health", eSP.healthSettings()));
            list.add(ControlSettings.Advanced.advanced("Limits and alerts", eSP.getMaxEntities()));
         }

         if (module2 instanceof ItemESP itemESP) {
            list.add(new ControlSettings.Advanced("Drops", itemESP.displaySettings()));
            list.add(new ControlSettings.Advanced("Appearance", itemESP.colorSettings()));
            list.add(ControlSettings.Advanced.advanced("Item limit", itemESP.getMaxItems()));
         }

         if (module2 instanceof Tracers tracers) {
            list.add(new ControlSettings.Advanced("Entities", tracers.targetSettings(), true));
            list.add(new ControlSettings.Advanced("Lines", tracers.colorSettings()));
            list.add(ControlSettings.Advanced.advanced("Entity limit", tracers.getMaxEntities()));
         }

         if (module2 instanceof Nametags nametags) {
            list.add(new ControlSettings.Advanced("Entities", nametags.targetSettings(), true));
            list.add(new ControlSettings.Advanced("Label content", nametags.infoSettings(), true));
            list.add(new ControlSettings.Advanced("Placement", nametags.layoutSettings()));
         }

         if (module2 instanceof XRay xRay) {
            list.add(new ControlSettings.Advanced("Ore view", xRay.generalSettings()));
            list.add(new ControlSettings.Advanced("Show", xRay.blockSettings(), true));
            list.add(new ControlSettings.Advanced("Markers", xRay.colorSettings()));
            list.add(ControlSettings.Advanced.advanced("Marker limit", xRay.getMaxOres()));
         }

         if (module2 instanceof CrystalChams crystalChams) {
            list.add(new ControlSettings.Advanced("Crystal", crystalChams.modelSettings()));
            list.add(new ControlSettings.Advanced("Appearance", crystalChams.colorSettings()));
            list.add(new ControlSettings.Advanced("Motion", crystalChams.getSpinRate()));
         }

         if (module2 instanceof Pets pets) {
            list.add(new ControlSettings.Advanced("Companion", pets.appearanceSettings()));
            list.add(new ControlSettings.Advanced("Follow", pets.behaviorSettings()));
            list.add(new ControlSettings.Advanced("Finish", pets.enabledPets()));
            list.add(new ControlSettings.Advanced("Glow", pets.allSettings()));
         }

         if (module2 instanceof CryptoPets cryptoPets) {
            list.add(new ControlSettings.Advanced("Coins", cryptoPets.coinToggles(), true));
            list.add(new ControlSettings.Advanced("Ring", cryptoPets.getCoinSettings()));
         }

         if (module2 instanceof RealisticWater realisticWater) {
            list.add(new ControlSettings.Advanced("Surface", List.of(realisticWater.intensity, realisticWater.waves, realisticWater.worldReflections, realisticWater.foam, realisticWater.caustics)));
            list.add(new ControlSettings.Advanced("Water view", List.of(realisticWater.underwater, realisticWater.volumetric)));
         }

         if (module2 instanceof WavingFoliage wavingFoliage) {
            list.add(new ControlSettings.Advanced("Foliage", List.of(wavingFoliage.leaves, wavingFoliage.trees, wavingFoliage.plants), true));
            list.add(new ControlSettings.Advanced("Wind", List.of(wavingFoliage.strength, wavingFoliage.speed, wavingFoliage.gusts)));
         }

         if (module2 instanceof WetGround wetGround) {
            list.add(new ControlSettings.Advanced("Puddles", List.of(wetGround.style, wetGround.puddles, wetGround.wetness, wetGround.shine, wetGround.worldReflections)));
            list.add(new ControlSettings.Advanced("Rain", List.of(wetGround.raindrops, wetGround.wetterInRain), true));
         }

         if (module2 instanceof SnowGround snowGround) {
            list.add(new ControlSettings.Advanced("Ground", List.of(snowGround.coverage, snowGround.depth, snowGround.sparkle, snowGround.quality)));
            list.add(new ControlSettings.Advanced("Snowfall", List.of(snowGround.snowfall, snowGround.density, snowGround.wind, snowGround.radius)));
            list.add(new ControlSettings.Advanced("Footsteps", List.of(snowGround.footsteps, snowGround.trailTime)));
         }

         if (module2 instanceof BlockOverlay blockOverlay) {
            list.add(new ControlSettings.Advanced("Appearance", blockOverlay.renderSettings()));
            list.add(new ControlSettings.Advanced("Animation", blockOverlay.getTransition()));
         }

         if (module2 instanceof ChunkFinderModule chunkFinderModule) {
            list.add(new ControlSettings.Advanced("Detection", chunkFinderModule.detectionSettings()));
            if (chunkFinderModule instanceof BaseFinder baseFinder) {
               list.add(new ControlSettings.Advanced("Diagnostics", baseFinder.getVisibilityDiagnostic()));
            }

            list.add(new ControlSettings.Advanced("Scanning", chunkFinderModule.scanSettings()));
            list.add(new ControlSettings.Advanced("Markers", chunkFinderModule.markerSettings()));
            list.add(new ControlSettings.Advanced("Alerts", chunkFinderModule.alertSettings()));
         }

         if (module2 instanceof AutoSell autoSell) {
            list.add(new ControlSettings.Advanced("Items", autoSell.timingSettings()));
            list.add(new ControlSettings.Advanced("Sell menu", autoSell.getMenuTitle()));
            list.add(new ControlSettings.Advanced("Timing", autoSell.selectionSettings()));
            list.add(new ControlSettings.Advanced("Feedback", autoSell.displaySettings()));
         }

         if (module2 instanceof MotionScanner motionScanner) {
            list.add(new ControlSettings.Advanced("Detection", motionScanner.getSensitivity()));
            list.add(new ControlSettings.Advanced("Alerts", motionScanner.scanSettings()));
            list.add(new ControlSettings.Advanced("Appearance", motionScanner.renderSettings()));
         }

         if (module2 instanceof HomeMacro homeMacro) {
            list.add(new ControlSettings.Advanced("Home replacement", homeMacro.getHomeSlot()));
         }

         if (module2 instanceof LightDebug lightDebug) {
            list.add(new ControlSettings.Advanced("Scanning", lightDebug.getMaxY()));
            list.add(new ControlSettings.Advanced("Appearance", lightDebug.getAlpha()));
         }

         if (module2 instanceof HolesESP holesESP) {
            list.add(new ControlSettings.Advanced("Passage colors", holesESP.colorSettings()));
            list.add(new ControlSettings.Advanced("Rendering", holesESP.getMarkerLimit()));
         }

         if (module2 instanceof StorageESP storageESP) {
            list.add(new ControlSettings.Advanced("Storage types", storageESP.styleSettings(), true));
            list.add(new ControlSettings.Advanced("Highlights", storageESP.targetSettings()));
            list.add(new ControlSettings.Advanced("Appearance", storageESP.colorSettings()));
            list.add(ControlSettings.Advanced.advanced("Distance and limits", storageESP.tracerSettings()));
         }

         if (module2 instanceof HUD hUD) {
            return List.of(
               new ControlSettings.Advanced("Widgets", hUD.moduleListSettings(), true), new ControlSettings.Advanced("Panels", hUD.styleSettings())
            );
         } else {
            if (module2 instanceof Animations animations) {
               list.add(new ControlSettings.Advanced("Swing", animations.swingSettings()));
               list.add(ControlSettings.Advanced.advanced("Fine tuning", animations.spinSettings()));
            }

            if (module2 instanceof ViewModel viewModel) {
               list.add(new ControlSettings.Advanced("Main hand", viewModel.settings2()));
               list.add(new ControlSettings.Advanced("Offhand", viewModel.settings()));
            }

            if (module2 instanceof SwordModels swordModels) {
               list.add(new ControlSettings.Advanced("Appearance", List.of(swordModels.model, swordModels.finish, swordModels.enchantmentGlint)));
               list.add(new ControlSettings.Advanced("Inspect", List.of(swordModels.inspectKey, swordModels.inspectSpeed, swordModels.idleMotion)));
               list.add(ControlSettings.Advanced.advanced("Hand placement", List.of(swordModels.modelScale, swordModels.handX, swordModels.handY, swordModels.handZ)));
            }

            if (module2 instanceof FakeSpawner fakeSpawner) {
               list.add(new ControlSettings.Advanced("Backing blocks", fakeSpawner.itemSettings()));
               list.add(new ControlSettings.Advanced("Appearance", fakeSpawner.previewSettings()));
               list.add(new ControlSettings.Advanced("Loot worth", fakeSpawner.priceSettings()));
            }

            if (module2 instanceof AutoTrap autoTrap) {
               list.add(new ControlSettings.Advanced("Trap", autoTrap.generalSettings()));
               list.add(ControlSettings.Advanced.advanced("Advanced", autoTrap.aimSettings()));
            }

            if (module2 instanceof Scaffold scaffold) {
               list.add(new ControlSettings.Advanced("Bridge", scaffold.generalSettings()));
               list.add(ControlSettings.Advanced.advanced("Advanced", scaffold.placementSettings()));
            }

            if (module2 instanceof PlacementPreview.Callback callback) {
               list.add(
                  !(module2 instanceof AutoTrap) && !(module2 instanceof Scaffold)
                     ? new ControlSettings.Advanced("Highlight", callback.placementHighlight().getSettings())
                     : ControlSettings.Advanced.advanced("Highlight", callback.placementHighlight().getSettings())
               );
            }

            for (ControlSettings.Advanced advanced2 : (Iterable<ControlSettings.Advanced>) (Iterable<?>) list) {
               set.addAll(advanced2.settings());
            }

            List list3 = module2.getSettings().stream().filter(arg -> !set.contains(arg)).toList();
            if (!list3.isEmpty()) {
               String text = list.isEmpty() ? "Settings" : (module2 instanceof CustomSky ? "General" : "Defaults");
               if (module2 instanceof BaseFinder || module2 instanceof StorageESP) {
                  text = "Appearance";
               }

               list.add(new ControlSettings.Advanced(text, list3));
            }

            return List.copyOf(list);
         }
      }
   }

   private static List<ControlSettings.Advanced> skySections(CustomSky customSky3) {
      return List.of(
         new ControlSettings.Advanced("Appearance", customSky3.nebulaSettings()),
         new ControlSettings.Advanced("Motion", customSky3.sunMoonSettings()),
         new ControlSettings.Advanced("Atmosphere", customSky3.atmosphereSettings()),
         ControlSettings.Advanced.advanced("Detail and placement", customSky3.motionSettings())
      );
   }

   private static List<ControlSettings.Advanced> shaderSections(SkyShader skyShader3) {
      return List.of(
         new ControlSettings.Advanced("Appearance", skyShader3.colorSettings()), new ControlSettings.Advanced("Motion and pattern", skyShader3.motionSettings())
      );
   }

   public record Advanced(String title, List<Setting<?>> settings, boolean chips, boolean collapsed) {
      public Advanced(String text2, List<Setting<?>> list4) {
         this(text2, list4, false, false);
      }

      public Advanced(String text3, List<Setting<?>> list5, boolean flag) {
         this(text3, list5, flag, false);
      }

      public static ControlSettings.Advanced advanced(String text4, List<Setting<?>> list6) {
         return new ControlSettings.Advanced(text4, list6, false, true);
      }
   }
}
