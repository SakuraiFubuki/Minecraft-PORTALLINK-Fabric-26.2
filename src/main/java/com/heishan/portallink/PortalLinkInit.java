package com.heishan.portallink;

import net.fabricmc.api.ModInitializer;

public class PortalLinkInit implements ModInitializer {
   public void onInitialize() {
      PortalLink.LOGGER.info("[{}] common init", "Portal Link");
   }
}
