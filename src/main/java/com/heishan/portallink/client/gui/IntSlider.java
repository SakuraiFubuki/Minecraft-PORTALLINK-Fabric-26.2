package com.heishan.portallink.client.gui;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

public class IntSlider extends AbstractSliderButton {
   private final int min;
   private final int max;
   private final Component label;
   private final String suffix;
   private final int step;
   private final IntConsumer onChange;

   public IntSlider(int x, int y, int width, int height, Component label, String suffix, int min, int max, int step, int value, IntConsumer onChange) {
      super(x, y, width, height, Component.empty(), toFraction(value, min, max));
      this.label = label;
      this.suffix = suffix;
      this.min = min;
      this.max = max;
      this.step = Math.max(1, step);
      this.onChange = onChange;
      this.updateMessage();
   }

   private static double toFraction(int value, int min, int max) {
      return max <= min ? 0.0 : (double)(value - min) / (max - min);
   }

   public int intValue() {
      int raw = this.min + (int)Math.round(this.value * (this.max - this.min));
      int snapped = Math.round((float)(raw - this.min) / this.step) * this.step + this.min;
      return Math.max(this.min, Math.min(this.max, snapped));
   }

   protected void updateMessage() {
      this.setMessage(Component.literal(this.label.getString() + ": " + this.intValue() + this.suffix));
   }

   protected void applyValue() {
      this.onChange.accept(this.intValue());
   }
}
