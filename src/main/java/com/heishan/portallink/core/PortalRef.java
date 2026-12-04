package com.heishan.portallink.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record PortalRef(ResourceKey<Level> dimension, Axis axis, BlockPos minCorner, int width, int height) {
   public static final int MAX_SIZE = 21;

   public PortalRef {
      if (axis == Axis.Y) {
         throw new IllegalArgumentException("a nether portal cannot span the Y axis");
      }
      width = Math.max(1, Math.min(width, MAX_SIZE));
      height = Math.max(1, Math.min(height, MAX_SIZE));
   }

   public BlockPos maxCorner() {
      int dx = this.axis == Axis.X ? this.width - 1 : 0;
      int dz = this.axis == Axis.Z ? this.width - 1 : 0;
      return this.minCorner.offset(dx, this.height - 1, dz);
   }

   public AABB bounds() {
      BlockPos max = this.maxCorner();
      return new AABB(this.minCorner.getX(), this.minCorner.getY(), this.minCorner.getZ(), max.getX() + 1.0, max.getY() + 1.0, max.getZ() + 1.0);
   }

   public Vec3 center() {
      return this.bounds().getCenter();
   }

   public BlockPos centerPos() {
      BlockPos max = this.maxCorner();
      return new BlockPos((this.minCorner.getX() + max.getX()) / 2, (this.minCorner.getY() + max.getY()) / 2, (this.minCorner.getZ() + max.getZ()) / 2);
   }

   public Vec3 topCenter() {
      BlockPos max = this.maxCorner();
      return new Vec3((this.minCorner.getX() + max.getX() + 1.0) * 0.5, max.getY() + 1.0, (this.minCorner.getZ() + max.getZ() + 1.0) * 0.5);
   }

   public boolean isNether() {
      return Level.NETHER.equals(this.dimension);
   }

   public int blockCount() {
      return this.width * this.height;
   }

   public String key() {
      return this.dimension.identifier().getPath() + "@" + this.minCorner.getX() + "," + this.minCorner.getY() + "," + this.minCorner.getZ();
   }

   public BlockPos anchorPos() {
      return this.centerPos();
   }
}
