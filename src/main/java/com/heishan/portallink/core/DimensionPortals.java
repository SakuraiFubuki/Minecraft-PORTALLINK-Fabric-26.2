package com.heishan.portallink.core;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class DimensionPortals {
   private final ResourceKey<Level> dimension;
   private final List<ScannedPortal> portals;
   private final boolean complete;

   public DimensionPortals(ResourceKey<Level> dimension, List<ScannedPortal> portals, boolean complete) {
      this.dimension = dimension;
      this.portals = List.copyOf(portals);
      this.complete = complete;
   }

   public static DimensionPortals empty(ResourceKey<Level> dimension) {
      return new DimensionPortals(dimension, List.of(), false);
   }

   public ResourceKey<Level> dimension() {
      return this.dimension;
   }

   public List<ScannedPortal> portals() {
      return this.portals;
   }

   public boolean complete() {
      return this.complete;
   }

   public int count() {
      return this.portals.size();
   }

   public DimensionPortals withComplete(boolean newComplete) {
      return new DimensionPortals(this.dimension, this.portals, newComplete);
   }

   public DimensionPortals plus(DimensionPortals other) {
      if (other != null && other.count() != 0) {
         List<ScannedPortal> merged = new ArrayList<>(this.portals);

         for (ScannedPortal candidate : other.portals) {
            boolean duplicate = false;

            for (ScannedPortal existing : merged) {
               if (existing.key().equals(candidate.key())) {
                  duplicate = true;
                  break;
               }
            }

            if (!duplicate) {
               merged.add(candidate);
            }
         }

         return new DimensionPortals(this.dimension, merged, this.complete && other.complete);
      } else {
         return this;
      }
   }
}
