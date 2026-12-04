package com.heishan.portallink.core;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.border.WorldBorder;

public final class LinkageResolver {
   private LinkageResolver() {
   }

   public static PortalEntry resolve(ScannedPortal portal, List<ScannedPortal> candidates, double scale, int radius, WorldBorder destBorder, boolean complete) {
      BlockPos anchor = LinkageMath.clampToBorder(LinkageMath.mapToDestination(portal.ref().centerPos(), scale), destBorder);
      BlockPos bestHit = null;
      ScannedPortal bestPortal = null;

      for (ScannedPortal candidate : candidates) {
         for (BlockPos block : candidate.blocks()) {
            if (LinkageMath.isInsideSearchSquare(block, anchor, radius) && (bestHit == null || LinkageMath.compare(block, bestHit, anchor) < 0)) {
               bestHit = block;
               bestPortal = candidate;
            }
         }
      }

      LinkStatus status = bestPortal != null ? LinkStatus.LINKED : LinkStatus.WILL_CREATE;
      return new PortalEntry(portal, anchor, radius, bestPortal, bestHit, complete, status);
   }

   public static List<PortalEntry> resolveAll(
      List<ScannedPortal> sourcePortals, List<ScannedPortal> candidates, double scale, int radius, WorldBorder destBorder, boolean complete
   ) {
      List<PortalEntry> entries = new ArrayList<>(sourcePortals.size());

      for (ScannedPortal portal : sourcePortals) {
         entries.add(resolve(portal, candidates, scale, radius, destBorder, complete));
      }

      return entries;
   }

   public static List<PortalEntry> applyConflicts(List<PortalEntry> entries, List<PortalEntry> backLinks) {
      List<PortalEntry> result = new ArrayList<>(entries.size());

      for (PortalEntry entry : entries) {
         if (!entry.hasMatch()) {
            result.add(entry);
            continue;
         }

         boolean symmetric = false;
         for (PortalEntry back : backLinks) {
            if (back.key().equals(entry.matched().key())) {
               symmetric = back.hasMatch() && back.matched().key().equals(entry.key());
               break;
            }
         }

         result.add(symmetric ? entry : entry.withStatus(LinkStatus.CONFLICT));
      }

      return result;
   }
}
