package com.larpclient;

import com.larpclient.module.Module;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class SkyShaderSettings {
   private SkyShaderSettings() {
   }

   private static String normalize(String text) {
      StringBuilder builder = new StringBuilder();
      text.toLowerCase(Locale.ROOT).codePoints().filter(Character::isLetterOrDigit).forEach(builder::appendCodePoint);
      return builder.toString();
   }

   private static String initials(String text2) {
      StringBuilder builder2 = new StringBuilder();
      byte b = 1;

      for (int i : text2.codePoints().toArray()) {
         if (!Character.isLetterOrDigit(i)) {
            b = 1;
         } else {
            if (b != 0 || Character.isUpperCase(i)) {
               builder2.appendCodePoint(Character.toLowerCase(i));
            }

            b = 0;
         }
      }

      return builder2.toString();
   }

   public static int matchScore(Module module2, String text3) {
      if (module2 instanceof SkySelector) {
         return Math.min(score("Sky Shader", text3), Math.min(score("CustomSky", text3), score("Sky", text3)));
      } else {
         int i2 = Math.min(score(module2.getDisplayName(), text3), score(module2.getName(), text3));

         for (String text4 : module2.getSearchAliases()) {
            i2 = Math.min(i2, score(text4, text3));
         }

         return i2;
      }
   }

   private static int score(String text5, String text6) {
      String text7 = normalize(text6);
      String text8 = normalize(text5);
      if (text7.isEmpty()) {
         return Integer.MAX_VALUE;
      } else if (text8.startsWith(text7)) {
         return 0;
      } else if (text7.length() >= 2 && initials(text5).equals(text7)) {
         return 2;
      } else if (text8.contains(text7)) {
         return 3;
      } else if (text7.length() >= 3 && text7.length() <= 64) {
         int i3 = text7.length() >= 7 ? 2 : 1;
         int i4 = i3 + 1;

         for (int i5 = Math.max(1, text7.length() - i3); i5 <= Math.min(text8.length(), text7.length() + i3); i5++) {
            i4 = Math.min(i4, prefixLength(text7, text8.substring(0, i5)));
         }

         return i4 <= i3 ? 10 + i4 : Integer.MAX_VALUE;
      } else {
         return Integer.MAX_VALUE;
      }
   }

   private static int prefixLength(String text9, String text10) {
      int[][] is = new int[text9.length() + 1][text10.length() + 1];
      int i6 = 0;

      while (i6 <= text9.length()) {
         is[i6][0] = i6++;
      }

      i6 = 0;

      while (i6 <= text10.length()) {
         is[0][i6] = i6++;
      }

      for (int i8 = 1; i8 <= text9.length(); i8++) {
         for (int i7 = 1; i7 <= text10.length(); i7++) {
            is[i8][i7] = Math.min(
               Math.min(is[i8 - 1][i7] + 1, is[i8][i7 - 1] + 1),
               is[i8 - 1][i7 - 1] + (text9.charAt(i8 - 1) == text10.charAt(i7 - 1) ? 0 : 1)
            );
            if (i8 > 1 && i7 > 1 && text9.charAt(i8 - 1) == text10.charAt(i7 - 2) && text9.charAt(i8 - 2) == text10.charAt(i7 - 1)) {
               is[i8][i7] = Math.min(is[i8][i7], is[i8 - 2][i7 - 2] + 1);
            }
         }
      }

      return is[text9.length()][text10.length()];
   }

   public static List<String> rank(List<Module> list, String text11) {
      record RankedModule(Module module, int rank) {
      }

      return !text11.isBlank() && !list.stream().anyMatch(arg2 -> arg2.getDisplayName().equalsIgnoreCase(text11.trim()))
         ? list.stream()
            .map(arg2 -> new RankedModule(arg2, matchScore(arg2, text11)))
            .filter(arg -> arg.rank() != Integer.MAX_VALUE)
            .sorted(
               Comparator.comparingInt(RankedModule::rank)
                  .thenComparing(arg -> arg.module().getDisplayName(), String.CASE_INSENSITIVE_ORDER)
                  .thenComparing(arg -> arg.module().getName())
            )
            .map(arg -> arg.module().getDisplayName())
            .distinct()
            .limit(6L)
            .toList()
         : List.of();
   }
}
