package com.heishan.portallink.client.render;

import com.heishan.portallink.config.PortalLinkConfig;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

final class PortalGizmoSupport {
   private static final int LINE_LIFETIME_MILLIS = 50;
   private static final int MAX_COPIES = 8;
   private static double smoothedFrameMillis = 16.7;
   private static int stableCopies = 3;
   private static long lastCopiesChangeMillis;

   private PortalGizmoSupport() {
   }

   static int copiesFor(double frameMillis) {
      smoothedFrameMillis = smoothedFrameMillis * 0.9 + frameMillis * 0.1;
      int candidate = (int)Math.ceil(50.0 / Math.max(1.0, smoothedFrameMillis));
      candidate = Math.max(1, Math.min(8, candidate));
      long now = System.currentTimeMillis();
      if (candidate != stableCopies && now - lastCopiesChangeMillis > 500L) {
         stableCopies = candidate;
         lastCopiesChangeMillis = now;
      }

      return stableCopies;
   }

   static int perCopyAlpha(int targetAlpha, int copies) {
      int clamped = Math.max(0, Math.min(255, targetAlpha));
      if (clamped == 0) {
         return 0;
      } else if (copies <= 1) {
         return clamped;
      } else {
         double target = clamped / 255.0;
         double perCopy = 1.0 - Math.pow(1.0 - target, 1.0 / copies);
         return Math.max(1, Math.min(255, (int)Math.round(perCopy * 255.0)));
      }
   }

   static void finish(GizmoProperties properties, PortalLinkConfig config) {
      if (config.alwaysOnTop) {
         properties.setAlwaysOnTop();
      }

      properties.persistForMillis(50);
   }

   static void line(Vec3 from, Vec3 to, int color, PortalLinkConfig config) {
      finish(Gizmos.line(from, to, color), config);
   }

   static double clamp(double value, double min, double max) {
      return value < min ? min : Math.min(value, max);
   }
}
