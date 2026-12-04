package com.inventoryhudplus.client.screen;

import java.util.function.Consumer;
import java.util.function.Function;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/**
 * A generic float slider bound to a config value with live update and
 * a custom value formatter for its label.
 */
public class FloatSlider extends AbstractSliderButton {
	private final float min;
	private final float max;
	private final Consumer<Float> setter;
	private final Function<Float, String> formatter;

	public FloatSlider(int x, int y, int width, int height, float value, float min, float max,
			Consumer<Float> setter, Function<Float, String> formatter) {
		super(x, y, width, height, Component.empty(), toSliderValue(value, min, max));
		this.min = min;
		this.max = max;
		this.setter = setter;
		this.formatter = formatter;
		updateMessage();
	}

	private static double toSliderValue(float value, float min, float max) {
		double normalized = (value - min) / (max - min);
		return Math.max(0.0, Math.min(1.0, normalized));
	}

	private float actualValue() {
		return min + (float) this.value * (max - min);
	}

	@Override
	protected void updateMessage() {
		setMessage(Component.literal(formatter.apply(actualValue())));
	}

	@Override
	protected void applyValue() {
		setter.accept(actualValue());
	}
}
