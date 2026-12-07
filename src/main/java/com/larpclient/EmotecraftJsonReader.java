package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;

public final class EmotecraftJsonReader {
   public static final int INT_VALUE = 0;
   public static final int INT_VALUE2 = 1;
   public static final int INT_VALUE3 = 2;
   public static final int INT_VALUE4 = 3;
   public static final int z = 4;
   public static final int INT_VALUE5 = 5;
   public static final int INT_VALUE6 = 6;
   public static final int INT_VALUE7 = 7;
   public static final int INT_VALUE8 = 8;
   public static final int INT_VALUE9 = 9;
   public static final int INT_VALUE10 = 10;
   public static final int INT_VALUE11 = EmotecraftJsonReader.BodyPart.values().length * 10;
   private static final String[] STRINGS = new String[]{"x", "y", "z", "pitch", "yaw", "roll", "bend", "scale", "spread", "hold"};
   private static final float[][] x = new float[][]{
      {0.0F, 0.0F, 0.0F},
      {0.0F, 0.0F, 0.0F},
      {-5.0F, 2.0F, 0.0F},
      {5.0F, 2.0F, 0.0F},
      {-1.9F, 12.0F, 0.1F},
      {1.9F, 12.0F, 0.1F},
      {0.0F, 0.0F, 0.0F},
      {0.0F, 0.0F, 0.0F}
   };
   public final String text;
   public final String text2;
   public final int intValue;
   public final int y;
   public final int intValue2;
   public final int intValue3;
   public final boolean flag;
   private final boolean flag2;
   private final EmotecraftJsonReader.State[] states = new EmotecraftJsonReader.State[INT_VALUE11];
   private final Set<String> stringSet = new TreeSet<>();

   private EmotecraftJsonReader(String text3, String text4, int i, int i2, int i3, boolean flag3, int i4, boolean flag4) {
      this.text = text3;
      this.text2 = text4;
      this.intValue = i;
      this.y = i2;
      this.intValue2 = i3;
      this.flag = flag3;
      this.intValue3 = i4;
      this.flag2 = flag4;
   }

   public static EmotecraftJsonReader parse(Reader reader, EmotecraftJsonReader.Loop loop) {
      JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
      if (!json.has("emote")) {
         throw new IllegalArgumentException("Only Emotecraft JSON emotes are supported");
      } else {
         int i5 = json.has("version") ? json.get("version").getAsInt() : 1;
         if (i5 > 3) {
            throw new IllegalArgumentException("Unsupported emote version " + i5);
         } else {
            JsonObject json2 = json.getAsJsonObject("emote");
            int i6 = json2.has("beginTick") ? json2.get("beginTick").getAsInt() : 0;
            int i7 = json2.get("endTick").getAsInt();
            if (i7 <= 0) {
               throw new IllegalArgumentException("endTick must be positive");
            } else {
               int i8 = json2.has("isLoop") && json2.has("returnTick") && json2.get("isLoop").getAsBoolean() ? 1 : 0;
               int i9 = i8 != 0 ? json2.get("returnTick").getAsInt() : 0;
               int i10 = json2.has("stopTick") ? json2.get("stopTick").getAsInt() : i7;
               if (loop != null) {
                  i8 = 1;
                  i9 = loop.returnTick();
                  i7 = loop.endTick();
                  i10 = i7 + 1;
               }

               if (i8 == 0 || i9 >= 0 && i9 <= i7) {
                  int i11 = json2.has("degrees") && !json2.get("degrees").getAsBoolean() ? 0 : 1;
                  int i12 = json2.has("easeBeforeKeyframe") && json2.get("easeBeforeKeyframe").getAsBoolean() ? 1 : 0;
                  EmotecraftJsonReader emotecraftJsonReader = new EmotecraftJsonReader(
                     stringField(json, "name"), stringField(json, "author"), i6, i7, i10, i8 != 0, i9, i12 != 0
                  );

                  for (JsonElement json3 : json2.getAsJsonArray("moves")) {
                     JsonObject json4 = json3.getAsJsonObject();
                     int i13 = json4.get("tick").getAsInt();
                     EmotecraftJsonReader.Easing easing2 = EmotecraftJsonReader.Easing.fromName(
                        json4.has("easing") ? json4.get("easing").getAsString() : "linear"
                     );
                     if (easing2 == null) {
                        emotecraftJsonReader.stringSet.add("easing " + json4.get("easing").getAsString());
                        easing2 = EmotecraftJsonReader.Easing.LINEAR;
                     }

                     int i14 = json4.has("turn") ? json4.get("turn").getAsInt() : 0;

                     for (Entry entry : json4.entrySet()) {
                        if (((JsonElement)entry.getValue()).isJsonObject()) {
                           EmotecraftJsonReader.BodyPart bodyPart = parsePart((String)entry.getKey(), i5);
                           if (bodyPart == null) {
                              emotecraftJsonReader.stringSet.add((String)entry.getKey());
                           } else {
                              for (Entry entry2 : ((JsonElement)entry.getValue()).getAsJsonObject().entrySet()) {
                                 int i15 = Arrays.asList(STRINGS).indexOf(entry2.getKey());
                                 if (i15 >= 0 && (i15 != 6 || isRootPart(bodyPart)) && (i15 < 7 || bodyPart == EmotecraftJsonReader.BodyPart.PROP)) {
                                    float f = ((JsonElement)entry2.getValue()).getAsFloat();
                                    if (Float.isNaN(f)) {
                                       throw new IllegalArgumentException("Keyframe value is NaN");
                                    }

                                    int i16 = (i15 < 3 || i15 > 6) && i15 != 8 ? 0 : 1;
                                    if (i16 != 0 && i11 != 0) {
                                       f *= (float) (Math.PI / 180.0);
                                    }

                                    float f2 = i16 != 0 && i14 != 0 ? f + (float)((Math.PI * 2) * i14) : f;
                                    emotecraftJsonReader.stateFor(bodyPart, i15).addKeyframe(i13, f, f2, easing2);
                                 } else {
                                    emotecraftJsonReader.stringSet.add((String)entry.getKey() + "." + (String)entry2.getKey());
                                 }
                              }
                           }
                        }
                     }
                  }

                  return emotecraftJsonReader;
               } else {
                  throw new IllegalArgumentException("returnTick must be within 0..endTick");
               }
            }
         }
      }
   }

   private static String stringField(JsonObject json5, String text5) {
      return json5.has(text5) && json5.get(text5).isJsonPrimitive() ? json5.get(text5).getAsString() : "";
   }

   private static EmotecraftJsonReader.BodyPart parsePart(String text6, int i17) {
      return switch (text6) {
         case "head" -> EmotecraftJsonReader.BodyPart.HEAD;
         case "torso" -> i17 < 3 ? EmotecraftJsonReader.BodyPart.BODY : EmotecraftJsonReader.BodyPart.TORSO;
         case "body" -> EmotecraftJsonReader.BodyPart.BODY;
         case "rightArm" -> EmotecraftJsonReader.BodyPart.RIGHT_ARM;
         case "leftArm" -> EmotecraftJsonReader.BodyPart.LEFT_ARM;
         case "rightLeg" -> EmotecraftJsonReader.BodyPart.RIGHT_LEG;
         case "leftLeg" -> EmotecraftJsonReader.BodyPart.LEFT_LEG;
         case "prop" -> EmotecraftJsonReader.BodyPart.PROP;
         default -> null;
      };
   }

   public static boolean isRootPart(EmotecraftJsonReader.BodyPart bodyPart2) {
      return bodyPart2 == EmotecraftJsonReader.BodyPart.RIGHT_ARM
         || bodyPart2 == EmotecraftJsonReader.BodyPart.LEFT_ARM
         || bodyPart2 == EmotecraftJsonReader.BodyPart.RIGHT_LEG
         || bodyPart2 == EmotecraftJsonReader.BodyPart.LEFT_LEG;
   }

   private EmotecraftJsonReader.State stateFor(EmotecraftJsonReader.BodyPart bodyPart3, int i18) {
      int i19 = bodyPart3.ordinal() * 10 + i18;
      if (this.states[i19] == null) {
         this.states[i19] = new EmotecraftJsonReader.State(i18 < 3 ? x[bodyPart3.ordinal()][i18] : (i18 == 7 ? 1.0F : 0.0F));
      }

      return this.states[i19];
   }

   public Set<String> copyOf() {
      return Set.copyOf(this.stringSet);
   }

   public boolean hasKeyframe(EmotecraftJsonReader.BodyPart bodyPart4, int i20) {
      return this.states[bodyPart4.ordinal() * 10 + i20] != null;
   }

   public int loopTick(int i21) {
      return this.flag && i21 > this.y ? this.intValue3 + (i21 - this.y - 1) % (this.y - this.intValue3 + 1) : i21;
   }

   public boolean isFinished(int i22) {
      return this.flag && i22 > this.y;
   }

   public float progress(int i23, float f3) {
      return !this.flag ? 0.0F : (this.loopTick(i23) + f3 - this.intValue3) / (this.y - this.intValue3 + 1);
   }

   public boolean hasStarted(int i24) {
      return !this.flag && i24 >= this.intValue2;
   }

   public void sample(int i25, float f4, float[] fs) {
      int i26 = this.loopTick(i25);
      boolean flag5 = this.isFinished(i25);

      for (int i27 = 0; i27 < INT_VALUE11; i27++) {
         fs[i27] = this.states[i27] == null ? Float.NaN : this.sampleState(this.states[i27], i26, f4, flag5);
      }
   }

   private float sampleState(EmotecraftJsonReader.State state, int i28, float f5, boolean flag6) {
      List list = state.snapshots;
      int i29 = this.y - this.intValue3 + 1;
      EmotecraftJsonReader.Snapshot snapshot = null;
      EmotecraftJsonReader.Snapshot snapshot2 = null;
      int i30 = 0;
      int i31 = 0;

      for (int i32 = list.size() - 1; i32 >= 0; i32--) {
         EmotecraftJsonReader.Snapshot snapshot3 = (EmotecraftJsonReader.Snapshot)list.get(i32);
         if (snapshot3.tick <= i28 && (!this.flag || snapshot3.tick <= this.y) && (!flag6 || snapshot3.tick >= this.intValue3)) {
            snapshot = snapshot3;
            i30 = snapshot3.tick;
            break;
         }
      }

      for (EmotecraftJsonReader.Snapshot snapshot4 : (Iterable<EmotecraftJsonReader.Snapshot>) (Iterable<?>) list) {
         if (snapshot4.tick > i28 && (!this.flag || snapshot4.tick <= this.y)) {
            snapshot2 = snapshot4;
            i31 = snapshot4.tick;
            break;
         }
      }

      if (this.flag && snapshot == null && flag6) {
         snapshot = this.nextKeyframe(list);
         if (snapshot != null) {
            i30 = snapshot.tick - i29;
         }
      }

      if (this.flag && snapshot2 == null) {
         snapshot2 = this.previousKeyframe(list);
         if (snapshot2 != null) {
            i31 = snapshot2.tick + i29;
         }
      }

      if (snapshot == null) {
         snapshot = new EmotecraftJsonReader.Snapshot(this.intValue, state.floatValue, state.floatValue, EmotecraftJsonReader.Easing.LINEAR);
         i30 = this.intValue;
      }

      if (snapshot2 == null) {
         return snapshot.depart;
      } else if (i31 <= i30) {
         return snapshot.depart;
      } else {
         float f6 = Math.clamp((i28 + f5 - i30) / (i31 - i30), 0.0F, 1.0F);
         float f7 = (this.flag2 ? snapshot2.ease : snapshot.ease).apply(f6);
         return snapshot.depart + (snapshot2.arrive - snapshot.depart) * f7;
      }
   }

   private EmotecraftJsonReader.Snapshot previousKeyframe(List<EmotecraftJsonReader.Snapshot> list2) {
      for (EmotecraftJsonReader.Snapshot snapshot5 : list2) {
         if (snapshot5.tick >= this.intValue3 && snapshot5.tick <= this.y) {
            return snapshot5;
         }
      }

      return null;
   }

   private EmotecraftJsonReader.Snapshot nextKeyframe(List<EmotecraftJsonReader.Snapshot> list3) {
      for (int i33 = list3.size() - 1; i33 >= 0; i33--) {
         EmotecraftJsonReader.Snapshot snapshot6 = list3.get(i33);
         if (snapshot6.tick >= this.intValue3 && snapshot6.tick <= this.y) {
            return snapshot6;
         }
      }

      return null;
   }

   public static enum BodyPart {
      HEAD,
      TORSO,
      RIGHT_ARM,
      LEFT_ARM,
      RIGHT_LEG,
      LEFT_LEG,
      BODY,
      PROP;
   }

   public static enum Easing {
      LINEAR,
      CONSTANT,
      EASEINSINE,
      EASEOUTSINE,
      EASEINOUTSINE,
      EASEINQUAD,
      EASEOUTQUAD,
      EASEINOUTQUAD,
      EASEINCUBIC,
      EASEOUTCUBIC,
      EASEINOUTCUBIC,
      EASEINQUART,
      EASEOUTQUART,
      EASEINOUTQUART,
      EASEINQUINT,
      EASEOUTQUINT,
      EASEINOUTQUINT,
      EASEINEXPO,
      EASEOUTEXPO,
      EASEINOUTEXPO,
      EASEINCIRC,
      EASEOUTCIRC,
      EASEINOUTCIRC,
      EASEINBACK,
      EASEOUTBACK,
      EASEINOUTBACK,
      EASEINELASTIC,
      EASEOUTELASTIC,
      EASEINOUTELASTIC,
      EASEINBOUNCE,
      EASEOUTBOUNCE,
      EASEINOUTBOUNCE;

      static EmotecraftJsonReader.Easing fromName(String text7) {
         String text8 = text7.toUpperCase(Locale.ROOT).replace("_", "");
         if (text8.equals("STEP")) {
            return CONSTANT;
         } else {
            for (EmotecraftJsonReader.Easing easing3 : values()) {
               if (easing3.name().equals(text8)) {
                  return easing3;
               }
            }

            return null;
         }
      }

      public float apply(float f8) {
         double d = f8;
         double d2 = 1.70158;
         double d3 = d2 * 1.525;
         double d4 = d2 + 1.0;
         double d5 = Math.PI * 2.0 / 3.0;
         double d6 = Math.PI * 4.0 / 9.0;

         return switch (this) {
            case LINEAR -> (float)d;
            case CONSTANT -> 0.0F;
            case EASEINSINE -> (float)(1.0 - Math.cos(d * Math.PI / 2.0));
            case EASEOUTSINE -> (float)Math.sin(d * Math.PI / 2.0);
            case EASEINOUTSINE -> (float)(-(Math.cos(Math.PI * d) - 1.0) / 2.0);
            case EASEINQUAD -> (float)(d * d);
            case EASEOUTQUAD -> (float)(1.0 - (1.0 - d) * (1.0 - d));
            case EASEINOUTQUAD -> d < 0.5 ? (float)(2.0 * d * d) : (float)(1.0 - Math.pow(-2.0 * d + 2.0, 2.0) / 2.0);
            case EASEINCUBIC -> (float)(d * d * d);
            case EASEOUTCUBIC -> (float)(1.0 - Math.pow(1.0 - d, 3.0));
            case EASEINOUTCUBIC -> d < 0.5 ? (float)(4.0 * d * d * d) : (float)(1.0 - Math.pow(-2.0 * d + 2.0, 3.0) / 2.0);
            case EASEINQUART -> (float)Math.pow(d, 4.0);
            case EASEOUTQUART -> (float)(1.0 - Math.pow(1.0 - d, 4.0));
            case EASEINOUTQUART -> d < 0.5 ? (float)(8.0 * Math.pow(d, 4.0)) : (float)(1.0 - Math.pow(-2.0 * d + 2.0, 4.0) / 2.0);
            case EASEINQUINT -> (float)Math.pow(d, 5.0);
            case EASEOUTQUINT -> (float)(1.0 - Math.pow(1.0 - d, 5.0));
            case EASEINOUTQUINT -> d < 0.5 ? (float)(16.0 * Math.pow(d, 5.0)) : (float)(1.0 - Math.pow(-2.0 * d + 2.0, 5.0) / 2.0);
            case EASEINEXPO -> d == 0.0 ? 0.0F : (float)Math.pow(2.0, 10.0 * d - 10.0);
            case EASEOUTEXPO -> d == 1.0 ? 1.0F : (float)(1.0 - Math.pow(2.0, -10.0 * d));
            case EASEINOUTEXPO -> d == 0.0 || d == 1.0
               ? (float)d
               : (d < 0.5 ? (float)(Math.pow(2.0, 20.0 * d - 10.0) / 2.0) : (float)((2.0 - Math.pow(2.0, -20.0 * d + 10.0)) / 2.0));
            case EASEINCIRC -> (float)(1.0 - Math.sqrt(1.0 - d * d));
            case EASEOUTCIRC -> (float)Math.sqrt(1.0 - Math.pow(d - 1.0, 2.0));
            case EASEINOUTCIRC -> d < 0.5
               ? (float)((1.0 - Math.sqrt(1.0 - Math.pow(2.0 * d, 2.0))) / 2.0)
               : (float)((Math.sqrt(1.0 - Math.pow(-2.0 * d + 2.0, 2.0)) + 1.0) / 2.0);
            case EASEINBACK -> (float)(d4 * d * d * d - d2 * d * d);
            case EASEOUTBACK -> (float)(1.0 + d4 * Math.pow(d - 1.0, 3.0) + d2 * Math.pow(d - 1.0, 2.0));
            case EASEINOUTBACK -> d < 0.5
               ? (float)(Math.pow(2.0 * d, 2.0) * ((d3 + 1.0) * 2.0 * d - d3) / 2.0)
               : (float)((Math.pow(2.0 * d - 2.0, 2.0) * ((d3 + 1.0) * (d * 2.0 - 2.0) + d3) + 2.0) / 2.0);
            case EASEINELASTIC -> d != 0.0 && d != 1.0
               ? (float)(-Math.pow(2.0, 10.0 * d - 10.0) * Math.sin((d * 10.0 - 10.75) * d5))
               : (float)d;
            case EASEOUTELASTIC -> d != 0.0 && d != 1.0
               ? (float)(Math.pow(2.0, -10.0 * d) * Math.sin((d * 10.0 - 0.75) * d5) + 1.0)
               : (float)d;
            case EASEINOUTELASTIC -> d == 0.0 || d == 1.0
               ? (float)d
               : (
                  d < 0.5
                     ? (float)(-(Math.pow(2.0, 20.0 * d - 10.0) * Math.sin((20.0 * d - 11.125) * d6)) / 2.0)
                     : (float)(Math.pow(2.0, -20.0 * d + 10.0) * Math.sin((20.0 * d - 11.125) * d6) / 2.0 + 1.0)
               );
            case EASEINBOUNCE -> (float)(1.0 - bounce(1.0 - d));
            case EASEOUTBOUNCE -> (float)bounce(d);
            case EASEINOUTBOUNCE -> d < 0.5 ? (float)((1.0 - bounce(1.0 - 2.0 * d)) / 2.0) : (float)((1.0 + bounce(2.0 * d - 1.0)) / 2.0);
         };
      }

      private static double bounce(double d7) {
         double d8 = 7.5625;
         double d9 = 2.75;
         if (d7 < 1.0 / d9) {
            return d8 * d7 * d7;
         } else if (d7 < 2.0 / d9) {
            double d12;
            return d8 * (d12 = d7 - 1.5 / d9) * d12 + 0.75;
         } else {
            double d10;
            double d11;
            return d7 < 2.5 / d9 ? d8 * (d10 = d7 - 2.25 / d9) * d10 + 0.9375 : d8 * (d11 = d7 - 2.625 / d9) * d11 + 0.984375;
         }
      }
   }

   public record Loop(int returnTick, int endTick) {
   }

   private record Snapshot(int tick, float arrive, float depart, EmotecraftJsonReader.Easing ease) {
   }

   private static final class State {
      final float floatValue;
      final List<EmotecraftJsonReader.Snapshot> snapshots = new ArrayList<>();

      State(float f9) {
         this.floatValue = f9;
      }

      void addKeyframe(int i34, float f10, float f11, EmotecraftJsonReader.Easing easing4) {
         int i35 = 0;

         while (i35 < this.snapshots.size() && this.snapshots.get(i35).tick < i34) {
            i35++;
         }

         if (i35 < this.snapshots.size() && this.snapshots.get(i35).tick == i34) {
            this.snapshots.set(i35, new EmotecraftJsonReader.Snapshot(i34, this.snapshots.get(i35).arrive, f11, easing4));
         } else {
            this.snapshots.add(i35, new EmotecraftJsonReader.Snapshot(i34, f10, f11, easing4));
         }
      }
   }
}
