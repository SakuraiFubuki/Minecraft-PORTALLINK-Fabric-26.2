package com.heishan.portallink.client.gui;

import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

public class FloatSlider extends AbstractSliderButton {
   private final float min;
   private final float max;
   private final Component label;
   private final String suffix;
   private final Consumer<Float> onChange;

   public FloatSlider(int x, int y, int width, int height, Component label, String suffix, float min, float max, float value, Consumer<Float> onChange) {
      super(x, y, width, height, Component.empty(), toFraction(value, min, max));
      this.label = label;
      this.suffix = suffix;
      this.min = min;
      this.max = max;
      this.onChange = onChange;
      this.updateMessage();
   }

   private static double toFraction(float value, float min, float max) {
      return max <= min ? 0.0 : (value - min) / (max - min);
   }

   public float floatValue() {
      float raw = this.min + (float)this.value * (this.max - this.min);
      return Math.max(this.min, Math.min(this.max, Math.round(raw * 10.0F) / 10.0F));
   }

   protected void updateMessage() {
      this.setMessage(Component.literal(this.label.getString() + ": " + String.format(Locale.ROOT, "%.1f", this.floatValue()) + this.suffix));
   }

   protected void applyValue() {
      this.onChange.accept(this.floatValue());
   }
}
