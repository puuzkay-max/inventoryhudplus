package com.inventoryhudplus.client.screen;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;

/**
 * A float slider that shows "Label: value" while dragging and re-reads
 * its bounds lazily, so tab rebuilds always reflect the live config.
 */
public class LabeledSlider extends FloatSlider {
	public LabeledSlider(int x, int y, int width, int height, String label, float value, float min, float max,
			Consumer<Float> setter, Function<Float, String> formatter) {
		super(x, y, width, height, value, min, max, setter,
				formatted -> label + ": " + formatter.apply(formatted));
	}

	/** Creates a slider whose initial value is pulled from the config. */
	public static LabeledSlider of(int x, int y, int width, int height, String label,
			Supplier<Float> getter, float min, float max,
			Consumer<Float> setter, Function<Float, String> formatter) {
		return new LabeledSlider(x, y, width, height, label, getter.get(), min, max, setter, formatter);
	}
}
