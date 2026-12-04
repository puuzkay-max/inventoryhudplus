package com.inventoryhudplus.client.util;

/**
 * Vanilla-inspired durability color palette and threshold logic.
 * Green 75-100%, Yellow 40-74%, Orange 15-39%, Red 0-14%.
 */
public final class DurabilityColors {
	public static final int GREEN = 0xFF55FF55;
	public static final int YELLOW = 0xFFFFFF55;
	public static final int ORANGE = 0xFFFFAA00;
	public static final int RED = 0xFFFF5555;

	private DurabilityColors() {
	}

	/**
	 * Returns the palette color for a durability fraction in [0, 1].
	 * Values outside the range are clamped.
	 */
	public static int forFraction(float fraction) {
		float f = Math.max(0.0f, Math.min(1.0f, fraction));
		if (f >= 0.75f) {
			return GREEN;
		}
		if (f >= 0.40f) {
			return YELLOW;
		}
		if (f >= 0.15f) {
			return ORANGE;
		}
		return RED;
	}
}
