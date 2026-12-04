package com.heishan.portallink.client.render;

import com.heishan.portallink.PortalLink;
import com.heishan.portallink.client.ClientPortalLinkState;
import com.heishan.portallink.config.PortalLinkConfig;
import com.heishan.portallink.core.LinkGroups;
import com.heishan.portallink.core.PortalEntry;
import com.heishan.portallink.core.PortalRef;
import com.heishan.portallink.core.PortalSnapshot;
import com.heishan.portallink.core.RangeMarker;
import com.heishan.portallink.core.RangePlanner;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class PortalLinkRenderer {
   public static final Identifier ID = Identifier.fromNamespaceAndPath("portallink", "portal_ranges");
   private static long lastLoggedTimestamp = -1L;
   private static long lastFrameNanos;

   private static double frameMillis() {
      long now = System.nanoTime();
      long previous = lastFrameNanos;
      lastFrameNanos = now;
      return previous == 0L ? 16.7 : Math.max(1.0, Math.min(200.0, (now - previous) / 1000000.0));
   }

   private PortalLinkRenderer() {
   }

   public static void render(LevelRenderContext context) {
      PortalLinkConfig config = PortalLinkConfig.get();
      if (config.enabled) {
         PortalSnapshot snapshot = ClientPortalLinkState.snapshot();
         if (snapshot != null && !snapshot.isEmpty()) {
            Minecraft client = Minecraft.getInstance();
            if (client.level != null && client.player != null) {
               Vec3 eye = client.player.getEyePosition();
               double maxDistSq = (double)config.maxRenderDistance * config.maxRenderDistance;
               LinkGroups groups = LinkGroups.of(snapshot);
               LinkColorAssigner colors = new LinkColorAssigner(snapshot, groups);
               if (config.renderRanges) {
                  List<RangeMarker> markers = RangePlanner.plan(snapshot, groups, client.level.getMinY(), client.level.getMaxY());
                  logOncePerScan(snapshot, markers);
                  PortalRangeRenderer.render(context, markers, colors, config, eye, maxDistSq);
               }

               int drawn = 0;

               for (PortalEntry entry : snapshot.entries()) {
                  if (drawn >= config.maxRenderedPortals) {
                     break;
                  }

                  PortalRef portal = entry.portal().ref();
                  if (!(portal.center().distanceToSqr(eye) > maxDistSq)) {
                     drawn++;
                     drawPortal(entry, colors.colorOf(entry, groups), config, eye, maxDistSq);
                  }
               }
            }
         }
      }
   }

   private static void logOncePerScan(PortalSnapshot snapshot, List<RangeMarker> markers) {
      if (snapshot.timestamp() != lastLoggedTimestamp) {
         lastLoggedTimestamp = snapshot.timestamp();
         if (PortalLink.LOGGER.isInfoEnabled()) {
            StringBuilder sb = new StringBuilder("[ranges] columns=")
               .append(markers.size())
               .append(" entriesHere=")
               .append(snapshot.entries().size())
               .append(" entriesOther=")
               .append(snapshot.otherEntries().size())
               .append(" otherKnown=")
               .append(snapshot.otherKnown())
               .append(" authoritative=")
               .append(snapshot.authoritative());

            for (RangeMarker marker : markers) {
               sb.append(" | group=")
                  .append(shortGroup(marker.groupKey()))
                  .append(" owner=")
                  .append(marker.ownerPos().getX())
                  .append(',')
                  .append(marker.ownerPos().getY())
                  .append(',')
                  .append(marker.ownerPos().getZ())
                  .append(" half=")
                  .append((int)marker.half())
                  .append(" x=")
                  .append(marker.minBlockX())
                  .append("..")
                  .append(marker.maxBlockX())
                  .append(" z=")
                  .append(marker.minBlockZ())
                  .append("..")
                  .append(marker.maxBlockZ())
                  .append(" y=")
                  .append((int)marker.bottomY())
                  .append("..")
                  .append((int)marker.topY());
            }

            PortalLink.LOGGER.info(sb.toString());
         }
      }
   }

   private static String shortGroup(String groupKey) {
      return groupKey.length() <= 40 ? groupKey.replace('\u0001', '/') : groupKey.substring(0, 40).replace('\u0001', '/') + "..";
   }

   private static void drawPortal(PortalEntry entry, int color, PortalLinkConfig config, Vec3 eye, double maxDistSq) {
      PortalGizmoSupport.finish(Gizmos.cuboid(entry.portal().ref().bounds().inflate(0.02), GizmoStyle.stroke(color)), config);
      if (config.renderGhosts) {
         PortalGhostRenderer.render(entry, color, config, eye, maxDistSq);
      }

      if (config.renderConnectors) {
         PortalGhostRenderer.renderConnector(entry, color, config, eye, maxDistSq);
      }

      if (config.renderLabels) {
         PortalLabelRenderer.render(entry, color, config);
      }
   }
}
