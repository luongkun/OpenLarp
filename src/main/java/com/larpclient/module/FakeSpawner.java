package com.larpclient.module;

import com.google.gson.JsonObject;
import com.larpclient.ClientLog;
import com.larpclient.DelayedTaskScheduler;
import com.larpclient.DonutAuctionApi;
import com.larpclient.FakePaymentNotice;
import com.larpclient.FakeSpawnerController;
import com.larpclient.FakeSpawnerDrops;
import com.larpclient.FakeSpawnerStateStore;
import com.larpclient.RealStackExemptions;
import com.larpclient.ShopPurchaseController;
import com.larpclient.SpawnerEntityCatalog;
import com.larpclient.VisualInventory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;

public final class FakeSpawner extends Module {
   private static final List<String> STRINGS = List.of(
      "None",
      "minecraft:cobblestone",
      "minecraft:stone",
      "minecraft:deepslate",
      "minecraft:netherrack",
      "minecraft:end_stone",
      "minecraft:iron_block",
      "minecraft:gold_block",
      "minecraft:glass"
   );
   private static FakeSpawner fakeSpawner;
   private final ModeSetting[] modeSettings = new ModeSetting[3];
   public final NumberSetting previewCount = this.addSetting(new NumberSetting("Preview Count", "Count for a standalone menu preview", 1.0, 1.0, 5000.0, 1.0));
   public final BooleanSetting enchantGlint = this.addSetting(new BooleanSetting("Enchant Glint", "Show an enchantment glint on spawner items", false));
   private final Map<String, NumberSetting> y = new LinkedHashMap<>();
   private boolean flag;
   private String text = "§dSpawner";
   private String text2 = "";
   private final Path path;

   private Path getPath() {
      return this.path != null ? this.path : FabricLoader.getInstance().getConfigDir().resolve("larp-client/fake-spawner-local.json");
   }

   public FakeSpawner() {
      this(null);
   }

   public FakeSpawner(Path path2) {
      super("Fake Spawner", "Show blocks as spawners; loot buys real items via /shop", Category.PLAYER, -1);
      this.path = path2;
      fakeSpawner = this;
      String[] texts = getStrings();

      for (final SpawnerEntityCatalog spawnerEntityCatalog : SpawnerEntityCatalog.values()) {
         this.modeSettings[spawnerEntityCatalog.ordinal()] = new ModeSetting(
            spawnerEntityCatalog.text + " Block",
            "Use a different ordinary block for each mob type",
            spawnerEntityCatalog == SpawnerEntityCatalog.SKELETON ? "minecraft:cobblestone" : "None",
            texts
         ) {
            private final Map<String, ItemStack> itemStackByString = new HashMap<>();

            @Override
            public String getDisplayName() {
               return switch (spawnerEntityCatalog) {
                  case SKELETON -> "Skeleton";
                  case IRON_GOLEM -> "Iron";
                  case PIGLIN -> "Piglin";
               };
            }

            @Override
            public List<String> getVisibleModes() {
               if (FakeSpawner.STRINGS.contains(this.getValue())) {
                  return FakeSpawner.STRINGS;
               } else {
                  ArrayList list = new ArrayList<>(FakeSpawner.STRINGS);
                  list.add(this.getValue());
                  return List.copyOf(list);
               }
            }

            @Override
            public ItemStack getModeIcon(String path2) {
               if (path2.equals("None")) {
                  return ItemStack.EMPTY;
               } else {
                  Item iconItem = FakeSpawnerController.itemFromId(path2);
                  return this.itemStackByString.computeIfAbsent(path2, key -> iconItem.getDefaultStack());
               }
            }

            @Override
            public boolean isSearchable() {
               return true;
            }

            @Override
            public String getModeLabel(String path2) {
               String text4 = path2.startsWith("minecraft:") ? path2.substring("minecraft:".length()) : path2;
               return Arrays.stream(text4.replace('_', ' ').split(" "))
                  .map(arg -> (CharSequence)(arg.isEmpty() ? arg : Character.toUpperCase(arg.charAt(0)) + arg.substring(1)))
                  .collect(Collectors.joining(" "));
            }

            @Override
            public void setValue(String path2) {
               if (!path2.equals("None")) {
                  for (ModeSetting modeSetting : FakeSpawner.this.modeSettings) {
                     if (modeSetting != null && modeSetting != this && modeSetting.getValue().equals(path2)) {
                        throw new IllegalArgumentException("Each spawner type needs a different backing block");
                     }
                  }
               }

               super.setValue(path2);
            }
         };
         this.modeSettings[spawnerEntityCatalog.ordinal()].onChanged(list -> this.save());
      }

      for (String text3 : List.of("bone", "arrow", "iron_ingot", "rotten_flesh", "gold_nugget")) {
         NumberSetting numberSetting = new NumberSetting(
            text3.replace('_', ' ') + " Unit Price", "Cosmetic worth per item; -1 uses server order/API prices", -1.0, -1.0, 1.0E12, 0.01
         );
         numberSetting.onChanged(list -> this.save());
         this.y.put("minecraft:" + text3, numberSetting);
      }

      if (path2 != null) {
         this.load();
      }
   }

   private static String[] getStrings() {
      ArrayList<String> list2 = new ArrayList<>();
      list2.add("None");
      Registries.ITEM
         .stream()
         .filter(
            arg2 -> arg2 instanceof BlockItem blockItem
               && !(blockItem.getBlock() instanceof BlockEntityProvider)
               && arg2 != Items.SPAWNER
               && !blockItem.getBlock().getDefaultState().isAir()
         )
         .map(arg2 -> Registries.ITEM.getId(arg2).toString())
         .sorted()
         .forEach(list2::add);
      return list2.toArray(String[]::new);
   }

   public static FakeSpawner getFakeSpawner() {
      return fakeSpawner;
   }

   public String itemAt(int i) {
      String text5 = this.modeSettings[i].getValue();
      return text5.equals("None") ? "" : text5;
   }

   public String primaryItem() {
      return this.itemAt(0);
   }

   public int getPreviewCount() {
      return this.previewCount.getValue().intValue();
   }

   public String getTitle() {
      return this.text;
   }

   public boolean isEnchantGlint() {
      return this.enchantGlint.getValue();
   }

   public Double unitPrice(String text6) {
      NumberSetting numberSetting2 = this.y.get(text6);
      return numberSetting2 != null && !(numberSetting2.getValue() < 0.0) ? numberSetting2.getValue() : null;
   }

   public String getApiKey() {
      return this.text2;
   }

   public void setApiKey(String text7) {
      this.text2 = text7 == null ? "" : text7.trim();
   }

   public String getTitleText() {
      return this.text;
   }

   public void setTitle(String text8) {
      this.text = text8 == null ? "§dSpawner" : text8;
      this.save();
   }

   public void save() {
      if (!this.flag) {
         JsonObject json2 = new JsonObject();
         json2.addProperty("itemName", this.text);
         json2.addProperty("apiKey", this.text2);

         for (SpawnerEntityCatalog spawnerEntityCatalog2 : SpawnerEntityCatalog.values()) {
            json2.addProperty(spawnerEntityCatalog2.name() + "Block", this.modeSettings[spawnerEntityCatalog2.ordinal()].getValue());
         }

         JsonObject json3 = new JsonObject();
         this.y.forEach((arg4, arg3) -> json3.addProperty(arg4, arg3.getValue()));
         json2.add("prices", json3);

         try {
            FakeSpawnerStateStore.write(this.getPath(), json2.toString());
         } catch (IOException e) {
            ClientLog.error("FakeSpawner", "Local preference save failed", e);
         }
      }
   }

   public void load() {
      if (Files.exists(this.getPath())) {
         this.flag = true;

         try {
            JsonObject json4 = FakeSpawnerStateStore.read(this.getPath());

            for (ModeSetting modeSetting2 : this.modeSettings) {
               modeSetting2.setValue("None");
            }

            for (SpawnerEntityCatalog spawnerEntityCatalog3 : SpawnerEntityCatalog.values()) {
               String text9 = spawnerEntityCatalog3.name() + "Block";
               if (json4.has(text9)) {
                  this.modeSettings[spawnerEntityCatalog3.ordinal()].setValue(json4.get(text9).getAsString());
               } else {
                  this.modeSettings[spawnerEntityCatalog3.ordinal()].reset();
               }
            }

            if (json4.has("prices")) {
               this.y.forEach((arg6, arg5) -> {
                  if (json4.getAsJsonObject("prices").has(arg6)) {
                     arg5.setClampedValue(json4.getAsJsonObject("prices").get(arg6).getAsDouble());
                  }
               });
            }

            if (json4.has("itemName")) {
               this.text = json4.get("itemName").getAsString();
            }

            if (json4.has("apiKey")) {
               this.text2 = json4.get("apiKey").getAsString();
            }
         } catch (Exception e2) {
            ClientLog.error("FakeSpawner", "Local preferences unreadable; valid values retained and file preserved", e2);
         } finally {
            this.flag = false;
         }
      }
   }

   public void resetItems() {
      this.flag = true;

      try {
         for (ModeSetting modeSetting3 : this.modeSettings) {
            modeSetting3.setValue("None");
         }

         for (ModeSetting modeSetting4 : this.modeSettings) {
            modeSetting4.reset();
         }

         for (NumberSetting numberSetting3 : this.y.values()) {
            numberSetting3.reset();
         }
      } finally {
         this.flag = false;
      }

      this.save();
   }

   public List<Setting<?>> itemSettings() {
      return List.of(this.modeSettings);
   }

   public List<Setting<?>> previewSettings() {
      return List.of(this.previewCount, this.enchantGlint);
   }

   public List<Setting<?>> priceSettings() {
      return List.copyOf(this.y.values());
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.RENDER_ONLY, NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onEnable() {
      this.load();
      FakeSpawnerController.getInstance().tick();
      ClientLog.info("FakeSpawner", "Active: {} / {} / {}; withdrawal purchases validate raw server lore", this.itemAt(0), this.itemAt(1), this.itemAt(2));
      ClientLog.debug(
         "FakeSpawner",
         "Inventory clicks predict against real backing reservations; compact block choices show native icons and retain saved legacy selections"
      );
   }

   @Override
   public void onTick() {
      MinecraftClient client2 = getMc();
      RealStackExemptions.load();
      FakeSpawnerController.getInstance().tick();
      ShopPurchaseController.tick(client2);
      FakeSpawnerDrops.tick();
      VisualInventory.invalidate();
      FakePaymentNotice.tick();
      DelayedTaskScheduler.runDue();
      DonutAuctionApi.getZ().tick();
   }

   @Override
   public void onDisable() {
      ShopPurchaseController.cancel();
      FakeSpawnerController.getInstance().cleanup();
      VisualInventory.reset();
      DelayedTaskScheduler.clear();
      FakePaymentNotice.clear();
      ClientLog.info("FakeSpawner", "Runtime released; saved piles retained for matching world/player restoration");
   }
}
