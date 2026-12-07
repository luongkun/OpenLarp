package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.DebugProfiler;
import com.larpclient.GuiTextureDrawing;
import com.larpclient.RenderCamera;
import com.larpclient.ScreenProjection;
import com.larpclient.TextDrawing;
import com.larpclient.ThemeSettings;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BeehiveBlockEntity;
import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.ChiseledBookshelfBlockEntity;
import net.minecraft.block.entity.CrafterBlockEntity;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SmokerBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class StorageESP extends Module {
   private final BooleanSetting chests = this.addSetting(new BooleanSetting("Chests", "Highlight regular and trapped chests", true));
   private final BooleanSetting enderChests = this.addSetting(new BooleanSetting("Ender Chests", "Highlight ender chests", true));
   private final BooleanSetting shulkers = this.addSetting(new BooleanSetting("Shulkers", "Highlight shulker boxes", true));
   private final BooleanSetting barrels = this.addSetting(new BooleanSetting("Barrels", "Highlight barrels", false));
   private final BooleanSetting spawners = this.addSetting(new BooleanSetting("Spawners", "Highlight mob spawners", true));
   private final BooleanSetting hoppers = this.addSetting(new BooleanSetting("Hoppers", "Highlight hoppers", false));
   private final BooleanSetting furnaces = this.addSetting(new BooleanSetting("Furnaces", "Highlight furnaces", false));
   private final BooleanSetting blastFurnaces = this.addSetting(new BooleanSetting("Blast Furnaces", "Highlight blast furnaces", false));
   private final BooleanSetting smokers = this.addSetting(new BooleanSetting("Smokers", "Highlight smokers", false));
   private final BooleanSetting dispensers = this.addSetting(new BooleanSetting("Dispensers", "Highlight dispensers", false));
   private final BooleanSetting droppers = this.addSetting(new BooleanSetting("Droppers", "Highlight droppers", false));
   private final BooleanSetting crafters = this.addSetting(new BooleanSetting("Crafters", "Highlight crafters", false));
   private final BooleanSetting brewingStands = this.addSetting(new BooleanSetting("Brewing Stands", "Highlight brewing stands", false));
   private final BooleanSetting beehives = this.addSetting(new BooleanSetting("Beehives", "Highlight beehives", false));
   private final BooleanSetting decoratedPots = this.addSetting(new BooleanSetting("Decorated Pots", "Highlight decorated pots", false));
   private final BooleanSetting chiseledBookshelves = this.addSetting(new BooleanSetting("Chiseled Bookshelves", "Highlight chiseled bookshelves", false));
   private final BooleanSetting jukeboxes = this.addSetting(new BooleanSetting("Jukeboxes", "Highlight jukeboxes", false));
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Loaded storage scan radius", 64.0, 16.0, 128.0, 8.0));
   private final NumberSetting maxBlocks = this.addSetting(new NumberSetting("Max Blocks", "Nearest storage blocks drawn", 256.0, 16.0, 512.0, 16.0));
   private final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "Storage highlight style", "Filled", "Box", "Corners", "Filled"));
   private final BooleanSetting x = this.addSetting(new BooleanSetting("Labels", "Show storage names above highlighted blocks", true));
   private final NumberSetting labelRange = this.addSetting(
      new NumberSetting("Label Range", "Maximum name-tag distance, within the storage scan range", 128.0, 16.0, 128.0, 8.0)
   );
   private final NumberSetting maxLabels = this.addSetting(new NumberSetting("Max Labels", "Nearest storage name tags drawn", 64.0, 1.0, 128.0, 1.0));
   private final NumberSetting labelScale = this.addSetting(
      new NumberSetting("Label Scale", "Name-tag size on screen, the same at every distance", 1.0, 0.5, 2.0, 0.1)
   );
   private final BooleanSetting labelIcons = this.addSetting(new BooleanSetting("Label Icons", "Show the block item beside each storage name", true));
   private final BooleanSetting y = this.addSetting(new BooleanSetting("Hide Overlaps", "Skip farther name tags that would cover nearer ones", true));
   private final BooleanSetting boxes = this.addSetting(new BooleanSetting("Boxes", "Draw storage highlight boxes", true));
   private final BooleanSetting tracers = this.addSetting(new BooleanSetting("Tracers", "Draw lines to selected storage blocks", false));
   private final ModeSetting tracerOrigin = this.addSetting(
      new ModeSetting("Tracer Origin", "Start at the camera crosshair or player feet", "Crosshair", "Crosshair", "Feet")
   );
   private final NumberSetting tracerRange = this.addSetting(
      new NumberSetting("Tracer Range", "Maximum line distance, within scan range", 64.0, 16.0, 128.0, 8.0)
   );
   private final NumberSetting maxTracers = this.addSetting(new NumberSetting("Max Tracers", "Nearest selected storage lines drawn", 64.0, 1.0, 128.0, 1.0));
   private final ThemeSettings z = new ThemeSettings(var1x -> this.addSetting(var1x));
   private final List<BlockEntity> blockEntitys = new ArrayList<>();
   private final Map<Block, ItemStack> itemStackByBlock = new HashMap<>();
   private ClientWorld clientWorld;
   private int intValue;
   private static StorageESP storageESP;
   private static boolean flag;
   private static final int INT_VALUE = 16;
   private static final int INT_VALUE2 = 12;

   public StorageESP() {
      super("StorageESP", "Highlight storage blocks", Category.RENDER, -1);

      for (Setting setting : List.of(this.labelRange, this.maxLabels, this.labelScale, this.labelIcons, this.y)) {
         setting.visibleWhen(this.x::getValue);
      }

      for (Setting setting2 : List.of(this.tracerOrigin, this.tracerRange, this.maxTracers)) {
         setting2.visibleWhen(this.tracers::getValue);
      }

      this.mode.visibleWhen(this.boxes::getValue);
      this.z
         .bindVisibility(
            () -> this.boxes.getValue() || this.tracers.getValue() || this.x.getValue(),
            () -> this.boxes.getValue() || this.tracers.getValue(),
            () -> this.boxes.getValue() || this.tracers.getValue() || this.x.getValue(),
            () -> this.boxes.getValue() && this.mode.is("Filled")
         );

      for (Setting setting3 : this.styleSettings()) {
         ((BooleanSetting)setting3).onChanged(arg2 -> this.clear());
      }

      this.range.onChanged(arg2 -> this.clear());
      this.maxBlocks.onChanged(arg2 -> this.clear());
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)arg2 -> this.render());
      storageESP = this;
      if (!flag) {
         flag = true;
         HudElementRegistry.addLast(Identifier.of("larp-client", "storage_esp_labels"), (arg, arg2) -> storageESP.renderLabels(arg, arg2));
      }
   }

   @Override
   public void onEnable() {
      this.intValue = 0;
      this.blockEntitys.clear();
      this.clientWorld = null;
      ClientLog.debug("ESP", "StorageESP enabled; received loaded storage only, tracers={}", this.tracers.getValue());
   }

   @Override
   public void onDisable() {
      ClientLog.debug("ESP", "StorageESP cleanup; discarded {} cached blocks", this.blockEntitys.size());
      this.blockEntitys.clear();
      this.itemStackByBlock.clear();
      this.clientWorld = null;
   }

   public List<Setting<?>> styleSettings() {
      return List.of(
         this.chests,
         this.enderChests,
         this.shulkers,
         this.barrels,
         this.spawners,
         this.hoppers,
         this.furnaces,
         this.blastFurnaces,
         this.smokers,
         this.dispensers,
         this.droppers,
         this.crafters,
         this.brewingStands,
         this.beehives,
         this.decoratedPots,
         this.chiseledBookshelves,
         this.jukeboxes
      );
   }

   public List<Setting<?>> getRange() {
      return List.of(this.range, this.maxBlocks);
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.range, this.boxes, this.mode, this.x, this.tracers, this.tracerOrigin);
   }

   public List<Setting<?>> tracerSettings() {
      return List.of(this.maxBlocks, this.labelRange, this.maxLabels, this.tracerRange, this.maxTracers);
   }

   public List<Setting<?>> tracerOptions() {
      return List.of(this.tracers, this.tracerOrigin, this.tracerRange, this.maxTracers);
   }

   public List<Setting<?>> getBoxes() {
      return List.of(this.boxes, this.mode);
   }

   public List<Setting<?>> colorSettings() {
      ArrayList list = new ArrayList<>(this.z.getColor());
      list.addAll(this.z.getLineWidth());
      list.addAll(this.z.getFillOpacity());
      list.addAll(List.of(this.labelScale, this.labelIcons, this.y));
      return List.copyOf(list);
   }

   private void clear() {
      this.intValue = 0;
      this.blockEntitys.clear();
   }

   public static Vec3d labelAnchor(Vec3d vec, Quaternionf rotation, Vec3d vec2, String text) {
      if (text.equals("Feet")) {
         return vec2.add(0.0, 0.1, 0.0);
      } else {
         Vector3f vec3 = new Vector3f(0.0F, 0.0F, -1.0F).rotate(rotation);
         return vec.add(vec3.x * 0.5, vec3.y * 0.5, vec3.z * 0.5);
      }
   }

   public List<Setting<?>> labelSettings() {
      return List.of(this.x, this.labelRange, this.maxLabels, this.labelScale, this.labelIcons, this.y);
   }

   public static String blockName(BlockEntity blockEntity) {
      return blockEntity.getCachedState().getBlock().getName().getString();
   }

   public static BlockPos chestPos(BlockEntity blockEntity2) {
      BlockState state = blockEntity2.getCachedState();
      return state.getBlock() instanceof ChestBlock && state.contains(ChestBlock.CHEST_TYPE) && state.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE
         ? ChestBlock.getPosInFrontOf(blockEntity2.getPos(), state)
         : null;
   }

   public static String labelFor(BlockEntity blockEntity3, boolean flag2) {
      return flag2 ? blockName(blockEntity3) + " x2" : blockName(blockEntity3);
   }

   public static String withDistance(String text2, double d) {
      String text3 = (int)d + "m";
      return text2 != null && !text2.isBlank() ? text2 + " · " + text3 : text3;
   }

   private boolean isTracked(BlockEntity blockEntity4) {
      if (blockEntity4 instanceof DropperBlockEntity) {
         return this.droppers.getValue();
      } else {
         return blockEntity4 instanceof DispenserBlockEntity
            ? this.dispensers.getValue()
            : blockEntity4 instanceof ChestBlockEntity && this.chests.getValue()
               || blockEntity4 instanceof EnderChestBlockEntity && this.enderChests.getValue()
               || blockEntity4 instanceof ShulkerBoxBlockEntity && this.shulkers.getValue()
               || blockEntity4 instanceof BarrelBlockEntity && this.barrels.getValue()
               || blockEntity4 instanceof MobSpawnerBlockEntity && this.spawners.getValue()
               || blockEntity4 instanceof HopperBlockEntity && this.hoppers.getValue()
               || blockEntity4 instanceof FurnaceBlockEntity && this.furnaces.getValue()
               || blockEntity4 instanceof BlastFurnaceBlockEntity && this.blastFurnaces.getValue()
               || blockEntity4 instanceof SmokerBlockEntity && this.smokers.getValue()
               || blockEntity4 instanceof CrafterBlockEntity && this.crafters.getValue()
               || blockEntity4 instanceof BrewingStandBlockEntity && this.brewingStands.getValue()
               || blockEntity4 instanceof BeehiveBlockEntity && this.beehives.getValue()
               || blockEntity4 instanceof DecoratedPotBlockEntity && this.decoratedPots.getValue()
               || blockEntity4 instanceof ChiseledBookshelfBlockEntity && this.chiseledBookshelves.getValue()
               || blockEntity4 instanceof JukeboxBlockEntity && this.jukeboxes.getValue();
      }
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         if (this.clientWorld != mc.world) {
            this.blockEntitys.clear();
            this.clientWorld = mc.world;
            this.intValue = 0;
         }

         int i4 = this.intValue++;
         if (i4 % 10 == 0) {
            this.blockEntitys.clear();
            int i = (int)Math.ceil(this.range.getValue() / 16.0) + 1;
            ChunkPos chunkPos = mc.player.getChunkPos();

            for (int i2 = chunkPos.x - i; i2 <= chunkPos.x + i; i2++) {
               for (int i3 = chunkPos.z - i; i3 <= chunkPos.z + i; i3++) {
                  WorldChunk worldChunk = mc.world.getChunkManager().getWorldChunk(i2, i3);
                  if (worldChunk != null) {
                     for (BlockEntity blockEntity5 : worldChunk.getBlockEntities().values()) {
                        if (!blockEntity5.isRemoved()
                           && this.isTracked(blockEntity5)
                           && mc.player.squaredDistanceTo(Vec3d.ofCenter(blockEntity5.getPos())) <= this.range.getValue() * this.range.getValue()) {
                           this.blockEntitys.add(blockEntity5);
                        }
                     }
                  }
               }
            }

            this.blockEntitys.sort(Comparator.comparingDouble(arg3 -> mc.player.squaredDistanceTo(Vec3d.ofCenter(arg3.getPos()))));
            if (this.blockEntitys.size() > this.maxBlocks.getValue().intValue()) {
               this.blockEntitys.subList(this.maxBlocks.getValue().intValue(), this.blockEntitys.size()).clear();
            }
         }
      }
   }

   private boolean isLoaded(BlockEntity blockEntity6) {
      if (!blockEntity6.isRemoved() && this.isTracked(blockEntity6)) {
         BlockPos pos = blockEntity6.getPos();
         WorldChunk worldChunk2 = mc.world.getChunkManager().getWorldChunk(pos.getX() >> 4, pos.getZ() >> 4);
         return worldChunk2 != null && worldChunk2.getBlockEntities().get(pos) == blockEntity6;
      } else {
         return false;
      }
   }

   private Box boxOf(BlockEntity blockEntity7) {
      BlockPos pos2 = blockEntity7.getPos();
      VoxelShape voxelShape = blockEntity7.getCachedState().getOutlineShape(mc.world, pos2);
      return (voxelShape.isEmpty() ? new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : voxelShape.getBoundingBox()).offset(pos2).expand(0.003);
   }

   private int colorFor(BlockEntity blockEntity8, double d2) {
      int i5 = blockEntity8 instanceof MobSpawnerBlockEntity
         ? -943189
         : (blockEntity8 instanceof EnderChestBlockEntity ? -5071873 : (blockEntity8 instanceof ShulkerBoxBlockEntity ? -1400362 : -1521772));
      return this.z.colorFor(i5, d2, this.range.getValue(), 1.0, blockEntity8.getPos().hashCode());
   }

   private void render() {
      if (this.isEnabled() && this.isRuntimeActive() && this.isInGame() && this.clientWorld == mc.world) {
         try {
            int i6 = 0;
            int i7 = 0;
            Camera camera2 = mc.gameRenderer.getCamera();
            Vec3d vec4 = this.tracers.getValue()
               ? labelAnchor(camera2.getCameraPos(), camera2.getRotation(), mc.player.getEntityPos(), this.tracerOrigin.getValue())
               : null;

            for (BlockEntity blockEntity9 : this.blockEntitys) {
               if (this.isLoaded(blockEntity9)) {
                  double d3 = mc.player.getEntityPos().distanceTo(Vec3d.ofCenter(blockEntity9.getPos()));
                  if (!(d3 >= this.range.getValue())) {
                     if (i6++ >= this.maxBlocks.getValue().intValue()) {
                        break;
                     }

                     Box box = this.boxOf(blockEntity9);
                     int i8 = this.colorFor(blockEntity9, d3);
                     if (this.boxes.getValue()) {
                        this.z.drawBox(box, this.mode.getValue(), i8);
                     }

                     if (vec4 != null && d3 <= this.tracerRange.getValue() && i7++ < this.maxTracers.getValue().intValue() && i8 >>> 24 != 0) {
                        this.z.line(vec4, box.getCenter(), i8);
                     }
                  }
               }
            }
         } catch (RuntimeException e) {
            ClientLog.errorOnce("ESP", "Storage overlay failed", e);
         }
      }
   }

   private void renderLabels(DrawContext context, RenderTickCounter renderTickCounter) {
      if (this.x.getValue() && this.isRuntimeActive() && this.isInGame() && this.clientWorld == mc.world && !mc.options.hudHidden) {
         long l = DebugProfiler.startTimer();

         try {
            Camera camera3 = mc.gameRenderer.getCamera();
            Vec3d vec5 = camera3.getCameraPos();
            Matrix4f matrix = RenderCamera.viewProjection(new Matrix4f());
            Vector3f vec6 = camera3.getRotation().transform(new Vector3f(0.0F, 1.0F, 0.0F));
            int i9 = mc.getWindow().getScaledWidth();
            int i10 = mc.getWindow().getScaledHeight();
            byte b = 0;
            float f = this.labelScale.getValue().floatValue();
            int i11 = this.maxLabels.getValue().intValue();
            HashSet set = new HashSet();
            ArrayList<float[]> list2 = new ArrayList<>();
            ArrayList list3 = new ArrayList();

            for (BlockEntity blockEntity10 : this.blockEntitys) {
               if (list3.size() >= i11) {
                  break;
               }

               if (this.isLoaded(blockEntity10)) {
                  BlockPos pos3 = blockEntity10.getPos();
                  double d4 = mc.player.getEntityPos().distanceTo(Vec3d.ofCenter(pos3));
                  if (!(d4 >= this.range.getValue()) && !(d4 > this.labelRange.getValue())) {
                     BlockPos pos4 = chestPos(blockEntity10);
                     Box box2 = this.boxOf(blockEntity10);
                     if (pos4 != null) {
                        if (set.contains(pos4)) {
                           continue;
                        }

                        if (mc.world.getBlockEntity(pos4) instanceof ChestBlockEntity chestBlockEntity && this.isLoaded(chestBlockEntity)) {
                           box2 = box2.union(this.boxOf(chestBlockEntity));
                        } else {
                           pos4 = null;
                        }
                     }

                     set.add(pos3);
                     Vec3d vec7 = new Vec3d((box2.minX + box2.maxX) / 2.0, box2.maxY + 0.25, (box2.minZ + box2.maxZ) / 2.0);
                     ScreenProjection.Point point = ScreenProjection.projectPoint(vec7, vec5, matrix, vec6, i9, i10, b != 0);
                     if (point != null) {
                        int i12 = this.colorFor(blockEntity10, d4);
                        double d5 = (i12 >>> 24) / 255.0;
                        if (!(d5 < 0.03) && (this.z.isY() || !this.isVisible(vec5, vec7, pos3, pos4))) {
                           String text4 = blockEntity10 instanceof MobSpawnerBlockEntity mobSpawnerBlockEntity ? this.spawnerLabel(mobSpawnerBlockEntity) : null;
                           String text6 = TextDrawing.truncateFont(labelFor(blockEntity10, pos4 != null), 160, TextDrawing.Font.MEDIUM);
                           String text5 = withDistance(text4, d4);
                           ItemStack stack = this.labelIcons.getValue() ? this.iconFor(blockEntity10) : ItemStack.EMPTY;
                           int i13 = 7
                              + (stack.isEmpty() ? 0 : 16)
                              + TextDrawing.measure(text6, TextDrawing.Font.MEDIUM)
                              + 6
                              + TextDrawing.regularWidth(text5)
                              + 6;
                           float f2 = point.x() - i13 * f / 2.0F;
                           float f3 = point.y() - 16.0F * f;
                           float[] fs = new float[]{f2, f3, f2 + i13 * f, f3 + 16.0F * f};
                           if (!this.y.getValue()
                              || !list2.stream()
                                 .anyMatch(
                                    arg4 -> fs[0] < arg4[2] + 1.0F
                                       && fs[2] + 1.0F > arg4[0]
                                       && fs[1] < arg4[3] + 1.0F
                                       && fs[3] + 1.0F > arg4[1]
                                 )) {
                              list2.add(fs);
                              list3.add(new StorageESP.Snapshot(point.x(), point.y(), i13, text6, text5, stack, i12, d5));
                           }
                        }
                     }
                  }
               }
            }

            for (int i14 = list3.size() - 1; i14 >= 0; i14--) {
               this.drawLabel(context, (StorageESP.Snapshot)list3.get(i14), f);
            }
         } catch (RuntimeException e2) {
            ClientLog.errorOnce("ESP", "Storage name tags failed", e2);
         } finally {
            DebugProfiler.addSample("StorageESP labels", l);
         }
      }
   }

   private void drawLabel(DrawContext context2, StorageESP.Snapshot snapshot, float f4) {
      context2.getMatrices().pushMatrix();

      try {
         context2.getMatrices().translate(snapshot.x(), snapshot.y()).scale(f4).translate(-snapshot.width() / 2.0F, -16.0F);
         GuiTextureDrawing.fill(context2, 0, 0, snapshot.width(), 16, ColorMath.fade(-435154666, snapshot.alpha()));
         GuiTextureDrawing.fill(context2, 0, 0, 2, 16, snapshot.color());
         int i15 = 7;
         if (!snapshot.icon().isEmpty()) {
            if (snapshot.alpha() > 0.5) {
               context2.getMatrices().pushMatrix();
               context2.getMatrices().translate(i15, 2.0F).scale(0.75F);
               context2.drawItem(snapshot.icon(), 0, 0);
               context2.getMatrices().popMatrix();
            }

            i15 += 16;
         }

         TextDrawing.draw(context2, snapshot.name(), i15, 4, ColorMath.fade(-854792, snapshot.alpha()), TextDrawing.Font.MEDIUM);
         i15 += TextDrawing.measure(snapshot.name(), TextDrawing.Font.MEDIUM) + 6;
         TextDrawing.drawText(context2, snapshot.detail(), i15, 4, ColorMath.fade(-6511697, snapshot.alpha()));
      } finally {
         context2.getMatrices().popMatrix();
      }
   }

   private boolean isVisible(Vec3d vec8, Vec3d vec9, BlockPos pos5, BlockPos pos6) {
      BlockHitResult blockHitResult = mc.world.raycast(new RaycastContext(vec8, vec9, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
      return blockHitResult.getType() != Type.BLOCK ? false : !blockHitResult.getBlockPos().equals(pos5) && !blockHitResult.getBlockPos().equals(pos6);
   }

   private ItemStack iconFor(BlockEntity blockEntity11) {
      return this.itemStackByBlock.computeIfAbsent(blockEntity11.getCachedState().getBlock(), arg5 -> new ItemStack(arg5.asItem()));
   }

   private String spawnerLabel(MobSpawnerBlockEntity mobSpawnerBlockEntity2) {
      try {
         Entity entity2 = mobSpawnerBlockEntity2.getLogic().getRenderedEntity(mc.world, mobSpawnerBlockEntity2.getPos());
         return entity2 == null ? null : entity2.getType().getName().getString();
      } catch (RuntimeException e3) {
         ClientLog.errorOnce("ESP", "Spawner mob name unavailable; tag shows the block name", e3);
         return null;
      }
   }

   private record Snapshot(float x, float y, int width, String name, String detail, ItemStack icon, int color, double alpha) {
   }
}
