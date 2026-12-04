package com.heishan.portallink.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class LinkageMath {
   public static final int RADIUS_TO_NETHER = 16;
   public static final int RADIUS_TO_OVERWORLD = 128;
   public static final double PLAYER_HALF_WIDTH = 0.3;

   private LinkageMath() {
   }

   public static double contactMargin(double portalWidth) {
      double halfWidth = Math.max(0.0, portalWidth) * 0.5;
      return halfWidth + 0.3;
   }

   public static double coordinateScale(double sourceScale, double destinationScale) {
      return sourceScale / destinationScale;
   }

   public static double defaultCoordinateScale(ResourceKey<Level> dimension) {
      return isNetherDimension(dimension) ? 8.0 : 1.0;
   }

   public static double scaleBetween(ResourceKey<Level> source, ResourceKey<Level> destination) {
      return coordinateScale(defaultCoordinateScale(source), defaultCoordinateScale(destination));
   }

   public static boolean isNetherDimension(ResourceKey<Level> dimension) {
      return Level.NETHER.equals(dimension);
   }

   public static ResourceKey<Level> targetDimension(ResourceKey<Level> dimension) {
      return isNetherDimension(dimension) ? Level.OVERWORLD : Level.NETHER;
   }

   public static int radiusForDestination(ResourceKey<Level> destination) {
      return isNetherDimension(destination) ? 16 : 128;
   }

   public static Vec3 mapToDestination(Vec3 source, double scale) {
      return new Vec3(source.x * scale, source.y, source.z * scale);
   }

   public static BlockPos mapToDestination(BlockPos source, double scale) {
      return BlockPos.containing(source.getX() * scale, source.getY(), source.getZ() * scale);
   }

   public static Vec3 mapBackToSource(Vec3 destination, double scale) {
      double safe = Math.abs(scale) < 1.0E-6 ? 1.0 : scale;
      return new Vec3(destination.x / safe, destination.y, destination.z / safe);
   }

   public static BlockPos mapBackToSource(BlockPos destination, double scale) {
      double safe = Math.abs(scale) < 1.0E-6 ? 1.0 : scale;
      return BlockPos.containing(destination.getX() / safe, destination.getY(), destination.getZ() / safe);
   }

   public static BlockPos clampToBorder(BlockPos pos, WorldBorder border) {
      return border == null ? pos : border.clampToBounds(pos.getX(), pos.getY(), pos.getZ());
   }

   public static AABB searchColumn(BlockPos center, int radius, int minY, int maxY) {
      return new AABB(center.getX() - radius, minY, center.getZ() - radius, center.getX() + radius + 1.0, maxY, center.getZ() + radius + 1.0);
   }

   public static boolean isInsideSearchSquare(BlockPos candidate, BlockPos origin, int radius) {
      return Math.abs(candidate.getX() - origin.getX()) <= radius && Math.abs(candidate.getZ() - origin.getZ()) <= radius;
   }

   public static int compare(BlockPos a, BlockPos b, BlockPos origin) {
      int byDistance = Double.compare(a.distSqr(origin), b.distSqr(origin));
      return byDistance != 0 ? byDistance : Integer.compare(a.getY(), b.getY());
   }

   public static Axis normalAxis(Axis horizontalAxis) {
      return horizontalAxis == Axis.X ? Axis.Z : Axis.X;
   }
}
