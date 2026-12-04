package com.heishan.portallink.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public record RangeMarker(Vec3 center, double half, double bottomY, double topY, BlockPos ownerPos, boolean ownerIsNether, boolean existing, String groupKey) {
   public static final double MAX_HALF = 2048.0;

   public RangeMarker {
      if (half < 0.5) {
         half = 0.5;
      }

      if (half > MAX_HALF) {
         half = MAX_HALF;
      }

      if (topY < bottomY) {
         double swap = bottomY;
         bottomY = topY;
         topY = swap;
      }
   }

   public int minBlockX() {
      return (int)Math.floor(this.center.x - this.half);
   }

   public int maxBlockX() {
      return (int)Math.floor(this.center.x + this.half);
   }

   public int minBlockZ() {
      return (int)Math.floor(this.center.z - this.half);
   }

   public int maxBlockZ() {
      return (int)Math.floor(this.center.z + this.half);
   }

   public int blockWidth() {
      return this.maxBlockX() - this.minBlockX() + 1;
   }

   public int blockDepth() {
      return this.maxBlockZ() - this.minBlockZ() + 1;
   }

   public int blockCount() {
      return this.blockWidth() * this.blockDepth();
   }

   public double bandHeight() {
      return this.topY - this.bottomY;
   }

   public boolean contains(int blockX, int blockY, int blockZ) {
      return blockX >= this.minBlockX()
         && blockX <= this.maxBlockX()
         && blockZ >= this.minBlockZ()
         && blockZ <= this.maxBlockZ()
         && blockY >= this.bottomY
         && blockY <= this.topY;
   }

   public RangeMarker withBand(double newBottomY, double newTopY) {
      double mid = (newBottomY + newTopY) * 0.5;
      return new RangeMarker(
         new Vec3(this.center.x, mid, this.center.z), this.half, newBottomY, newTopY, this.ownerPos, this.ownerIsNether, this.existing, this.groupKey
      );
   }
}
