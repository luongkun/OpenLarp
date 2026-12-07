package com.larpclient.module;

public final class NameChanger extends Module {
   private static NameChanger nameChanger;
   private final TextSetting name2 = this.addSetting(new TextSetting("Name", "Shown instead of your username on your screen. Any text works", ""));

   public NameChanger() {
      super("Name Changer", "Show any name in place of your username. Only you see it", Category.PLAYER, -1);
      nameChanger = this;
      this.name2.withHint("Type any name");
   }

   public static NameChanger getNameChanger() {
      return nameChanger;
   }

   public String customName() {
      return this.isOperational() ? this.name2.getValue().strip() : "";
   }

   @Override
   public String getStatus() {
      String text2 = this.name2.getValue().strip();
      return text2.isEmpty() ? "Type a name to use" : "Showing as " + text2;
   }
}
