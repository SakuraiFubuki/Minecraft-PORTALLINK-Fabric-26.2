package com.heishan.portallink.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class RangePlanner {
   private static final int HEIGHT_MARGIN = 1;

   private RangePlanner() {
   }

   public static List<RangeMarker> plan(PortalSnapshot snapshot, LinkGroups groups, int minY, int maxY) {
      if (snapshot != null && groups != null) {
         double bottom = minY + 1;
         double top = maxY - 1;
         if (top <= bottom) {
            return List.of();
         } else {
            Map<String, List<RangePlanner.Draft>> byColumn = new LinkedHashMap<>();

            for (PortalEntry entry : snapshot.otherEntries()) {
               if (entry.hasMatch()) {
                  RangePlanner.Draft draft = draftForOtherDimension(entry, groups);
                  if (draft != null) {
                     byColumn.computeIfAbsent(draft.columnKey(), key -> new ArrayList<>()).add(draft);
                  }
               }
            }

            for (PortalEntry entry : snapshot.entries()) {
               if (!entry.hasMatch()) {
                  RangePlanner.Draft draft = draftForUnlinkedHere(entry, groups);
                  if (draft != null) {
                     byColumn.computeIfAbsent(draft.columnKey(), key -> new ArrayList<>()).add(draft);
                  }
               }
            }

            List<RangeMarker> out = new ArrayList<>();

            for (List<RangePlanner.Draft> sharing : byColumn.values()) {
               out.addAll(cutIntoBands(sharing, bottom, top));
            }

            return out;
         }
      } else {
         return List.of();
      }
   }

   private static List<RangeMarker> cutIntoBands(List<RangePlanner.Draft> drafts, double bottom, double top) {
      Map<String, RangePlanner.Draft> byGroup = new LinkedHashMap<>();

      for (RangePlanner.Draft draft : drafts) {
         byGroup.putIfAbsent(draft.groupKey(), draft);
      }

      List<RangePlanner.Draft> ordered = new ArrayList<>(byGroup.values());
      ordered.sort(Comparator.comparingDouble(draft -> draft.ownerY()));
      List<RangeMarker> out = new ArrayList<>(ordered.size());

      for (int i = 0; i < ordered.size(); i++) {
         RangePlanner.Draft draft = ordered.get(i);
         double bandBottom = bottom;
         double bandTop = top;
         if (i > 0) {
            bandBottom = (ordered.get(i - 1).ownerY() + draft.ownerY()) * 0.5;
         }

         if (i < ordered.size() - 1) {
            bandTop = (draft.ownerY() + ordered.get(i + 1).ownerY()) * 0.5;
         }

         double lo = Math.max(bottom, Math.min(bandBottom, top));
         double hi = Math.max(bottom, Math.min(bandTop, top));
         if (hi - lo < 1.0) {
            if (!out.isEmpty()) {
               continue;
            }

            lo = bottom;
            hi = top;
         }

         double mid = (lo + hi) * 0.5;
         out.add(
            new RangeMarker(
               new Vec3(draft.centerXZ().x, mid, draft.centerXZ().z),
               draft.half(),
               lo,
               hi,
               draft.ownerPos(),
               draft.ownerIsNether(),
               draft.existing(),
               draft.groupKey()
            )
         );
      }

      return out;
   }

   private static RangePlanner.Draft draftForOtherDimension(PortalEntry entry, LinkGroups groups) {
      PortalRef portal = entry.portal().ref();
      double scale = LinkageMath.scaleBetween(entry.dimension(), entry.targetDimension());
      Vec3 mapped = LinkageMath.mapToDestination(portal.center(), scale);
      double half = LinkageMath.radiusForDestination(entry.dimension()) * Math.abs(scale) + LinkageMath.contactMargin(portal.width());
      int minX = (int)Math.floor(mapped.x - half);
      int maxX = (int)Math.floor(mapped.x + half);
      int minZ = (int)Math.floor(mapped.z - half);
      int maxZ = (int)Math.floor(mapped.z + half);
      String columnKey = minX + "," + minZ + "," + maxX + "," + maxZ;
      return new RangePlanner.Draft(
         new Vec3(mapped.x, portal.center().y, mapped.z),
         half,
         portal.center().y,
         columnKey,
         portal.centerPos(),
         portal.isNether(),
         true,
         groups.groupOf(portal.key())
      );
   }

   private static RangePlanner.Draft draftForUnlinkedHere(PortalEntry entry, LinkGroups groups) {
      PortalRef portal = entry.portal().ref();
      double scale = LinkageMath.scaleBetween(entry.dimension(), entry.targetDimension());
      double half = LinkageMath.radiusForDestination(entry.targetDimension()) / Math.max(Math.abs(scale), 1.0E-4) + LinkageMath.contactMargin(portal.width());
      Vec3 center = portal.center();
      int minX = (int)Math.floor(center.x - half);
      int maxX = (int)Math.floor(center.x + half);
      int minZ = (int)Math.floor(center.z - half);
      int maxZ = (int)Math.floor(center.z + half);
      String columnKey = minX + "," + minZ + "," + maxX + "," + maxZ;
      return new RangePlanner.Draft(center, half, center.y, columnKey, portal.centerPos(), portal.isNether(), false, groups.groupOf(portal.key()));
   }

   private record Draft(
      Vec3 centerXZ, double half, double ownerY, String columnKey, BlockPos ownerPos, boolean ownerIsNether, boolean existing, String groupKey
   ) {
   }
}
