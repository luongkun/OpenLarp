package com.larpclient;

public final class AuthException extends RuntimeException {
   private final int intValue;
   private final String text;

   public AuthException(int i, String text2) {
      super(describe(i, text2));
      this.intValue = i;
      this.text = text2;
   }

   public int getStatus() {
      return this.intValue;
   }

   public String getCode() {
      return this.text;
   }

   private static String describe(int i2, String text3) {
      if (text3.equals("TIMEOUT")) {
         return "Larp took too long to respond. Try again shortly.";
      } else if (text3.equals("NETWORK")) {
         return "Could not reach Larp. Check your connection and try again.";
      } else if (text3.equals("INVALID_RESPONSE")) {
         return "Larp returned an invalid response. No changes were applied.";
      } else {
         return switch (i2) {
            case 400 -> "This data is not supported by the platform. Its module manifest or profile schema may need updating.";
            case 401 -> "Your Larp session is no longer valid. Re-authenticate from the Larp login screen.";
            case 403 -> "You do not have access to this feature.";
            case 404 -> "No item was found. The share code may be invalid or revoked.";
            case 409 -> text3.equals("REVISION_CONFLICT")
               ? "This cloud item changed. It has been refreshed; review it before trying again."
               : (
                  text3.equals("DISCORD_LIMIT")
                     ? "You already have the most configs posted in Discord. Turn one off first, or use Share to just copy the code."
                     : "The operation conflicts with a server limit or the item's current state."
               );
            case 413 -> "The config or report is too large.";
            case 429 -> "Too many requests. Try again shortly.";
            case 503 -> "Larp authentication is temporarily unavailable.";
            case 507 -> "Larp's storage is full. Try again later.";
            default -> "Larp's service could not complete the request.";
         };
      }
   }

   public static AuthException getAuthException() {
      return new AuthException(0, "INVALID_RESPONSE");
   }
}
