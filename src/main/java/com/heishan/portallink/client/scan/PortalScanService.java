package com.heishan.portallink.client.scan;

import com.heishan.portallink.core.DimensionPortals;
import com.heishan.portallink.core.LinkageMath;
import com.heishan.portallink.core.LinkageResolver;
import com.heishan.portallink.core.PortalEntry;
import com.heishan.portallink.core.PortalFrameBuilder;
import com.heishan.portallink.core.PortalRef;
import com.heishan.portallink.core.PortalSnapshot;
import com.heishan.portallink.core.ScannedPortal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;

public final class PortalScanService {
   private static final int MAX_CLIENT_RADIUS = 128;
   private static final int OTHER_DIM_MARGIN = 32;
   private static final int MAX_SCAN_ANCHORS = 8;
   private static final int PORTAL_MARGIN = 21;
   private static final int HOST_MARGIN = 128;

   private PortalScanService() {
   }

   private static int otherRadius(int radius) {
      return radius + 32;
   }

   private static List<BlockPos> otherCenters(List<ScannedPortal> sourcePortals, double scale) {
      List<BlockPos> centers = new ArrayList<>();

      for (ScannedPortal portal : sourcePortals) {
         if (centers.size() >= 8) {
            break;
         }

         centers.add(LinkageMath.mapToDestination(portal.ref().centerPos(), scale));
      }

      return centers;
   }

   public static PortalSnapshot build(MinecraftServer server, ResourceKey<Level> sourceDim, BlockPos playerPos) {
      ResourceKey<Level> otherDim = LinkageMath.targetDimension(sourceDim);
      int radius = LinkageMath.radiusForDestination(otherDim);
      double scale = LinkageMath.scaleBetween(sourceDim, otherDim);
      Optional<ServerLevel> sourceLevel = levelFor(server, sourceDim);
      Optional<ServerLevel> otherLevel = levelFor(server, otherDim);
      DimensionPortals source = sourceLevel.<DimensionPortals>map(level -> scanServer(level, sourceDim, playerPos, hostRadius(radius)))
         .orElseGet(() -> DimensionPortals.empty(sourceDim));
      List<BlockPos> anchors = otherCenters(source.portals(), scale);
      DimensionPortals other = otherLevel.isPresent() && !anchors.isEmpty()
         ? scanServerAround(otherLevel.get(), otherDim, anchors, otherRadius(radius))
         : DimensionPortals.empty(otherDim);
      return assemble(
         sourceDim,
         source,
         other,
         scale,
         radius,
         sourceLevel.<WorldBorder>map(ServerLevel::getWorldBorder).orElse(null),
         otherLevel.<WorldBorder>map(ServerLevel::getWorldBorder).orElse(null),
         true
      );
   }

   public static PortalSnapshot buildOnClientThread(Minecraft client, ClientLevel clientLevel) {
      ResourceKey<Level> sourceDim = clientLevel.dimension();
      ResourceKey<Level> otherDim = LinkageMath.targetDimension(sourceDim);
      BlockPos playerPos = playerAnchor(client, clientLevel);
      int radius = LinkageMath.radiusForDestination(otherDim);
      double scale = LinkageMath.scaleBetween(sourceDim, otherDim);
      DimensionPortals source = scanClient(clientLevel, sourceDim, playerPos, Math.min(hostRadius(radius), 128));
      List<BlockPos> anchors = otherCenters(source.portals(), scale);
      DimensionPortals other = clientLevel.dimension().equals(otherDim) && !anchors.isEmpty()
         ? scanClientAround(clientLevel, otherDim, anchors, Math.min(otherRadius(radius), 128))
         : DimensionPortals.empty(otherDim);
      return assemble(sourceDim, source, other, scale, radius, clientLevel.getWorldBorder(), null, false);
   }

   private static PortalSnapshot assemble(
      ResourceKey<Level> sourceDim,
      DimensionPortals source,
      DimensionPortals other,
      double scale,
      int radius,
      WorldBorder sourceBorder,
      WorldBorder destBorder,
      boolean authoritative
   ) {
      List<PortalEntry> forward = LinkageResolver.resolveAll(source.portals(), other.portals(), scale, radius, destBorder, other.complete());
      double backScale = 1.0 / scale;
      int backRadius = LinkageMath.radiusForDestination(sourceDim);
      List<PortalEntry> backward = LinkageResolver.resolveAll(other.portals(), source.portals(), backScale, backRadius, sourceBorder, source.complete());
      List<PortalEntry> entries = new ArrayList<>(LinkageResolver.applyConflicts(forward, backward));
      List<PortalEntry> otherEntries = new ArrayList<>(LinkageResolver.applyConflicts(backward, forward));
      return new PortalSnapshot(
         sourceDim, source, other, entries, otherEntries, other.complete() || other.count() > 0, authoritative, System.currentTimeMillis()
      );
   }

   private static DimensionPortals scanServerAround(ServerLevel level, ResourceKey<Level> dimension, List<BlockPos> centers, int radius) {
      DimensionPortals merged = DimensionPortals.empty(dimension);

      for (BlockPos center : centers) {
         merged = merged.plus(scanServer(level, dimension, center, radius));
      }

      return merged;
   }

   private static DimensionPortals scanClientAround(ClientLevel level, ResourceKey<Level> dimension, List<BlockPos> centers, int radius) {
      DimensionPortals merged = DimensionPortals.empty(dimension);

      for (BlockPos center : centers) {
         merged = merged.plus(scanClient(level, dimension, center, radius));
      }

      return merged;
   }

   private static DimensionPortals scanServer(ServerLevel level, ResourceKey<Level> dimension, BlockPos center, int radius) {
      ServerPortalScanner.Result result = ServerPortalScanner.scan(level, center, radius + 21);
      List<ScannedPortal> portals = PortalFrameBuilder.build(level, dimension, result.portalBlocks());
      return new DimensionPortals(dimension, fullyInside(portals, center, radius), result.complete());
   }

   private static DimensionPortals scanClient(ClientLevel level, ResourceKey<Level> dimension, BlockPos center, int radius) {
      ClientPortalScanner.Result result = ClientPortalScanner.scan(level, center, radius + 21);
      List<ScannedPortal> portals = PortalFrameBuilder.build(level, dimension, result.portalBlocks());
      return new DimensionPortals(dimension, fullyInside(portals, center, radius), result.complete());
   }

   private static List<ScannedPortal> fullyInside(List<ScannedPortal> portals, BlockPos center, int radius) {
      List<ScannedPortal> kept = new ArrayList<>(portals.size());
      int minX = center.getX() - radius;
      int maxX = center.getX() + radius;
      int minZ = center.getZ() - radius;
      int maxZ = center.getZ() + radius;

      for (ScannedPortal portal : portals) {
         PortalRef ref = portal.ref();
         BlockPos max = ref.maxCorner();
         if (ref.minCorner().getX() >= minX && max.getX() <= maxX && ref.minCorner().getZ() >= minZ && max.getZ() <= maxZ) {
            kept.add(portal);
         }
      }

      return kept;
   }

   private static int hostRadius(int destinationRadius) {
      return Math.max(destinationRadius, 128) + 128;
   }

   public static Optional<ServerLevel> levelFor(MinecraftServer server, ResourceKey<Level> dimension) {
      if (server == null) {
         return Optional.empty();
      } else {
         try {
            return Optional.ofNullable(server.getLevel(dimension));
         } catch (RuntimeException ignored) {
            return Optional.empty();
         }
      }
   }

   private static BlockPos playerAnchor(Minecraft client, ClientLevel level) {
      return client.player != null ? client.player.blockPosition() : new BlockPos(0, level.getMinY() + 64, 0);
   }
}
