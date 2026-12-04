package com.heishan.portallink.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.heishan.portallink.PortalLink;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class PortalLinkConfig {
   public String language = "auto";
   public boolean enabled = true;
   public boolean renderRanges = true;
   public boolean renderLabels = true;
   public boolean renderConnectors = false;
   public boolean renderGhosts = false;
   public boolean alwaysOnTop = true;
   public int maxRenderDistance = 1536;
   public int maxRenderedPortals = 32;
   public int zoneFillAlpha = 40;
   public int zoneWallAlpha = 120;
   public int zoneStrokeAlpha = 255;
   public int zoneEdgeAlpha = 255;
   public boolean showZoneWalls = true;
   public boolean fullHeightZones = true;
   public int zoneUpHeight = 12;
   public int zoneDownHeight = 4;
   public boolean showStatusPanel = true;
   public boolean warnOnConflict = true;
   public float labelScale = 1.0F;
   public static final String LANGUAGE_AUTO = "auto";
   public static final String LANGUAGE_ZH_CN = "zh_cn";
   public static final String LANGUAGE_EN_US = "en_us";
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static PortalLinkConfig instance;

   public static PortalLinkConfig get() {
      if (instance == null) {
         instance = load();
      }

      return instance;
   }

   private static Path path() {
      return FabricLoader.getInstance().getConfigDir().resolve("portallink.json");
   }

   private static PortalLinkConfig load() {
      Path file = path();
      if (!Files.exists(file)) {
         PortalLinkConfig fresh = new PortalLinkConfig();
         fresh.save();
         return fresh;
      }

      try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
         PortalLinkConfig loaded = GSON.fromJson(reader, PortalLinkConfig.class);
         return loaded == null ? new PortalLinkConfig() : loaded.sanitise();
      } catch (RuntimeException | IOException ignored) {
         PortalLink.LOGGER.warn("could not read {}, using defaults", file, ignored);
         return new PortalLinkConfig();
      }
   }

   public void save() {
      Path file = path();

      try {
         Files.createDirectories(file.getParent());

         try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(this, writer);
         }
      } catch (IOException ignored) {
         PortalLink.LOGGER.warn("could not write {}", file, ignored);
      }
   }

   private PortalLinkConfig sanitise() {
      this.maxRenderDistance = clampInt(this.maxRenderDistance, 16, 8192, 1536);
      this.maxRenderedPortals = clampInt(this.maxRenderedPortals, 1, 512, 32);
      this.labelScale = clampFloat(this.labelScale, 0.25F, 4.0F, 1.0F);
      this.zoneFillAlpha = clampInt(this.zoneFillAlpha, 0, 255, 40);
      this.zoneWallAlpha = clampInt(this.zoneWallAlpha, 0, 255, 120);
      this.zoneStrokeAlpha = clampInt(this.zoneStrokeAlpha, 0, 255, 255);
      this.zoneEdgeAlpha = clampInt(this.zoneEdgeAlpha, 0, 255, 255);
      this.zoneUpHeight = clampInt(this.zoneUpHeight, 1, 64, 12);
      this.zoneDownHeight = clampInt(this.zoneDownHeight, 0, 64, 4);
      if (this.language == null || this.language.isBlank()) {
         this.language = "auto";
      }

      return this;
   }

   private static int clampInt(int value, int min, int max, int fallback) {
      if (value >= min && value <= max) {
         return value;
      } else {
         return value == 0 ? fallback : Math.max(min, Math.min(max, value));
      }
   }

   private static float clampFloat(float value, float min, float max, float fallback) {
      return !Float.isNaN(value) && !(value <= 0.0F) ? Math.max(min, Math.min(max, value)) : fallback;
   }

   public static void replace(PortalLinkConfig replacement) {
      instance = replacement;
      replacement.save();
   }
}
