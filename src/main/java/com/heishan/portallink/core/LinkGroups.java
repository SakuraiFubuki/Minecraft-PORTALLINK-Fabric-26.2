package com.heishan.portallink.core;

import java.util.HashMap;
import java.util.Map;

public final class LinkGroups {
   private static final String JOIN = "\u0001";
   private static final String SOLO_PREFIX = "solo:";
   private final Map<String, String> groupByPortal;

   private LinkGroups(Map<String, String> groupByPortal) {
      this.groupByPortal = groupByPortal;
   }

   public static LinkGroups empty() {
      return new LinkGroups(new HashMap<>());
   }

   public static LinkGroups of(PortalSnapshot snapshot) {
      if (snapshot == null) {
         return empty();
      } else {
         Map<String, PortalEntry> byKey = new HashMap<>();

         for (PortalEntry entry : snapshot.allEntries()) {
            byKey.put(entry.key(), entry);
         }

         Map<String, String> groups = new HashMap<>();

         for (PortalEntry entry : snapshot.allEntries()) {
            if (entry.hasMatch() && isMutual(entry, byKey)) {
               PortalEntry partner = byKey.get(entry.matched().key());
               String id = pairKey(entry.key(), partner.key());
               groups.put(entry.key(), id);
               groups.put(partner.key(), id);
            }
         }

         for (PortalEntry entry : snapshot.allEntries()) {
            groups.putIfAbsent(entry.key(), solo(entry.key()));
         }

         return new LinkGroups(groups);
      }
   }

   private static boolean isMutual(PortalEntry entry, Map<String, PortalEntry> byKey) {
      if (!entry.hasMatch()) {
         return false;
      } else {
         PortalEntry partner = byKey.get(entry.matched().key());
         return partner != null && partner.hasMatch() && partner.matched().key().equals(entry.key());
      }
   }

   public String groupOf(String portalKey) {
      String group = this.groupByPortal.get(portalKey);
      return group == null ? solo(portalKey) : group;
   }

   public boolean linkedTogether(String keyA, String keyB) {
      String groupA = this.groupByPortal.get(keyA);
      String groupB = this.groupByPortal.get(keyB);
      return groupA != null && groupA.equals(groupB);
   }

   public static String pairKey(String keyA, String keyB) {
      return keyA.compareTo(keyB) <= 0 ? keyA + keyB : keyB + keyA;
   }

   private static String solo(String portalKey) {
      return "solo:" + portalKey;
   }
}
