package com.heishan.portallink.client.scan;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.level.border.WorldBorder;

public final class ServerPortalScanner {
   private static final Predicate<Holder<PoiType>> NETHER_PORTAL = holder -> holder.is(PoiTypes.NETHER_PORTAL);

   private ServerPortalScanner() {
   }

   public static ServerPortalScanner.Result scan(ServerLevel level, BlockPos center, int radius) {
      PoiManager poiManager = level.getPoiManager();
      WorldBorder border = level.getWorldBorder();
      List<BlockPos> found = new ArrayList<>();
      boolean complete = true;

      try {
         poiManager.ensureLoadedAndValid(level, center, radius);
      } catch (RuntimeException ignored) {
         complete = false;
      }

      try (Stream<PoiRecord> stream = poiManager.getInSquare(NETHER_PORTAL, center, radius, Occupancy.ANY)) {
         for (PoiRecord record : stream.toList()) {
            found.add(record.getPos().immutable());
         }
      } catch (RuntimeException ignored) {
         complete = false;
      }

      return new ServerPortalScanner.Result(found, border, complete);
   }

   public record Result(List<BlockPos> portalBlocks, WorldBorder border, boolean complete) {
      public Result {
         portalBlocks = List.copyOf(portalBlocks);
      }
   }
}
