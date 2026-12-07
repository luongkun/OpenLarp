package com.larpclient.mixin.fakespawner;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class CompatibilityMixinPlugin implements IMixinConfigPlugin {
   private static final String TEXT = "com.larpclient.mixin.fakespawner.BasePreviewRendererMixin";
   private static final String TEXT2 = "com.larpclient.mixin.fakespawner.sodium.LevelSliceMixin";

   public void onLoad(String text) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String text2, String text3) {
      if ("com.larpclient.mixin.fakespawner.BasePreviewRendererMixin".equals(text3)) {
         return FabricLoader.getInstance().isModLoaded("shulkerboxtooltip");
      } else {
         return "com.larpclient.mixin.fakespawner.sodium.LevelSliceMixin".equals(text3)
            ? FabricLoader.getInstance()
               .getModContainer("sodium")
               .map(arg -> arg.getMetadata().getVersion().getFriendlyString().startsWith("0.8."))
               .orElse(false)
            : true;
      }
   }

   public void acceptTargets(Set<String> set, Set<String> set2) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String text4, ClassNode classNode, String text5, IMixinInfo iMixinInfo) {
   }

   public void postApply(String text6, ClassNode classNode2, String text7, IMixinInfo iMixinInfo2) {
   }
}
