package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.larpclient.module.FakeSpawner;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen.CreativeScreenHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class FakeSpawnerController {
   private static final FakeSpawnerController INSTANCE = new FakeSpawnerController();
   private static final int INT_VALUE = 45;
   private static final String TEXT = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀsᴛᴜᴠᴡxʏᴢ";
   private static final long LONG_VALUE = 1800L;
   private static final long LONG_VALUE2 = 650L;
   private static final int INT_VALUE2 = 64648;
   private static final int INT_VALUE3 = 16711680;
   private static final double DOUBLE_VALUE = 75.0;
   private final Map<Long, Long> longByLong = new HashMap<>();
   private final Map<Long, Map<Item, Integer>> mapByLong = new HashMap<>();
   private final Map<Long, Integer> integerByLong = new ConcurrentHashMap<>();
   private final Set<Long> longSet = ConcurrentHashMap.newKeySet();
   private final Map<Long, FakeSpawnerController.Snapshot> snapshotByLong = new HashMap<>();
   private final Map<Long, Deque<FakeSpawnerController.HiddenStack>> dequeByLong = new HashMap<>();
   private final Map<Integer, ItemStack> itemStackByInteger = new HashMap<>();
   private final Map<Long, FakeSpawnerController.PosUntilMs> posUntilMsByLong = new HashMap<>();
   private volatile Map<Long, MobSpawnerBlockEntity> mobSpawnerBlockEntityByLong = new ConcurrentHashMap<>();
   private final Long2ObjectMap<List<MobSpawnerBlockEntity>> long2ObjectMap = new Long2ObjectOpenHashMap();
   private final Map<Long, Long> longByLong2 = new HashMap<>();
   private final Map<Long, Float> floatByLong = new HashMap<>();
   private final Map<Long, Integer> integerByLong2 = new HashMap<>();
   private int intValue;
   private final Set<Integer> integerSet = new HashSet<>();
   private final Map<Integer, FakeSpawnerController.Snapshot2> snapshot2ByInteger = new HashMap<>();
   private BlockPos blockPos;
   private int z = -1;
   private final Map<Long, Integer> integerByLong3 = new HashMap<>();
   private final Map<Long, Double> doubleByLong = new HashMap<>();
   private final Map<Long, Integer> integerByLong4 = new ConcurrentHashMap<>();
   private final Set<Long> longSet2 = new HashSet<>();
   private final Map<Item, Double> doubleByItem = new HashMap<>();
   private final Set<Long> longSet3 = ConcurrentHashMap.newKeySet();
   private volatile World world;
   private ClientPlayerEntity clientPlayerEntity;
   private Item x;
   private String text;
   private volatile Map<Item, SpawnerEntityCatalog> spawnerEntityCatalogByItem = Map.of();
   private volatile LongSet longSet4 = LongSets.EMPTY_SET;
   private volatile LongSet longSet5 = LongSets.EMPTY_SET;
   private final Map<Long, Long> longByLong3 = new ConcurrentHashMap<>();
   private final Map<Long, SpawnerEntityCatalog> spawnerEntityCatalogByLong = new ConcurrentHashMap<>();
   private final Map<Long, FakeSpawnerController.Snapshot5> snapshot5ByLong = new HashMap<>();
   private final List<JsonElement> jsonElements = new ArrayList<>();
   private String text2;
   private boolean y = true;
   private long longValue;
   private long longValue2;
   private long longValue3;
   private long longValue4;
   private long longValue5;
   private long longValue6;
   private final Set<ItemStack> itemStackSet = Collections.newSetFromMap(new IdentityHashMap<>());
   private final Set<ItemStack> itemStackSet2 = Collections.newSetFromMap(new WeakHashMap<>());
   private Hand hand;
   private int intValue2 = -1;
   private int intValue3 = -1;
   private final Set<Long> longSet6 = ConcurrentHashMap.newKeySet();
   private long longValue7;

   private static Path getPath() {
      return FabricLoader.getInstance().getConfigDir().resolve("larp-client/fake-spawner-piles.json");
   }

   void snapshotInventory(Inventory inventory2) {
      this.itemStackSet.clear();
      this.itemStackSet2.clear();

      for (int i = 0; i < inventory2.size(); i++) {
         ItemStack stack2 = inventory2.getStack(i);
         if (!stack2.isEmpty()) {
            this.itemStackSet.add(stack2);
         }
      }
   }

   public ItemStack debugStack(ItemStack stack3, ItemStack stack4) {
      if (!stack4.isEmpty() && (this.itemStackSet.contains(stack3) || this.itemStackSet2.contains(stack3))) {
         this.itemStackSet2.add(stack4);
         if (Boolean.getBoolean("larp.debug")) {
            this.longValue5++;
         }
      }

      return stack4;
   }

   public void refreshInventory() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.isOnThread() && client2.player != null) {
         this.snapshotInventory(client2.player.getInventory());
         if (!client2.player.currentScreenHandler.getCursorStack().isEmpty()) {
            this.itemStackSet.add(client2.player.currentScreenHandler.getCursorStack());
         }

         VisualInventory.markDirty();
      }
   }

   public void markDirtyDebug() {
      this.markDirty();
      if (Boolean.getBoolean("larp.debug")) {
         this.longValue2++;
      }
   }

   public void countRenders(int i2, int i3) {
      if (Boolean.getBoolean("larp.debug")) {
         this.longValue3 += i2;
         this.longValue4 += i3;
      }
   }

   public boolean isHoldingSpawner(ItemStack stack5) {
      if (!this.isActive()) {
         return false;
      } else {
         ClientPlayerEntity player2 = MinecraftClient.getInstance().player;
         return player2 != null
            && (
               stack5 == player2.getMainHandStack() && this.isHiddenIndex(player2.getInventory().getSelectedSlot())
                  || stack5 == player2.getOffHandStack() && this.isHiddenIndex(40)
            );
      }
   }

   public void cleanup() {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (client3 != null && !client3.isOnThread()) {
         throw new IllegalStateException("Fake spawner reset must run on the client thread");
      } else {
         this.saveState();
         FakeSpawnerTransaction.finish("controller cleanup");
         VisualInventory.reset();
         this.itemStackSet.clear();
         this.itemStackSet2.clear();
         this.mobSpawnerBlockEntityByLong = new ConcurrentHashMap<>();
         this.long2ObjectMap.clear();
         this.longSet4 = LongSets.EMPTY_SET;
         this.longSet5 = LongSets.EMPTY_SET;
         this.world = null;
         this.z = -1;
         this.hand = null;
         this.intValue3 = -1;
         this.integerByLong2.clear();
         this.intValue = 0;
         this.longSet6.clear();
         this.integerSet.clear();
         this.snapshot2ByInteger.clear();
         this.integerByLong3.clear();
         this.doubleByLong.clear();
         this.integerByLong4.clear();
         this.longSet2.clear();
         this.doubleByItem.clear();
         this.longSet3.clear();

         for (Long longValue8 : new ArrayList<>(this.floatByLong.keySet())) {
            this.clearBreakAnimation(BlockPos.fromLong(longValue8));
         }

         int i4 = this.integerByLong.isEmpty() && this.longSet.isEmpty() ? 0 : 1;
         this.integerByLong.clear();
         this.spawnerEntityCatalogByLong.clear();
         this.snapshot5ByLong.clear();
         this.jsonElements.clear();
         this.text2 = null;
         this.longSet.clear();
         this.longByLong.clear();
         this.mapByLong.clear();
         this.snapshotByLong.clear();
         this.dequeByLong.clear();
         this.itemStackByInteger.clear();

         for (long l : this.longByLong3.keySet()) {
            this.rerender(BlockPos.fromLong(l));
         }

         this.longByLong3.clear();
         this.longSet5 = LongSets.EMPTY_SET;
         this.posUntilMsByLong.clear();
         this.floatByLong.clear();
         this.longByLong2.clear();
         this.blockPos = null;
         this.clientPlayerEntity = null;
         this.x = null;
         if (client3 != null) {
            if (client3.currentScreen instanceof SpawnerLootScreen || client3.currentScreen instanceof AuctionConfirmScreen) {
               client3.setScreen(null);
            }

            if (i4 != 0 && client3.world != null) {
               client3.worldRenderer.reload();
            }
         }
      }
   }

   private void assertMainThread() {
      MinecraftClient client4 = MinecraftClient.getInstance();
      if (client4 != null && !client4.isOnThread()) {
         throw new IllegalStateException("Fake spawner state must be updated on the client thread");
      } else {
         ClientWorld world2 = client4 == null ? null : client4.world;
         ClientPlayerEntity player3 = client4 == null ? null : client4.player;
         Item item3 = this.getItem();
         if (world2 != this.world || player3 != this.clientPlayerEntity || !this.spawnerName().equals(this.text) || !this.isActive()) {
            this.cleanup();
            this.world = world2;
            this.clientPlayerEntity = player3;
            this.x = item3;
            this.text = this.spawnerName();
            HashMap map = new HashMap();
            FakeSpawner fakeSpawner = FakeSpawner.getFakeSpawner();
            if (fakeSpawner != null) {
               for (SpawnerEntityCatalog spawnerEntityCatalog : SpawnerEntityCatalog.values()) {
                  String text3 = fakeSpawner.itemAt(spawnerEntityCatalog.ordinal());
                  if (text3 != null && !text3.isBlank()) {
                     map.put(itemFromId(text3), spawnerEntityCatalog);
                  }
               }
            }

            this.spawnerEntityCatalogByItem = Map.copyOf(map);
            if (world2 != null && player3 != null && this.isActive()) {
               this.text2 = this.worldKey(client4);
               this.loadState();
               this.y = true;
            }
         }
      }
   }

   private String worldKey(MinecraftClient client5) {
      String text4 = client5.getCurrentServerEntry() != null
         ? client5.getCurrentServerEntry().address
         : (client5.getServer() != null ? "singleplayer:" + client5.getServer().getSavePath(WorldSavePath.ROOT).toAbsolutePath().normalize() : null);
      return text4 == null ? null : text4 + "|" + client5.world.getRegistryKey().getValue() + "|" + client5.player.getUuid();
   }

   private void loadState() {
      if (this.text2 != null) {
         this.readState(getPath());
      }
   }

   private void readState(Path path) {
      if (this.text2 != null && Files.exists(path)) {
         try {
            JsonObject json2 = FakeSpawnerStateStore.read(path);
            if (json2.has("quarantined") && json2.get("quarantined").isJsonObject() && json2.getAsJsonObject("quarantined").has(this.text2)) {
               for (JsonElement json3 : json2.getAsJsonObject("quarantined").getAsJsonArray(this.text2)) {
                  this.jsonElements.add(json3.deepCopy());
               }
            }

            if (!json2.has(this.text2)) {
               return;
            }

            int i7 = 0;

            for (JsonElement json4 : json2.getAsJsonArray(this.text2)) {
               try {
                  JsonObject json5 = json4.getAsJsonObject();
                  long l2 = json5.get("pos").getAsLong();
                  SpawnerEntityCatalog spawnerEntityCatalog2 = SpawnerEntityCatalog.valueOf(json5.get("kind").getAsString());
                  int i5 = json5.get("count").getAsInt();
                  long l3 = json5.get("placedAt").getAsLong();
                  ArrayList list = new ArrayList();

                  for (JsonElement json6 : json5.getAsJsonArray("backing")) {
                     JsonObject json7 = json6.getAsJsonObject();
                     list.add(
                        new FakeSpawnerController.Snapshot4(
                           json7.get("slot").getAsInt(), json7.get("item").getAsString(), json7.get("amount").getAsInt(), json7.get("reserved").getAsInt()
                        )
                     );
                  }

                  HashMap map2 = new HashMap();
                  if (json5.has("purchased")) {
                     for (Entry entry2 : json5.getAsJsonObject("purchased").entrySet()) {
                        int i6 = ((JsonElement)entry2.getValue()).getAsInt();
                        if (i6 > 0) {
                           map2.put((String)entry2.getKey(), i6);
                        }
                     }
                  }

                  if (i5 < 1 || i5 > 100000 || i5 > 1 && list.isEmpty() || this.snapshot5ByLong.containsKey(l2)) {
                     throw new IllegalArgumentException("Invalid or conflicting saved pile");
                  }

                  this.snapshot5ByLong.put(l2, new FakeSpawnerController.Snapshot5(l2, spawnerEntityCatalog2, i5, l3, list, map2));
               } catch (RuntimeException e) {
                  i7++;
                  this.jsonElements.add(json4.deepCopy());
               }
            }

            if (i7 > 0) {
               ClientLog.warn("FakeSpawner", "Retaining {} unmatched pile records for recovery; no inventory was restored", i7);
            }
         } catch (Exception e2) {
            ClientLog.error("FakeSpawner", "Pile load failed; retaining the file for recovery", e2);
         }
      }
   }

   private void saveState() {
      if (this.text2 != null) {
         this.writeState(getPath());
      }
   }

   private void writeState(Path path2) {
      if (this.text2 != null) {
         try {
            JsonObject json8 = Files.exists(path2) ? FakeSpawnerStateStore.read(path2) : new JsonObject();
            JsonArray array = new JsonArray();
            if (json8.has(this.text2) && !json8.get(this.text2).isJsonArray()) {
               throw new IOException("Unrecognized saved pile data; original file retained");
            }

            if (json8.has("quarantined") && !json8.get("quarantined").isJsonObject()) {
               throw new IOException("Unrecognized pile quarantine data; original file retained");
            }

            JsonObject json9 = json8.has("quarantined") ? json8.getAsJsonObject("quarantined") : new JsonObject();
            if (json9.has(this.text2) && !json9.get(this.text2).isJsonArray()) {
               throw new IOException("Unrecognized retained pile records; original file retained");
            }

            JsonArray array2 = new JsonArray();

            for (JsonElement json10 : this.jsonElements) {
               array2.add(json10.deepCopy());
            }

            if (!array2.isEmpty()) {
               json9.add(this.text2, array2);
               json8.add("quarantined", json9);
            }

            for (FakeSpawnerController.Snapshot5 snapshot5 : this.snapshot5ByLong.values()) {
               array.add(snapshot5.toJson());
            }

            for (Entry entry3 : this.integerByLong.entrySet()) {
               long l4 = (Long)entry3.getKey();
               if (!this.snapshot5ByLong.containsKey(l4) && (Integer)entry3.getValue() >= 1) {
                  Deque queue = this.dequeByLong.get(l4);
                  if (queue == null) {
                     queue = new ArrayDeque();
                  }

                  if ((Integer)entry3.getValue() <= 1 || !queue.isEmpty()) {
                     ArrayList list2 = new ArrayList();

                     for (FakeSpawnerController.HiddenStack hiddenStack2 : (Iterable<FakeSpawnerController.HiddenStack>) (Iterable<?>) queue) {
                        ItemStack stack6 = this.itemStackByInteger.get(hiddenStack2.preferredSlot);
                        if (stack6 == null || stack6.isEmpty()) {
                           list2.clear();
                           break;
                        }

                        list2.add(
                           new FakeSpawnerController.Snapshot4(
                              hiddenStack2.preferredSlot, Registries.ITEM.getId(hiddenStack2.stack.getItem()).toString(), hiddenStack2.stack.getCount(), stack6.getCount()
                           )
                        );
                     }

                     if (!list2.isEmpty() || (Integer)entry3.getValue() == 1) {
                        HashMap map3 = new HashMap();
                        this.mapByLong.getOrDefault(l4, Map.of()).forEach((arg, arg2) -> map3.put(Registries.ITEM.getId(arg).toString(), arg2));
                        array.add(
                           new FakeSpawnerController.Snapshot5(
                                 l4,
                                 this.catalogAt(BlockPos.fromLong(l4)),
                                 (Integer)entry3.getValue(),
                                 this.longByLong.getOrDefault(l4, System.currentTimeMillis()),
                                 list2,
                                 map3
                              )
                              .toJson()
                        );
                     }
                  }
               }
            }

            json8.add(this.text2, array);
            Files.createDirectories(path2.getParent());
            FakeSpawnerStateStore.write(path2, json8.toString());
         } catch (Exception e3) {
            ClientLog.error("FakeSpawner", "Pile save failed; previous file retained", e3);
         }
      }
   }

   public void markDirty() {
      this.y = true;
   }

   private void refreshChunks(MinecraftClient client6) {
      if (this.y && !this.snapshot5ByLong.isEmpty()) {
         this.y = false;
         byte b2 = 0;

         for (FakeSpawnerController.Snapshot5 snapshot52 : new ArrayList<>(this.snapshot5ByLong.values())) {
            BlockPos pos2 = BlockPos.fromLong(snapshot52.pos);
            if (client6.world.isChunkLoaded(pos2)) {
               WorldChunk worldChunk = client6.world.getWorldChunk(pos2);
               int i8 = worldChunk.getSectionIndex(pos2.getY());
               BlockState state2 = i8 >= 0 && i8 < worldChunk.getSectionArray().length
                  ? worldChunk.getSection(i8).getBlockState(pos2.getX() & 15, pos2.getY() & 15, pos2.getZ() & 15)
                  : Blocks.AIR.getDefaultState();
               if (this.catalogFor(state2.getBlock().asItem()) == snapshot52.kind) {
                  HashMap map4 = new HashMap();

                  for (FakeSpawnerController.Snapshot4 snapshot4 : snapshot52.backing) {
                     if ((snapshot4.slot < 0 || snapshot4.slot >= 36) && snapshot4.slot != 40
                        || snapshot4.amount < 1
                        || snapshot4.reserved < 1
                        || snapshot4.amount > snapshot4.reserved + 1
                        || snapshot4.reserved > 64
                        || map4.containsKey(snapshot4.slot)
                        || this.isHiddenIndex(snapshot4.slot)) {
                        break;
                     }

                     ItemStack stack7 = client6.player.getInventory().getStack(snapshot4.slot);
                     if (stack7.isEmpty() || stack7.getCount() != snapshot4.reserved || !Registries.ITEM.getId(stack7.getItem()).toString().equals(snapshot4.item)) {
                        break;
                     }

                     map4.put(snapshot4.slot, stack7.copy());
                  }

                  if (map4.size() == snapshot52.backing.size()) {
                     int i9 = snapshot52.backing.stream().mapToInt(arg3 -> Math.min(arg3.amount, arg3.reserved)).sum();
                     if (i9 == snapshot52.count - 1 || i9 == snapshot52.count) {
                        ArrayDeque queue2 = new ArrayDeque();
                        VisualInventory.invalidate();

                        for (FakeSpawnerController.Snapshot4 snapshot42 : snapshot52.backing) {
                           ItemStack stack8 = (ItemStack)map4.get(snapshot42.slot);
                           this.itemStackByInteger.put(snapshot42.slot, stack8);
                           queue2.addLast(new FakeSpawnerController.HiddenStack(snapshot42.slot, stack8.copyWithCount(Math.min(snapshot42.amount, snapshot42.reserved))));
                        }

                        this.dequeByLong.put(snapshot52.pos, queue2);
                        this.integerByLong.put(snapshot52.pos, snapshot52.count);
                        this.spawnerEntityCatalogByLong.put(snapshot52.pos, snapshot52.kind);
                        this.longByLong.put(snapshot52.pos, snapshot52.placedAt);
                        HashMap map5 = new HashMap();
                        snapshot52.purchased.forEach((arg4, arg5) -> {
                           Identifier id2 = Identifier.tryParse(arg4);
                           if (id2 != null && Registries.ITEM.get(id2) != Items.AIR) {
                              map5.put(Registries.ITEM.get(id2), arg5);
                           }
                        });
                        if (!map5.isEmpty()) {
                           this.mapByLong.put(snapshot52.pos, map5);
                        }

                        this.snapshot5ByLong.remove(snapshot52.pos);
                        this.removeBlockEntity(snapshot52.pos);
                        this.spawnerEntityAt(client6.world, pos2);
                        this.rerender(pos2);
                        VisualInventory.invalidate();
                        b2 = 1;
                     }
                  }
               }
            }
         }

         if (b2 != 0) {
            this.saveState();
         }
      }
   }

   private FakeSpawnerController() {
   }

   public static FakeSpawnerController getInstance() {
      return INSTANCE;
   }

   public boolean isActive() {
      FakeSpawner fakeSpawner2 = FakeSpawner.getFakeSpawner();
      return fakeSpawner2 != null && fakeSpawner2.isRuntimeActive();
   }

   public boolean isFakeItemActive(ItemStack stack9) {
      return this.isActive() && this.isFakeItem(stack9);
   }

   public boolean isFakeItem(ItemStack stack10) {
      return this.isAuctionFake(stack10) && (this.itemStackSet.contains(stack10) || this.itemStackSet2.contains(stack10) || Sha256Digest.isPreview(stack10));
   }

   private boolean isAuctionFake(ItemStack stack11) {
      return stack11 != null && !stack11.isEmpty() && !AuctionMenuText.isRealPurchase(stack11) && this.catalogFor(stack11.getItem()) != null;
   }

   private String spawnerName() {
      FakeSpawner fakeSpawner3 = FakeSpawner.getFakeSpawner();
      return fakeSpawner3.itemAt(0) + "|" + fakeSpawner3.itemAt(1) + "|" + fakeSpawner3.itemAt(2);
   }

   public SpawnerEntityCatalog catalogFor(Item item4) {
      FakeSpawner fakeSpawner4 = FakeSpawner.getFakeSpawner();

      for (SpawnerEntityCatalog spawnerEntityCatalog3 : SpawnerEntityCatalog.values()) {
         String text5 = fakeSpawner4.itemAt(spawnerEntityCatalog3.ordinal());
         if (text5 != null && !text5.isBlank() && item4 == itemFromId(text5)) {
            return spawnerEntityCatalog3;
         }
      }

      return null;
   }

   public SpawnerEntityCatalog catalogAt(BlockPos pos3) {
      return pos3 == null ? SpawnerEntityCatalog.SKELETON : this.spawnerEntityCatalogByLong.getOrDefault(pos3.asLong(), SpawnerEntityCatalog.SKELETON);
   }

   private Item dropItemAt(long l5) {
      return itemFromId(FakeSpawner.getFakeSpawner().itemAt(this.catalogAt(BlockPos.fromLong(l5)).ordinal()));
   }

   public Item getItem() {
      FakeSpawner fakeSpawner5 = FakeSpawner.getFakeSpawner();
      return itemFromId(fakeSpawner5 == null ? null : fakeSpawner5.primaryItem());
   }

   public static Item itemFromId(String text6) {
      Identifier id3 = text6 == null ? null : Identifier.tryParse(text6);
      Item item5 = id3 == null ? Items.COBBLESTONE : Registries.ITEM.get(id3);
      return item5 instanceof BlockItem blockItem
            && item5 != Items.AIR
            && !blockItem.getBlock().getDefaultState().isAir()
            && !(blockItem.getBlock() instanceof BlockEntityProvider)
            && blockItem.getBlock() != Blocks.SPAWNER
         ? item5
         : Items.COBBLESTONE;
   }

   private Block getBlock() {
      return this.getItem() instanceof BlockItem blockItem2 ? blockItem2.getBlock() : Blocks.COBBLESTONE;
   }

   public boolean isSpawnerBlock(BlockState state3) {
      return this.isActive() && state3 != null ? this.catalogFor(state3.getBlock().asItem()) != null || state3.isOf(Blocks.SPAWNER) : false;
   }

   public void removeSpawner(BlockPos pos4) {
      this.assertMainThread();
      this.longSet3.add(pos4.asLong());
      this.integerByLong.remove(pos4.asLong());
      this.removeBlockEntity(pos4.asLong());
      this.rerender(pos4);
   }

   public BlockState visibleState(BlockPos pos5, BlockState state4) {
      return pos5 == null ? state4 : this.maskBlockFast(pos5.asLong(), state4);
   }

   public BlockState maskBlockFast(long l6, BlockState state5) {
      if (!this.longSet4.contains(l6) || !this.isMaskingActive() || state5 == null || this.longSet6.contains(l6)) {
         return state5;
      } else if (this.integerByLong4.containsKey(l6)) {
         return Blocks.AIR.getDefaultState();
      } else if (this.longSet3.contains(l6)) {
         return state5;
      } else if (!this.longSet.contains(l6) || !state5.isOf(Blocks.SPAWNER) && !this.spawnerEntityCatalogByItem.containsKey(state5.getBlock().asItem())) {
         int i10 = this.integerByLong.getOrDefault(l6, 0);
         if (i10 <= 0) {
            return state5;
         } else {
            return !state5.isAir() && !state5.isOf(Blocks.SPAWNER) && !this.spawnerEntityCatalogByItem.containsKey(state5.getBlock().asItem())
               ? state5
               : Blocks.SPAWNER.getDefaultState();
         }
      } else {
         return Blocks.AIR.getDefaultState();
      }
   }

   public boolean isMaskingActive() {
      return (!this.integerByLong.isEmpty() || !this.longSet.isEmpty() || !this.integerByLong4.isEmpty())
         && this.isActive()
         && this.world == MinecraftClient.getInstance().world;
   }

   private void rebuildIndex() {
      LongOpenHashSet longOpenHashSet = new LongOpenHashSet();

      for (long l7 : this.integerByLong.keySet()) {
         longOpenHashSet.add(l7);
      }

      for (long l9 : this.longSet) {
         longOpenHashSet.add(l9);
      }

      for (long l10 : this.integerByLong4.keySet()) {
         longOpenHashSet.add(l10);
      }

      this.longSet4 = LongSets.unmodifiable(longOpenHashSet);
      LongOpenHashSet longOpenHashSet2 = new LongOpenHashSet();

      for (long l8 : this.longByLong3.keySet()) {
         longOpenHashSet2.add(l8);
      }

      this.longSet5 = LongSets.unmodifiable(longOpenHashSet2);
   }

   public void onBlockUpdate(BlockPos pos6, BlockState state6) {
      this.assertMainThread();
      if (pos6 != null) {
         long l11 = pos6.asLong();
         if (this.consumeBreak(l11)) {
            this.intValue = 0;
            this.rerender(pos6);
            ClientLog.debug("FakeSpawner", "Final break {} at {}; server state={}", state6 != null && state6.isAir() ? "confirmed" : "corrected", pos6, state6);
         }

         if (this.longSet3.contains(l11)) {
            if (state6 != null && !state6.isAir()) {
               return;
            }

            FakeSpawnerDrops.expectDrops(pos6);
            this.longSet3.remove(l11);
         }

         if (this.longSet.contains(l11)) {
            if (state6 != null && this.isSpawnerBlock(state6)) {
               this.intValue = 0;
            }

            this.posUntilMsByLong.put(l11, new FakeSpawnerController.PosUntilMs(pos6.toImmutable(), System.currentTimeMillis() + 10000L));
            this.longSet.remove(l11);
            this.rerender(pos6);
         }

         int i11 = this.integerByLong.getOrDefault(l11, 0);
         if (state6 != null && !state6.isAir()) {
            if (this.isActive()) {
               if (this.isSpawnerBlock(state6)) {
                  if (i11 <= 0 && !this.snapshotByLong.containsKey(l11)) {
                     return;
                  }

                  SpawnerEntityCatalog spawnerEntityCatalog4 = this.catalogFor(state6.getBlock().asItem());
                  if (spawnerEntityCatalog4 != null && this.spawnerEntityCatalogByLong.put(l11, spawnerEntityCatalog4) != spawnerEntityCatalog4) {
                     this.removeBlockEntity(l11);
                  }

                  this.longByLong.putIfAbsent(l11, System.currentTimeMillis());
                  FakeSpawnerController.Snapshot snapshot = this.snapshotByLong.remove(l11);
                  int i12 = snapshot == null ? this.integerByLong.getOrDefault(l11, 1) : Math.max(1, snapshot.stackCount);
                  this.integerByLong.put(l11, Math.max(1, i12));
                  this.debugEvent(
                     "track:" + l11, 1500L, "trackWorldState fake pos={} state={} resolvedCount={} pending={}", pos6, state6.getBlock(), i12, snapshot != null
                  );
                  if (snapshot != null && snapshot.hiddenStack != null) {
                     this.restoreHiddenStack(l11, snapshot.hiddenStack, true);
                  }

                  if (snapshot != null) {
                     this.saveState();
                  }

                  this.spawnerEntityAt(MinecraftClient.getInstance() == null ? null : MinecraftClient.getInstance().world, pos6);
                  if (i11 <= 0) {
                     this.rerender(pos6);
                  }
               } else {
                  this.onBlockUpdate(pos6, null);
               }
            }
         } else {
            if (i11 > 0) {
               this.debug("trackWorldState removed pos={} previousCount={} state={}", pos6, i11, state6);
            }

            if (i11 > 0 && !this.hasPile(pos6)) {
               this.breakSpawner(pos6);
            } else if (this.hasPile(pos6)) {
               this.takeHidden(l11, Integer.MAX_VALUE);
               VisualInventory.markDirty();
               this.debug("Placement rejected at {}; reservations released without inventory replay", pos6);
            }

            this.longByLong.remove(l11);
            this.mapByLong.remove(l11);
            this.integerByLong.remove(l11);
            this.snapshotByLong.remove(l11);
            this.dequeByLong.remove(l11);
            this.removeBlockEntity(l11);
            if (i11 > 0) {
               this.rerender(pos6);
            }

            this.floatByLong.remove(l11);
            this.longByLong2.remove(l11);
            this.doubleByLong.remove(l11);
            this.clearBreakAnimation(pos6);
            if (pos6.equals(this.blockPos)) {
               this.blockPos = null;
            }
         }
      }
   }

   public void addToPile(BlockPos pos7, ItemStack stack12, int i13, boolean flag) {
      this.assertMainThread();
      if (this.isActive() && pos7 != null && this.isFakeItem(stack12)) {
         FakeSpawnerController.Snapshot5 snapshot53 = this.snapshot5ByLong.remove(pos7.asLong());
         if (snapshot53 != null) {
            this.jsonElements.add(snapshot53.toJson());
            this.debug("New placement at {} archives a superseded saved pile for recovery", pos7);
         }

         this.spawnerEntityCatalogByLong.put(pos7.asLong(), this.catalogFor(stack12.getItem()));
         ItemStack stack13 = flag ? stack12.copy() : ItemStack.EMPTY;
         int i14 = flag ? stack12.getCount() : 1;
         this.snapshotByLong
            .put(pos7.asLong(), new FakeSpawnerController.Snapshot(i14, new FakeSpawnerController.HiddenStack(i13, stack13), System.currentTimeMillis()));
      }
   }

   public void placeSpawner(BlockPos pos8, BlockState state7) {
      this.assertMainThread();
      FakeSpawnerController.Snapshot snapshot2 = this.snapshotByLong.get(pos8.asLong());
      if (snapshot2 != null && this.isSpawnerBlock(state7)) {
         this.longSet.remove(pos8.asLong());
         this.integerByLong.put(pos8.asLong(), snapshot2.stackCount);
         this.longByLong.putIfAbsent(pos8.asLong(), snapshot2.createdAtMs);
         this.spawnerEntityAt(this.world, pos8);
         this.rerender(pos8);
      }
   }

   public void restoreHidden() {
      MinecraftClient client7 = MinecraftClient.getInstance();
      if (this.isActive() && client7.player != null) {
         for (Entry entry4 : new ArrayList<>(this.snapshotByLong.entrySet())) {
            if (this.integerByLong.containsKey(entry4.getKey())) {
               FakeSpawnerController.Snapshot snapshot3 = (FakeSpawnerController.Snapshot)entry4.getValue();
               if (snapshot3.hiddenStack != null && !snapshot3.hiddenStack.stack.isEmpty()) {
                  this.restoreHiddenStack((Long)entry4.getKey(), snapshot3.hiddenStack, true);
               }

               this.integerByLong.put((Long)entry4.getKey(), snapshot3.stackCount);
            }
         }
      }
   }

   public void syncInventory() {
      MinecraftClient client8 = MinecraftClient.getInstance();
      if (client8.isOnThread()
         && client8.player != null
         && this.isActive()
         && client8.world == this.world
         && client8.player == this.clientPlayerEntity
         && !FakeSpawnerTransaction.isActive()) {
         this.restoreInventory(client8.player.getInventory());
         this.snapshot2ByInteger
            .entrySet()
            .removeIf(
               arg7 -> {
                  ItemStack stack14 = client8.player.getInventory().getStack(arg7.getKey());
                  FakeSpawnerController.Snapshot2 snapshot22 = arg7.getValue();
                  return client8.player.age >= snapshot22.expires
                     || !stack14.isEmpty() && !stack14.isOf(snapshot22.stack.getItem())
                     || stack14.isOf(snapshot22.stack.getItem()) && stack14.getCount() >= snapshot22.expected;
               }
            );

         for (Entry entry5 : this.itemStackByInteger.entrySet()) {
            if (!this.snapshotByLong
               .values()
               .stream()
               .anyMatch(arg6 -> arg6.hiddenStack != null && arg6.hiddenStack.preferredSlot == (Integer)entry5.getKey())) {
               ItemStack stack15 = client8.player.getInventory().getStack((Integer)entry5.getKey());
               if (stack15.isOf(((ItemStack)entry5.getValue()).getItem())
                  && stack15.getCount() > ((ItemStack)entry5.getValue()).getCount()
                  && this.hasSurplus((Integer)entry5.getKey(), stack15.getCount() - ((ItemStack)entry5.getValue()).getCount())) {
                  break;
               }
            }
         }
      }
   }

   void restoreInventory(Inventory inventory3) {
      Iterator it2 = this.itemStackByInteger.entrySet().iterator();

      while (it2.hasNext()) {
         Entry entry6 = (Entry)it2.next();
         int i15 = (Integer)entry6.getKey();
         ItemStack stack16 = inventory3.getStack(i15);
         ItemStack stack17 = (ItemStack)entry6.getValue();
         if (stack16.isOf(stack17.getItem()) && stack16.getCount() >= stack17.getCount()) {
            this.hideStack(i15, stack16);
         } else {
            int i16 = stack16.isOf(stack17.getItem()) ? stack16.getCount() : 0;
            int i17 = stack17.getCount() - i16;
            if (i16 == 0) {
               it2.remove();
            } else {
               entry6.setValue(stack16.copyWithCount(i16));
            }

            for (Entry entry7 : this.dequeByLong.entrySet()) {
               ArrayDeque queue3 = new ArrayDeque();

               for (FakeSpawnerController.HiddenStack hiddenStack3 : (Iterable<FakeSpawnerController.HiddenStack>) (Iterable<?>) (Deque)entry7.getValue()) {
                  int i18 = hiddenStack3.preferredSlot == i15 ? Math.min(i17, hiddenStack3.stack.getCount()) : 0;
                  i17 -= i18;
                  if (i18 > 0) {
                     this.integerByLong.computeIfPresent((Long)entry7.getKey(), (arg8, arg9) -> Math.max(1, arg9 - i18));
                  }

                  if (hiddenStack3.stack.getCount() > i18) {
                     queue3.addLast(new FakeSpawnerController.HiddenStack(hiddenStack3.preferredSlot, hiddenStack3.stack.copyWithCount(hiddenStack3.stack.getCount() - i18)));
                  }
               }

               ((Deque)entry7.getValue()).clear();
               ((Deque)entry7.getValue()).addAll(queue3);
            }

            ClientLog.debug(
               "FakeSpawner",
               "Reservation corrected physical={} item={} old={} available={}; real inventory retained",
               i15,
               Registries.ITEM.getId(stack17.getItem()),
               stack17.getCount(),
               i16
            );
            VisualInventory.markDirty();
         }
      }
   }

   private boolean hasSurplus(int i19, int i20) {
      MinecraftClient client9 = MinecraftClient.getInstance();
      int i21 = this.freeSlot();
      return i21 >= 0 && client9.player != null
         ? FakeSpawnerTransaction.beginCurrent(
            "separate reservation surplus",
            FakeSpawnerTransaction.planTransfers(i19, i21, i20, client9.player.getInventory().getStack(i19).getCount()),
            VisualInventory::markDirty,
            VisualInventory::markDirty
         )
         : false;
   }

   public boolean hasPile(BlockPos pos9) {
      return pos9 != null && this.snapshotByLong.containsKey(pos9.asLong());
   }

   public boolean isFakePosition(BlockPos pos10) {
      return this.isActive() && this.world == MinecraftClient.getInstance().world && pos10 != null && this.longSet.contains(pos10.asLong());
   }

   public void selectHand(Hand hand2) {
      ClientPlayerEntity player4 = MinecraftClient.getInstance().player;
      if (player4 != null) {
         this.hand = hand2;
         this.intValue2 = player4.getInventory().getSelectedSlot();
         this.intValue3 = player4.age + 4;
      }
   }

   public boolean isHoldingFake(Hand hand3) {
      ClientPlayerEntity player5 = MinecraftClient.getInstance().player;
      return this.isActive()
         && player5 == this.clientPlayerEntity
         && hand3 == this.hand
         && player5.age <= this.intValue3
         && player5.getInventory().getSelectedSlot() == this.intValue2
         && this.isFakeItem(player5.getStackInHand(hand3));
   }

   public void updateBreakProgress(BlockPos pos11) {
      MinecraftClient client10 = MinecraftClient.getInstance();
      if (this.isActive()
         && client10.world != null
         && client10.world.getBlockState(pos11).isAir()
         && this.longByLong3.put(pos11.asLong(), client10.world.getTime() + 10L) == null) {
         this.rerender(pos11);
      }
   }

   public BlockState maskedState(BlockPos pos12, BlockState state8) {
      return this.maskBlock(pos12.asLong(), state8);
   }

   public BlockState maskBlock(long l12, BlockState state9) {
      return this.longSet5.contains(l12) && state9.isAir() && this.isActive() && this.world == MinecraftClient.getInstance().world
         ? Blocks.SPAWNER.getDefaultState()
         : state9;
   }

   public boolean tryAddToPile(BlockPos pos13, ItemStack stack18, int i22, boolean flag2) {
      this.assertMainThread();
      if (this.isActive()
         && pos13 != null
         && !this.hasPile(pos13)
         && this.stackCountAt(pos13) > 0
         && this.isFakeItem(stack18)
         && this.catalogFor(stack18.getItem()) == this.catalogAt(pos13)
         && !this.isHiddenIndex(i22)
         && !FakeSpawnerTransaction.isActive()) {
         long l13 = pos13.asLong();
         int i23 = flag2 ? stack18.getCount() : 1;
         if (i23 < stack18.getCount()) {
            int i24 = this.freeSlot();
            if (i24 < 0) {
               return false;
            } else {
               Item item6 = stack18.getItem();
               return FakeSpawnerTransaction.beginCurrent(
                  "single pile addition", FakeSpawnerTransaction.planTransfers(i22, i24, i23, stack18.getCount()), () -> {
                     MinecraftClient client11 = MinecraftClient.getInstance();
                     ItemStack stack19 = client11.player.getInventory().getStack(i24);
                     if (this.integerByLong.containsKey(l13) && stack19.isOf(item6) && stack19.getCount() == i23) {
                        this.hideFromSlot(l13, i24, stack19, i23);
                     }
                  }, VisualInventory::markDirty
               );
            }
         } else {
            return this.hideFromSlot(l13, i22, stack18, i23);
         }
      } else {
         return false;
      }
   }

   private boolean hideFromSlot(long l14, int i25, ItemStack stack20, int i26) {
      if (!this.restoreHiddenStack(l14, new FakeSpawnerController.HiddenStack(i25, stack20.copy()), false)) {
         return false;
      } else {
         int i27 = (int)Math.min(2147483647L, (long)this.integerByLong.getOrDefault(l14, 1).intValue() + i26);
         this.integerByLong.put(l14, i27);
         this.longByLong.putIfAbsent(l14, System.currentTimeMillis());
         this.playPlaceSound(MinecraftClient.getInstance().world, BlockPos.fromLong(l14));
         this.chat("You just added another spawner! There are now " + i27 + " spawners in the stack.");
         this.saveState();
         return true;
      }
   }

   public boolean isHoldingPickaxe() {
      ClientPlayerEntity player6 = MinecraftClient.getInstance().player;
      if (player6 != null && player6.getMainHandStack().isIn(ItemTags.PICKAXES)) {
         ItemEnchantmentsComponent itemEnchantmentsComponent = player6.getMainHandStack().get(DataComponentTypes.ENCHANTMENTS);
         Reference reference = player6.getEntityWorld().getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
         return itemEnchantmentsComponent != null && itemEnchantmentsComponent.getLevel(reference) > 0;
      } else {
         return false;
      }
   }

   public boolean interceptBreak(BlockPos pos14, Direction direction) {
      MinecraftClient client12 = MinecraftClient.getInstance();
      if (!this.isFakeAt(pos14)) {
         return false;
      } else {
         long l15 = pos14.asLong();
         if (this.integerByLong4.containsKey(l15)) {
            return true;
         } else if (this.isHoldingPickaxe()) {
            this.integerByLong3.remove(l15);
            this.doubleByLong.remove(l15);
            this.longSet2.remove(l15);
            return false;
         } else if (this.longSet2.contains(l15)) {
            return true;
         } else {
            int i28 = client12.player.age;
            long l16 = pos14.asLong();
            if (this.integerByLong2.getOrDefault(l16, -1) == i28) {
               return true;
            } else {
               this.integerByLong2.put(l16, i28);
               this.integerByLong3.computeIfAbsent(l15, arg10 -> i28);
               double d = client12.player.getAbilities().creativeMode
                  ? 1.0
                  : Blocks.SPAWNER.getDefaultState().calcBlockBreakingDelta(client12.player, client12.world, pos14);
               double d2 = Math.min(1.0, this.doubleByLong.getOrDefault(l15, 0.0) + d);
               this.doubleByLong.put(l15, d2);
               this.animateBreak(client12, pos14, direction, d2);
               if (d2 >= 1.0) {
                  this.integerByLong3.remove(l15);
                  this.doubleByLong.remove(l15);
                  this.longSet2.add(l15);
                  this.integerByLong4.put(l15, i28 + 4);
                  this.clearBreakAnimation(pos14);
                  this.spawnBreakParticles(pos14, direction);
                  this.playBreakSound(pos14, true);
                  this.rerender(pos14);
               }

               return true;
            }
         }
      }
   }

   private void flushPendingRenders() {
      MinecraftClient client13 = MinecraftClient.getInstance();

      for (Entry entry8 : new ArrayList<>(this.integerByLong4.entrySet())) {
         if (client13.player.age >= (Integer)entry8.getValue()) {
            this.integerByLong4.remove(entry8.getKey());
            this.rerender(BlockPos.fromLong((Long)entry8.getKey()));
            this.chat("You cannot break spawners without a silk touch!");
         }
      }

      if (!client13.options.attackKey.isPressed()) {
         for (long l17 : this.integerByLong3.keySet()) {
            this.clearBreakAnimation(BlockPos.fromLong(l17));
         }

         this.integerByLong3.clear();
         this.doubleByLong.clear();
         this.longSet2.clear();
      } else {
         this.integerByLong3.keySet().removeIf(arg11 -> {
            int i29 = client13.crosshairTarget instanceof BlockHitResult blockHitResult && blockHitResult.getBlockPos().asLong() == arg11 ? 0 : 1;
            if (i29 != 0) {
               this.clearBreakAnimation(BlockPos.fromLong(arg11));
            }

            return i29 != 0;
         });
      }
   }

   public boolean isInteractableSpawner(BlockPos pos15) {
      if (this.interceptBreak(pos15, null)) {
         return true;
      } else {
         MinecraftClient client14 = MinecraftClient.getInstance();
         if (this.isActive() && client14 != null && client14.world != null && client14.player != null && pos15 != null) {
            if (this.isSpawnerBlock(client14.world.getBlockState(pos15)) && this.stackCountAt(pos15) > this.stackModifier()) {
               long l18 = pos15.asLong();
               this.floatByLong.putIfAbsent(l18, 0.0F);
               this.animateBreak(client14, pos15, null, 0.0);
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public boolean canInteract(BlockPos pos16, Direction direction2) {
      if (this.interceptBreak(pos16, direction2)) {
         return true;
      } else {
         MinecraftClient client15 = MinecraftClient.getInstance();
         if (this.isActive() && client15 != null && client15.world != null && client15.player != null && pos16 != null) {
            if (this.isFakeAt(pos16) && client15.player.age < this.intValue) {
               return true;
            } else if (this.isSpawnerBlock(client15.world.getBlockState(pos16)) && this.stackCountAt(pos16) > this.stackModifier()) {
               long l19 = pos16.asLong();
               int i30 = client15.player.age;
               if (this.integerByLong2.getOrDefault(l19, -1) == i30) {
                  return true;
               } else {
                  this.integerByLong2.put(l19, i30);
                  float f2 = client15.player.getAbilities().creativeMode
                     ? 1.0F
                     : Blocks.SPAWNER.getDefaultState().calcBlockBreakingDelta(client15.player, client15.world, pos16);
                  float f3 = Math.min(1.0F, this.floatByLong.getOrDefault(l19, 0.0F) + f2);
                  this.floatByLong.put(l19, f3);
                  this.animateBreak(client15, pos16, direction2, f3);
                  if (f3 >= 1.0F) {
                     if (this.isPileFull(pos16, this.stackModifier())) {
                        this.intValue = i30 + 5;
                        this.playBreakSound(pos16, true);
                     }

                     this.floatByLong.remove(l19);
                     this.longByLong2.remove(l19);
                     this.clearBreakAnimation(pos16);
                  }

                  return true;
               }
            } else {
               if (pos16 != null) {
                  this.floatByLong.remove(pos16.asLong());
                  this.longByLong2.remove(pos16.asLong());
                  this.clearBreakAnimation(pos16);
               }

               return false;
            }
         } else {
            if (pos16 != null) {
               this.floatByLong.remove(pos16.asLong());
               this.longByLong2.remove(pos16.asLong());
               this.clearBreakAnimation(pos16);
            }

            return false;
         }
      }
   }

   public void breakSpawner(BlockPos pos17) {
      if (pos17 != null && this.longSet3.contains(pos17.asLong())) {
         FakeSpawnerDrops.expectDrops(pos17);
      }

      if (pos17 != null && this.longSet.contains(pos17.asLong())) {
         this.posUntilMsByLong.put(pos17.asLong(), new FakeSpawnerController.PosUntilMs(pos17.toImmutable(), System.currentTimeMillis() + 10000L));
      }

      if (pos17 != null && this.stackCountAt(pos17) > 0) {
         this.posUntilMsByLong.put(pos17.asLong(), new FakeSpawnerController.PosUntilMs(pos17.toImmutable(), System.currentTimeMillis() + 10000L));
         int i31 = this.integerByLong.getOrDefault(pos17.asLong(), 0);
         FakeSpawnerController.HiddenStack hiddenStack4 = this.takeHidden(pos17.asLong(), i31);
         this.updateBreak(pos17.asLong(), i31);
         this.restoreStack(new ItemStack(this.dropItemAt(pos17.asLong()), 1), 1);
         VisualInventory.markDirty();
         this.floatByLong.remove(pos17.asLong());
         this.longByLong2.remove(pos17.asLong());
         this.clearBreakAnimation(pos17);
      }
   }

   private int stackModifier() {
      MinecraftClient client16 = MinecraftClient.getInstance();
      return client16.player != null && (client16.player.isSneaking() || client16.options.sneakKey.isPressed()) ? 64 : 1;
   }

   public boolean hasRoom(BlockPos pos18) {
      return this.isPileFull(pos18, 64);
   }

   private boolean isPileFull(BlockPos pos19, int i32) {
      if (this.hasPile(pos19)) {
         return false;
      } else if (this.isFakeAt(pos19)) {
         long l20 = pos19.asLong();
         int i33 = this.integerByLong.getOrDefault(l20, 0);
         if (i33 <= 0) {
            return false;
         } else {
            int i34 = Math.min(i32, i33);
            Deque queue4 = this.dequeByLong.get(l20);
            if (queue4 != null && !queue4.isEmpty()) {
               ItemStack stack21 = MinecraftClient.getInstance().player.getInventory().getStack(((FakeSpawnerController.HiddenStack)queue4.getLast()).preferredSlot);
               int i35 = 0;

               for (FakeSpawnerController.HiddenStack hiddenStack5 : (Iterable<FakeSpawnerController.HiddenStack>) (Iterable<?>) queue4.reversed()) {
                  if (!ItemStack.areItemsAndComponentsEqual(stack21, MinecraftClient.getInstance().player.getInventory().getStack(hiddenStack5.preferredSlot))) {
                     break;
                  }

                  i35 += hiddenStack5.stack.getCount();
               }

               if (i35 < i34 && i35 < i33 - 1) {
                  i34 = i35;
               }
            }

            if (!this.returnMinedItems(l20, i34)) {
               return false;
            } else {
               this.updateBreak(l20, i34);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private void updateBreak(long l21, int i36) {
      int i37 = Math.max(0, this.integerByLong.getOrDefault(l21, 0) - i36);
      BlockPos pos20 = BlockPos.fromLong(l21);
      if (i37 > 0) {
         this.integerByLong.put(l21, i37);
         this.longByLong.put(l21, System.currentTimeMillis());
      } else {
         this.longSet.add(l21);
         this.integerByLong.remove(l21);
         this.snapshotByLong.remove(l21);
         this.longByLong.remove(l21);
         this.mapByLong.remove(l21);
         this.dequeByLong.remove(l21);
         this.removeBlockEntity(l21);
         this.rerender(pos20);
         if (pos20.equals(this.blockPos)) {
            this.blockPos = null;
         }
      }

      this.posUntilMsByLong.put(l21, new FakeSpawnerController.PosUntilMs(pos20.toImmutable(), System.currentTimeMillis() + 10000L));
      this.saveState();
   }

   public boolean isFakeAt(BlockPos pos21) {
      if (pos21 == null) {
         return false;
      } else {
         long l22 = pos21.asLong();
         return this.integerByLong.getOrDefault(l22, 0) > 0
            && !this.longSet6.contains(l22)
            && this.world == MinecraftClient.getInstance().world
            && this.isActive();
      }
   }

   public FakeSpawnerController.Snapshot3 breakSound(BlockPos pos22, SoundEvent soundEvent, float f4, float f5) {
      if (pos22 != null && soundEvent != null && this.isFakeAt(pos22)) {
         BlockState state10 = ((BlockItem)this.dropItemAt(pos22.asLong())).getBlock().getDefaultState();
         if (state10 == null) {
            return null;
         } else {
            BlockSoundGroup blockSoundGroup = state10.getSoundGroup();
            BlockSoundGroup blockSoundGroup2 = Blocks.SPAWNER.getDefaultState().getSoundGroup();
            if (sameSound(soundEvent, blockSoundGroup.getPlaceSound())) {
               return new FakeSpawnerController.Snapshot3(blockSoundGroup2.getPlaceSound(), (blockSoundGroup2.getVolume() + 1.0F) / 2.0F, blockSoundGroup2.getPitch() * 0.8F);
            } else if (sameSound(soundEvent, blockSoundGroup.getBreakSound())) {
               return new FakeSpawnerController.Snapshot3(blockSoundGroup2.getBreakSound(), (blockSoundGroup2.getVolume() + 1.0F) / 2.0F, blockSoundGroup2.getPitch() * 0.8F);
            } else {
               return sameSound(soundEvent, blockSoundGroup.getHitSound())
                  ? new FakeSpawnerController.Snapshot3(blockSoundGroup2.getHitSound(), (blockSoundGroup2.getVolume() + 1.0F) / 8.0F, blockSoundGroup2.getPitch() * 0.5F)
                  : null;
            }
         }
      } else {
         return null;
      }
   }

   private static boolean sameSound(SoundEvent soundEvent2, SoundEvent soundEvent3) {
      return soundEvent2 == soundEvent3 || soundEvent2.id().equals(soundEvent3.id());
   }

   private void playPlaceSound(World world3, BlockPos pos23) {
      if (world3 != null && pos23 != null && this.isFakeAt(pos23)) {
         BlockSoundGroup blockSoundGroup3 = Blocks.SPAWNER.getDefaultState().getSoundGroup();
         world3.playSoundClient(
            pos23.getX() + 0.5,
            pos23.getY() + 0.5,
            pos23.getZ() + 0.5,
            blockSoundGroup3.getPlaceSound(),
            SoundCategory.BLOCKS,
            (blockSoundGroup3.getVolume() + 1.0F) / 2.0F,
            blockSoundGroup3.getPitch() * 0.8F,
            false
         );
      }
   }

   private void playBreakSound(BlockPos pos24, boolean flag3) {
      MinecraftClient client17 = MinecraftClient.getInstance();
      if (client17 != null && client17.world != null && pos24 != null && this.isFakeAt(pos24)) {
         BlockSoundGroup blockSoundGroup4 = Blocks.SPAWNER.getDefaultState().getSoundGroup();
         client17.world
            .playSoundClient(
               pos24.getX() + 0.5,
               pos24.getY() + 0.5,
               pos24.getZ() + 0.5,
               flag3 ? blockSoundGroup4.getBreakSound() : blockSoundGroup4.getHitSound(),
               SoundCategory.BLOCKS,
               (blockSoundGroup4.getVolume() + 1.0F) / (flag3 ? 2.0F : 8.0F),
               blockSoundGroup4.getPitch() * (flag3 ? 0.8F : 0.5F),
               false
            );
      }
   }

   public BlockState visibleStateAt(BlockPos pos25, BlockState state11) {
      return this.visibleState(pos25, state11);
   }

   public MobSpawnerBlockEntity spawnerEntityAt(World world4, BlockPos pos26) {
      Map map6 = this.mobSpawnerBlockEntityByLong;
      if (world4 != null && world4 == this.world && this.isFakeAt(pos26) && !this.integerByLong4.containsKey(pos26.asLong())) {
         long l23 = pos26.asLong();
         MobSpawnerBlockEntity mobSpawnerBlockEntity = (MobSpawnerBlockEntity)map6.get(l23);
         if (mobSpawnerBlockEntity == null && MinecraftClient.getInstance().isOnThread()) {
            mobSpawnerBlockEntity = new MobSpawnerBlockEntity(pos26.toImmutable(), Blocks.SPAWNER.getDefaultState());
            mobSpawnerBlockEntity.setEntityType(this.catalogAt(pos26).entityType, world4.getRandom());
            mobSpawnerBlockEntity.setWorld(world4);
            mobSpawnerBlockEntity.getLogic().getRenderedEntity(world4, pos26);
            map6.put(l23, mobSpawnerBlockEntity);
            ((List)this.long2ObjectMap.computeIfAbsent(ChunkPos.toLong(pos26.getX() >> 4, pos26.getZ() >> 4), arg12 -> new ArrayList())).add(mobSpawnerBlockEntity);
         }

         return map6 == this.mobSpawnerBlockEntityByLong && world4 == this.world && this.isFakeAt(pos26) ? mobSpawnerBlockEntity : null;
      } else {
         return null;
      }
   }

   private void rerender(BlockPos pos27) {
      this.rebuildIndex();
      MinecraftClient client18 = MinecraftClient.getInstance();
      if (client18 != null && client18.world != null && client18.world == this.world) {
         this.longValue++;
         client18.worldRenderer.scheduleBlockRenders(pos27.getX() - 1, pos27.getY() - 1, pos27.getZ() - 1, pos27.getX() + 1, pos27.getY() + 1, pos27.getZ() + 1);
      }
   }

   public Collection<MobSpawnerBlockEntity> allSpawners(World world5) {
      return (Collection<MobSpawnerBlockEntity>)(world5 == this.world && this.isActive() ? this.mobSpawnerBlockEntityByLong.values() : List.of());
   }

   private void removeBlockEntity(long l24) {
      MobSpawnerBlockEntity mobSpawnerBlockEntity2 = this.mobSpawnerBlockEntityByLong.remove(l24);
      if (mobSpawnerBlockEntity2 != null) {
         BlockPos pos28 = mobSpawnerBlockEntity2.getPos();
         long l25 = ChunkPos.toLong(pos28.getX() >> 4, pos28.getZ() >> 4);
         List list3 = (List)this.long2ObjectMap.get(l25);
         if (list3 != null) {
            list3.remove(mobSpawnerBlockEntity2);
            if (list3.isEmpty()) {
               this.long2ObjectMap.remove(l25);
            }
         }
      }
   }

   public Collection<MobSpawnerBlockEntity> spawnersInRange(World world6, Vec3d vec, int i38) {
      if (world6 == this.world && this.isActive() && !this.long2ObjectMap.isEmpty()) {
         ArrayList list4 = null;
         int i39 = MathHelper.floor(vec.x - i38) >> 4;
         int i40 = MathHelper.floor(vec.x + i38) >> 4;
         int i41 = MathHelper.floor(vec.z - i38) >> 4;
         int i42 = MathHelper.floor(vec.z + i38) >> 4;

         for (int i43 = i39; i43 <= i40; i43++) {
            for (int i44 = i41; i44 <= i42; i44++) {
               List list5 = (List)this.long2ObjectMap.get(ChunkPos.toLong(i43, i44));
               if (list5 != null) {
                  if (list4 == null) {
                     list4 = new ArrayList();
                  }

                  list4.addAll(list5);
               }
            }
         }

         return list4 == null ? List.of() : (Collection<MobSpawnerBlockEntity>) (Collection<?>) list4;
      } else {
         return List.of();
      }
   }

   public boolean isFakeBlockEntity(BlockEntity blockEntity) {
      if (blockEntity instanceof MobSpawnerBlockEntity mobSpawnerBlockEntity3) {
         BlockPos pos29 = mobSpawnerBlockEntity3.getPos();
         if (pos29 == null) {
            return false;
         } else {
            MobSpawnerBlockEntity mobSpawnerBlockEntity4 = this.mobSpawnerBlockEntityByLong.get(pos29.asLong());
            return mobSpawnerBlockEntity4 == blockEntity;
         }
      } else {
         return false;
      }
   }

   public void debugRequest(String text7, BlockPos pos30, BlockEntity blockEntity2) {
      if (Boolean.getBoolean("larp.debug") && pos30 != null) {
         this.debugEvent(
            "request:" + text7 + ":" + pos30.asLong(),
            1500L,
            "{} requested fake block entity pos={} result={} count={}",
            text7,
            pos30,
            blockEntity2 != null ? blockEntity2.getClass().getSimpleName() : "null",
            this.stackCountAt(pos30)
         );
      }
   }

   public void debugRender(String text8, BlockPos pos31, String text9) {
      if (Boolean.getBoolean("larp.debug")) {
         if (pos31 == null) {
            this.debugEvent("render:" + text8, 1500L, "renderer {} {}", text8, text9);
         } else {
            this.debugEvent("render:" + text8 + ":" + pos31.asLong(), 1500L, "renderer {} pos={} count={} {}", text8, pos31, this.stackCountAt(pos31), text9);
         }
      }
   }

   public void onChunkLoad(WorldChunk worldChunk2, Collection<BlockPos> items2) {
      this.assertMainThread();
      this.markDirty();
      if (this.isActive() && worldChunk2 != null) {
         int i45 = worldChunk2.getPos().x;
         int i46 = worldChunk2.getPos().z;
         int i47 = i45 << 4;
         int i48 = i46 << 4;
         int i49 = i47 + 15;
         int i50 = i48 + 15;
         Mutable mutable = new Mutable();
         HashSet set2 = new HashSet<>(this.integerByLong.keySet());
         set2.addAll(this.longSet);

         for (Long longValue9 : (Iterable<Long>) (Iterable<?>) set2) {
            BlockPos pos32 = BlockPos.fromLong(longValue9);
            int i51 = pos32.getX();
            int i52 = pos32.getZ();
            if (i51 >= i47 && i51 <= i49 && i52 >= i48 && i52 <= i50) {
               mutable.set(i51, pos32.getY(), i52);
               if (!worldChunk2.getWorld().isOutOfHeightLimit(mutable)) {
                  this.onBlockUpdate(
                     mutable, worldChunk2.getSection(worldChunk2.getSectionIndex(mutable.getY())).getBlockState(mutable.getX() & 15, mutable.getY() & 15, mutable.getZ() & 15)
                  );
               }
            }
         }

         if (items2 != null) {
            for (BlockPos pos33 : new ArrayList<>(items2)) {
               if (pos33 != null) {
                  this.onBlockUpdate(pos33, worldChunk2.getBlockState(pos33));
               }
            }
         }
      }
   }

   public void tick() {
      long l26 = Boolean.getBoolean("larp.debug") ? System.nanoTime() : 0L;
      this.assertMainThread();
      MinecraftClient client19 = MinecraftClient.getInstance();
      if (client19 != null && client19.world != null && client19.player != null && this.isActive()) {
         this.refreshChunks(client19);
         this.refreshInventory();

         for (Entry entry9 : this.longByLong3.entrySet()) {
            if (client19.world.getTime() >= (Long)entry9.getValue()) {
               this.longByLong3.remove(entry9.getKey());
               this.rerender(BlockPos.fromLong((Long)entry9.getKey()));
            }
         }

         this.flushPendingRenders();
         if (!this.posUntilMsByLong.isEmpty() || !this.floatByLong.isEmpty() || !this.longSet.isEmpty()) {
            for (Entity entity2 : client19.world.getEntities()) {
               if (entity2 instanceof ItemEntity itemEntity) {
                  this.isFakeItemEntity(itemEntity);
               }
            }
         }

         this.readSellOrder();
         this.posUntilMsByLong.entrySet().removeIf(arg13 -> arg13.getValue().untilMs < System.currentTimeMillis());
         this.integerSet.removeIf(arg14 -> !(client19.world.getEntityById(arg14) instanceof ItemEntity));
         FakeSpawnerTransaction.tick();
         this.syncInventory();

         for (Entry entry10 : new ArrayList<>(this.snapshotByLong.entrySet())) {
            if (!this.integerByLong.containsKey(entry10.getKey())
               && System.currentTimeMillis() - ((FakeSpawnerController.Snapshot)entry10.getValue()).createdAtMs > 5000L) {
               this.onBlockUpdate(BlockPos.fromLong((Long)entry10.getKey()), null);
            }
         }

         if (!client19.options.attackKey.isPressed()) {
            for (Long longValue10 : new ArrayList<>(this.floatByLong.keySet())) {
               this.clearBreakAnimation(BlockPos.fromLong(longValue10));
            }

            this.floatByLong.clear();
            this.longByLong2.clear();
         }

         for (Long longValue11 : new ArrayList<>(this.floatByLong.keySet())) {
            if (!(client19.crosshairTarget instanceof BlockHitResult blockHitResult2 && blockHitResult2.getBlockPos().equals(BlockPos.fromLong(longValue11)))) {
               this.clearBreakAnimation(BlockPos.fromLong(longValue11));
               this.floatByLong.remove(longValue11);
               this.longByLong2.remove(longValue11);
            }
         }

         if (client19 != null && client19.world != null && client19.player != null && this.isActive()) {
            for (BlockEntity blockEntity3 : this.spawnersInRange(client19.world, client19.player.getEntityPos(), 32)) {
               if (blockEntity3 instanceof MobSpawnerBlockEntity mobSpawnerBlockEntity5
                  && mobSpawnerBlockEntity5.getPos() != null
                  && client19.world.isChunkLoaded(mobSpawnerBlockEntity5.getPos())
                  && this.isFakeAt(mobSpawnerBlockEntity5.getPos())
                  && mobSpawnerBlockEntity5.getPos().getSquaredDistance(client19.player.getEntityPos()) <= 1024.0) {
                  MobSpawnerBlockEntity.clientTick(client19.world, mobSpawnerBlockEntity5.getPos(), mobSpawnerBlockEntity5.getCachedState(), mobSpawnerBlockEntity5);
               }
            }

            long l27 = client19.world.getTime();

            for (BlockPos pos34 : this.spawnersNear(client19.player.getBlockPos(), 16, 8)) {
               if ((l27 + Math.floorMod(pos34.asLong(), 3L)) % 20L == 0L) {
                  this.spawnParticles(client19.world, pos34);
               }
            }
         } else {
            for (Long longValue12 : new ArrayList<>(this.floatByLong.keySet())) {
               this.clearBreakAnimation(BlockPos.fromLong(longValue12));
            }

            this.floatByLong.clear();
            this.longByLong2.clear();
         }

         if (l26 != 0L) {
            long l28 = System.nanoTime() - l26;
            long l29 = System.currentTimeMillis();
            if (l29 >= this.longValue6) {
               this.longValue6 = l29 + 5000L;
               this.debug(
                  "Work counters: piles={} reservations={} mappingRebuilds={} terrainInvalidations={} inventoryUpdates={} renderCandidates={} renderExtractions={} displayCopies={} tickMicros={}",
                  this.integerByLong.size(),
                  this.itemStackByInteger.size(),
                  VisualInventory.getRevision(),
                  this.longValue,
                  this.longValue2,
                  this.longValue3,
                  this.longValue4,
                  this.longValue5,
                  l28 / 1000L
               );
            }

            if (l28 > 5000000L) {
               this.debugEvent(
                  "tick-spike",
                  2000L,
                  "Client tick CPU spike micros={} piles={} reservations={}",
                  l28 / 1000L,
                  this.integerByLong.size(),
                  this.itemStackByInteger.size()
               );
            }
         }
      } else {
         this.cleanup();
      }
   }

   public int stackCountAt(BlockPos pos35) {
      return !this.isFakeAt(pos35) ? 0 : this.integerByLong.getOrDefault(pos35.asLong(), 0);
   }

   public List<BlockPos> spawnersNear(BlockPos pos36, int i53, int i54) {
      ArrayList list6 = new ArrayList();
      if (this.isActive() && pos36 != null && !this.integerByLong.isEmpty()) {
         int i55 = pos36.getX();
         int i56 = pos36.getY();
         int i57 = pos36.getZ();

         for (MobSpawnerBlockEntity mobSpawnerBlockEntity6 : this.spawnersInRange(this.world, Vec3d.ofCenter(pos36), i53 + 1)) {
            BlockPos pos37 = mobSpawnerBlockEntity6.getPos();
            if (this.isFakeAt(pos37) && Math.abs(pos37.getX() - i55) <= i53 && Math.abs(pos37.getY() - i56) <= i54 && Math.abs(pos37.getZ() - i57) <= i53
               )
             {
               list6.add(pos37);
            }
         }

         return list6;
      } else {
         return list6;
      }
   }

   public boolean isFakeItemEntity(ItemEntity itemEntity2) {
      if (this.isActive() && itemEntity2 != null && this.isAuctionFake(itemEntity2.getStack()) && !Sha256Digest.isRealPurchase(itemEntity2.getStack())) {
         long l30 = System.currentTimeMillis();
         if (this.integerSet.contains(itemEntity2.getId())) {
            return true;
         } else {
            HashSet set3 = new HashSet<>(this.longSet);
            set3.addAll(this.floatByLong.keySet());

            for (long l31 : (Iterable<Long>) (Iterable<?>) set3) {
               BlockPos pos38 = BlockPos.fromLong(l31);
               if (itemEntity2.squaredDistanceTo(pos38.getX() + 0.5, pos38.getY() + 0.5, pos38.getZ() + 0.5) <= 4.84) {
                  this.integerSet.add(itemEntity2.getId());
                  return true;
               }
            }

            this.posUntilMsByLong.entrySet().removeIf(arg15 -> arg15.getValue().untilMs < l30);

            for (FakeSpawnerController.PosUntilMs posUntilMs : this.posUntilMsByLong.values()) {
               double d3 = posUntilMs.pos.getX() + 0.5 - itemEntity2.getX();
               double d4 = posUntilMs.pos.getY() + 0.5 - itemEntity2.getY();
               double d5 = posUntilMs.pos.getZ() + 0.5 - itemEntity2.getZ();
               if (d3 * d3 + d4 * d4 + d5 * d5 <= 4.840000000000001) {
                  this.integerSet.add(itemEntity2.getId());
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public boolean isFakeDrop(ItemEntity itemEntity3) {
      return this.isFakeItemEntity(itemEntity3);
   }

   public ItemStack decorateStack(ItemStack stack22) {
      if (!this.isFakeItemActive(stack22)) {
         return stack22;
      } else {
         ItemStack stack23 = new ItemStack(Items.SPAWNER, stack22.getCount());
         stack23.set(DataComponentTypes.CUSTOM_NAME, this.spawnerName(stack22));
         stack23.set(DataComponentTypes.LORE, new LoreComponent(List.of(styled(this.catalogFor(stack22.getItem()).text, Formatting.YELLOW))));
         if (this.isGlinting()) {
            stack23.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
         }

         return stack23;
      }
   }

   public ItemStack identity(ItemStack stack24) {
      return stack24;
   }

   public boolean isFakeSellable(ItemStack stack25) {
      return this.isActive()
         && stack25 != null
         && !stack25.isEmpty()
         && !AuctionMenuText.isRealPurchase(stack25)
         && this.isBlockItem(stack25)
         && this.shulkerWorth(stack25) > 0L;
   }

   public Text priceText(long l32) {
      return styled("~", Formatting.DARK_GRAY).append(colored("$ ", 65280)).append(styled(this.formatPrice(l32), Formatting.WHITE));
   }

   public Text worthText(ItemStack stack26) {
      return this.shortPriceText(this.worthOf(stack26));
   }

   public Text contentsText(ItemStack stack27) {
      long l33 = this.shulkerWorth(stack27);
      long l34 = Math.max(1L, (l33 + 63L) / 64L);
      return styled("Contains: " + l34 + " stack(s)", Formatting.WHITE);
   }

   public Text viewHint() {
      return styled("Left Shift", Formatting.GOLD).append(styled(": ", Formatting.GOLD)).append(styled("view contents", Formatting.WHITE));
   }

   public Text previewHint() {
      return styled("Left Alt + Left Shift", Formatting.GOLD).append(styled(": ", Formatting.GOLD)).append(styled("view contents", Formatting.WHITE));
   }

   public Text lockHint() {
      return styled("Left Control", Formatting.GOLD).append(styled(": ", Formatting.GOLD)).append(styled("lock tooltip", Formatting.WHITE));
   }

   public List<Text> tooltipFor(ItemStack stack28, boolean flag4) {
      ArrayList list7 = new ArrayList();
      list7.add(stack28.getName());
      list7.add(this.worthText(stack28));
      if (!flag4) {
         return list7;
      } else {
         boolean flag5 = this.isKeyDown(341);
         boolean flag6 = this.isKeyDown(340);
         boolean flag7 = this.isKeyDown(342);
         if (flag5) {
            return list7;
         } else if (flag6 && flag7) {
            list7.add(this.lockHint());
            return list7;
         } else if (flag6) {
            list7.add(this.contentsText(stack28));
            list7.add(this.previewHint());
            list7.add(this.lockHint());
            return list7;
         } else {
            list7.add(this.contentsText(stack28));
            list7.add(this.viewHint());
            return list7;
         }
      }
   }

   public Text spawnerTitle() {
      FakeSpawner fakeSpawner6 = FakeSpawner.getFakeSpawner();
      String text10 = fakeSpawner6 != null ? fakeSpawner6.getTitle() : "§dSpawner";
      return legacyFormatted(text10);
   }

   public Text spawnerName(ItemStack stack29) {
      Text text11 = stack29.get(DataComponentTypes.CUSTOM_NAME);
      if (text11 != null) {
         return Text.literal(text11.getString()).formatted(Formatting.WHITE, Formatting.ITALIC);
      } else {
         SpawnerEntityCatalog spawnerEntityCatalog5 = this.catalogFor(stack29.getItem());
         return styled("Spawner", Formatting.LIGHT_PURPLE);
      }
   }

   public List<Text> lootTooltip(int i58, boolean flag8, boolean flag9) {
      return this.buildLootLore(new ItemStack(this.getItem(), i58), flag8, flag9);
   }

   public List<Text> buildLootLore(ItemStack stack30, boolean flag10, boolean flag11) {
      int i59 = stack30.getCount();
      ArrayList list8 = new ArrayList();
      list8.add(styled(this.catalogFor(stack30.getItem()).text, Formatting.YELLOW));
      if (flag10) {
         list8.add(styled("~", Formatting.DARK_GRAY).append(colored("$ ", 65280)).append(styled(this.formatAmount(i59), Formatting.WHITE)));
      }

      list8.add(Text.empty());
      list8.add(styled("Interact with Spawn Egg:", Formatting.GRAY));
      list8.add(styled(" Sets Mob Type", Formatting.BLUE));
      if (flag11) {
         list8.add(styled("minecraft:spawner", Formatting.DARK_GRAY));
         list8.add(styled("13 component(s)", Formatting.DARK_GRAY));
      }

      return list8;
   }

   public boolean isShulkerScreen() {
      MinecraftClient client20 = MinecraftClient.getInstance();
      if (client20 == null) {
         return false;
      } else if (client20.currentScreen instanceof HandledScreen handledScreen) {
         Text text12 = handledScreen.getTitle();
         return text12 == null ? false : text12.getString().toLowerCase(Locale.ROOT).contains("shulker");
      } else {
         return false;
      }
   }

   public boolean isGlinting() {
      FakeSpawner fakeSpawner7 = FakeSpawner.getFakeSpawner();
      return fakeSpawner7 != null && fakeSpawner7.isEnchantGlint();
   }

   public void openLoot() {
      this.openSpawnerMenu(this.blockPos);
   }

   public void openSpawnerMenu(BlockPos pos39) {
      this.assertMainThread();
      MinecraftClient client21 = MinecraftClient.getInstance();
      if (this.isActive() && client21 != null && client21.world != null && client21.player != null) {
         this.blockPos = pos39 == null ? null : pos39.toImmutable();
         long l35 = this.createdAt(pos39);
         int i60 = this.previewCount(pos39);
         SpawnerEntityCatalog spawnerEntityCatalog6 = this.catalogAt(pos39);
         FakeSpawnerController.State state12 = this.pileStateFor(l35, i60, spawnerEntityCatalog6);
         Map<Item, Integer> map7 = pos39 == null ? Map.of() : this.mapByLong.getOrDefault(pos39.asLong(), Map.of());
         state12 = new FakeSpawnerController.State(
            Math.max(0, state12.intValue - map7.getOrDefault(spawnerEntityCatalog6.item, 0) - ShopPurchaseController.purchased(spawnerEntityCatalog6.item)),
            Math.max(0, state12.intValue2 - map7.getOrDefault(spawnerEntityCatalog6.item2, 0) - ShopPurchaseController.purchased(spawnerEntityCatalog6.item2)),
            state12.doubleValue,
            state12.doubleValue2
         );
         String text13 = i60 + " " + smallCaps(spawnerEntityCatalog6.text.toLowerCase(Locale.ROOT) + " spawner" + (i60 == 1 ? "" : "s"));
         SimpleInventory simpleInventory = new SimpleInventory(54);
         int i61 = 0;
         i61 = fillSlots(simpleInventory, i61, spawnerEntityCatalog6.item, state12.intValue);
         fillSlots(simpleInventory, i61, spawnerEntityCatalog6.item2, state12.intValue2);
         simpleInventory.setStack(
            48,
            withLore(
               Items.GOLD_INGOT.getDefaultStack(),
               styled("Sell All", Formatting.WHITE),
               List.of(styled("Click to sell all loot", Formatting.GRAY).formatted(Formatting.ITALIC))
            )
         );
         simpleInventory.setStack(
            49,
            withLore(
               spawnerEntityCatalog6.getItemStack(),
               coloredHex(i60 + " " + spawnerEntityCatalog6.text.toLowerCase(Locale.ROOT) + " spawner" + (i60 == 1 ? "" : "s"), 64648),
               this.lootLines(state12, spawnerEntityCatalog6)
            )
         );
         simpleInventory.setStack(
            50,
            withLore(
               Items.DROPPER.getDefaultStack(),
               styled("Drop Loot", Formatting.WHITE),
               List.of(styled("Click to drop all loot on the page", Formatting.GRAY).formatted(Formatting.ITALIC))
            )
         );
         GenericContainerScreenHandler genericContainerScreenHandler = new GenericContainerScreenHandler(ScreenHandlerType.GENERIC_9X6, 0, client21.player.getInventory(), simpleInventory, 6);
         client21.setScreen(new SpawnerLootScreen(genericContainerScreenHandler, client21.player.getInventory(), Text.literal(text13), pos39));
      }
   }

   public void addLoot(BlockPos pos40, Item item7, int i62) {
      if (pos40 != null && item7 != null && i62 > 0) {
         this.mapByLong.computeIfAbsent(pos40.asLong(), arg16 -> new HashMap<>()).merge(item7, i62, Integer::sum);
      }
   }

   public long worthOf(ItemStack stack31) {
      if (!this.isActive() || stack31.isEmpty() || AuctionMenuText.isRealPurchase(stack31)) {
         return 0L;
      } else if (this.isAuctionFake(stack31)) {
         return stack31.getCount() * 1000L;
      } else if (SpawnerEntityCatalog.isDropItem(stack31.getItem())) {
         return this.unitPrice(stack31.getItem(), stack31.getCount());
      } else {
         ContainerComponent containerComponent = stack31.get(DataComponentTypes.CONTAINER);
         return containerComponent == null ? 0L : StreamSupport.stream(containerComponent.iterateNonEmptyCopy().spliterator(), false).mapToLong(this::worthOf).sum() * stack31.getCount();
      }
   }

   public Text shortPriceText(long l36) {
      double d6 = l36 >= 1000000000L ? 1.0E9 : (l36 >= 1000000L ? 1000000.0 : (l36 >= 1000L ? 1000.0 : 1.0));
      String text14 = d6 == 1.0E9 ? "B" : (d6 == 1000000.0 ? "M" : (d6 == 1000.0 ? "K" : ""));
      return styled("~", Formatting.DARK_GRAY)
         .append(colored("$ ", 65280))
         .append(styled(formatNumber(l36 / d6, d6 == 1.0 ? 0 : 1) + text14, Formatting.WHITE));
   }

   public long boneWorth(int i63) {
      return this.unitPrice(Items.BONE, i63);
   }

   public long unitPrice(Item item8, int i64) {
      Double doubleValue3 = FakeSpawner.getFakeSpawner().unitPrice(Registries.ITEM.getId(item8).toString());
      if (doubleValue3 != null) {
         return Math.round(doubleValue3 * Math.max(0, i64));
      } else {
         String text15 = Registries.ITEM.getId(item8).getPath().replace('_', ' ');
         DonutAuctionApi donutAuctionApi = DonutAuctionApi.getZ();
         donutAuctionApi.lookup(text15, arg17 -> {});
         double d7 = this.doubleByItem.getOrDefault(item8, (double)donutAuctionApi.cachedPrice(text15));
         return Math.round(d7 * Math.max(0, i64));
      }
   }

   public void readSellOrder() {
      MinecraftClient client22 = MinecraftClient.getInstance();
      if (client22.player != null && client22.currentScreen != null && client22.currentScreen.getTitle().getString().toLowerCase(Locale.ROOT).contains("order")) {
         ScreenHandler screenHandler = client22.player.currentScreenHandler;
         HashMap<Item, Double> map8 = new HashMap<>();

         for (Slot slot2 : screenHandler.slots) {
            if (slot2.inventory != client22.player.getInventory()) {
               ItemStack stack32 = slot2.getStack();
               if (SpawnerEntityCatalog.isDropItem(stack32.getItem())) {
                  LoreComponent loreComponent = stack32.get(DataComponentTypes.LORE);
                  if (loreComponent != null) {
                     for (Text text16 : loreComponent.lines()) {
                        String text17 = text16.getString().toLowerCase(Locale.ROOT);
                        if (text17.contains("each") || text17.contains("per item") || text17.contains("unit price")) {
                           Matcher matcher2 = Pattern.compile("\\$\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([kmb]?)").matcher(text17);
                           if (matcher2.find()) {
                              double d8 = Double.parseDouble(matcher2.group(1).replace(",", ""));
                              String text18 = matcher2.group(2);

                              d8 *= switch (text18) {
                                 case "k" -> 1000;
                                 case "m" -> 1000000;
                                 case "b" -> 1000000000;
                                 default -> 1;
                              };
                              if (Double.isFinite(d8) && d8 > 0.0) {
                                 map8.merge(stack32.getItem(), d8, Math::max);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         map8.forEach((arg18, arg19) -> this.doubleByItem.merge(arg18, arg19, Math::max));
      }
   }

   public int boneCount() {
      return this.countBones(Items.BONE);
   }

   private boolean isSpawnerDrop(ItemStack stack33) {
      if (stack33.contains(DataComponentTypes.CUSTOM_NAME)) {
         return false;
      } else {
         FakeSpawner fakeSpawner8 = FakeSpawner.getFakeSpawner();

         for (SpawnerEntityCatalog spawnerEntityCatalog7 : SpawnerEntityCatalog.values()) {
            String text19 = fakeSpawner8.itemAt(spawnerEntityCatalog7.ordinal());
            if (text19 != null && !text19.isBlank() && stack33.isOf(spawnerEntityCatalog7.item)) {
               return true;
            }
         }

         return false;
      }
   }

   private int countBones(Item item9) {
      MinecraftClient client23 = MinecraftClient.getInstance();
      if (this.isActive() && client23.player != null) {
         int i65 = -1;
         int i66 = 0;

         for (int i67 = 0; i67 < 36; i67++) {
            ItemStack stack34 = client23.player.getInventory().getStack(i67);
            if (stack34.isOf(item9) && !stack34.contains(DataComponentTypes.CUSTOM_NAME) && !FakeSpawnerBones.isWithdrawn(stack34) && stack34.getCount() > i66) {
               i65 = i67;
               i66 = stack34.getCount();
            }
         }

         return this.z = i65;
      } else {
         return -1;
      }
   }

   public void setPreviewSlot(int i68) {
   }

   public void onSlotUpdate(ScreenHandler screenHandler2, Slot slot3) {
   }

   public void onSlotChanged(Slot slot4) {
   }

   public void onBreakConfirmed(BlockPos pos41) {
      if (pos41 != null && this.beginBreak(pos41.asLong())) {
         this.clearBreakAnimation(pos41);
         this.rerender(pos41);
         ClientLog.debug("FakeSpawner", "Final break predicted at {}; retaining pile and reservations until server acknowledgment", pos41);
      }
   }

   boolean beginBreak(long l37) {
      return this.integerByLong.getOrDefault(l37, 0) > 0 && this.longSet6.add(l37);
   }

   boolean consumeBreak(long l38) {
      return this.longSet6.remove(l38);
   }

   public BlockState worldState(World world7, BlockPos pos42, BlockState state13) {
      if (this.isActive() && world7 == this.world && this.integerByLong.getOrDefault(pos42.asLong(), 0) > 0 && world7 instanceof ClientWorld world8) {
         if (world7.isOutOfHeightLimit(pos42)) {
            return Blocks.AIR.getDefaultState();
         } else {
            WorldChunk worldChunk3 = world8.getWorldChunk(pos42);
            return worldChunk3.getSection(worldChunk3.getSectionIndex(pos42.getY())).getBlockState(pos42.getX() & 15, pos42.getY() & 15, pos42.getZ() & 15);
         }
      } else {
         return state13;
      }
   }

   public void runVisual(Runnable task) {
      MinecraftClient client24 = MinecraftClient.getInstance();
      if (this.isActive() && client24.player != null && client24.isOnThread()) {
         try {
            this.runWithInventory(client24.player.getInventory(), task);
         } finally {
            this.refreshInventory();
         }
      } else {
         task.run();
      }
   }

   void runWithInventory(Inventory inventory4, Runnable task2) {
      try {
         task2.run();
      } finally {
         VisualInventory.markDirty();
      }
   }

   private void hideStack(int i69, ItemStack stack35) {
      ItemStack stack36 = this.itemStackByInteger.get(i69);
      if (stack36 != null && stack35.isOf(stack36.getItem()) && stack35.getCount() >= stack36.getCount() && !ItemStack.areItemsAndComponentsEqual(stack35, stack36)) {
         this.itemStackByInteger.put(i69, stack35.copyWithCount(stack36.getCount()));

         for (Deque queue5 : this.dequeByLong.values()) {
            ArrayDeque queue6 = new ArrayDeque();

            for (FakeSpawnerController.HiddenStack hiddenStack6 : (Iterable<FakeSpawnerController.HiddenStack>) (Iterable<?>) queue5) {
               queue6.addLast(
                  hiddenStack6.preferredSlot == i69 && hiddenStack6.stack.isOf(stack35.getItem())
                     ? new FakeSpawnerController.HiddenStack(i69, stack35.copyWithCount(hiddenStack6.stack.getCount()))
                     : hiddenStack6
               );
            }

            queue5.clear();
            queue5.addAll(queue6);
         }
      }
   }

   public boolean isHiddenStack(ItemStack stack37) {
      return this.isActive()
         && !stack37.isEmpty()
         && this.itemStackByInteger.values().stream().anyMatch(arg20 -> ItemStack.areItemsAndComponentsEqual(stack37, arg20));
   }

   public boolean interceptClick(int i70, int i71, int i72, SlotActionType slotActionType) {
      if (!this.isActive() || FakeSpawnerTransaction.isLocked()) {
         return true;
      } else if (FakeSpawnerTransaction.isActive()) {
         return false;
      } else {
         ClientPlayerEntity player7 = MinecraftClient.getInstance().player;
         return player7 != null && player7.currentScreenHandler.syncId == i70 ? this.interceptHandlerClick(player7.currentScreenHandler, i71, i72, slotActionType) : true;
      }
   }

   public boolean interceptHandlerClick(ScreenHandler screenHandler3, int i73, int i74, SlotActionType slotActionType2) {
      if (!this.isActive() || FakeSpawnerTransaction.isLocked()) {
         return true;
      } else if (FakeSpawnerTransaction.isActive()) {
         return false;
      } else {
         ClientPlayerEntity player8 = MinecraftClient.getInstance().player;
         if (player8 == null) {
            return true;
         } else if (screenHandler3 != player8.currentScreenHandler && screenHandler3 != player8.playerScreenHandler) {
            return false;
         } else {
            if (i73 >= 0 && i73 < screenHandler3.slots.size()) {
               Slot slot5 = screenHandler3.getSlot(i73);
               if (slot5.inventory == player8.getInventory()
                  && (this.isHiddenIndex(slot5.getIndex()) || ShopPurchaseController.hasSlot(slot5.getIndex()) || this.isHiddenSlot(slot5.getIndex()))) {
                  return false;
               }
            }

            return slotActionType2 != SlotActionType.SWAP || !this.isHiddenIndex(i74) && !ShopPurchaseController.hasSlot(i74) && !this.isHiddenSlot(i74)
               ? slotActionType2 != SlotActionType.PICKUP_ALL || !this.isHiddenStack(screenHandler3.getCursorStack())
               : false;
         }
      }
   }

   public void runForSlot(int i75, Runnable task3) {
      this.runVisual(task3);
   }

   public boolean isSellSlotClick(int i76, int i77) {
      MinecraftClient client25 = MinecraftClient.getInstance();
      ItemStack stack38 = this.itemStackByInteger.get(i77);
      if (stack38 == null || stack38.isEmpty()) {
         return false;
      } else if (client25.player != null
         && client25.interactionManager != null
         && i76 >= 9
         && i76 < 36
         && !this.isHiddenIndex(i76)
         && client25.player.playerScreenHandler.getCursorStack().isEmpty()
         && client25.player.currentScreenHandler == client25.player.playerScreenHandler) {
         if (this.isSpawnerDrop(client25.player.getInventory().getStack(i76))) {
            this.setPreviewSlot(i77);
         }

         FakeSpawnerTransaction.runIfActive(() -> client25.interactionManager.clickSlot(0, i76, i77, SlotActionType.SWAP, client25.player));
         if (stack38 != null && !stack38.isEmpty()) {
            this.itemStackByInteger.remove(i77);
            this.itemStackByInteger.put(i76, stack38);

            for (Deque queue7 : this.dequeByLong.values()) {
               ArrayDeque queue8 = new ArrayDeque();

               for (FakeSpawnerController.HiddenStack hiddenStack7 : (Iterable<FakeSpawnerController.HiddenStack>) (Iterable<?>) queue7) {
                  queue8.addLast(hiddenStack7.preferredSlot == i77 ? new FakeSpawnerController.HiddenStack(i76, hiddenStack7.stack) : hiddenStack7);
               }

               queue7.clear();
               queue7.addAll(queue8);
            }

            VisualInventory.markDirty();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean isHiddenIndex(int i78) {
      return this.isActive() && this.itemStackByInteger.containsKey(i78) && !this.itemStackByInteger.get(i78).isEmpty();
   }

   public int fakeCountAt(int i79, ItemStack stack39) {
      ItemStack stack40 = this.itemStackByInteger.get(i79);
      return this.isActive() && stack40 != null && stack39.isOf(stack40.getItem()) ? Math.max(0, stack39.getCount() - stack40.getCount()) : 0;
   }

   public ItemStack slotDisplayStack(int i80, ItemStack stack41) {
      if (!this.isHiddenIndex(i80)) {
         return stack41;
      } else {
         int i81 = this.fakeCountAt(i80, stack41);
         return i81 == 0 ? ItemStack.EMPTY : Sha256Digest.markPreview(stack41.copyWithCount(i81));
      }
   }

   public boolean dispatchClick(ScreenHandler screenHandler4, List<FakeSpawnerTransaction.Snapshot> list9) {
      MinecraftClient client26 = MinecraftClient.getInstance();
      if (client26.player != null
         && screenHandler4 == client26.player.playerScreenHandler
         && client26.player.isInCreativeMode()
         && client26.player.currentScreenHandler instanceof CreativeScreenHandler) {
         this.runVisual(() -> {
            for (FakeSpawnerTransaction.Snapshot snapshot6 : list9) {
               screenHandler4.onSlotClick(snapshot6.slot(), snapshot6.button(), snapshot6.type(), client26.player);
            }

            screenHandler4.sendContentUpdates();
         });
         return true;
      } else {
         return false;
      }
   }

   public boolean interceptPickup(ScreenHandler screenHandler5, Slot slot6, int i82) {
      MinecraftClient client27 = MinecraftClient.getInstance();
      if (client27.player != null && slot6 != null && slot6.inventory == client27.player.getInventory() && i82 >= 0 && i82 <= 1) {
         int i83 = slot6.getIndex();
         ItemStack stack42 = client27.player.getInventory().getStack(i83);
         int i84 = this.fakeCountAt(i83, stack42);
         if (i84 != 0 && screenHandler5.getCursorStack().isEmpty()) {
            int i85 = i82 == 0 ? i84 : (i84 + 1) / 2;
            ArrayList list10 = new ArrayList();
            list10.add(new FakeSpawnerTransaction.Snapshot(slot6.id, 0, SlotActionType.PICKUP));

            for (int i86 = 0; i86 < stack42.getCount() - i85; i86++) {
               list10.add(new FakeSpawnerTransaction.Snapshot(slot6.id, 1, SlotActionType.PICKUP));
            }

            int i87 = stack42.getCount() - i84;
            if (this.dispatchClick(screenHandler5, list10)) {
               ClientLog.debug("FakeSpawner", "Creative surplus picked physical={} amount={} reserved={}", i83, i85, i87);
               return true;
            } else {
               FakeSpawnerTransaction.begin(
                  screenHandler5, "pick unreserved surplus", list10, stack42.copyWithCount(i85), VisualInventory::markDirty, VisualInventory::markDirty
               );
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private int freeSlot() {
      PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();

      for (int i88 = 0; i88 < 36; i88++) {
         if (!this.isHiddenIndex(i88) && !this.isHiddenSlot(i88) && playerInventory.getStack(i88).isEmpty()) {
            return i88;
         }
      }

      return -1;
   }

   public int bonePrice(int i89) {
      return this.shopPrice(Items.BONE, i89);
   }

   public int shopPrice(Item item10, int i90) {
      return ShopPurchaseController.shopCount(item10, i90);
   }

   public boolean isLocked(ItemStack stack43) {
      return false;
   }

   public boolean isBoneSellable() {
      return this.boneValue(1) == 1;
   }

   public int boneValue(int i91) {
      return this.sellPrice(Items.BONE, i91);
   }

   public int sellPrice(Item item11, int i92) {
      return this.shopPrice(item11, i92);
   }

   public boolean isSellAllSlot(int i93) {
      return i93 == 48 || i93 == 50;
   }

   public boolean isSellScreen(Text text20, ScreenHandler screenHandler6) {
      if (text20 != null && screenHandler6 != null) {
         String text21 = text20.getString().toLowerCase(Locale.ROOT);
         return text21.contains("sell") && screenHandler6.slots.size() >= 72;
      } else {
         return false;
      }
   }

   public Text sellTitle(Text text22) {
      return text22 == null ? Text.literal(smallCaps("place items in here to sell")) : Text.literal(smallCaps(text22.getString()));
   }

   public void onSaleConfirmed(Text text23, ScreenHandler screenHandler7) {
      if (this.isActive() && this.isSellScreen(text23, screenHandler7)) {
         long l39 = 0L;

         for (int i94 = 0; i94 < Math.max(0, screenHandler7.slots.size() - 36); i94++) {
            l39 += this.worthOf(screenHandler7.getSlot(i94).getStack());
         }

         if (l39 > 0L) {
            FakePaymentNotice.schedule(l39);
         }
      }
   }

   private long createdAt(BlockPos pos43) {
      long l40 = System.currentTimeMillis();
      return pos43 == null ? l40 : this.longByLong.computeIfAbsent(pos43.asLong(), arg21 -> l40);
   }

   private int previewCount(BlockPos pos44) {
      return pos44 == null ? Math.max(1, FakeSpawner.getFakeSpawner().getPreviewCount()) : Math.max(1, this.integerByLong.getOrDefault(pos44.asLong(), 1));
   }

   private FakeSpawnerController.State pileState(long l41, int i95) {
      return this.pileStateFor(l41, i95, SpawnerEntityCatalog.SKELETON);
   }

   private FakeSpawnerController.State pileStateFor(long l42, int i96, SpawnerEntityCatalog spawnerEntityCatalog8) {
      double d9 = this.lootFill(i96);
      double d10 = spawnerEntityCatalog8.item2 == Items.AIR ? 0.0 : Math.max(0.15, d9 * 0.33);
      long l43 = Math.max(0L, System.currentTimeMillis() - l42);
      long l44 = l43 / 60000L;
      return new FakeSpawnerController.State(Math.max(0, (int)(l44 * d9)), Math.max(0, (int)(l44 * d10)), d9, d10);
   }

   private double lootFill(int i97) {
      int i98 = Math.max(1, i97);
      if (i98 == 1) {
         return 1.9;
      } else {
         return i98 <= 64 ? i98 * 1.9453125 : 124.5 + (i98 - 64) * 0.88671875;
      }
   }

   private static int fillSlots(SimpleInventory simpleInventory2, int i99, Item item12, int i100) {
      int i101 = Math.max(0, i100);

      while (i101 > 0 && i99 < 45) {
         int i102 = Math.min(64, i101);
         simpleInventory2.setStack(i99++, new ItemStack(item12, i102));
         i101 -= i102;
      }

      return i99;
   }

   private List<Text> lootLines(FakeSpawnerController.State state14, SpawnerEntityCatalog spawnerEntityCatalog9) {
      int i103 = state14 == null ? 0 : Math.max(0, state14.intValue2);
      int i104 = state14 == null ? 0 : Math.max(0, state14.intValue);
      if (i103 <= 0 && i104 <= 0) {
         return List.of(colored("(0% filled)", 64648));
      } else {
         ArrayList list11 = new ArrayList();
         if (i103 > 0) {
            list11.add(colored(i103 + " ", 64648).append(spawnerEntityCatalog9.item2.getName(new ItemStack(spawnerEntityCatalog9.item2)).copy().formatted(Formatting.WHITE)));
         }

         if (i104 > 0) {
            list11.add(colored(i104 + " ", 64648).append(spawnerEntityCatalog9.item.getName(new ItemStack(spawnerEntityCatalog9.item)).copy().formatted(Formatting.WHITE)));
         }

         list11.add(colored("(0% filled)", 64648));
         return list11;
      }
   }

   private boolean returnMinedItems(long l45, int i105) {
      MinecraftClient client28 = MinecraftClient.getInstance();
      if (client28.player != null
         && !FakeSpawnerTransaction.isActive()
         && client28.player.currentScreenHandler == client28.player.playerScreenHandler
         && client28.player.playerScreenHandler.getCursorStack().isEmpty()) {
         Deque queue9 = this.dequeByLong.get(l45);
         if (queue9 != null && !queue9.isEmpty()) {
            LinkedHashMap<Integer, Integer> map9 = new LinkedHashMap<>();
            int i106 = i105;

            for (FakeSpawnerController.HiddenStack hiddenStack8 : (Iterable<FakeSpawnerController.HiddenStack>) (Iterable<?>) queue9.reversed()) {
               ItemStack stack44 = client28.player.getInventory().getStack(hiddenStack8.preferredSlot);
               if (!stack44.isOf(hiddenStack8.stack.getItem()) || stack44.getCount() < hiddenStack8.stack.getCount()) {
                  return false;
               }

               int i107 = Math.min(i106, hiddenStack8.stack.getCount());
               map9.merge(hiddenStack8.preferredSlot, i107, Integer::sum);
               i106 -= i107;
               if (i106 <= 0) {
                  break;
               }
            }

            int i108 = i105 - i106;
            int i109 = -1;

            for (Entry entry11 : map9.entrySet()) {
               ItemStack stack45 = this.itemStackByInteger.get(entry11.getKey());
               if (stack45 != null
                  && stack45.getCount() == (Integer)entry11.getValue()
                  && client28.player.getInventory().getStack((Integer)entry11.getKey()).getCount() == (Integer)entry11.getValue()) {
                  i109 = (Integer)entry11.getKey();
                  break;
               }
            }

            if (i109 < 0) {
               i109 = this.freeSlot();
            }

            if (i109 < 0) {
               return false;
            } else {
               ArrayList list12 = new ArrayList();

               for (Entry entry12 : map9.entrySet()) {
                  if ((Integer)entry12.getKey() != i109) {
                     list12.addAll(
                        FakeSpawnerTransaction.planTransfers(
                           (Integer)entry12.getKey(), i109, (Integer)entry12.getValue(), client28.player.getInventory().getStack((Integer)entry12.getKey()).getCount()
                        )
                     );
                  }
               }

               if (list12.isEmpty()) {
                  this.takeHidden(l45, i105);
                  if (i106 > 0) {
                     this.restoreStack(new ItemStack(this.dropItemAt(l45), i106), i106);
                  }

                  VisualInventory.markDirty();
                  return true;
               } else {
                  int i110 = i109;
                  int i111 = i106;
                  FakeSpawnerTransaction.beginCurrent("mining return", list12, () -> {
                     this.takeHidden(l45, i105);
                     this.updateBreak(l45, i105);
                     if (i111 > 0) {
                        this.restoreStack(new ItemStack(this.dropItemAt(l45), i111), i111);
                     }

                     this.playBreakSound(BlockPos.fromLong(l45), true);
                     VisualInventory.markDirty();
                     this.debug("Mining return predicted pile={} physical={} amount={} worldPending={}", l45, i110, i108, i111);
                  }, () -> this.syncInventory());
                  return false;
               }
            }
         } else {
            this.restoreStack(new ItemStack(this.dropItemAt(l45), i105), i105);
            return true;
         }
      } else {
         return false;
      }
   }

   private void restoreStack(ItemStack stack46, int i112) {
      if (i112 > 0 && !stack46.isEmpty()) {
         PlayerInventory playerInventory2 = MinecraftClient.getInstance().player.getInventory();
         int i113 = -1;

         for (int i114 = 0; i114 < 36; i114++) {
            if (!this.isHiddenIndex(i114)) {
               ItemStack stack47 = playerInventory2.getStack(i114);
               FakeSpawnerController.Snapshot2 snapshot23 = this.snapshot2ByInteger.get(i114);
               if (snapshot23 != null && ItemStack.areItemsAndComponentsEqual(snapshot23.stack, stack46) && snapshot23.expected + i112 <= stack46.getMaxCount()) {
                  i113 = i114;
                  break;
               }

               if (snapshot23 == null && !stack47.isEmpty() && ItemStack.areItemsAndComponentsEqual(stack47, stack46) && stack47.getCount() + i112 <= stack47.getMaxCount()) {
                  i113 = i114;
                  break;
               }
            }
         }

         if (i113 < 0) {
            i113 = this.freeSlot();
         }

         if (i113 >= 0) {
            int i115 = playerInventory2.getStack(i113).isEmpty() && !this.snapshot2ByInteger.containsKey(i113) ? VisualInventory.freeSlot() : -1;
            this.recordSlotChange(i113, stack46, 0, i112);
            if (i115 >= 0) {
               VisualInventory.move(i115, i113);
            }
         }
      }
   }

   private void recordSlotChange(int i116, ItemStack stack48, int i117, int i118) {
      if (i118 > 0) {
         FakeSpawnerController.Snapshot2 snapshot24 = this.snapshot2ByInteger.get(i116);
         int i119 = MinecraftClient.getInstance().player.getInventory().getStack(i116).getCount();
         int i120 = snapshot24 != null && ItemStack.areItemsAndComponentsEqual(snapshot24.stack, stack48) ? Math.max(snapshot24.expected + i117, i119) : i119;
         this.snapshot2ByInteger
            .put(i116, new FakeSpawnerController.Snapshot2(stack48.copyWithCount(1), i120 + i118, MinecraftClient.getInstance().player.age + 100));
         VisualInventory.invalidate();
      }
   }

   public boolean isHiddenSlot(int i121) {
      return this.snapshot2ByInteger.containsKey(i121);
   }

   public ItemStack displayStackAt(int i122, ItemStack stack49) {
      FakeSpawnerController.Snapshot2 snapshot25 = this.snapshot2ByInteger.get(i122);
      return snapshot25 != null && stack49.isEmpty() ? Sha256Digest.markPreview(snapshot25.stack.copyWithCount(snapshot25.expected)) : stack49;
   }

   private FakeSpawnerController.HiddenStack takeHidden(long l46, int i123) {
      Deque queue10 = this.dequeByLong.get(l46);
      if (queue10 != null && !queue10.isEmpty() && i123 > 0) {
         int i124 = i123;
         int i125 = -1;
         ItemStack stack50 = ItemStack.EMPTY;

         while (i124 > 0 && !queue10.isEmpty()) {
            FakeSpawnerController.HiddenStack hiddenStack9 = (FakeSpawnerController.HiddenStack)queue10.removeLast();
            if (hiddenStack9 != null && hiddenStack9.stack != null && !hiddenStack9.stack.isEmpty()) {
               if (i125 < 0) {
                  i125 = hiddenStack9.preferredSlot;
               }

               if (stack50.isEmpty()) {
                  stack50 = hiddenStack9.stack.copy();
               }

               int i126 = Math.min(i124, hiddenStack9.stack.getCount());
               ItemStack stack51 = this.itemStackByInteger.get(hiddenStack9.preferredSlot);
               if (stack51 != null && ItemStack.areItemsAndComponentsEqual(stack51, hiddenStack9.stack)) {
                  if (stack51.getCount() <= i126) {
                     this.itemStackByInteger.remove(hiddenStack9.preferredSlot);
                  } else {
                     this.itemStackByInteger.put(hiddenStack9.preferredSlot, stack51.copyWithCount(stack51.getCount() - i126));
                  }
               }

               i124 -= i126;
               int i127 = hiddenStack9.stack.getCount() - i126;
               if (i127 > 0) {
                  queue10.addLast(new FakeSpawnerController.HiddenStack(hiddenStack9.preferredSlot, hiddenStack9.stack.copyWithCount(i127)));
               }
            }
         }

         if (queue10.isEmpty()) {
            this.dequeByLong.remove(l46);
         }

         return stack50.isEmpty() ? null : new FakeSpawnerController.HiddenStack(i125, stack50.copyWithCount(i123));
      } else {
         return null;
      }
   }

   private boolean restoreHiddenStack(long l47, FakeSpawnerController.HiddenStack hiddenStack10, boolean flag12) {
      if (hiddenStack10 != null && !hiddenStack10.stack.isEmpty()) {
         MinecraftClient client29 = MinecraftClient.getInstance();
         if (client29.player == null) {
            return false;
         } else {
            int i128 = hiddenStack10.preferredSlot;
            if (i128 >= 0 && i128 < client29.player.getInventory().size() && !this.itemStackByInteger.containsKey(i128)) {
               ItemStack stack52 = client29.player.getInventory().getStack(i128);
               int i129 = hiddenStack10.stack.getCount();
               int i130 = flag12 && !client29.player.isInCreativeMode() ? i129 - 1 : i129;
               if (i130 <= 0) {
                  return true;
               } else if (stack52.isOf(hiddenStack10.stack.getItem()) && stack52.getCount() >= i130) {
                  this.itemStackByInteger.put(i128, stack52.copyWithCount(i130));
                  this.dequeByLong
                     .computeIfAbsent(l47, arg22 -> new ArrayDeque<>())
                     .addFirst(new FakeSpawnerController.HiddenStack(i128, stack52.copyWithCount(i130)));
                  VisualInventory.markDirty();
                  ClientLog.debug(
                     "FakeSpawner",
                     "Reservation created pile={} physical={} item={} reserved={} real={}",
                     l47,
                     i128,
                     Registries.ITEM.getId(stack52.getItem()),
                     i130,
                     stack52.getCount()
                  );
                  return true;
               } else {
                  return false;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private void spawnBreakParticles(BlockPos pos45, Direction direction3) {
      MinecraftClient client30 = MinecraftClient.getInstance();
      if (client30 != null && client30.particleManager != null && client30.world != null && pos45 != null) {
         double d11 = pos45.getX() + 0.5;
         double d12 = pos45.getY() + 0.55;
         double d13 = pos45.getZ() + 0.5;
         if (direction3 != null) {
            d11 += direction3.getOffsetX() * 0.42;
            d12 += direction3.getOffsetY() * 0.42;
            d13 += direction3.getOffsetZ() * 0.42;
         }

         BlockStateParticleEffect blockStateParticleEffect = new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.SPAWNER.getDefaultState());

         for (int i131 = 0; i131 < 1; i131++) {
            client30.particleManager
               .addParticle(
                  blockStateParticleEffect,
                  d11,
                  d12,
                  d13,
                  (client30.world.getRandom().nextDouble() - 0.5) * 0.14,
                  client30.world.getRandom().nextDouble() * 0.12 + 0.02,
                  (client30.world.getRandom().nextDouble() - 0.5) * 0.14
               );
         }
      }
   }

   private void animateBreak(MinecraftClient client31, BlockPos pos46, Direction direction4, double d14) {
      if (client31 != null && client31.player != null && client31.worldRenderer != null && pos46 != null) {
         int i132 = MathHelper.clamp((int)(d14 * 10.0), 0, 9);
         client31.world.setBlockBreakingInfo(client31.player.getId(), pos46, i132);
         if (d14 <= 0.0) {
            return;
         }

         long l48 = pos46.asLong();
         long l49 = client31.player.age;
         long l50 = this.longByLong2.getOrDefault(l48, 0L);
         if (l49 - l50 >= 4L) {
            this.longByLong2.put(l48, l49);
            this.spawnBreakParticles(pos46, direction4);
            this.playBreakSound(pos46, false);
         }
      }
   }

   private void clearBreakAnimation(BlockPos pos47) {
      MinecraftClient client32 = MinecraftClient.getInstance();
      if (client32 != null && client32.player != null && client32.worldRenderer != null && pos47 != null) {
         client32.world.setBlockBreakingInfo(client32.player.getId(), pos47, -1);
      }
   }

   private void spawnParticles(World world9, BlockPos pos48) {
      MinecraftClient client33 = MinecraftClient.getInstance();
      if (client33 != null && client33.particleManager != null && pos48 != null) {
         double d15 = pos48.getX() + 0.5 + (world9.getRandom().nextDouble() - 0.5) * 0.45;
         double d16 = pos48.getY() + 0.35 + world9.getRandom().nextDouble() * 0.45;
         double d17 = pos48.getZ() + 0.5 + (world9.getRandom().nextDouble() - 0.5) * 0.45;
         client33.particleManager.addParticle(ParticleTypes.FLAME, d15, d16, d17, 0.0, 0.006, 0.0);
         if (world9.getRandom().nextInt(4) == 0) {
            client33.particleManager.addParticle(ParticleTypes.SMOKE, d15, d16 + 0.02, d17, 0.0, 0.004, 0.0);
         }
      }
   }

   private void chat(String text24) {
      MinecraftClient client34 = MinecraftClient.getInstance();
      if (client34 != null && client34.player != null && text24 != null && !text24.isBlank()) {
         ChatMessages.show(colored(text24, 16711680), false);
         ChatMessages.show(colored(text24, 16711680), true);
      }
   }

   private void debug(String text25, Object... var2) {
      if (Boolean.getBoolean("larp.debug")) {
         ClientLog.debug("FakeSpawner", text25, var2);
      }
   }

   private void debugEvent(String text26, long l51, String text27, Object... var5) {
      if (Boolean.getBoolean("larp.debug")) {
         long l52 = System.currentTimeMillis();
         if (l52 >= this.longValue7) {
            this.longValue7 = l52 + l51;
            this.debug(text27, var5);
         }
      }
   }

   private static ItemStack withLore(ItemStack stack53, Text text28, List<Text> list13) {
      stack53.set(DataComponentTypes.CUSTOM_NAME, text28);
      stack53.set(DataComponentTypes.RARITY, Rarity.COMMON);
      if (list13 != null && !list13.isEmpty()) {
         stack53.set(DataComponentTypes.LORE, new LoreComponent(list13));
      }

      return stack53;
   }

   private static Text coloredText(String text29, Formatting formatting) {
      return styled(smallCaps(text29), formatting);
   }

   private static MutableText styled(String text30, Formatting formatting2) {
      return Text.literal(text30).setStyle(Style.EMPTY.withFormatting(formatting2).withItalic(false));
   }

   private static Text coloredHex(String text31, int i133) {
      return colored(smallCaps(text31), i133);
   }

   private static MutableText colored(String text32, int i134) {
      return Text.literal(text32).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(i134)).withItalic(false));
   }

   private static String smallCaps(String text33) {
      StringBuilder builder = new StringBuilder();

      for (int i135 = 0; i135 < text33.length(); i135++) {
         char c = text33.charAt(i135);
         if (c >= 'A' && c <= 'Z') {
            builder.append("ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀsᴛᴜᴠᴡxʏᴢ".charAt(c - 'A'));
         } else if (c >= 'a' && c <= 'z') {
            builder.append("ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀsᴛᴜᴠᴡxʏᴢ".charAt(c - 'a'));
         } else {
            builder.append(c);
         }
      }

      return builder.toString();
   }

   private static String formatNumber(double d18, int i136) {
      String text34 = String.format(Locale.US, "%." + i136 + "f", d18);

      while (text34.contains(".") && text34.endsWith("0")) {
         text34 = text34.substring(0, text34.length() - 1);
      }

      if (text34.endsWith(".")) {
         text34 = text34.substring(0, text34.length() - 1);
      }

      return text34;
   }

   private static Text legacyFormatted(String text35) {
      if (text35 != null && !text35.isEmpty()) {
         MutableText text36 = Text.empty();
         Style style = Style.EMPTY.withItalic(false);
         StringBuilder builder2 = new StringBuilder();

         for (int i137 = 0; i137 < text35.length(); i137++) {
            char c2 = text35.charAt(i137);
            if ((c2 == 167 || c2 == '&') && i137 + 1 < text35.length()) {
               if (c2 == '&' && i137 + 7 < text35.length() && text35.charAt(i137 + 1) == '#') {
                  Integer integer = hexDigit(text35.substring(i137 + 2, i137 + 8));
                  if (integer != null) {
                     flushStyled(text36, builder2, style);
                     style = style.withColor(TextColor.fromRgb(integer)).withItalic(false);
                     i137 += 7;
                     continue;
                  }
               }

               Formatting formatting3 = Formatting.byCode(text35.charAt(i137 + 1));
               if (formatting3 != null) {
                  flushStyled(text36, builder2, style);
                  if (formatting3 == Formatting.RESET) {
                     style = Style.EMPTY.withItalic(false);
                  } else if ("0123456789abcdef".indexOf(Character.toLowerCase(text35.charAt(i137 + 1))) >= 0) {
                     style = Style.EMPTY.withFormatting(formatting3).withItalic(false);
                  } else {
                     style = style.withFormatting(formatting3).withItalic(false);
                  }

                  i137++;
                  continue;
               }
            }

            builder2.append(c2);
         }

         flushStyled(text36, builder2, style);
         return text36;
      } else {
         return Text.empty();
      }
   }

   private static void flushStyled(MutableText text37, StringBuilder builder3, Style style2) {
      if (builder3.length() != 0) {
         text37.append(Text.literal(builder3.toString()).setStyle(style2));
         builder3.setLength(0);
      }
   }

   private static Integer hexDigit(String text38) {
      try {
         return Integer.parseInt(text38, 16);
      } catch (NumberFormatException numberFormatException) {
         return null;
      }
   }

   private String formatAmount(long l53) {
      long l54 = Math.max(1L, l53);
      double d19 = l54 * 1000.0;
      if (d19 >= 1.0E9) {
         return formatNumber(d19 / 1.0E9, 1) + "B";
      } else if (d19 >= 1000000.0) {
         return formatNumber(d19 / 1000000.0, 1) + "M";
      } else {
         return d19 >= 1000.0 ? formatNumber(d19 / 1000.0, 1) + "K" : formatNumber(d19, 0);
      }
   }

   private String formatPrice(long l55) {
      long l56 = Math.max(1L, l55);
      double d20 = l56 * 1000.0 + 75.0;
      if (d20 >= 1.0E9) {
         return formatNumber(d20 / 1.0E9, 1) + "B";
      } else if (d20 >= 1000000.0) {
         return formatNumber(d20 / 1000000.0, 1) + "M";
      } else {
         return d20 >= 1000.0 ? formatNumber(d20 / 1000.0, 1) + "K" : formatNumber(d20, 0);
      }
   }

   private boolean isBlockItem(ItemStack stack54) {
      return stack54 != null && !stack54.isEmpty() ? stack54.getItem() instanceof BlockItem blockItem3 && blockItem3.getBlock() instanceof ShulkerBoxBlock : false;
   }

   private long shulkerWorth(ItemStack stack55) {
      if (stack55 != null && !stack55.isEmpty()) {
         long l57 = 0L;
         ContainerComponent containerComponent2 = stack55.get(DataComponentTypes.CONTAINER);
         if (containerComponent2 != null) {
            for (ItemStack stack56 : containerComponent2.iterateNonEmpty()) {
               if (stack56 != null && !stack56.isEmpty() && this.isAuctionFake(stack56)) {
                  l57 += stack56.getCount();
               }
            }
         }

         return l57;
      } else {
         return 0L;
      }
   }

   private int countOf(NbtCompound nbtCompound) {
      if (nbtCompound == null) {
         return 0;
      } else if (nbtCompound.contains("count")) {
         return Math.max(0, nbtCompound.getInt("count", 0));
      } else {
         return nbtCompound.contains("Count") ? Math.max(0, nbtCompound.getInt("Count", 0)) : 0;
      }
   }

   private boolean isKeyDown(int i138) {
      MinecraftClient client35 = MinecraftClient.getInstance();
      return client35 != null && client35.getWindow() != null ? net.minecraft.client.util.InputUtil.isKeyPressed(client35.getWindow(), i138) : false;
   }

   private record HiddenStack(int preferredSlot, ItemStack stack) {
   }

   private record PosUntilMs(BlockPos pos, long untilMs) {
   }

   private record Snapshot(int stackCount, FakeSpawnerController.HiddenStack hiddenStack, long createdAtMs) {
   }

   private record Snapshot2(ItemStack stack, int expected, int expires) {
   }

   public record Snapshot3(SoundEvent event, float volume, float pitch) {
   }

   private record Snapshot4(int slot, String item, int amount, int reserved) {
   }

   private record Snapshot5(
      long pos, SpawnerEntityCatalog kind, int count, long placedAt, List<FakeSpawnerController.Snapshot4> backing, Map<String, Integer> purchased
   ) {
      JsonObject toJson() {
         JsonObject json11 = new JsonObject();
         json11.addProperty("pos", this.pos);
         json11.addProperty("kind", this.kind.name());
         json11.addProperty("count", this.count);
         json11.addProperty("placedAt", this.placedAt);
         JsonArray array3 = new JsonArray();

         for (FakeSpawnerController.Snapshot4 snapshot43 : this.backing) {
            JsonObject json12 = new JsonObject();
            json12.addProperty("slot", snapshot43.slot);
            json12.addProperty("item", snapshot43.item);
            json12.addProperty("amount", snapshot43.amount);
            json12.addProperty("reserved", snapshot43.reserved);
            array3.add(json12);
         }

         json11.add("backing", array3);
         JsonObject json13 = new JsonObject();
         this.purchased.forEach(json13::addProperty);
         json11.add("purchased", json13);
         return json11;
      }
   }

   public static final class State {
      public final int intValue;
      public final int intValue2;
      public final double doubleValue;
      public final double doubleValue2;

      public State(int i139, int i140, double d21, double d22) {
         this.intValue = Math.max(0, i139);
         this.intValue2 = Math.max(0, i140);
         this.doubleValue = Math.max(0.0, d21);
         this.doubleValue2 = Math.max(0.0, d22);
      }
   }
}
