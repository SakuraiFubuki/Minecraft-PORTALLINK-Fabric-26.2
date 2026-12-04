package com.heishan.portallink.client.render;

import com.heishan.portallink.client.PortalIdStore;
import com.heishan.portallink.config.PortalLinkConfig;
import com.heishan.portallink.core.RangeMarker;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

final class PortalRangeRenderer {
   private PortalRangeRenderer() {
   }

   static boolean appliesAt(RangeMarker marker, double eyeY) {
      return eyeY >= marker.bottomY() && eyeY <= marker.topY();
   }

   static void render(LevelRenderContext context, List<RangeMarker> markers, LinkColorAssigner colors, PortalLinkConfig config, Vec3 eye, double maxDistSq) {
      for (RangeMarker marker : markers) {
         if (appliesAt(marker, eye.y)) {
            double nearestX = PortalGizmoSupport.clamp(eye.x, marker.minBlockX(), marker.maxBlockX() + 1);
            double nearestZ = PortalGizmoSupport.clamp(eye.z, marker.minBlockZ(), marker.maxBlockZ() + 1);
            double dx = nearestX - eye.x;
            double dz = nearestZ - eye.z;
            if (!(dx * dx + dz * dz > maxDistSq)) {
               int rgb = colors.colorOf(marker) & 16777215;
               RangeMeshRenderer.render(context, config, marker, rgb);
               areaLabel(marker, rgb, config);
            }
         }
      }
   }

   private static void areaLabel(RangeMarker marker, int rgb, PortalLinkConfig config) {
      if (config.renderLabels) {
         int cx = (marker.minBlockX() + marker.maxBlockX()) / 2;
         int cz = (marker.minBlockZ() + marker.maxBlockZ()) / 2;
         int y = marker.ownerPos().getY() + 2;
         int id = PortalIdStore.get().idOf(marker.ownerPos(), marker.ownerIsNether());
         PortalGizmoSupport.finish(
            Gizmos.billboardTextOverBlock("#" + id, BlockPos.containing(cx, y, cz), PortalPalette.withAlpha(rgb, 255), -1342177280, config.labelScale), config
         );
      }
   }
}
