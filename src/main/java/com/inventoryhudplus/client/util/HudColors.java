package com.inventoryhudplus.client.util;

/**
 * Small helpers for working with ARGB color constants.
 */
public final class HudColors {
	private HudColors() {
	}

	/** Replaces the alpha channel of an ARGB color. */
	public static int withAlpha(int argb, int alpha) {
		return (clampAlpha(alpha) << 24) | (argb & 0x00FFFFFF);
	}

	/** Scales the alpha channel of an ARGB color by a 0..1 factor. */
	public static int scaledAlpha(int argb, float factor) {
		int alpha = (argb >>> 24) & 0xFF;
		return withAlpha(argb, Math.round(alpha * Math.max(0.0f, Math.min(1.0f, factor))));
	}

	private static int clampAlpha(int alpha) {
		return Math.max(0, Math.min(255, alpha));
	}
}
