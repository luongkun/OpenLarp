package com.larpclient;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.ToDoubleFunction;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;

public final class LyricsTextLayout {
   public static final int INT_VALUE = 32;
   public static final double DOUBLE_VALUE = 0.01890625;
   private final ArrayDeque<LyricsTextLayout.Line> lines = new ArrayDeque<>();
   private final Quaterniond quaterniond = new Quaterniond();
   private final Vector3d vector3d = new Vector3d();
   private final Vector3d vector3d2 = new Vector3d();
   private String text = "";
   private LyricsTextLayout.Glyph glyph;
   private int intValue = 16;
   private int z;
   private int intValue2 = -1;
   private boolean flag;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3 = 1.0;
   private double doubleValue4;
   private double doubleValue5;
   private double doubleValue6 = 8.0;
   private LyricsTextLayout.Glyph glyph2;
   private double y = 8.0;

   public void clear() {
      this.flag = false;
      this.doubleValue = this.doubleValue2 = 0.0;
      this.text = "";
      this.intValue2 = -1;
      this.z = 0;
      this.glyph = null;
      this.glyph2 = null;
      this.y = 8.0;
      this.lines.clear();
   }

   public void setMaxLines(int i) {
      this.intValue = Math.clamp((long)i, 4, 32);
      this.trim();
   }

   public void setScale(double d) {
      this.y = Math.clamp(d, 0.6, 8.0);
   }

   private void trim() {
      int i2 = 1 + (this.intValue - 4) * 3 / 28;

      while (this.lines.size() > i2) {
         this.lines.removeLast();
      }
   }

   public void pushLines(List<String> list) {
      String text2 = list.isEmpty() ? "" : list.getFirst();
      this.pushLine(list, this.text.equals(text2) ? this.intValue2 : this.intValue2 + 1);
   }

   public void pushLine(List<String> list2, int i3) {
      String text3 = list2.isEmpty() ? "" : list2.getFirst();
      if (!this.text.equals(text3) || this.intValue2 != i3) {
         if (this.glyph != null && this.glyph.opacity >= 0.00392156862745098) {
            this.lines.addFirst(new LyricsTextLayout.Line(this.glyph));
         }

         this.trim();
         this.text = text3;
         this.intValue2 = i3;
         this.z++;
         this.doubleValue3 = this.z % 2 == 0 ? -1.0 : 1.0;
         this.doubleValue4 = this.doubleValue3 * 0.1;
         this.doubleValue5 = 0.17 + 0.035 * Math.sin(this.z * 2.399);
         this.doubleValue6 = Math.min(7.5 + 0.6 * Math.sin(this.z * 1.7), this.y);
         this.doubleValue = this.doubleValue2 = 0.0;
         this.flag = false;
         this.glyph = null;
      }
   }

   public List<LyricsTextLayout.Glyph> layout(
      double d2,
      double d3,
      double d4,
      Quaterniondc quaterniondc,
      double d5,
      double d6,
      double d7,
      double d8,
      double d9,
      ToDoubleFunction<String> toDoubleFunction
   ) {
      d9 = Math.clamp(d9, 0.0, 0.1);
      this.vector3d.set(d2, d3, d4);
      ArrayList list3 = new ArrayList(5);
      double d10 = 0.65 + this.intValue / 32.0 * 0.65;
      Iterator it = this.lines.iterator();

      while (it.hasNext()) {
         LyricsTextLayout.Line line = (LyricsTextLayout.Line)it.next();
         line.doubleValue += d9;
         if (line.doubleValue >= d10) {
            it.remove();
         } else {
            double d11 = FloatingTextAnimator.smoothstep(line.doubleValue / d10);
            LyricsTextLayout.Glyph glyph3 = line.glyph;
            double d12 = glyph3.opacity * (1.0 - d11);
            if (d12 >= 0.00392156862745098) {
               list3.add(this.animateGlyph(glyph3, d12, glyph3.age, line.doubleValue / d10));
            }
         }
      }

      if (this.text.isBlank()) {
         return List.copyOf(list3);
      } else {
         if (!this.flag) {
            double d15 = Math.clamp(Math.abs(d5), 0.1, 8.0);
            double d16 = Math.clamp(Math.abs(d6), 0.1, 8.0);
            double d17 = 0.7 * Math.clamp(d15 / d16, 0.25, 4.0);
            double d13 = 0.75 + Math.clamp(d8, 0.0, 2.2) * 0.25;
            this.vector3d2.set(this.doubleValue4 * d15 * this.doubleValue6, this.doubleValue5 * d16 * this.doubleValue6, -this.doubleValue6).rotate(quaterniondc);
            this.quaterniond.set(quaterniondc).rotateXYZ(0.07 * Math.sin(this.z * 1.7), this.doubleValue3 * 0.16 * d13, this.doubleValue3 * 0.1 * d13);
            double d14 = 0.098 * this.doubleValue6 / 0.75625 * d7;
            d14 = Math.min(d14, 1.3 * d17 * this.doubleValue6 / (0.01890625 * Math.max(1.0, toDoubleFunction.applyAsDouble(this.text))));
            d14 = Math.min(d14, 0.154 * this.doubleValue6 / 0.75625);
            this.glyph2 = new LyricsTextLayout.Glyph(
               this.text,
               this.vector3d2.x,
               this.vector3d2.y,
               this.vector3d2.z,
               d14,
               1.0,
               this.quaterniond.x,
               this.quaterniond.y,
               this.quaterniond.z,
               this.quaterniond.w,
               0.0,
               0.0
            );
            this.flag = true;
         }

         this.doubleValue = Math.min(1.0, this.doubleValue + d9 / 0.28);
         this.doubleValue2 += d9;
         LyricsTextLayout.Glyph glyph4 = new LyricsTextLayout.Glyph(
            this.text,
            this.glyph2.x,
            this.glyph2.y,
            this.glyph2.z,
            this.glyph2.scale,
            FloatingTextAnimator.smoothstep(this.doubleValue),
            this.glyph2.qx,
            this.glyph2.qy,
            this.glyph2.qz,
            this.glyph2.qw,
            this.doubleValue2,
            0.0
         );
         this.glyph = glyph4;
         if (glyph4.opacity >= 0.00392156862745098) {
            list3.add(this.animateGlyph(glyph4, glyph4.opacity, this.doubleValue2, 0.0));
         }

         return List.copyOf(list3);
      }
   }

   private LyricsTextLayout.Glyph animateGlyph(LyricsTextLayout.Glyph glyph5, double d18, double d19, double d20) {
      return new LyricsTextLayout.Glyph(
         glyph5.text,
         this.vector3d.x + glyph5.x,
         this.vector3d.y + glyph5.y,
         this.vector3d.z + glyph5.z,
         glyph5.scale,
         d18,
         glyph5.qx,
         glyph5.qy,
         glyph5.qz,
         glyph5.qw,
         d19,
         d20
      );
   }

   public record Glyph(
      String text, double x, double y, double z, double scale, double opacity, double qx, double qy, double qz, double qw, double age, double exit
   ) {
   }

   private static final class Line {
      final LyricsTextLayout.Glyph glyph;
      double doubleValue;

      Line(LyricsTextLayout.Glyph glyph6) {
         this.glyph = glyph6;
      }
   }
}
