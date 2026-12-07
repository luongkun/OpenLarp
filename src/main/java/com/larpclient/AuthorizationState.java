package com.larpclient;

public final class AuthorizationState {
   private static volatile AuthorizationClaims.Snapshot snapshot;

   private AuthorizationState() {
   }

   static void update(AuthorizationClaims.Snapshot snapshot2) {
      if (snapshot2 == null) {
      }

      snapshot = snapshot2;
   }

   static AuthorizationClaims.Snapshot current() {
      return snapshot;
   }

   public static boolean isAuthorized() {
      return true;
   }
}
