package com.larpclient;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class BuildMetadata {
   private static final Properties PROPERTIES = new Properties();
   public static final String TEXT;
   public static final String TEXT2;
   public static final String TEXT3;
   public static final String z;
   public static final String TEXT4;
   public static final String TEXT5;
   public static final String TEXT6;
   public static final String TEXT7;

   private BuildMetadata() {
   }

   static {
      try (InputStream inputStream = BuildMetadata.class.getResourceAsStream("/larp-version.properties")) {
         if (inputStream == null) {
            throw new IllegalStateException("Missing build metadata");
         }

         PROPERTIES.load(inputStream);
      } catch (IOException e) {
         throw new ExceptionInInitializerError(e);
      }

      TEXT = PROPERTIES.getProperty("larpVersion");
      TEXT2 = PROPERTIES.getProperty("minecraftVersion");
      TEXT3 = PROPERTIES.getProperty("product");
      z = PROPERTIES.getProperty("edition");
      TEXT4 = PROPERTIES.getProperty("loader");
      TEXT5 = PROPERTIES.getProperty("channel");
      TEXT6 = PROPERTIES.getProperty("flavor");
      TEXT7 = PROPERTIES.getProperty("buildId");
   }
}
