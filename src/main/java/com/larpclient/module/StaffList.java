package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.LarpClient;
import com.larpclient.NotificationHud;
import com.larpclient.StaffDetector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;

public final class StaffList extends Module {
   public final BooleanSetting playerHeads = this.addSetting(new BooleanSetting("Player Heads", "Show staff player heads", true));
   public final BooleanSetting alerts = this.addSetting(new BooleanSetting("Alerts", "Notify when staff join, leave or go into Vanish", true));
   public final TextSetting staffNames = this.addSetting(
      new TextSetting(
         "Staff Names", "Players who always count as staff, separated by commas or spaces. Needed for Vanish and for servers that hide staff ranks", ""
      )
   );
   private static final Pattern PATTERN = Pattern.compile("[.*]?[A-Za-z0-9_]{1,16}");
   private static volatile StaffList.RawLowerCase rawLowerCase = new StaffList.RawLowerCase("", Set.of());
   private final StaffList.State state = new StaffList.State();
   private int intValue;

   public StaffList() {
      super("Staff List", "Show staff from server rank labels and your Staff Names list", Category.RENDER, -1);
      this.staffNames.withHint("Name1, Name2");
   }

   private static StaffList getStaffList() {
      LarpClient larpClient = LarpClient.getInstance();
      return larpClient == null ? null : larpClient.getModuleManager().get(StaffList.class);
   }

   public static boolean isActive() {
      StaffList staffList = getStaffList();
      return staffList != null && staffList.isOperational();
   }

   public static boolean isEnabledStatic() {
      StaffList staffList2 = getStaffList();
      return staffList2 == null || staffList2.playerHeads.getValue();
   }

   public static Set<String> staffNames() {
      StaffList staffList3 = getStaffList();
      String text2 = staffList3 == null ? "" : staffList3.staffNames.getValue();
      StaffList.RawLowerCase rawLowerCase2 = rawLowerCase;
      if (!rawLowerCase2.raw().equals(text2)) {
         rawLowerCase = rawLowerCase2 = new StaffList.RawLowerCase(text2, parseNames(text2));
      }

      return rawLowerCase2.lowerCase();
   }

   public static Set<String> parseNames(String text3) {
      LinkedHashSet linkedHashSet = new LinkedHashSet();

      for (String text4 : text3.split("[\\s,;]+")) {
         if (!text4.isEmpty()) {
            linkedHashSet.add(text4.toLowerCase(Locale.ROOT));
         }
      }

      return Collections.unmodifiableSet(linkedHashSet);
   }

   public static List<StaffList.Snapshot> onlineStaff() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      ArrayList list2 = new ArrayList();
      ClientPlayNetworkHandler clientPlayNetworkHandler = client2.getNetworkHandler();
      if (clientPlayNetworkHandler != null && client2.world != null) {
         Set set = staffNames();
         HashSet set2 = new HashSet();

         for (PlayerListEntry playerListEntry : clientPlayNetworkHandler.getPlayerList()) {
            String text5 = playerListEntry.getProfile().name();
            set2.add(text5.toLowerCase(Locale.ROOT));
            if (PATTERN.matcher(text5).matches() && isStaff(playerListEntry, set)) {
               StaffList.Presence presence = playerListEntry.getGameMode() == GameMode.SPECTATOR
                  ? StaffList.Presence.SPECTATOR
                  : (client2.world.getPlayerByUuid(playerListEntry.getProfile().id()) != null ? StaffList.Presence.NEAR : StaffList.Presence.ONLINE);
               list2.add(new StaffList.Snapshot(text5, playerListEntry, presence));
            }
         }

         if (!set.isEmpty()) {
            for (Team team : client2.world.getScoreboard().getTeams()) {
               for (String text7 : team.getPlayerList()) {
                  String text6 = text7.toLowerCase(Locale.ROOT);
                  if (set.contains(text6) && set2.add(text6)) {
                     list2.add(new StaffList.Snapshot(text7, null, StaffList.Presence.VANISH));
                  }
               }
            }
         }

         list2.sort(Comparator.comparing(StaffList.Snapshot::name, String.CASE_INSENSITIVE_ORDER));
         return list2;
      } else {
         return list2;
      }
   }

   private static boolean isStaff(PlayerListEntry playerListEntry2, Set<String> set3) {
      if (set3.contains(playerListEntry2.getProfile().name().toLowerCase(Locale.ROOT))) {
         return true;
      } else {
         Team team2 = playerListEntry2.getScoreboardTeam();
         return team2 != null && StaffDetector.isStaff(team2.getPrefix().getString()) || StaffDetector.isStaff(rankLabel(playerListEntry2));
      }
   }

   private static String rankLabel(PlayerListEntry playerListEntry3) {
      Text text8 = playerListEntry3.getDisplayName();
      if (text8 == null) {
         return "";
      } else {
         String text9 = text8.getString();
         int i = text9.toLowerCase(Locale.ROOT).indexOf(playerListEntry3.getProfile().name().toLowerCase(Locale.ROOT));
         return i < 0 ? "" : text9.substring(0, i);
      }
   }

   @Override
   public void onEnable() {
      this.state.clear();
      this.intValue = 0;
   }

   @Override
   public void onDisable() {
      this.state.clear();
      this.intValue = 0;
   }

   private void scanTeams(List<StaffList.Snapshot> list3) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (client3.getNetworkHandler() != null && client3.world != null) {
         LinkedHashSet<String> linkedHashSet2 = new LinkedHashSet<>();

         for (Team team3 : client3.world.getScoreboard().getTeams()) {
            if (!team3.getPlayerList().isEmpty()) {
               linkedHashSet2.add(team3.getPrefix().getString().strip());
            }
         }

         for (PlayerListEntry playerListEntry4 : client3.getNetworkHandler().getPlayerList()) {
            linkedHashSet2.add(rankLabel(playerListEntry4).strip());
         }

         linkedHashSet2.removeIf(String::isEmpty);
         List list4 = linkedHashSet2.stream().limit(16L).map(arg -> (StaffDetector.isStaff(arg) ? "+" : "-") + "'" + arg + "'").toList();
         ClientLog.info(
            "StaffList",
            "Detected {} staff ({} in Vanish) among {} players with {} Staff Names; rank labels seen ({} total, + counts as staff): {}",
            list3.size(),
            list3.stream().filter(StaffList.Snapshot::vanished).count(),
            client3.getNetworkHandler().getPlayerList().size(),
            staffNames().size(),
            linkedHashSet2.size(),
            list4
         );
      }
   }

   @Override
   public void onTick() {
      List list5 = onlineStaff();
      if (++this.intValue == 40) {
         this.scanTeams(list5);
      }

      LinkedHashMap map2 = new LinkedHashMap();

      for (StaffList.Snapshot snapshot : (Iterable<StaffList.Snapshot>) (Iterable<?>) list5) {
         map2.put(snapshot.name(), snapshot.vanished());
      }

      StaffList.State.Snapshot snapshot2 = this.state.diff(map2);
      if (this.alerts.getValue()) {
         notifyChange("Staff online", snapshot2.online(), NotificationHud.Severity.WARNING, 5000L);
         notifyChange("Staff joined", snapshot2.joined(), NotificationHud.Severity.WARNING, 5000L);
         notifyChange("Staff left", snapshot2.left(), NotificationHud.Severity.INFO, 4000L);
         notifyChange("Staff in Vanish", snapshot2.vanished(), NotificationHud.Severity.DANGER, 6000L);
      }
   }

   private static void notifyChange(String text10, List<String> list6, NotificationHud.Severity severity, long l) {
      if (!list6.isEmpty()) {
         String text11 = list6.size() <= 3 ? String.join(", ", list6) : String.join(", ", list6.subList(0, 3)) + " +" + (list6.size() - 3);
         ClientLog.info("StaffList", "{}: {}", text10, String.join(", ", list6));
         NotificationHud.getInstance().showFor(text10, text11, severity, l);
      }
   }

   public static enum Presence {
      ONLINE("Online", -10551483),
      NEAR("Near", -15821),
      SPECTATOR("Spectator", -44462),
      VANISH("Vanish", -44462);

      public final String x;
      public final int intValue;

      private Presence(String text12, int i2) {
         this.x = text12;
         this.intValue = i2;
      }
   }

   private record RawLowerCase(String raw, Set<String> lowerCase) {
   }

   public record Snapshot(String name, PlayerListEntry info, StaffList.Presence status) {
      public boolean vanished() {
         return this.status == StaffList.Presence.VANISH;
      }
   }

   public static final class State {
      public static final int INT_VALUE = 40;
      public static final int INT_VALUE2 = 40;
      private final Map<String, Boolean> booleanByString = new LinkedHashMap<>();
      private final Map<String, Integer> integerByString = new HashMap<>();
      private int intValue;

      public void clear() {
         this.booleanByString.clear();
         this.integerByString.clear();
         this.intValue = 0;
      }

      public StaffList.State.Snapshot diff(Map<String, Boolean> map3) {
         ArrayList list7 = new ArrayList();
         ArrayList list8 = new ArrayList();
         ArrayList list9 = new ArrayList();
         ArrayList list10 = new ArrayList();
         if (this.intValue < 40) {
            this.booleanByString.clear();
            this.booleanByString.putAll(map3);
            this.integerByString.clear();
            if (++this.intValue == 40) {
               map3.forEach((arg3, arg2) -> (arg2 ? list10 : list7).add(arg3));
            }

            return new StaffList.State.Snapshot(list7, list8, list9, list10);
         } else {
            for (String text13 : List.copyOf(this.booleanByString.keySet())) {
               if (!map3.containsKey(text13)) {
                  this.booleanByString.remove(text13);
                  list9.add(text13);
               }
            }

            this.integerByString.keySet().retainAll(map3.keySet());

            for (Entry entry : map3.entrySet()) {
               String text14 = (String)entry.getKey();
               boolean flag = (Boolean)entry.getValue();
               Boolean booleanValue = this.booleanByString.get(text14);
               if (booleanValue == null && !flag) {
                  this.integerByString.remove(text14);
                  this.booleanByString.put(text14, false);
                  list8.add(text14);
               } else if (booleanValue != null && booleanValue == flag) {
                  this.integerByString.remove(text14);
               } else if (this.integerByString.merge(text14, 1, Integer::sum) >= 40) {
                  this.integerByString.remove(text14);
                  this.booleanByString.put(text14, flag);
                  if (flag) {
                     list10.add(text14);
                  }
               }
            }

            return new StaffList.State.Snapshot(list7, list8, list9, list10);
         }
      }

      public record Snapshot(List<String> online, List<String> joined, List<String> left, List<String> vanished) {
      }
   }
}
