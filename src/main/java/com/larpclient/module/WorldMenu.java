package com.larpclient.module;

import com.larpclient.AnimatedValue;
import com.larpclient.ClickGuiLayout;
import com.larpclient.ClickGuiScreen;
import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.GuiIcons;
import com.larpclient.GuiScaleScope;
import com.larpclient.GuiTextureDrawing;
import com.larpclient.GuiTheme;
import com.larpclient.GuiWarp;
import com.larpclient.HudEditorScreen;
import com.larpclient.RenderCamera;
import com.larpclient.WorldMenuCamera;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.Window;
import net.minecraft.util.Util;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Matrix4f;

public final class WorldMenu extends Module {
   private static WorldMenu worldMenu;
   private final ModeSetting placement = this.addSetting(
      new ModeSetting("Placement", "Pinned stays where you leave it and closes once you walk away; Follow moves along with you", "Pinned", "Pinned", "Follow")
   );
   private final NumberSetting closeDistance = this.addSetting(
      new NumberSetting("Close Distance", "A pinned menu closes once you are this many blocks from it", 15.0, 4.0, 48.0, 1.0)
   );
   private final NumberSetting menuHeight = this.addSetting(
      new NumberSetting("Menu Height", "Share of your view the menu fills when it opens in front of you, in percent", 50.0, 30.0, 90.0, 1.0)
   );
   private final NumberSetting panelSize = this.addSetting(new NumberSetting("Panel Size", "Height of the menu panel in blocks", 1.5, 0.5, 4.0, 0.1));
   private static final double DOUBLE_VALUE = 0.5;
   private static final double z = 16.0;
   private static final long LONG_VALUE = 50000000L;
   private static final long LONG_VALUE2 = 250L;
   private static final int INT_VALUE = 76;
   private static final int INT_VALUE2 = 6;
   private static final int INT_VALUE3 = 9;
   private static final int INT_VALUE4 = 16;
   private static final int INT_VALUE5 = 9;
   private static final int INT_VALUE6 = 16;
   private static final int INT_VALUE7 = 22;
   private WorldMenuCamera.View view;
   private Object lock;
   private ClickGuiScreen clickGuiScreen;
   private ClickGuiScreen clickGuiScreen2;
   private Vec3d vec3d;
   private boolean flag;
   private double doubleValue;
   private double doubleValue2;
   private int intValue;
   private double doubleValue3;
   private double x;
   private long longValue;
   private int intValue2 = -1;
   private WorldMenu.Snapshot snapshot;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue2 = new AnimatedValue(0.0);
   private double doubleValue4 = 1.0;
   private long longValue2;

   public WorldMenu() {
      super("World Menu", "Opens the ClickGUI on a panel in the world while you keep playing", Category.RENDER, -1);
      worldMenu = this;
   }

   public static WorldMenu getWorldMenu() {
      return worldMenu;
   }

   @Override
   public String getDisplayName() {
      return "3D Click UI";
   }

   private boolean isReady() {
      MinecraftClient client2 = getMc();
      return this.isRuntimeActive() && client2.player != null && client2.world != null && client2.gameRenderer.getCamera().isReady();
   }

   private boolean isCursorFree() {
      MinecraftClient client3 = getMc();
      return client3.currentScreen == null && client3.getOverlay() == null && client3.mouse.isCursorLocked();
   }

   private double panelDistance(ClickGuiScreen clickGuiScreen3) {
      double[] ds = clickGuiScreen3.bounds();
      return this.panelSize.getValue() / Math.max(1.0, ds[3] - ds[1]);
   }

   private GuiWarp.CurvedWarp warpFor(ClickGuiScreen clickGuiScreen4, WorldMenuCamera.View view2) {
      Camera camera = getMc().gameRenderer.getCamera();
      Vec3d vec = camera.getCameraPos();
      return WorldMenuCamera.warp(
         view2,
         this.panelDistance(clickGuiScreen4),
         clickGuiScreen4.width / 2.0,
         clickGuiScreen4.height / 2.0,
         vec.x,
         vec.y,
         vec.z,
         RenderCamera.viewProjection(new Matrix4f()),
         clickGuiScreen4.width,
         clickGuiScreen4.height
      );
   }

   private static double panelScale(ClickGuiScreen clickGuiScreen5, GuiWarp.CurvedWarp curvedWarp) {
      double[] ds2 = clickGuiScreen5.bounds();
      double[] ds3 = curvedWarp.bounds(ds2[0], ds2[1], ds2[2], ds2[3]);
      if (ds3[0] == -10000.0) {
         return 0.0;
      } else {
         double d = RenderCamera.getZ();
         double d2 = getMc().options.getFov().getValue().intValue();
         double d3 = d > 1.0 && d < 179.0 && d2 > 1.0 && d2 < 179.0
            ? Math.tan(Math.toRadians(d) / 2.0) / Math.tan(Math.toRadians(d2) / 2.0)
            : 1.0;
         return (ds3[3] - ds3[1]) / Math.max(1, clickGuiScreen5.height) * d3;
      }
   }

   private double maxDistance() {
      return this.placement.is("Pinned") ? Math.clamp(this.closeDistance.getValue() - 1.0, 0.5, 16.0) : 16.0;
   }

   public static boolean checkReplaced(ClickGuiScreen clickGuiScreen6) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu2 = worldMenu;
         return worldMenu2 != null && worldMenu2.isReplaced(clickGuiScreen6);
      } else {
         return false;
      }
   }

   private boolean isReplaced(ClickGuiScreen clickGuiScreen7) {
      if (!this.isReady()) {
         return false;
      } else if (clickGuiScreen7 == this.clickGuiScreen) {
         return true;
      } else if (clickGuiScreen7.getScreen() != null) {
         return false;
      } else {
         if (this.clickGuiScreen != null) {
            this.detach("a new window replaced it");
         }

         this.clickGuiScreen2 = null;
         this.clickGuiScreen = clickGuiScreen7;
         this.reset();
         Window window2 = getMc().getWindow();
         clickGuiScreen7.init(window2.getScaledWidth(), window2.getScaledHeight());
         this.pinToView(clickGuiScreen7);
         return true;
      }
   }

   private void pinToView(ClickGuiScreen clickGuiScreen8) {
      Camera camera2 = getMc().gameRenderer.getCamera();
      Vec3d vec2 = camera2.getCameraPos();
      WorldMenuCamera.View view3 = WorldMenuCamera.view(vec2.x, vec2.y, vec2.z, camera2.getYaw(), camera2.getPitch(), 1.0);
      double d4 = panelScale(clickGuiScreen8, this.warpFor(clickGuiScreen8, view3));
      double d5 = d4 > 0.0 ? Math.clamp(d4 / (this.menuHeight.getValue() / 100.0), 0.5, 16.0) : 2.0;
      this.view = WorldMenuCamera.view(vec2.x, vec2.y, vec2.z, camera2.getYaw(), camera2.getPitch(), d5);
      this.lock = getMc().world;
      this.vec3d = vec2;
      this.animatedValue.snapTo(1.0);
      this.doubleValue4 = 1.0;
      this.longValue2 = 0L;
      ClientLog.debug(
         "GUI",
         "World Menu opened in the world, {} blocks ahead, yaw {}, pitch {}, {}",
         format(d5),
         Math.round(this.view.yaw()),
         Math.round(this.view.pitch()),
         this.placement.is("Pinned") ? "closes beyond " + this.closeDistance.getValue().intValue() + " blocks" : "following"
      );
   }

   private double cameraDistance() {
      if (this.view == null) {
         return 0.0;
      } else {
         Vec3d vec3 = getMc().gameRenderer.getCamera().getCameraPos();
         return this.view.distance(vec3.x, vec3.y, vec3.z);
      }
   }

   private static String format(double d6) {
      return String.format(Locale.ROOT, "%.2f", d6);
   }

   public static boolean isActive() {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu3 = worldMenu;
         return worldMenu3 != null && worldMenu3.clickGuiScreen != null && worldMenu3.isReady();
      } else {
         return false;
      }
   }

   public static boolean closeWithKey() {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu4 = worldMenu;
         if (worldMenu4 != null && worldMenu4.clickGuiScreen != null && worldMenu4.isReady()) {
            ClientLog.debug("GUI", "World Menu closed with the menu key");
            worldMenu4.clickGuiScreen.close();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean close(ClickGuiScreen clickGuiScreen9) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu5 = worldMenu;
         return worldMenu5 != null && worldMenu5.closeFar(clickGuiScreen9);
      } else {
         return false;
      }
   }

   private boolean closeFar(ClickGuiScreen clickGuiScreen10) {
      if (clickGuiScreen10 != null && clickGuiScreen10 == this.clickGuiScreen) {
         this.clickGuiScreen = null;
         this.clickGuiScreen2 = clickGuiScreen10;
         this.reset();
         clickGuiScreen10.removed();
         ClientLog.debug("GUI", "World Menu closing {} blocks away", format(this.cameraDistance()));
         return true;
      } else {
         return false;
      }
   }

   private void detach(String text) {
      ClickGuiScreen clickGuiScreen11 = this.clickGuiScreen;
      this.clickGuiScreen = this.clickGuiScreen2 = null;
      this.reset();
      this.view = null;
      this.lock = null;
      this.vec3d = null;
      if (clickGuiScreen11 != null) {
         ClientLog.debug("GUI", "World Menu removed its panel ({})", text);

         try {
            clickGuiScreen11.removed();
         } catch (RuntimeException e) {
            ClientLog.warn("GUI", "World Menu window cleanup failed after {}: {}", text, e.toString());
         }
      }
   }

   private void reset() {
      this.intValue = 0;
      this.snapshot = null;
      this.flag = false;
   }

   @Override
   public void onTick() {
      ClickGuiScreen clickGuiScreen12 = this.clickGuiScreen;
      if (clickGuiScreen12 != null) {
         if (this.isReady() && this.lock == getMc().world) {
            clickGuiScreen12.tick();
            if (this.clickGuiScreen == clickGuiScreen12 && this.placement.is("Pinned") && this.snapshot == null) {
               double d7 = this.cameraDistance();
               double d8;
               if (((d8 = d7 - this.closeDistance.getValue()) == 0.0 ? 0 : (d8 < 0.0 ? -1 : 1)) > 0) {
                  ClientLog.debug(
                     "GUI", "World Menu closed: you are {} blocks from it, past Close Distance {}", format(d7), this.closeDistance.getValue().intValue()
                  );
                  clickGuiScreen12.close();
               }
            }
         } else {
            this.detach("left the level");
         }
      }
   }

   public static void render(DrawContext context, float f) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu6 = worldMenu;
         if (worldMenu6 != null) {
            worldMenu6.renderInWorld(context, f);
         }
      }
   }

   private void renderInWorld(DrawContext context2, float f2) {
      this.flag = false;
      ClickGuiScreen clickGuiScreen13 = this.clickGuiScreen != null ? this.clickGuiScreen : this.clickGuiScreen2;
      if (clickGuiScreen13 != null) {
         MinecraftClient client4 = getMc();
         if (!this.isReady() || this.view == null || this.lock != client4.world) {
            this.detach(this.isReady() ? "left the level" : "unavailable");
         } else if (clickGuiScreen13 == this.clickGuiScreen2 && clickGuiScreen13.isClosed()) {
            this.clickGuiScreen2 = null;
         } else {
            if (clickGuiScreen13.width != context2.getScaledWindowWidth() || clickGuiScreen13.height != context2.getScaledWindowHeight()) {
               if (clickGuiScreen13 != this.clickGuiScreen) {
                  this.clickGuiScreen2 = null;
                  return;
               }

               clickGuiScreen13.init(context2.getScaledWindowWidth(), context2.getScaledWindowHeight());
               ClientLog.debug("GUI", "World Menu window laid out again at {}x{}", clickGuiScreen13.width, clickGuiScreen13.height);
            }

            if (!client4.options.hudHidden && !(client4.currentScreen instanceof HudEditorScreen)) {
               Vec3d vec4 = client4.gameRenderer.getCamera().getCameraPos();
               if (this.placement.is("Follow") && this.vec3d != null && this.snapshot == null) {
                  this.view = new WorldMenuCamera.View(
                     this.view.x() + vec4.x - this.vec3d.x,
                     this.view.y() + vec4.y - this.vec3d.y,
                     this.view.z() + vec4.z - this.vec3d.z,
                     this.view.yaw(),
                     this.view.pitch()
                  );
               }

               this.vec3d = vec4;
               if (this.snapshot != null) {
                  this.updateProjection(clickGuiScreen13);
               }

               if (!this.view.faces(vec4.x, vec4.y, vec4.z)) {
                  this.animatedValue.snapTo(0.0);
               } else {
                  GuiWarp.CurvedWarp curvedWarp2 = this.warpFor(clickGuiScreen13, this.view);
                  double[] ds4 = clickGuiScreen13.bounds();
                  double[] ds5 = curvedWarp2.bounds(0.0, 0.0, clickGuiScreen13.width, Math.max((double)clickGuiScreen13.height, ds4[3] + 24.0));
                  if (!(ds5[2] < 0.0) && !(ds5[3] < 0.0) && !(ds5[0] > clickGuiScreen13.width) && !(ds5[1] > clickGuiScreen13.height)) {
                     long l = System.nanoTime();
                     if (l - this.longValue2 >= 50000000L) {
                        this.longValue2 = l;
                        this.doubleValue4 = this.hitDistance(clickGuiScreen13, vec4);
                     }

                     double d9 = this.animatedValue.value(this.doubleValue4, 160);
                     if (!(d9 < 0.01)) {
                        double[] ds6 = curvedWarp2.inverse(clickGuiScreen13.width / 2.0, clickGuiScreen13.height / 2.0);
                        int i = clickGuiScreen13 == this.clickGuiScreen && ds6[0] != -10000.0 ? 1 : 0;
                        this.flag = i != 0
                           && d9 > 0.5
                           && this.isCursorFree()
                           && clickGuiScreen13.isInside(ds6[0], ds6[1])
                           && !this.hasLineOfSight(clickGuiScreen13, ds6, vec4);
                        if (this.flag) {
                           this.doubleValue = ds6[0];
                           this.doubleValue2 = ds6[1];
                        }

                        if (i != 0 && this.intValue != 0 && this.snapshot == null && (ds6[0] != this.doubleValue3 || ds6[1] != this.x)) {
                           MouseInput mouseInput = new MouseInput(Integer.numberOfTrailingZeros(this.intValue), 0);
                           clickGuiScreen13.mouseDragged(new Click(ds6[0], ds6[1], mouseInput), ds6[0] - this.doubleValue3, ds6[1] - this.x);
                           this.doubleValue3 = ds6[0];
                           this.x = ds6[1];
                        }

                        int i4 = this.flag || i != 0 && this.intValue != 0 ? 1 : 0;
                        int i2 = i4 != 0 ? (int)Math.floor(ds6[0]) : -10000;
                        int i3 = i4 != 0 ? (int)Math.floor(ds6[1]) : -10000;
                        context2.createNewRootLayer();
                        GuiWarp.renderWarped(context2, curvedWarp2, false, () -> {
                           context2.createNewRootLayer();

                           try (GuiScaleScope guiScaleScope = GuiScaleScope.push(d9)) {
                              clickGuiScreen13.render(context2, i2, i3, f2);
                           }
                        });
                        context2.createNewRootLayer();
                     }
                  } else {
                     this.animatedValue.snapTo(0.0);
                  }
               }
            }
         }
      }
   }

   private boolean hasLineOfSight(ClickGuiScreen clickGuiScreen14, double[] ds7, Vec3d vec5) {
      HitResult hitResult = getMc().crosshairTarget;
      if (hitResult != null && hitResult.getType() != Type.MISS) {
         double d10 = this.panelDistance(clickGuiScreen14);
         double[] ds8 = this.view.point((ds7[0] - clickGuiScreen14.width / 2.0) * d10, (clickGuiScreen14.height / 2.0 - ds7[1]) * d10);
         return hitResult.getPos().distanceTo(vec5) < new Vec3d(ds8[0], ds8[1], ds8[2]).distanceTo(vec5);
      } else {
         return false;
      }
   }

   private void updateProjection(ClickGuiScreen clickGuiScreen15) {
      Camera camera3 = getMc().gameRenderer.getCamera();
      double[] ds9 = WorldMenuCamera.unproject(RenderCamera.viewProjection(new Matrix4f()), clickGuiScreen15.width / 2.0, clickGuiScreen15.height / 2.0, clickGuiScreen15.width, clickGuiScreen15.height);
      if (ds9 != null) {
         Vec3d vec6 = camera3.getCameraPos();
         this.view = WorldMenuCamera.viewFrom(vec6.x, vec6.y, vec6.z, ds9, this.snapshot.distance(), this.snapshot.right(), this.snapshot.up());
      }
   }

   private double hitDistance(ClickGuiScreen clickGuiScreen16, Vec3d vec7) {
      MinecraftClient client5 = getMc();
      double[] ds10 = clickGuiScreen16.bounds();
      double d11 = this.panelDistance(clickGuiScreen16);
      double d12 = clickGuiScreen16.width / 2.0;
      double d13 = clickGuiScreen16.height / 2.0;
      double d14 = (ds10[0] + ds10[2]) / 2.0;
      double d15 = (ds10[1] + ds10[3]) / 2.0;
      double d16 = (ds10[2] - ds10[0]) * 0.4;
      double d17 = (ds10[3] - ds10[1]) * 0.4;
      double[][] ds11 = new double[][]{
         {d14, d15}, {d14 - d16, d15 - d17}, {d14 + d16, d15 - d17}, {d14 - d16, d15 + d17}, {d14 + d16, d15 + d17}
      };
      int i5 = 0;

      for (double[] ds12 : ds11) {
         double[] ds13 = this.view.point((ds12[0] - d12) * d11, (d13 - ds12[1]) * d11);
         Vec3d vec8 = new Vec3d(ds13[0], ds13[1], ds13[2]);
         BlockHitResult blockHitResult = client5.world.raycast(new RaycastContext(vec7, vec8, ShapeType.VISUAL, FluidHandling.NONE, client5.player));
         if (blockHitResult.getType() == Type.MISS || blockHitResult.getPos().distanceTo(vec7) >= vec8.distanceTo(vec7) - 0.05) {
            i5++;
         }
      }

      return (double)i5 / ds11.length;
   }

   public static boolean mouseReleasedStatic(MouseInput mouseInput2, int i6) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu7 = worldMenu;
         return worldMenu7 != null && worldMenu7.mouseReleased(mouseInput2, i6);
      } else {
         return false;
      }
   }

   private boolean mouseReleased(MouseInput mouseInput3, int i7) {
      ClickGuiScreen clickGuiScreen17 = this.clickGuiScreen;
      int i8 = 1 << Math.clamp((long)mouseInput3.button(), 0, 30);
      if (i7 == 0) {
         if ((this.intValue & i8) == 0) {
            return false;
         } else {
            this.intValue &= ~i8;
            if (mouseInput3.button() == 0) {
               this.logView();
            }

            if (clickGuiScreen17 != null) {
               clickGuiScreen17.mouseReleased(new Click(this.doubleValue3, this.x, mouseInput3));
            }

            return getMc().currentScreen == null;
         }
      } else if (i7 != 1 || clickGuiScreen17 == null || !this.isReady() || !this.isCursorFree()) {
         return false;
      } else if (!this.flag) {
         if (clickGuiScreen17.isEditingModule()) {
            clickGuiScreen17.refreshSettings();
            ClientLog.debug("GUI", "World Menu typing ended by a click in the world");
         }

         return false;
      } else {
         long l2 = Util.getMeasuringTimeMs();
         int i9 = mouseInput3.button() == this.intValue2 && l2 - this.longValue < 250L ? 1 : 0;
         this.longValue = l2;
         this.intValue2 = mouseInput3.button();
         this.intValue |= i8;
         this.doubleValue3 = this.doubleValue;
         this.x = this.doubleValue2;
         clickGuiScreen17.mouseClicked(new Click(this.doubleValue, this.doubleValue2, mouseInput3), i9 != 0);
         return true;
      }
   }

   public static boolean isOpen() {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu8 = worldMenu;
         return worldMenu8 != null && worldMenu8.clickGuiScreen != null && (worldMenu8.flag || worldMenu8.intValue != 0) && worldMenu8.isCursorFree();
      } else {
         return false;
      }
   }

   public static boolean isReachable(double d18) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu9 = worldMenu;
         return worldMenu9 != null && worldMenu9.isInRange(d18);
      } else {
         return false;
      }
   }

   private boolean isInRange(double d19) {
      ClickGuiScreen clickGuiScreen18 = this.clickGuiScreen;
      if (clickGuiScreen18 == null || !this.isReady() || !this.isCursorFree()) {
         return false;
      } else if (this.snapshot != null) {
         this.snapshot = new WorldMenu.Snapshot(
            Math.clamp(this.snapshot.distance() * Math.pow(1.12, d19), 0.5, this.maxDistance()), this.snapshot.right(), this.snapshot.up()
         );
         return true;
      } else if (!this.flag) {
         return false;
      } else {
         clickGuiScreen18.mouseScrolled(this.doubleValue, this.doubleValue2, 0.0, d19);
         return true;
      }
   }

   private boolean isInputActive(ClickGuiScreen clickGuiScreen19) {
      return clickGuiScreen19 != null && clickGuiScreen19 == this.clickGuiScreen && this.isReady() && this.isCursorFree() && clickGuiScreen19.isEditingModule();
   }

   public static boolean isTyping() {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu10 = worldMenu;
         return worldMenu10 != null && worldMenu10.isInputActive(worldMenu10.clickGuiScreen);
      } else {
         return false;
      }
   }

   public static boolean keyPressed(int i10, KeyInput keyInput) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu11 = worldMenu;
         if (worldMenu11 != null && i10 != 0 && worldMenu11.isInputActive(worldMenu11.clickGuiScreen)) {
            if (keyInput.key() == 256) {
               worldMenu11.clickGuiScreen.focusSettings();
               ClientLog.debug("GUI", "World Menu typing ended with Escape");
            } else {
               worldMenu11.clickGuiScreen.keyPressed(keyInput);
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean charTyped(CharInput charInput) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu12 = worldMenu;
         if (worldMenu12 != null && worldMenu12.isInputActive(worldMenu12.clickGuiScreen)) {
            worldMenu12.clickGuiScreen.charTyped(charInput);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isWorldMenu(ClickGuiScreen clickGuiScreen20) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu13 = worldMenu;
         return worldMenu13 != null && clickGuiScreen20 != null && (clickGuiScreen20 == worldMenu13.clickGuiScreen || clickGuiScreen20 == worldMenu13.clickGuiScreen2) && worldMenu13.isReady();
      } else {
         return false;
      }
   }

   private static int[] panelBounds(ClickGuiLayout clickGuiLayout) {
      return new int[]{clickGuiLayout.left() + (clickGuiLayout.width() - 76) / 2, clickGuiLayout.top() + clickGuiLayout.height() + 9, 76, 6};
   }

   private static boolean isInsideBounds(ClickGuiLayout clickGuiLayout2, double d20, double d21) {
      int[] is2 = panelBounds(clickGuiLayout2);
      return d20 >= is2[0] - 16 && d20 < is2[0] + is2[2] + 16 && d21 >= is2[1] - 9 && d21 < is2[1] + is2[3] + 9;
   }

   private static int[] closeButtonBounds(ClickGuiLayout clickGuiLayout3) {
      int[] is3 = panelBounds(clickGuiLayout3);
      return new int[]{is3[0] + is3[2] + 22, is3[1] + is3[3] / 2 - 8, 16, 16};
   }

   private static boolean isOverClose(ClickGuiLayout clickGuiLayout4, double d22, double d23) {
      int[] is4 = closeButtonBounds(clickGuiLayout4);
      return d22 >= is4[0] - 4 && d22 < is4[0] + is4[2] + 4 && d23 >= is4[1] - 4 && d23 < is4[1] + is4[3] + 4;
   }

   public static boolean isInsidePanel(ClickGuiLayout clickGuiLayout5, double d24, double d25) {
      return isInsideBounds(clickGuiLayout5, d24, d25) || isOverClose(clickGuiLayout5, d24, d25);
   }

   public static void renderFrame(DrawContext context3, ClickGuiScreen clickGuiScreen21, ClickGuiLayout clickGuiLayout6, int i11, int i12) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu14 = worldMenu;
         if (worldMenu14 != null && isWorldMenu(clickGuiScreen21)) {
            worldMenu14.drawFrame(context3, clickGuiScreen21, clickGuiLayout6, i11, i12);
         }
      }
   }

   private void drawFrame(DrawContext context4, ClickGuiScreen clickGuiScreen22, ClickGuiLayout clickGuiLayout7, int i13, int i14) {
      int i15 = clickGuiScreen22 == this.clickGuiScreen ? 1 : 0;
      int i16 = i15 != 0 && this.snapshot != null ? 1 : 0;
      int i17 = i16 != 0 || i15 != 0 && isInsideBounds(clickGuiLayout7, i13, i14) ? 1 : 0;
      double d26 = this.animatedValue2.value(i17 != 0 ? 1.0 : 0.0, 180);
      int[] is5 = panelBounds(clickGuiLayout7);
      int i18 = is5[2] + (int)Math.round(18.0 * d26);
      int i19 = is5[0] - (i18 - is5[2]) / 2;
      int i20 = i16 != 0 ? GuiTheme.readableAccent(i19, GuiTheme.intValue13) : ColorMath.withAlpha(GuiTheme.intValue6, 0.34 + 0.42 * d26);
      GuiTextureDrawing.fillRounded(context4, i19, is5[1], i18, is5[3], is5[3] / 2, i20);
      int[] is6 = closeButtonBounds(clickGuiLayout7);
      int i21 = i15 != 0 && this.snapshot == null && isOverClose(clickGuiLayout7, i13, i14) ? 1 : 0;
      GuiTextureDrawing.fillRounded(
         context4, is6[0], is6[1], is6[2], is6[3], is6[2] / 2, i21 != 0 ? -1750963 : ColorMath.withAlpha(GuiTheme.intValue6, 0.16)
      );
      GuiIcons.drawIcon(context4, GuiIcons.icon("x"), is6[0] + 3, is6[1] + 3, is6[2] - 6, i21 != 0 ? -1 : ColorMath.withAlpha(GuiTheme.intValue6, 0.8));
   }

   public static boolean mouseClickedStatic(ClickGuiScreen clickGuiScreen23, double d27, double d28, int i22, ClickGuiLayout clickGuiLayout8) {
      if (worldMenu != null && worldMenu.isEnabled()) {
         WorldMenu worldMenu15 = worldMenu;
         return worldMenu15 != null && worldMenu15.mouseClicked(clickGuiScreen23, d27, d28, i22, clickGuiLayout8);
      } else {
         return false;
      }
   }

   private boolean mouseClicked(ClickGuiScreen clickGuiScreen24, double d29, double d30, int i23, ClickGuiLayout clickGuiLayout9) {
      if (i23 != 0 || clickGuiScreen24 != this.clickGuiScreen || !this.isReady()) {
         return false;
      } else if (isOverClose(clickGuiLayout9, d29, d30)) {
         ClientLog.debug("GUI", "World Menu closed with its X");
         clickGuiScreen24.close();
         return true;
      } else if (isInsideBounds(clickGuiLayout9, d29, d30) && this.flag) {
         double d31 = this.panelDistance(clickGuiScreen24);
         double d32 = (this.doubleValue - clickGuiScreen24.width / 2.0) * d31;
         double d33 = (clickGuiScreen24.height / 2.0 - this.doubleValue2) * d31;
         double[] ds14 = this.view.point(d32, d33);
         Vec3d vec9 = getMc().gameRenderer.getCamera().getCameraPos();
         double d34 = new Vec3d(ds14[0], ds14[1], ds14[2]).distanceTo(vec9);
         this.snapshot = new WorldMenu.Snapshot(Math.clamp(d34, 0.5, this.maxDistance()), d32, d33);
         ClientLog.debug("GUI", "World Menu grabbed {} blocks away", format(d34));
         return true;
      } else {
         return false;
      }
   }

   private void logView() {
      if (this.snapshot != null) {
         this.snapshot = null;
         ClientLog.debug(
            "GUI",
            "World Menu set down {} blocks away, yaw {}, pitch {}",
            format(this.cameraDistance()),
            this.view == null ? 0L : Math.round(this.view.yaw()),
            this.view == null ? 0L : Math.round(this.view.pitch())
         );
      }
   }

   @Override
   public void onEnable() {
      ClientLog.debug(
         "GUI",
         "World Menu active: placement={}, close distance={}, height={}%, size={}",
         this.placement.getValue(),
         this.closeDistance.getValue().intValue(),
         this.menuHeight.getValue().intValue(),
         this.panelSize.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.detach("turned off");
      this.animatedValue.snapTo(0.0);
   }

   private record Snapshot(double distance, double right, double up) {
   }
}
