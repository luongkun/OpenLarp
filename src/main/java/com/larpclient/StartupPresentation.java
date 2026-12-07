package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.texture.MipmapStrategy;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.slf4j.LoggerFactory;

public final class StartupPresentation extends ReloadableTexture {
   public static final Identifier IDENTIFIER = Identifier.of("larp-client", "textures/gui/startup-brand.png");
   public static final Identifier IDENTIFIER2 = Identifier.of("larp-client", "startup/typography");
   private final String text;

   public static StartupPresentation.Motion load(Path path) {
      byte b = 1;
      if (!Files.exists(path)) {
         return new StartupPresentation.Motion(b != 0);
      } else {
         try {
            if (Files.isSymbolicLink(path) || Files.size(path) > 131072L) {
               throw new IOException("Unsafe startup appearance preferences");
            }

            JsonObject json = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            JsonElement json2 = json.get("motion");
            if (json2 != null && json2.isJsonPrimitive() && json2.getAsJsonPrimitive().isBoolean()) {
               b = (byte)(json2.getAsBoolean() ? 1 : 0);
            }
         } catch (RuntimeException | IOException e) {
            LoggerFactory.getLogger("Larp/Startup").warn("Startup motion preferences unavailable; using default motion", e);
         }

         return new StartupPresentation.Motion(b != 0);
      }
   }

   public StartupPresentation() {
      this(IDENTIFIER, "textures/gui/logo.png");
   }

   public StartupPresentation(Identifier id, String text2) {
      super(id);
      this.text = "/assets/larp-client/" + text2;
   }

   @Override
   public TextureContents loadContents(ResourceManager resourceManager) throws IOException {
      TextureContents textureContents;
      try (InputStream inputStream = StartupPresentation.class.getResourceAsStream(this.text)) {
         if (inputStream == null) {
            throw new IOException("Missing startup asset: " + this.text);
         }

         textureContents = new TextureContents(NativeImage.read(inputStream), new TextureResourceMetadata(true, true, MipmapStrategy.MEAN, 0.0F));
      }

      return textureContents;
   }

   public record Motion(boolean motion) {
   }
}
