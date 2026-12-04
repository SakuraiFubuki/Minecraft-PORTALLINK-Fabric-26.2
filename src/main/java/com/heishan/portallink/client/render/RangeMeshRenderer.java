package com.heishan.portallink.client.render;

import com.heishan.portallink.PortalLink;
import com.heishan.portallink.config.PortalLinkConfig;
import com.heishan.portallink.core.RangeMarker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

final class RangeMeshRenderer {
   private static final int FULL_BRIGHT = 15728880;
   private static final double EDGE = 0.08;
   private static final double RIM_INSET = 0.02;

   private RangeMeshRenderer() {
   }

   private static Vec3 camera(LevelRenderContext context) {
      try {
         return context.levelState().cameraRenderState.pos;
      } catch (RuntimeException ignored) {
         return Minecraft.getInstance().gameRenderer.mainCamera().position();
      }
   }

   static void render(LevelRenderContext context, PortalLinkConfig config, RangeMarker marker, int rgb) {
      Vec3 cam = camera(context);
      double x0 = marker.minBlockX() - cam.x;
      double x1 = marker.maxBlockX() + 1.0 - cam.x;
      double z0 = marker.minBlockZ() - cam.z;
      double z1 = marker.maxBlockZ() + 1.0 - cam.z;
      double yDown = marker.bottomY() - cam.y;
      double yUp = marker.topY() - cam.y;
      int wallArgb = PortalPalette.withAlpha(rgb, config.zoneWallAlpha);
      int edgeArgb = PortalPalette.withAlpha(rgb, config.zoneEdgeAlpha);

      try {
         SubmitNodeCollector collector = context.submitNodeCollector();
         PoseStack pose = context.poseStack();
         if (config.showZoneWalls) {
            collector.submitCustomGeometry(pose, RenderTypes.debugFilledBox(), (p, buffer) -> {
               wallQuad(buffer, p, wallArgb, x0, z0, x1, z0, yDown, yUp);
               wallQuad(buffer, p, wallArgb, x1, z0, x1, z1, yDown, yUp);
               wallQuad(buffer, p, wallArgb, x1, z1, x0, z1, yDown, yUp);
               wallQuad(buffer, p, wallArgb, x0, z1, x0, z0, yDown, yUp);
            });
         }

         collector.submitCustomGeometry(pose, RenderTypes.debugFilledBox(), (p, buffer) -> {
            postXZ(buffer, p, edgeArgb, x0, z0, yDown, yUp);
            postXZ(buffer, p, edgeArgb, x1, z0, yDown, yUp);
            postXZ(buffer, p, edgeArgb, x1, z1, yDown, yUp);
            postXZ(buffer, p, edgeArgb, x0, z1, yDown, yUp);
            rimX(buffer, p, edgeArgb, x0, x1, z0, yDown);
            rimX(buffer, p, edgeArgb, x0, x1, z1, yDown);
            rimZ(buffer, p, edgeArgb, z0, z1, x0, yDown);
            rimZ(buffer, p, edgeArgb, z0, z1, x1, yDown);
            rimX(buffer, p, edgeArgb, x0, x1, z0, yUp);
            rimX(buffer, p, edgeArgb, x0, x1, z1, yUp);
            rimZ(buffer, p, edgeArgb, z0, z1, x0, yUp);
            rimZ(buffer, p, edgeArgb, z0, z1, x1, yUp);
         });
      } catch (RuntimeException ignored) {
         PortalLink.LOGGER.warn("could not submit claim area", ignored);
      }
   }

   private static void wallQuad(VertexConsumer buffer, Pose pose, int argb, double ax, double az, double bx, double bz, double yDown, double yUp) {
      quadBothSides(buffer, pose, argb, ax, yDown, az, bx, yDown, bz, bx, yUp, bz, ax, yUp, az);
   }

   private static void postXZ(VertexConsumer buffer, Pose pose, int argb, double x, double z, double yDown, double yUp) {
      quadBothSides(buffer, pose, argb, x - 0.08, yDown, z, x + 0.08, yDown, z, x + 0.08, yUp, z, x - 0.08, yUp, z);
      quadBothSides(buffer, pose, argb, x, yDown, z - 0.08, x, yDown, z + 0.08, x, yUp, z + 0.08, x, yUp, z - 0.08);
   }

   private static void rimX(VertexConsumer buffer, Pose pose, int argb, double x0, double x1, double z, double y) {
      double yOffset = y > 0.0 ? -0.02 : 0.02;
      double yy = y + yOffset;
      quadBothSides(buffer, pose, argb, x0, yy, z - 0.08, x1, yy, z - 0.08, x1, yy, z + 0.08, x0, yy, z + 0.08);
   }

   private static void rimZ(VertexConsumer buffer, Pose pose, int argb, double z0, double z1, double x, double y) {
      double yOffset = y > 0.0 ? -0.02 : 0.02;
      double yy = y + yOffset;
      quadBothSides(buffer, pose, argb, x - 0.08, yy, z0, x + 0.08, yy, z0, x + 0.08, yy, z1, x - 0.08, yy, z1);
   }

   private static void quad(
      VertexConsumer buffer,
      Pose pose,
      int argb,
      double ax,
      double ay,
      double az,
      double bx,
      double by,
      double bz,
      double cx,
      double cy,
      double cz,
      double dx,
      double dy,
      double dz
   ) {
      vertex(buffer, pose, argb, ax, ay, az);
      vertex(buffer, pose, argb, bx, by, bz);
      vertex(buffer, pose, argb, cx, cy, cz);
      vertex(buffer, pose, argb, dx, dy, dz);
   }

   private static void quadBothSides(
      VertexConsumer buffer,
      Pose pose,
      int argb,
      double ax,
      double ay,
      double az,
      double bx,
      double by,
      double bz,
      double cx,
      double cy,
      double cz,
      double dx,
      double dy,
      double dz
   ) {
      quad(buffer, pose, argb, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz);
      quad(buffer, pose, argb, dx, dy, dz, cx, cy, cz, bx, by, bz, ax, ay, az);
   }

   private static void vertex(VertexConsumer buffer, Pose pose, int argb, double x, double y, double z) {
      buffer.addVertex(pose, (float)x, (float)y, (float)z)
         .setColor(argb)
         .setUv(0.0F, 0.0F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, 0.0F, 1.0F, 0.0F);
   }
}
