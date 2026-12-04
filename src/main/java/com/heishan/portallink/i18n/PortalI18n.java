package com.heishan.portallink.i18n;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.heishan.portallink.PortalLink;
import com.heishan.portallink.config.PortalLinkConfig;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

public final class PortalI18n {
   private static final Gson GSON = new Gson();
   private static final Map<String, Map<String, String>> BUNDLED = new HashMap<>();
   private static String loadedLanguage = "";
   private static String lastSelected = "";

   private PortalI18n() {
   }

   public static String tr(String key) {
      return tr(key, new Object[0]);
   }

   public static String tr(String key, Object... args) {
      String pattern = lookup(key);
      if (args.length == 0) {
         return pattern;
      } else {
         try {
            return String.format(pattern, args);
         } catch (RuntimeException ignored) {
            return pattern;
         }
      }
   }

   private static String lookup(String key) {
      String forced = PortalLinkConfig.get().language;
      if (!"auto".equals(forced)) {
         String value = bundled(forced).get(key);
         if (value != null) {
            return value;
         }
      }

      return Language.getInstance().getOrDefault(key, key);
   }

   private static Map<String, String> bundled(String language) {
      if (language.equals(loadedLanguage) && BUNDLED.containsKey(language)) {
         return BUNDLED.get(language);
      } else {
         Map<String, String> table = new HashMap<>();
         Identifier id = Identifier.fromNamespaceAndPath("portallink", "lang/" + language + ".json");
         Minecraft client = Minecraft.getInstance();
         if (client != null) {
            try {
               Optional<Resource> resource = client.getResourceManager().getResource(id);
               if (resource.isPresent()) {
                  try (BufferedReader reader = resource.get().openAsReader()) {
                     JsonObject root = (JsonObject)GSON.fromJson(reader, JsonObject.class);
                     if (root != null) {
                        for (String name : root.keySet()) {
                           table.put(name, root.get(name).getAsString());
                        }
                     }
                  }
               }
            } catch (RuntimeException | IOException ignored) {
               PortalLink.LOGGER.warn("could not read translations for {}", language, ignored);
            }
         }

         BUNDLED.put(language, table);
         loadedLanguage = language;
         return table;
      }
   }

   public static void invalidate() {
      BUNDLED.clear();
      loadedLanguage = "";
      lastSelected = "";
   }

   public static void tick() {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.getLanguageManager() != null) {
         String selected = client.getLanguageManager().getSelected();
         if (!selected.equals(lastSelected)) {
            lastSelected = selected;
            invalidate();
         }
      }
   }
}
