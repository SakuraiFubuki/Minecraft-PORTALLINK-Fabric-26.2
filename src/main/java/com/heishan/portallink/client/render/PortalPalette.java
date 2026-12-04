package com.heishan.portallink.client.render;

public final class PortalPalette {
   public static final int OVERWORLD = -11549705;
   public static final int NETHER = -36797;
   public static final int CONFLICT = -1092784;
   public static final int UNKNOWN = -6381922;

   private PortalPalette() {
   }

   public static int forDimension(boolean nether) {
      return nether ? -36797 : -11549705;
   }

   public static int withAlpha(int color, int alpha) {
      return color & 16777215 | (alpha & 0xFF) << 24;
   }
}
