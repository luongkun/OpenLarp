package com.larpclient;

import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextVisitFactory;

public final class DisplayAliasManager {
   private static Map<String, String> stringByString = Map.of();
   private static Object lock;
   private static long longValue;
   private static final ReferenceQueue<StringVisitable> STRING_VISITABLES = new ReferenceQueue<>();
   private static final Set<DisplayAliasManager.WeakReferenceImpl> WEAK_REFERENCE_IMPL_SET = new HashSet<>();

   public static long getRevision() {
      return longValue;
   }

   public static void refresh() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      HashMap map = new HashMap();
      if (client2.world != null && DisplayAppearance.isActive()) {
         String text2 = DisplayAppearance.displayNameOf(client2.getSession().getUuidOrNull());
         addAlias(map, client2.getSession().getUsername(), text2);
         if (client2.player != null) {
            addAlias(map, client2.player.getGameProfile().name(), text2);
         }
      }

      setAliases(client2.world, map);

      for (Reference reference = STRING_VISITABLES.poll(); reference != null; reference = STRING_VISITABLES.poll()) {
         WEAK_REFERENCE_IMPL_SET.remove(reference);
      }
   }

   static void setAliases(Object obj, Map<String, String> map2) {
      if (lock != obj || !map2.equals(stringByString)) {
         lock = obj;
         stringByString = Map.copyOf(map2);
         longValue++;
         WEAK_REFERENCE_IMPL_SET.clear();
         ClientLog.debug("Appearance", "Display aliases refreshed: {} participants; chat will reflow", stringByString.size());
      }
   }

   private static void addAlias(Map<String, String> map3, String text3, String text4) {
      if (!text4.isEmpty() && !text3.equals(text4)) {
         map3.put(text3.toLowerCase(Locale.ROOT), text4);
      }
   }

   public static Text applyAliasesText(Text text5) {
      return (Text)applyAliases(text5);
   }

   public static StringVisitable applyAliases(StringVisitable stringVisitable) {
      return !stringByString.isEmpty() && DisplayAppearance.isActive() && MinecraftClient.getInstance().world != null ? wrapCached(stringVisitable) : stringVisitable;
   }

   static StringVisitable wrapCached(StringVisitable stringVisitable2) {
      if (WEAK_REFERENCE_IMPL_SET.contains(new DisplayAliasManager.WeakReferenceImpl(stringVisitable2, null))) {
         return stringVisitable2;
      } else {
         Text text6 = replaceNames(stringVisitable2, stringByString);
         if (text6 != stringVisitable2) {
            WEAK_REFERENCE_IMPL_SET.add(new DisplayAliasManager.WeakReferenceImpl(text6, STRING_VISITABLES));
         }

         return text6;
      }
   }

   public static Text aliasFor(UUID uuid, String text7, Text text8) {
      String text9 = DisplayAppearance.displayNameOf(uuid);
      if (text9.isEmpty()) {
         return text8;
      } else {
         Text text10 = replaceNames(text8, Map.of(text7.toLowerCase(Locale.ROOT), text9));
         if (text10 != text8) {
            WEAK_REFERENCE_IMPL_SET.add(new DisplayAliasManager.WeakReferenceImpl(text10, STRING_VISITABLES));
         }

         return text10;
      }
   }

   public static Text replaceNames(StringVisitable stringVisitable3, Map<String, String> map4) {
      if (map4.isEmpty()) {
         return flatten(stringVisitable3);
      } else {
         String text11 = stringVisitable3.getString();
         List list = null;
         if (text11.indexOf(167) >= 0) {
            list = spans(stringVisitable3);
            StringBuilder builder = new StringBuilder();

            for (DisplayAliasManager.Snapshot snapshot : (Iterable<DisplayAliasManager.Snapshot>) (Iterable<?>) list) {
               builder.append(snapshot.text());
            }

            text11 = builder.toString();
         }

         ArrayList list2 = new ArrayList();
         int i = 0;

         while (i < text11.length()) {
            if (!isNameChar(text11.charAt(i))) {
               i++;
            } else {
               int i2 = i;

               while (i < text11.length() && isNameChar(text11.charAt(i))) {
                  i++;
               }

               String text12 = map4.get(text11.substring(i2, i).toLowerCase(Locale.ROOT));
               if (text12 != null && !text12.equals(text11.substring(i2, i))) {
                  list2.add(new DisplayAliasManager.Snapshot2(i2, i, text12));
               }
            }
         }

         if (list2.isEmpty()) {
            return flatten(stringVisitable3);
         } else {
            if (list == null) {
               list = spans(stringVisitable3);
            }

            MutableText text13 = Text.empty();
            int i3 = 0;

            for (DisplayAliasManager.Snapshot2 snapshot2 : (Iterable<DisplayAliasManager.Snapshot2>) (Iterable<?>) list2) {
               appendRange(text13, list, i3, snapshot2.start());
               Style style2 = Style.EMPTY;

               for (DisplayAliasManager.Snapshot snapshot3 : (Iterable<DisplayAliasManager.Snapshot>) (Iterable<?>) list) {
                  if (snapshot3.start() <= snapshot2.start() && snapshot3.end() > snapshot2.start()) {
                     style2 = snapshot3.style();
                     break;
                  }
               }

               text13.append(Text.literal(snapshot2.name()).setStyle(style2));
               i3 = snapshot2.end();
            }

            appendRange(text13, list, i3, text11.length());
            return text13;
         }
      }
   }

   private static List<DisplayAliasManager.Snapshot> spans(StringVisitable stringVisitable4) {
      ArrayList list3 = new ArrayList();
      int[] is = new int[]{0};
      stringVisitable4.visit((arg3, arg) -> {
         if (arg.indexOf(167) < 0) {
            list3.add(new DisplayAliasManager.Snapshot(is[0], is[0] + arg.length(), arg3, arg));
            is[0] += arg.length();
         } else {
            StringBuilder builder2 = new StringBuilder();
            Style[] styles = new Style[]{arg3};
            TextVisitFactory.visitFormatted(arg, arg3, (arg4, arg5, arg2) -> {
               if (!arg5.equals(styles[0])) {
                  flushSpan(list3, is, styles[0], builder2);
                  styles[0] = arg5;
               }

               builder2.appendCodePoint(arg2);
               return true;
            });
            flushSpan(list3, is, styles[0], builder2);
         }

         return Optional.empty();
      }, Style.EMPTY);
      return list3;
   }

   private static void flushSpan(List<DisplayAliasManager.Snapshot> list4, int[] is2, Style style3, StringBuilder builder3) {
      if (!builder3.isEmpty()) {
         String text14 = builder3.toString();
         list4.add(new DisplayAliasManager.Snapshot(is2[0], is2[0] + text14.length(), style3, text14));
         is2[0] += text14.length();
         builder3.setLength(0);
      }
   }

   private static Text flatten(StringVisitable stringVisitable5) {
      if (stringVisitable5 instanceof Text text16) {
         return text16;
      } else {
         MutableText text15 = Text.empty();
         stringVisitable5.visit((arg7, arg6) -> {
            text15.append(Text.literal(arg6).setStyle(arg7));
            return Optional.empty();
         }, Style.EMPTY);
         return text15;
      }
   }

   private static void appendRange(MutableText text17, List<DisplayAliasManager.Snapshot> list5, int i4, int i5) {
      for (DisplayAliasManager.Snapshot snapshot4 : list5) {
         int i6 = Math.max(i4, snapshot4.start());
         int i7 = Math.min(i5, snapshot4.end());
         if (i6 < i7) {
            text17.append(Text.literal(snapshot4.text().substring(i6 - snapshot4.start(), i7 - snapshot4.start())).setStyle(snapshot4.style()));
         }
      }
   }

   private static boolean isNameChar(char c) {
      return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_';
   }

   private record Snapshot(int start, int end, Style style, String text) {
   }

   private record Snapshot2(int start, int end, String name) {
   }

   private static final class WeakReferenceImpl extends WeakReference<StringVisitable> {
      private final int intValue;

      WeakReferenceImpl(StringVisitable stringVisitable6, ReferenceQueue<StringVisitable> referenceQueue) {
         super(stringVisitable6, referenceQueue);
         this.intValue = System.identityHashCode(stringVisitable6);
      }

      @Override
      public int hashCode() {
         return this.intValue;
      }

      @Override
      public boolean equals(Object obj2) {
         return this == obj2 || obj2 instanceof DisplayAliasManager.WeakReferenceImpl weakReferenceImpl && this.get() != null && this.get() == weakReferenceImpl.get();
      }
   }
}
