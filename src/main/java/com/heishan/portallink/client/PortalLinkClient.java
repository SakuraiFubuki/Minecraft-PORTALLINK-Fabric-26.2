package com.heishan.portallink.client;

import com.heishan.portallink.PortalLink;
import com.heishan.portallink.client.command.PortalLinkCommand;
import com.heishan.portallink.client.render.PortalLinkHud;
import com.heishan.portallink.client.render.PortalLinkRenderer;
import com.heishan.portallink.config.PortalLinkConfig;
import com.heishan.portallink.i18n.PortalI18n;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;

public final class PortalLinkClient implements ClientModInitializer {
   private static KeyMapping toggleKey;

   public void onInitializeClient() {
      registerKeyMappings();
      registerTick();
      registerWorldRenderer();
      registerHud();
      PortalLinkCommand.register();
      registerLifecycle();
      PortalLink.LOGGER.info("PortalLink client initialised");
   }

   private static void registerKeyMappings() {
      Category category = Category.register(Identifier.fromNamespaceAndPath("portallink", "main"));
      // 26.3 unified keyboard input onto SDL scancodes (Type.KEYBOARD, scancode 19 = the P key).
      // 26.2 still runs GLFW: the idiomatic keyboard type here is Type.KEYSYM (vanilla uses it for
      // every keybind), and this mod's table maps key.keyboard.p to 80.
      toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.portallink.toggle", Type.KEYSYM, 80, category));
   }

   private static void registerTick() {
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         PortalI18n.tick();
         ClientPortalLinkState.tick();
         ConflictNotifier.tick();
         handleKeys(client);
      });
   }

   private static void handleKeys(Minecraft client) {
      if (client.player == null) {
         drain(toggleKey);
      } else {
         if (drain(toggleKey)) {
            PortalLinkConfig config = PortalLinkConfig.get();
            config.enabled = !config.enabled;
            config.save();
            ClientPortalLinkState.markDirty();
         }
      }
   }

   private static boolean drain(KeyMapping mapping) {
      return mapping != null && mapping.consumeClick();
   }

   private static void registerWorldRenderer() {
      LevelRenderEvents.BEFORE_GIZMOS.register(PortalLinkRenderer::render);
   }

   private static void registerHud() {
      HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("portallink", "status_panel"), new PortalLinkHud());
   }

   private static void registerLifecycle() {
      ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
         PortalLinkConfig.get().save();
         ConflictNotifier.reset();
      });
   }
}
