package com.heishan.portallink.core;

public enum LinkStatus {
   LINKED(0),
   CONFLICT(1),
   WILL_CREATE(2),
   UNKNOWN(3);

   private final int id;

   private LinkStatus(int id) {
      this.id = id;
   }

   public int id() {
      return this.id;
   }

   public static LinkStatus byId(int id) {
      for (LinkStatus status : values()) {
         if (status.id == id) {
            return status;
         }
      }

      return UNKNOWN;
   }

   public boolean isProblem() {
      return this == CONFLICT;
   }
}
