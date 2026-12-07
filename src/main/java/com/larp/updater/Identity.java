package com.larp.updater;

import java.io.IOException;
import java.util.Set;

public record Identity(String product, String edition, String minecraft, String loader, String channel, String flavor, String version, String buildId) {
   public Identity(String product, String edition, String minecraft, String loader, String channel, String flavor, String version, String buildId) {
      for (String text : new String[]{product, edition, minecraft, loader, channel, flavor, buildId}) {
         if (text == null || !StrictJson.IDENTIFIER.matcher(text).matches()) {
            throw new IllegalArgumentException("Invalid build identity");
         }
      }

      if (!product.equals("larpclient")
         || !Set.of("full", "legit").contains(edition)
         || !loader.equals("fabric")
         || !Set.of("stable", "beta", "experimental").contains(channel)
         || !Set.of("plain", "protected").contains(flavor)) {
         throw new IllegalArgumentException("Unsupported build identity");
      } else if (version != null && !version.isBlank() && version.length() <= 128 && !version.chars().anyMatch(arg -> arg < 33 || arg > 126)) {
         this.product = product;
         this.edition = edition;
         this.minecraft = minecraft;
         this.loader = loader;
         this.channel = channel;
         this.flavor = flavor;
         this.version = version;
         this.buildId = buildId;
      } else {
         throw new IllegalArgumentException("Invalid build version");
      }
   }

   public boolean sameStream(Identity identity2) {
      return identity2 != null
         && this.product.equals(identity2.product)
         && this.edition.equals(identity2.edition)
         && this.minecraft.equals(identity2.minecraft)
         && this.loader.equals(identity2.loader)
         && this.channel.equals(identity2.channel)
         && this.flavor.equals(identity2.flavor);
   }

   static Identity checked(String text2, String text3, String text4, String text5, String text6, String text7, String text8, String text9) throws IOException {
      try {
         return new Identity(text2, text3, text4, text5, text6, text7, text8, text9);
      } catch (IllegalArgumentException e) {
         throw new IOException("Invalid artifact identity", e);
      }
   }
}
