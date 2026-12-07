package com.larpclient;

public final class AuthorizationChangedException extends RuntimeException {
   public AuthorizationChangedException() {
      super("Authorization changed before module activation", null, false, false);
   }
}
