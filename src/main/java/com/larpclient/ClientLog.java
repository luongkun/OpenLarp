package com.larpclient;

import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientLog {
   private static final Logger LOGGER = LoggerFactory.getLogger("Larp");
   private static final Set<String> REPORTED_ERRORS = new HashSet<>();

   public static void info(String text, String text2, Object... var2) {
      NotificationCategory.recordError(text, "Info", null);
      LOGGER.info("[Larp/" + text + "] " + text2, var2);
   }

   public static void debug(String text3, String text4, Object... var2) {
      if (Boolean.getBoolean("larp.debug")) {
         info(text3, text4, var2);
      } else {
         LOGGER.debug("[Larp/" + text3 + "] " + text4, var2);
      }
   }

   public static void warn(String text5, String text6, Object... var2) {
      NotificationCategory.recordError(text5, "Warning", null);
      LOGGER.warn("[Larp/" + text5 + "] " + text6, var2);
   }

   public static void error(String text7, String text8, Throwable t) {
      NotificationCategory.recordError(text7, "Error", t);
      LOGGER.error("[Larp/" + text7 + "] " + text8, t);
   }

   public static void errorOnce(String text9, String text10, Throwable t2) {
      if (REPORTED_ERRORS.add(text9 + text10)) {
         error(text9, text10, t2);
      }
   }
}
