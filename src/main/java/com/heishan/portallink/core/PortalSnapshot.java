package com.heishan.portallink.core;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record PortalSnapshot(
   ResourceKey<Level> sourceDim,
   DimensionPortals source,
   DimensionPortals other,
   List<PortalEntry> entries,
   List<PortalEntry> otherEntries,
   boolean otherKnown,
   boolean authoritative,
   long timestamp
) {
   public PortalSnapshot {
      entries = List.copyOf(entries);
      otherEntries = List.copyOf(otherEntries);
   }

   public static PortalSnapshot empty(ResourceKey<Level> sourceDim) {
      return new PortalSnapshot(
         sourceDim, DimensionPortals.empty(sourceDim), DimensionPortals.empty(LinkageMath.targetDimension(sourceDim)), List.of(), List.of(), false, false, 0L
      );
   }

   public boolean isEmpty() {
      return this.entries.isEmpty() && this.otherEntries.isEmpty();
   }

   public ResourceKey<Level> otherDim() {
      return LinkageMath.targetDimension(this.sourceDim);
   }

   public List<PortalEntry> allEntries() {
      if (this.otherEntries.isEmpty()) {
         return this.entries;
      } else {
         List<PortalEntry> all = new ArrayList<>(this.entries.size() + this.otherEntries.size());
         all.addAll(this.entries);
         all.addAll(this.otherEntries);
         return all;
      }
   }

   public boolean hasProblems() {
      for (PortalEntry entry : this.allEntries()) {
         if (entry.status().isProblem()) {
            return true;
         }
      }

      return false;
   }
}
