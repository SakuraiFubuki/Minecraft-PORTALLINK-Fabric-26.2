package com.heishan.portallink.client;

import com.heishan.portallink.PortalLink;
import com.heishan.portallink.config.PortalLinkConfig;
import com.heishan.portallink.core.LinkStatus;
import com.heishan.portallink.core.PortalEntry;
import com.heishan.portallink.core.PortalSnapshot;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class ConflictNotifier {
   private static final Set<String> REPORTED = new HashSet<>();
   private static ResourceKey<Level> lastDimension;
   private static volatile int warningCount;
   private static volatile String lastWarnedKey = "";

   private ConflictNotifier() {
   }

   public static void tick() {
      PortalLinkConfig config = PortalLinkConfig.get();
      if (config.enabled && config.warnOnConflict) {
         PortalSnapshot snapshot = ClientPortalLinkState.snapshot();
         if (snapshot != null && !snapshot.isEmpty()) {
            if (!snapshot.sourceDim().equals(lastDimension)) {
               REPORTED.clear();
               lastDimension = snapshot.sourceDim();
            }

            for (PortalEntry entry : snapshot.entries()) {
               if (entry.status() == LinkStatus.CONFLICT && REPORTED.add(entry.key())) {
                  announce(entry);
               }
            }
         }
      }
   }

   private static void announce(PortalEntry entry) {
      Minecraft client = Minecraft.getInstance();
      if (client.player != null) {
         BlockPos self = entry.portal().ref().centerPos();
         BlockPos partner = entry.matched() == null ? null : entry.matched().ref().centerPos();
         int px = partner == null ? 0 : partner.getX();
         int py = partner == null ? 0 : partner.getY();
         int pz = partner == null ? 0 : partner.getZ();
         int selfId = PortalIdStore.get().idOf(entry.portal().ref());
         int partnerId = entry.matched() == null ? 0 : PortalIdStore.get().idOf(entry.matched().ref());
         Component message = Component.translatable(
               "portallink.warn.conflict_numbered", new Object[]{selfId, self.getX(), self.getY(), self.getZ(), partnerId, px, py, pz}
            )
            .withStyle(ChatFormatting.RED);
         client.player.sendSystemMessage(message);
         lastWarnedKey = entry.key();
         warningCount++;
         PortalLink.LOGGER.debug("asymmetric link at {} -> {}", self.toShortString(), partner == null ? "none" : partner.toShortString());
      }
   }

   public static void reset() {
      REPORTED.clear();
      lastDimension = null;
      lastWarnedKey = "";
      warningCount = 0;
   }

   public static int warningCount() {
      return warningCount;
   }

   public static String lastWarnedKey() {
      return lastWarnedKey;
   }
}
