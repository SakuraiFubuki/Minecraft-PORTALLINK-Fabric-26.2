package com.heishan.portallink.client.render;

import com.heishan.portallink.config.PortalLinkConfig;
import com.heishan.portallink.core.LinkageMath;
import com.heishan.portallink.core.PortalEntry;
import com.heishan.portallink.core.PortalRef;
import com.heishan.portallink.core.ScannedPortal;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class PortalGhostRenderer {
   private PortalGhostRenderer() {
   }

   static void render(PortalEntry entry, int color, PortalLinkConfig config, Vec3 eye, double maxDistSq) {
      ScannedPortal matched = entry.matched();
      if (matched != null) {
         PortalRef partner = matched.ref();
         double scale = LinkageMath.scaleBetween(entry.dimension(), entry.targetDimension());
         Vec3 ghostCenter = LinkageMath.mapBackToSource(partner.center(), scale);
         ghostCenter = new Vec3(ghostCenter.x, entry.portal().ref().center().y, ghostCenter.z);
         if (!(ghostCenter.distanceToSqr(eye) > maxDistSq * 4.0)) {
            AABB partnerBox = partner.bounds();
            Vec3 offset = ghostCenter.subtract(partner.bounds().getCenter());
            AABB ghostBox = partnerBox.move(offset);
            int ghostColor = PortalPalette.withAlpha(color, 170);
            PortalGizmoSupport.finish(Gizmos.cuboid(ghostBox, GizmoStyle.stroke(ghostColor)), config);
            PortalGizmoSupport.finish(Gizmos.point(ghostCenter, ghostColor, 8.0F), config);
            PortalGizmoSupport.finish(Gizmos.circle(ghostCenter.subtract(0.0, partnerBox.getYsize() * 0.5, 0.0), 1.2F, GizmoStyle.stroke(ghostColor)), config);
         }
      }
   }

   static void renderConnector(PortalEntry entry, int color, PortalLinkConfig config, Vec3 eye, double maxDistSq) {
      ScannedPortal matched = entry.matched();
      if (matched != null) {
         double scale = LinkageMath.scaleBetween(entry.dimension(), entry.targetDimension());
         Vec3 from = entry.portal().ref().topCenter();
         Vec3 to = LinkageMath.mapBackToSource(matched.ref().center(), scale);
         to = new Vec3(to.x, from.y, to.z);
         if (!(from.distanceToSqr(eye) > maxDistSq) || !(to.distanceToSqr(eye) > maxDistSq)) {
            PortalGizmoSupport.line(from, to, PortalPalette.withAlpha(color, 204), config);
         }
      }
   }
}
