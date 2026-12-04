package com.heishan.portallink.client;

import com.heishan.portallink.PortalLink;
import com.heishan.portallink.client.scan.PortalScanService;
import com.heishan.portallink.core.PortalSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

public final class ClientPortalLinkState {
   private static final double RESCAN_DISTANCE = 16.0;
   private static final long RESCAN_INTERVAL_MILLIS = 3000L;
   private static volatile PortalSnapshot snapshot = PortalSnapshot.empty(Level.OVERWORLD);
   private static volatile long published;
   private static final AtomicBoolean SCAN_IN_FLIGHT = new AtomicBoolean(false);
   private static final List<ClientPortalLinkState.Pending> WAITING = new ArrayList<>();
   private static ResourceKey<Level> lastDimension;
   private static double lastX = Double.NaN;
   private static double lastZ = Double.NaN;
   private static long lastScanMillis;
   private static boolean dirty = true;

   private ClientPortalLinkState() {
   }

   public static PortalSnapshot snapshot() {
      return snapshot;
   }

   public static void markDirty() {
      dirty = true;
   }

   public static void requestScan(Consumer<PortalSnapshot> callback) {
      if (callback != null) {
         WAITING.add(new ClientPortalLinkState.Pending(published, callback));
      }

      dirty = true;
   }

   public static void tick() {
      Minecraft client = Minecraft.getInstance();
      ClientLevel level = client.level;
      if (level != null && client.player != null) {
         if (isScanDue(client, level)) {
            startScan(client, level);
         }

         deliver();
      } else {
         reset();
      }
   }

   private static boolean isScanDue(Minecraft client, ClientLevel level) {
      if (!dirty && level.dimension().equals(lastDimension)) {
         double dx = client.player.getX() - lastX;
         double dz = client.player.getZ() - lastZ;
         return !Double.isNaN(dx) && !Double.isNaN(dz) && !(dx * dx + dz * dz >= 256.0) ? System.currentTimeMillis() - lastScanMillis >= 3000L : true;
      } else {
         return true;
      }
   }

   private static void startScan(Minecraft client, ClientLevel level) {
      ResourceKey<Level> dimension = level.dimension();
      BlockPos anchor = client.player.blockPosition();
      markScanStarted(client, level);
      MinecraftServer server = client.getSingleplayerServer();
      if (server == null) {
         publish(PortalScanService.buildOnClientThread(client, level));
      } else if (SCAN_IN_FLIGHT.compareAndSet(false, true)) {
         server.execute(() -> {
            try {
               publish(PortalScanService.build(server, dimension, anchor));
            } catch (RuntimeException ignored) {
               PortalLink.LOGGER.warn("server-side portal scan failed", ignored);
            } finally {
               SCAN_IN_FLIGHT.set(false);
            }
         });
      }
   }

   private static void deliver() {
      if (!WAITING.isEmpty()) {
         long current = published;
         PortalSnapshot latest = snapshot;
         List<ClientPortalLinkState.Pending> ready = new ArrayList<>();
         WAITING.removeIf(pending -> {
            if (pending.generation() < current) {
               ready.add(pending);
               return true;
            } else {
               return false;
            }
         });

         for (ClientPortalLinkState.Pending pending : ready) {
            try {
               pending.callback().accept(latest);
            } catch (RuntimeException ignored) {
               PortalLink.LOGGER.warn("portal scan callback failed", ignored);
            }
         }
      }
   }

   private static void markScanStarted(Minecraft client, ClientLevel level) {
      lastDimension = level.dimension();
      lastScanMillis = System.currentTimeMillis();
      dirty = false;
      if (client.player != null) {
         lastX = client.player.getX();
         lastZ = client.player.getZ();
      }
   }

   private static void publish(PortalSnapshot built) {
      snapshot = built;
      published++;
      dirty = false;
      lastScanMillis = System.currentTimeMillis();
   }

   private static void reset() {
      snapshot = PortalSnapshot.empty(Level.OVERWORLD);
      WAITING.clear();
      lastDimension = null;
      lastX = Double.NaN;
      lastZ = Double.NaN;
      lastScanMillis = 0L;
      dirty = true;
      SCAN_IN_FLIGHT.set(false);
   }

   private record Pending(long generation, Consumer<PortalSnapshot> callback) {
   }
}
