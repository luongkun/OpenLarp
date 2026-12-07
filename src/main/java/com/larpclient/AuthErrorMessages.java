package com.larpclient;

import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.file.FileSystemException;
import javax.net.ssl.SSLException;

public final class AuthErrorMessages {
   private AuthErrorMessages() {
   }

   public static String messageForException(Exception e) {
      if (e instanceof FileSystemException) {
         return "Cannot access local license files; check .config/larp-client permissions and retry";
      } else if (e instanceof UnknownHostException) {
         return "Auth server address not found (DNS)";
      } else if (e instanceof SocketTimeoutException) {
         return "Auth server timed out; retry shortly";
      } else {
         return e instanceof SSLException ? "Secure auth connection failed (TLS)" : "Cannot reach auth server; check connection";
      }
   }

   public static String messageForStatus(int i) {
      return switch (i) {
         case 401, 403 -> "Auth server rejected client credentials";
         case 404 -> "Auth endpoint not found; check server setup";
         case 429 -> "Too many auth requests; retry shortly";
         default -> i >= 500 ? "Auth service unavailable (HTTP " + i + ")" : "Auth request rejected (HTTP " + i + ")";
      };
   }
}
