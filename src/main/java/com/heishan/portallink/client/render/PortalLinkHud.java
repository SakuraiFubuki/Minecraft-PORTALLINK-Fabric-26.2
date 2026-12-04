package com.heishan.portallink.client.render;

import com.heishan.portallink.client.ClientPortalLinkState;
import com.heishan.portallink.client.PortalIdStore;
import com.heishan.portallink.config.PortalLinkConfig;
import com.heishan.portallink.core.LinkGroups;
import com.heishan.portallink.core.PortalEntry;
import com.heishan.portallink.core.PortalRef;
import com.heishan.portallink.core.PortalSnapshot;
import com.heishan.portallink.i18n.PortalI18n;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;

public final class PortalLinkHud implements HudElement {
   private static final int MARGIN = 4;
   private static final int LINE_HEIGHT = 10;
   private static final int MAX_LINES = 7;
   private static final int BACKGROUND = -1879048192;

   public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
      PortalLinkConfig config = PortalLinkConfig.get();
      if (config.enabled && config.showStatusPanel) {
         PortalSnapshot snapshot = ClientPortalLinkState.snapshot();
         if (snapshot != null && !snapshot.isEmpty()) {
            Minecraft client = Minecraft.getInstance();
            if (client.font != null) {
               List<PortalEntry> entries = snapshot.entries();
               int shown = Math.min(entries.size(), 7);
               String title = PortalI18n.tr("portallink.hud.title", entries.size());
               LinkGroups groups = LinkGroups.of(snapshot);
               LinkColorAssigner colors = new LinkColorAssigner(snapshot, groups);
               int width = client.font.width(title);

               for (int index = 0; index < shown; index++) {
                  String line = line(entries.get(index));
                  width = Math.max(width, client.font.width(line));
               }

               int height = 10 * (shown + 1) + 2;
               graphics.fill(2, 2, 4 + width + 2, 4 + height, -1879048192);
               graphics.text(client.font, title, 4, 4, -1, true);

               for (int index = 0; index < shown; index++) {
                  PortalEntry entry = entries.get(index);
                  int y = 4 + 10 * (index + 1);
                  graphics.text(client.font, line(entry), 4, y, colors.colorOf(entry, groups), true);
               }
            }
         }
      }
   }

   private static String line(PortalEntry entry) {
      PortalRef portal = entry.portal().ref();
      BlockPos self = portal.centerPos();
      String status = PortalI18n.tr("portallink.status." + entry.status().name().toLowerCase());
      int selfId = PortalIdStore.get().idOf(portal);
      if (entry.hasMatch()) {
         PortalRef partner = entry.matched().ref();
         BlockPos partnerPos = partner.centerPos();
         return PortalI18n.tr(
            "portallink.hud.line_linked_numbered",
            status,
            selfId,
            self.getX(),
            self.getY(),
            self.getZ(),
            PortalIdStore.get().idOf(partner),
            partnerPos.getX(),
            partnerPos.getY(),
            partnerPos.getZ(),
            Math.round(entry.matchedDistance())
         );
      } else {
         BlockPos target = entry.targetAnchor();
         return PortalI18n.tr(
            "portallink.hud.line_open_numbered", status, selfId, self.getX(), self.getY(), self.getZ(), target.getX(), target.getY(), target.getZ()
         );
      }
   }
}
