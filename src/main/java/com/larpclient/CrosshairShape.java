package com.larpclient;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.PathIterator;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Path2D.Double;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class CrosshairShape {
   public static final String TEXT = "Draw Your Own";
   public static final List<String> STRINGS = List.of("Star of David", "67", "Draw Your Own", "Cross", "Dot", "Heart", "Star", "Crown");
   private static final List<String> STRINGS2 = List.of("Star of David", "Cross");
   private static final double DOUBLE_VALUE = 7.0;
   public static final double DOUBLE_VALUE2 = 0.65;
   public static final double DOUBLE_VALUE3 = 1.0;
   public static final double DOUBLE_VALUE4 = 0.5;
   public static final double DOUBLE_VALUE5 = 8.0;
   private static final int INT_VALUE = 8;
   static final String TEXT2 = "/assets/larp-client/font/semibold.ttf";
   private static Shape shape;
   private final CrosshairShape.Drawing drawing;
   private final double doubleValue;
   private final double doubleValue2;
   private final double doubleValue3;
   private final boolean flag;
   private final Area area;

   public CrosshairShape(CrosshairShape.Drawing drawing2) {
      this.drawing = drawing2;
      double d = drawing2.scale;
      long l = Math.max(1L, Math.round(drawing2.thickness * d));
      this.doubleValue = d >= 1.0 ? l / d : drawing2.thickness;
      this.doubleValue2 = drawing2.outline ? Math.min(1.0, Math.max(1L, Math.round(0.65 * d)) / d) : 0.0;
      double d2 = drawing2.size / 7.0;
      long l2 = (long)Math.floor(d2 * d + 1.0E-9);
      this.doubleValue3 = d >= 1.0 && l2 >= 1L ? l2 / d : d2;
      this.flag = contains(drawing2.style) && l % 2L == 1L || "Draw Your Own".equals(drawing2.style) && d >= 1.0 && l2 % 2L == 1L;
      this.area = this.starOfDavid();
   }

   public static boolean contains(String text) {
      return STRINGS2.contains(text);
   }

   public static double snapScale(double d3) {
      return Math.clamp(Math.round(d3 * 8.0) / 8.0, 0.5, 8.0);
   }

   public static int boundingSize(int i, int i2, boolean flag2) {
      return (int)Math.ceil(Math.max(i + i2 / 2.0, i / 2.0 + i2) + (flag2 ? 1.0 : 0.0) + 1.0);
   }

   public static int textureSize(String text2, int i3, int i4, boolean flag3) {
      return !"Draw Your Own".equals(text2) ? boundingSize(i3, i4, flag3) : (int)Math.ceil(7.5 * i3 / 7.0 * Math.sqrt(2.0) + (flag3 ? 1.0 : 0.0) + 1.0);
   }

   public boolean contains2(double d4, double d5) {
      return this.area.contains(d4, d5);
   }

   private double armLength(double d6) {
      if (this.drawing.scale < 1.0) {
         return d6;
      } else {
         double d7 = this.flag ? 0.5 : 0.0;
         return (Math.round(d6 * this.drawing.scale - d7) + d7) / this.drawing.scale;
      }
   }

   private Area starOfDavid() {
      double d8 = this.drawing.size;
      String text3 = this.drawing.style;

      return switch (text3) {
         case "Star of David" -> {
            double d13 = Math.max(d8 - this.doubleValue, d8 / 2.0) / 2.0;
            double d14 = Math.floor(d13 * this.drawing.scale) / this.drawing.scale;
            double d15 = !(this.drawing.scale < 1.0) && !(d14 <= 0.0) ? d14 : d13;
            double d16 = 2.0 * d15;
            double d12 = d16 * Math.sqrt(3.0) / 2.0;
            Double doubleValue4 = new Double();
            doubleValue4.moveTo(0.0, -d16);
            doubleValue4.lineTo(d12, d15);
            doubleValue4.lineTo(-d12, d15);
            doubleValue4.closePath();
            doubleValue4.moveTo(0.0, d16);
            doubleValue4.lineTo(-d12, -d15);
            doubleValue4.lineTo(d12, -d15);
            doubleValue4.closePath();
            yield new Area(new BasicStroke((float)this.doubleValue, 0, 0, 10.0F).createStrokedShape(doubleValue4));
         }
         case "67" -> centered(sixtySevenGlyph(), d8);
         case "Draw Your Own" -> this.getArea();
         case "Cross" -> {
            double d9 = this.armLength(Math.max(1.0, d8 * 0.3));
            double d10 = this.doubleValue / 2.0;
            double d11 = this.armLength(d8);
            Area area2 = new Area(new java.awt.geom.Rectangle2D.Double(-d11, -d10, d11 - d9, this.doubleValue));
            area2.add(new Area(new java.awt.geom.Rectangle2D.Double(d9, -d10, d11 - d9, this.doubleValue)));
            area2.add(new Area(new java.awt.geom.Rectangle2D.Double(-d10, d9, this.doubleValue, d11 - d9)));
            area2.add(new Area(new java.awt.geom.Rectangle2D.Double(-d10, -d11, this.doubleValue, d11 - d9)));
            yield area2;
         }
         case "Dot" -> circle(Math.max(1.0, d8 / 3.0));
         case "Heart" -> centered(triangleShape(), d8);
         case "Star" -> centered(arrowShape(), d8);
         case "Crown" -> centered(getShape(), d8);
         default -> throw new IllegalStateException(this.drawing.style);
      };
   }

   private Area getArea() {
      Area area3 = new Area();
      double d17 = -15.0 * this.doubleValue3 / 2.0;

      for (int i5 = 0; i5 < 15; i5++) {
         for (int i6 = 0; i6 < 15; i6++) {
            if (this.drawing.drawing.isFilled(i6, i5)) {
               int i7 = i6;

               while (i7 + 1 < 15 && this.drawing.drawing.isFilled(i7 + 1, i5)) {
                  i7++;
               }

               area3.add(
                  new Area(
                     new java.awt.geom.Rectangle2D.Double(
                        d17 + i6 * this.doubleValue3, d17 + i5 * this.doubleValue3, (i7 - i6 + 1) * this.doubleValue3, this.doubleValue3
                     )
                  )
               );
               i6 = i7;
            }
         }
      }

      return area3;
   }

   private static Area circle(double d18) {
      return new Area(new java.awt.geom.Ellipse2D.Double(-d18, -d18, 2.0 * d18, 2.0 * d18));
   }

   private static Double polygon(double... var0) {
      Double doubleValue5 = new Double();
      doubleValue5.moveTo(var0[0], var0[1]);

      for (int i8 = 2; i8 < var0.length; i8 += 2) {
         doubleValue5.lineTo(var0[i8], var0[i8 + 1]);
      }

      doubleValue5.closePath();
      return doubleValue5;
   }

   private static Area centered(Shape shape2, double d19) {
      Rectangle2D rectangle2D = shape2.getBounds2D();
      Area area4 = new Area(shape2).createTransformedArea(AffineTransform.getTranslateInstance(-rectangle2D.getCenterX(), -rectangle2D.getCenterY()));
      double d20 = 0.0;
      double[] ds = new double[6];

      for (PathIterator pathIterator = area4.getPathIterator(null, 0.001); !pathIterator.isDone(); pathIterator.next()) {
         if (pathIterator.currentSegment(ds) != 4) {
            d20 = Math.max(d20, Math.hypot(ds[0], ds[1]));
         }
      }

      return area4.createTransformedArea(AffineTransform.getScaleInstance(d19 / d20, d19 / d20));
   }

   private static Shape triangleShape() {
      Double doubleValue6 = new Double();

      for (int i9 = 0; i9 < 160; i9++) {
         double d21 = i9 * 2 * Math.PI / 160.0;
         double d22 = Math.sin(d21);
         double d23 = 16.0 * d22 * d22 * d22;
         double d24 = -(13.0 * Math.cos(d21) - 5.0 * Math.cos(2.0 * d21) - 2.0 * Math.cos(3.0 * d21) - Math.cos(4.0 * d21));
         if (i9 == 0) {
            doubleValue6.moveTo(d23, d24);
         } else {
            doubleValue6.lineTo(d23, d24);
         }
      }

      doubleValue6.closePath();
      return doubleValue6;
   }

   private static Shape arrowShape() {
      double[] ds2 = new double[20];

      for (int i10 = 0; i10 < 10; i10++) {
         double d25 = (-Math.PI / 2) + i10 * Math.PI / 5.0;
         double d26 = i10 % 2 == 0 ? 1.0 : 0.46;
         ds2[i10 * 2] = Math.cos(d25) * d26;
         ds2[i10 * 2 + 1] = Math.sin(d25) * d26;
      }

      return polygon(ds2);
   }

   private static Shape getShape() {
      Area area5 = new Area(polygon(-0.9, 0.45, -0.9, -0.4, -0.45, 0.05, 0.0, -0.62, 0.45, 0.05, 0.9, -0.4, 0.9, 0.45));
      area5.add(new Area(new java.awt.geom.Rectangle2D.Double(-0.9, 0.55, 1.8, 0.32)));

      for (double[] ds3 : new double[][]{{-0.9, -0.5}, {0.0, -0.72}, {0.9, -0.5}}) {
         area5.add(new Area(new java.awt.geom.Ellipse2D.Double(ds3[0] - 0.14, ds3[1] - 0.14, 0.28, 0.28)));
      }

      return area5;
   }

   static synchronized Shape sixtySevenGlyph() {
      if (shape != null) {
         return shape;
      } else {
         try {
            Shape shape3;
            try (InputStream inputStream = CrosshairShape.class.getResourceAsStream("/assets/larp-client/font/semibold.ttf")) {
               if (inputStream == null) {
                  throw new IllegalStateException("Missing /assets/larp-client/font/semibold.ttf");
               }

               Font font2 = Font.createFont(0, inputStream).deriveFont(100.0F);
               shape3 = shape = font2.createGlyphVector(new FontRenderContext(null, true, true), "67").getOutline();
            }

            return shape3;
         } catch (FontFormatException | IOException e) {
            throw new IllegalStateException("Could not read the 67 font", e);
         }
      }
   }

   public CrosshairShape.Snapshot build() {
      double d27 = this.drawing.scale;
      double d28 = (
            "Draw Your Own".equals(this.drawing.style)
               ? 15.0 * this.doubleValue3 / 2.0
               : Math.max(this.drawing.size + this.doubleValue / 2.0, this.drawing.size / 2.0 + this.doubleValue)
         )
         + this.doubleValue2;
      int i11 = (int)Math.ceil(d28 * d27) + 2;
      int i12 = 2 * i11 + (this.flag ? 1 : 0);
      int i13 = i12;
      float[] fs = this.rasterize(this.area, i12, i12);
      float[] fs2 = fs;
      if (this.doubleValue2 > 0.0) {
         Area area6 = new Area(this.area);
         area6.add(new Area(new BasicStroke((float)(2.0 * this.doubleValue2), 1, 1).createStrokedShape(this.area)));
         fs2 = this.rasterize(area6, i12, i12);
      }

      int[] is = new int[i12 * i12 * 2];

      for (int i14 = 0; i14 < i12 * i13; i14++) {
         int i15 = toByte(fs[i14]);
         int i16 = Math.max(i15, toByte(fs2[i14]));
         is[i14] = i15 << 24 | 16777215;
         is[i12 * i13 + i14] = i16 - i15 << 24 | 16777215;
      }

      return new CrosshairShape.Snapshot(i12, i13, d27, is);
   }

   private static int toByte(float f) {
      return Math.round(Math.clamp(f, 0.0F, 1.0F) * 255.0F);
   }

   private float[] rasterize(Area area7, int i17, int i18) {
      AffineTransform affineTransform = new AffineTransform();
      affineTransform.translate(i17 / 2.0, i18 / 2.0);
      affineTransform.scale(this.drawing.scale, this.drawing.scale);
      PathIterator pathIterator2 = area7.getPathIterator(affineTransform, 0.02);
      int i19 = pathIterator2.getWindingRule() == 0 ? 1 : 0;
      ArrayList list = new ArrayList();
      double[] ds4 = new double[6];
      double d29 = 0.0;
      double d30 = 0.0;
      double d31 = 0.0;

      for (double d32 = 0.0; !pathIterator2.isDone(); pathIterator2.next()) {
         switch (pathIterator2.currentSegment(ds4)) {
            case 0:
               d29 = d31 = ds4[0];
               d30 = d32 = ds4[1];
               break;
            case 1:
               addSegments(list, d31, d32, ds4[0], ds4[1]);
               d31 = ds4[0];
               d32 = ds4[1];
               break;
            case 2:
            case 3:
            default:
               throw new IllegalStateException("Unflattened crosshair segment");
            case 4:
               addSegments(list, d31, d32, d29, d30);
               d31 = d29;
               d32 = d30;
         }
      }

      float[] fs3 = new float[i17 * i18];
      double[] ds5 = new double[list.size()];
      int[] is2 = new int[list.size()];
      Integer[] integers = new Integer[list.size()];

      for (int i20 = 0; i20 < i18 * 8; i20++) {
         double d33 = (i20 + 0.5) / 8.0;
         int i21 = 0;

         for (double[] ds6 : (Iterable<double[]>) (Iterable<?>) list) {
            if (!(d33 < ds6[1]) && !(d33 >= ds6[3])) {
               ds5[i21] = ds6[0] + (d33 - ds6[1]) / (ds6[3] - ds6[1]) * (ds6[2] - ds6[0]);
               is2[i21] = (int)ds6[4];
               integers[i21] = i21++;
            }
         }

         if (i21 >= 2) {
            Arrays.sort(integers, 0, i21, (arg, arg2) -> java.lang.Double.compare(ds5[arg], ds5[arg2]));
            int i24 = 0;
            int i25 = i20 / 8 * i17;

            for (int i22 = 0; i22 < i21 - 1; i22++) {
               i24 += is2[integers[i22]];
               int i23 = i19 != 0 ? ((i24 & 1) != 0 ? 1 : 0) : (i24 != 0 ? 1 : 0);
               if (i23 != 0) {
                  rasterizeLine(fs3, i25, i17, ds5[integers[i22]], ds5[integers[i22 + 1]]);
               }
            }
         }
      }

      return fs3;
   }

   private static void addSegments(List<double[]> list2, double d34, double d35, double d36, double d37) {
      if (d35 != d37) {
         list2.add(d35 < d37 ? new double[]{d34, d35, d36, d37, 1.0} : new double[]{d36, d37, d34, d35, -1.0});
      }
   }

   private static void rasterizeLine(float[] fs4, int i26, int i27, double d38, double d39) {
      d38 = Math.max(0.0, d38);
      d39 = Math.min((double)i27, d39);
      if (!(d39 <= d38)) {
         float f2 = 0.125F;
         int i28 = (int)d38;
         int i29 = Math.min(i27 - 1, (int)Math.ceil(d39) - 1);

         for (int i30 = i28; i30 <= i29; i30++) {
            fs4[i26 + i30] = fs4[i26 + i30] + (float)(Math.min(d39, (double)(i30 + 1)) - Math.max(d38, (double)i30)) * f2;
         }
      }
   }

   public record Drawing(String style, int size, int thickness, boolean outline, double scale, CrosshairDrawingCodec drawing) {
      public Drawing(String style, int size, int thickness, boolean outline, double scale, CrosshairDrawingCodec drawing) {
         if (CrosshairShape.STRINGS.contains(style)
            && size >= 2
            && size <= 24
            && thickness >= 1
            && thickness <= 5
            && scale >= 0.5
            && scale <= 8.0
            && (!"Draw Your Own".equals(style) || drawing != null)) {
            if (!"Draw Your Own".equals(style)) {
               drawing = null;
            }

            this.style = style;
            this.size = size;
            this.thickness = thickness;
            this.outline = outline;
            this.scale = scale;
            this.drawing = drawing;
         } else {
            throw new IllegalArgumentException("Invalid crosshair geometry");
         }
      }

      public Drawing(String text4, int i31, int i32, boolean flag4, double d40) {
         this(text4, i31, i32, flag4, d40, "Draw Your Own".equals(text4) ? CrosshairDrawingCodec.INSTANCE2 : null);
      }
   }

   public record Snapshot(int width, int height, double scale, int[] pixels) {
   }
}
