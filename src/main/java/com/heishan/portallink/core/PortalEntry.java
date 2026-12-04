package com.heishan.portallink.core;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record PortalEntry(
   ScannedPortal portal, BlockPos targetAnchor, int radius, ScannedPortal matched, BlockPos matchedHit, boolean complete, LinkStatus status
) {
   public ResourceKey<Level> dimension() {
      return this.portal.ref().dimension();
   }

   public ResourceKey<Level> targetDimension() {
      return LinkageMath.targetDimension(this.dimension());
   }

   public boolean hasMatch() {
      return this.matched != null;
   }

   public String key() {
      return this.portal.key();
   }

   public double matchedDistance() {
      if (this.matchedHit == null) {
         return -1.0;
      } else {
         double dx = this.matchedHit.getX() - this.targetAnchor.getX();
         double dz = this.matchedHit.getZ() - this.targetAnchor.getZ();
         return Math.sqrt(dx * dx + dz * dz);
      }
   }

   public PortalEntry withMatch(ScannedPortal newMatch, BlockPos newHit, boolean destinationComplete, LinkStatus newStatus) {
      return new PortalEntry(this.portal, this.targetAnchor, this.radius, newMatch, newHit, destinationComplete, newStatus);
   }

   public PortalEntry withStatus(LinkStatus newStatus) {
      return new PortalEntry(this.portal, this.targetAnchor, this.radius, this.matched, this.matchedHit, this.complete, newStatus);
   }
}
