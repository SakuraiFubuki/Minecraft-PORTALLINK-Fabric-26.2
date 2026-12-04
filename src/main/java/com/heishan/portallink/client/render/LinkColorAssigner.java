package com.heishan.portallink.client.render;

import com.heishan.portallink.core.LinkGroups;
import com.heishan.portallink.core.LinkStatus;
import com.heishan.portallink.core.PortalEntry;
import com.heishan.portallink.core.PortalSnapshot;
import com.heishan.portallink.core.RangeMarker;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

public final class LinkColorAssigner {
   private static final double HUE_STEP = 0.618033988749895;
   private static final double HUE_SEED = 0.08;
   private static final float SATURATION = 0.78F;
   private static final float VALUE = 1.0F;
   private final Map<String, Integer> colorByGroup = new HashMap<>();

   public LinkColorAssigner(PortalSnapshot snapshot, LinkGroups groups) {
      if (snapshot != null && groups != null) {
         TreeSet<String> ordered = new TreeSet<>();

         for (PortalEntry entry : snapshot.allEntries()) {
            ordered.add(groups.groupOf(entry.key()));
         }

         int index = 0;

         for (String group : ordered) {
            this.colorByGroup.put(group, nextColor(index++));
         }
      }
   }

   public int colorOf(String groupKey) {
      Integer color = this.colorByGroup.get(groupKey);
      return color == null ? -6381922 : color;
   }

   public int colorOf(RangeMarker marker) {
      return this.colorOf(marker.groupKey());
   }

   public int colorOf(PortalEntry entry, LinkGroups groups) {
      return entry.status() == LinkStatus.CONFLICT ? -1092784 : this.colorOf(groups.groupOf(entry.key()));
   }

   static int nextColor(int index) {
      double hue = (0.08 + index * 0.618033988749895) % 1.0;
      return hsvToArgb((float)hue, 0.78F, 1.0F);
   }

   static int hsvToArgb(float hue, float saturation, float value) {
      int sector = (int)Math.floor(hue * 6.0F) % 6;
      float fraction = hue * 6.0F - (float)Math.floor(hue * 6.0F);
      float p = value * (1.0F - saturation);
      float q = value * (1.0F - saturation * fraction);
      float t = value * (1.0F - saturation * (1.0F - fraction));
      float r;
      float g;
      float b;
      switch (sector) {
         case 0:
            r = value;
            g = t;
            b = p;
            break;
         case 1:
            r = q;
            g = value;
            b = p;
            break;
         case 2:
            r = p;
            g = value;
            b = t;
            break;
         case 3:
            r = p;
            g = q;
            b = value;
            break;
         case 4:
            r = t;
            g = p;
            b = value;
            break;
         default:
            r = value;
            g = p;
            b = q;
      }

      int ri = Math.round(r * 255.0F);
      int gi = Math.round(g * 255.0F);
      int bi = Math.round(b * 255.0F);
      return 0xFF000000 | ri << 16 | gi << 8 | bi;
   }
}
