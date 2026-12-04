package com.heishan.portallink.client.render;

import com.heishan.portallink.client.PortalIdStore;
import com.heishan.portallink.config.PortalLinkConfig;
import com.heishan.portallink.core.PortalEntry;
import com.heishan.portallink.core.PortalRef;
import com.heishan.portallink.i18n.PortalI18n;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo.Style;
import net.minecraft.world.phys.Vec3;

final class PortalLabelRenderer {
   private static final float LABEL_BASE_SCALE = 0.5F;

   private PortalLabelRenderer() {
   }

   static void render(PortalEntry entry, int color, PortalLinkConfig config) {
      Vec3 anchor = entry.portal().ref().topCenter().add(0.0, 1.9, 0.0);
      float base = config.labelScale * 0.5F;
      Style style = Style.forColorAndCentered(color).withScale(base);
      Style detail = style.withScale(base * 0.75F);
      billboard(
         PortalI18n.tr(
            "portallink.label.numbered",
            PortalIdStore.get().idOf(entry.portal().ref()),
            PortalI18n.tr("portallink.status." + entry.status().name().toLowerCase())
         ),
         anchor,
         style,
         config
      );
      billboard(describePartner(entry), anchor.subtract(0.0, 0.85, 0.0), detail, config);
   }

   private static void billboard(String text, Vec3 pos, Style style, PortalLinkConfig config) {
      PortalGizmoSupport.finish(Gizmos.billboardText(text, pos, style), config);
   }

   private static String describePartner(PortalEntry entry) {
      if (!entry.hasMatch()) {
         BlockPos anchor = entry.targetAnchor();
         return PortalI18n.tr("portallink.label.will_create", anchor.getX(), anchor.getY(), anchor.getZ());
      } else {
         PortalRef partner = entry.matched().ref();
         BlockPos pos = partner.centerPos();
         return PortalI18n.tr(
            "portallink.label.partner_numbered", PortalIdStore.get().idOf(partner), pos.getX(), pos.getY(), pos.getZ(), Math.round(entry.matchedDistance())
         );
      }
   }
}
