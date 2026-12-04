package com.heishan.portallink.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.heishan.portallink.PortalLink;
import com.heishan.portallink.core.PortalRef;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;

public final class PortalIdStore {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final String FILE_NAME = "portallink-ids.json";
   private final Map<String, Integer> ids = new HashMap<>();
   private int next = 1;
   private static PortalIdStore instance;

   private PortalIdStore() {
   }

   public static PortalIdStore get() {
      if (instance == null) {
         instance = load();
      }

      return instance;
   }

   public int idOf(PortalRef portal) {
      return this.idOf(portal.key());
   }

   public int idOf(String key) {
      Integer existing = this.ids.get(key);
      if (existing != null) {
         return existing;
      } else {
         int assigned = this.next++;
         this.ids.put(key, assigned);
         this.save();
         return assigned;
      }
   }

   public int idOf(BlockPos anchor, boolean nether) {
      String dimension = nether ? "the_nether" : "overworld";
      return this.idOf(dimension + "@" + anchor.getX() + "," + anchor.getY() + "," + anchor.getZ());
   }

   public int count() {
      return this.ids.size();
   }

   private static Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("portallink-ids.json");
   }

   private static PortalIdStore load() {
      Path path = file();
      if (!Files.exists(path)) {
         return new PortalIdStore();
      }

      try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
         PortalIdStore loaded = GSON.fromJson(reader, PortalIdStore.class);
         if (loaded == null) {
            return new PortalIdStore();
         }

         loaded.next = Math.max(1, loaded.next);

         for (int value : loaded.ids.values()) {
            loaded.next = Math.max(loaded.next, value + 1);
         }

         return loaded;
      } catch (JsonSyntaxException | IOException ignored) {
         PortalLink.LOGGER.warn("could not read {}, starting a fresh portal numbering", path, ignored);
         return new PortalIdStore();
      }
   }

   private void save() {
      Path path = file();

      try {
         Files.createDirectories(path.getParent());

         try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            GSON.toJson(this, writer);
         }
      } catch (IOException ignored) {
         PortalLink.LOGGER.warn("could not write {}", path, ignored);
      }
   }
}
