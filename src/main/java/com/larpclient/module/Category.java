package com.larpclient.module;

public enum Category {
   COMBAT("Combat"),
   MOVEMENT("Movement"),
   RENDER("Render"),
   VISUALS("Visuals"),
   PLAYER("Player");

   public final String displayName;

   private Category(String text) {
      this.displayName = text;
   }
}
