package com.heishan.portallink.core;

import java.util.List;
import net.minecraft.core.BlockPos;

public record ScannedPortal(PortalRef ref, List<BlockPos> blocks) {
   public ScannedPortal {
      blocks = List.copyOf(blocks);
   }

   public String key() {
      return this.ref.key();
   }

   public boolean contains(BlockPos pos) {
      return this.blocks.contains(pos);
   }
}
