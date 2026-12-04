package com.heishan.portallink.client.gui;

import com.heishan.portallink.PortalLink;
import com.heishan.portallink.client.ClientPortalLinkState;
import com.heishan.portallink.config.PortalLinkConfig;
import com.heishan.portallink.i18n.PortalI18n;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PortalLinkConfigScreen extends Screen {
   private static final int ROW_HEIGHT = 20;
   private static final int ROW_GAP = 2;
   private static final int WIDGET_WIDTH = 210;
   private static final int TITLE_TOP = 12;
   private static final int FOOTER_HEIGHT = 22;
   private static final int ROW_COUNT = 9;
   private final Screen parent;
   private PortalLinkConfig config;

   public PortalLinkConfigScreen(Screen parent) {
      super(Component.translatable("portallink.config.title"));
      this.parent = parent;
      this.config = PortalLinkConfig.get();
   }

   protected void init() {
      this.config = PortalLinkConfig.get();
      int centerX = this.width / 2;
      int left = centerX - 105;
      int column = 103;
      int blockHeight = 186;
      int top = Math.max(28, (this.height - blockHeight - 22) / 2);
      this.addRenderableWidget(Button.builder(this.masterLabel(), button -> {
         this.config.enabled = !this.config.enabled;
         button.setMessage(this.masterLabel());
         ClientPortalLinkState.markDirty();
      }).bounds(left, top, 210, 20).tooltip(Tooltip.create(Component.translatable("portallink.config.master.tip"))).build());
      int y = top + 22;
      this.addRenderableWidget(
         CycleButton.<String>builder(this::languageLabel, () -> this.config.language)
            .withValues(new String[]{"auto", "zh_cn", "en_us"})
            .create(left, y, 210, 20, Component.translatable("portallink.config.language"), (button, value) -> {
               this.config.language = value;
               PortalI18n.invalidate();
            })
      );
      y += 22;
      this.addRenderableWidget(this.toggle(left, y, column, "portallink.config.ranges", this.config.renderRanges, value -> this.config.renderRanges = value));
      this.addRenderableWidget(
         this.toggle(left + column + 4, y, column, "portallink.config.labels", this.config.renderLabels, value -> this.config.renderLabels = value)
      );
      y += 22;
      this.addRenderableWidget(
         this.toggle(left, y, column, "portallink.config.connectors", this.config.renderConnectors, value -> this.config.renderConnectors = value)
      );
      this.addRenderableWidget(
         this.toggle(left + column + 4, y, column, "portallink.config.always_on_top", this.config.alwaysOnTop, value -> this.config.alwaysOnTop = value)
      );
      y += 22;
      this.addRenderableWidget(
         this.toggle(left, y, column, "portallink.config.panel", this.config.showStatusPanel, value -> this.config.showStatusPanel = value)
      );
      this.addRenderableWidget(
         this.toggle(left + column + 4, y, column, "portallink.config.warn", this.config.warnOnConflict, value -> this.config.warnOnConflict = value)
      );
      y += 22;
      this.addRenderableWidget(
         new IntSlider(
            left,
            y,
            210,
            20,
            Component.translatable("portallink.config.distance"),
            " m",
            32,
            1024,
            16,
            this.config.maxRenderDistance,
            value -> this.config.maxRenderDistance = value
         )
      );
      y += 22;
      this.addRenderableWidget(
         new IntSlider(
            left,
            y,
            210,
            20,
            Component.translatable("portallink.config.max_portals"),
            "",
            1,
            128,
            1,
            this.config.maxRenderedPortals,
            value -> this.config.maxRenderedPortals = value
         )
      );
      y += 22;
      this.addRenderableWidget(
         new FloatSlider(
            left,
            y,
            210,
            20,
            Component.translatable("portallink.config.label_scale"),
            "x",
            0.5F,
            2.5F,
            this.config.labelScale,
            value -> this.config.labelScale = value
         )
      );
      y += 26;
      this.addRenderableWidget(
         Button.builder(Component.translatable("portallink.config.rescan"), button -> ClientPortalLinkState.requestScan(null))
            .bounds(left, y, column, 20)
            .build()
      );
      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose()).bounds(left + column + 4, y, column, 20).build());
   }

   private Component masterLabel() {
      return Component.translatable(this.config.enabled ? "portallink.config.master.on" : "portallink.config.master.off");
   }

   private Component languageLabel(String value) {
      return switch (value) {
         case "zh_cn" -> Component.translatable("portallink.lang.zh_cn");
         case "en_us" -> Component.translatable("portallink.lang.en_us");
         default -> Component.translatable("portallink.lang.auto");
      };
   }

   private CycleButton<Boolean> toggle(int x, int y, int width, String key, boolean initial, Consumer<Boolean> setter) {
      return CycleButton.onOffBuilder(initial).create(x, y, width, 20, Component.translatable(key), (button, value) -> setter.accept(value));
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(graphics, mouseX, mouseY, partialTick);
      graphics.centeredText(this.font, this.title, this.width / 2, 12, -1);
      int footerTop = this.height - 22;
      if (footerTop > this.lastWidgetBottom() + 4) {
         List<Component> footer = List.of(
            Component.translatable("portallink.config.footer.author").withStyle(ChatFormatting.GRAY),
            Component.translatable("portallink.config.footer.links").withStyle(ChatFormatting.DARK_GRAY)
         );
         int y = footerTop + 2;

         for (Component line : footer) {
            graphics.centeredText(this.font, line, this.width / 2, y, -1);
            y += 10;
         }
      }
   }

   private int lastWidgetBottom() {
      int bottom = 0;

      for (GuiEventListener child : this.children()) {
         if (child instanceof AbstractWidget widget) {
            bottom = Math.max(bottom, widget.getBottom());
         }
      }

      return bottom;
   }

   public void onClose() {
      this.config.save();
      PortalI18n.invalidate();
      ClientPortalLinkState.markDirty();
      if (this.minecraft != null) {
         this.minecraft.setScreenAndShow(this.parent);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   public static void open(Screen parent) {
      Minecraft client = Minecraft.getInstance();
      client.setScreenAndShow(new PortalLinkConfigScreen(parent));
      PortalLink.LOGGER.debug("opened config screen");
   }
}
