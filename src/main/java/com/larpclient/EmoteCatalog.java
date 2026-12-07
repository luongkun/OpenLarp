package com.larpclient;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.Identifier;

public final class EmoteCatalog {
   public static final String TEXT = "Empty";
   private static final String TEXT2 = "/assets/larp-client/emotes/";
   public static final String TEXT3 = "cash_fans";
   public static final String y = "ak47";
   public static final List<EmoteCatalog.Emote> EMOTES = List.of(
      new EmoteCatalog.Emote("Take the L", "take_the_l.json", null),
      new EmoteCatalog.Emote("Floss", "floss.json", null),
      new EmoteCatalog.Emote("Maybach Bounce", "maybach_bounce.json", null, "maybach"),
      new EmoteCatalog.Emote("Money Spread", "money_spread.json", null, "cash_fans"),
      new EmoteCatalog.Emote("AK Spray", "ak_spray.json", null, "ak47")
   );
   private static final Map<String, EmotecraftJsonReader> EMOTECRAFT_JSON_READER_BY_STRING = new ConcurrentHashMap<>();

   private EmoteCatalog() {
   }

   public static String[] getStrings() {
      String[] texts = new String[EMOTES.size() + 1];
      texts[0] = "Empty";

      for (int i = 0; i < EMOTES.size(); i++) {
         texts[i + 1] = EMOTES.get(i).label();
      }

      return texts;
   }

   public static EmoteCatalog.Emote find(String text) {
      for (EmoteCatalog.Emote emote2 : EMOTES) {
         if (emote2.label().equals(text)) {
            return emote2;
         }
      }

      return null;
   }

   public static EmotecraftJsonReader load(EmoteCatalog.Emote emote3) {
      EmotecraftJsonReader emotecraftJsonReader = EMOTECRAFT_JSON_READER_BY_STRING.get(emote3.label());
      if (emotecraftJsonReader != null) {
         return emotecraftJsonReader;
      } else {
         try {
            EmotecraftJsonReader emotecraftJsonReader3;
            try (InputStream inputStream = EmoteCatalog.class.getResourceAsStream("/assets/larp-client/emotes/" + emote3.file())) {
               if (inputStream == null) {
                  throw new IllegalStateException("missing /assets/larp-client/emotes/" + emote3.file());
               }

               EmotecraftJsonReader emotecraftJsonReader2 = EmotecraftJsonReader.parse(new InputStreamReader(inputStream, StandardCharsets.UTF_8), emote3.loop());
               ClientLog.debug(
                  "Emotes",
                  "Loaded {} by {}: ticks {}..{}, loop={} from {}, ignored={}",
                  emote3.label(),
                  emotecraftJsonReader2.text2,
                  emotecraftJsonReader2.intValue,
                  emotecraftJsonReader2.y,
                  emotecraftJsonReader2.flag,
                  emotecraftJsonReader2.intValue3,
                  emotecraftJsonReader2.copyOf()
               );
               EMOTECRAFT_JSON_READER_BY_STRING.put(emote3.label(), emotecraftJsonReader2);
               emotecraftJsonReader3 = emotecraftJsonReader2;
            }

            return emotecraftJsonReader3;
         } catch (Exception e) {
            ClientLog.error("Emotes", "Could not load bundled emote " + emote3.label() + "; slot stays unavailable", e);
            return null;
         }
      }
   }

   public record Emote(String label, String file, EmotecraftJsonReader.Loop loop, String prop) {
      public Emote(String text3, String text4, EmotecraftJsonReader.Loop loop2) {
         this(text3, text4, loop2, null);
      }

      public boolean handProp() {
         return "cash_fans".equals(this.prop) || "ak47".equals(this.prop);
      }

      public Identifier icon() {
         return Identifier.of("larp-client", "textures/gui/emotes/" + this.file.replace(".json", ".png"));
      }

      public Identifier music() {
         return Identifier.of("larp-client", "emote." + this.file.replace(".json", ""));
      }
   }
}
