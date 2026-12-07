package com.larpclient;

public record DiscordPresenceStatus(DiscordPresenceStatus.State state, DiscordAvatarClient account) {
   private static volatile DiscordPresenceStatus current = new DiscordPresenceStatus(DiscordPresenceStatus.State.OFF, null);

   public static DiscordPresenceStatus current() {
      return current;
   }

   static void publish(DiscordPresenceStatus.State state2, DiscordAvatarClient discordAvatarClient) {
      current = new DiscordPresenceStatus(state2, state2 == DiscordPresenceStatus.State.ONLINE ? discordAvatarClient : null);
   }

   public static enum State {
      OFF("Discord activity off", -8354674),
      WAITING("Discord offline", -8354674),
      ONLINE("Online", -14441126);

      private final String text;
      private final int intValue;

      private State(String text2, int i) {
         this.text = text2;
         this.intValue = i;
      }

      public String getLabel() {
         return this.text;
      }

      public int getColor() {
         return this.intValue;
      }
   }
}
