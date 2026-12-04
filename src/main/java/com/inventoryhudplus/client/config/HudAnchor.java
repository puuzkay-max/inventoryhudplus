package com.inventoryhudplus.client.config;

/**
 * Anchor points on the screen. A HUD component is positioned relative to
 * its anchor plus a pixel offset, so layouts stay correct across
 * different resolutions and GUI scales.
 */
public enum HudAnchor {
	TOP_LEFT,
	TOP_CENTER,
	TOP_RIGHT,
	MIDDLE_LEFT,
	MIDDLE_CENTER,
	MIDDLE_RIGHT,
	BOTTOM_LEFT,
	BOTTOM_CENTER,
	BOTTOM_RIGHT;

	/**
	 * Computes the base screen position for this anchor.
	 *
	 * @param screenWidth  GUI-scaled screen width in pixels
	 * @param screenHeight GUI-scaled screen height in pixels
	 * @return {@code [x, y]} of the anchor point
	 */
	public int[] computeBase(int screenWidth, int screenHeight) {
		return switch (this) {
			case TOP_LEFT -> new int[]{0, 0};
			case TOP_CENTER -> new int[]{screenWidth / 2, 0};
			case TOP_RIGHT -> new int[]{screenWidth, 0};
			case MIDDLE_LEFT -> new int[]{0, screenHeight / 2};
			case MIDDLE_CENTER -> new int[]{screenWidth / 2, screenHeight / 2};
			case MIDDLE_RIGHT -> new int[]{screenWidth, screenHeight / 2};
			case BOTTOM_LEFT -> new int[]{0, screenHeight};
			case BOTTOM_CENTER -> new int[]{screenWidth / 2, screenHeight};
			case BOTTOM_RIGHT -> new int[]{screenWidth, screenHeight};
		};
	}

	public boolean isRightAligned() {
		return this == TOP_RIGHT || this == MIDDLE_RIGHT || this == BOTTOM_RIGHT;
	}

	public boolean isBottom() {
		return this == BOTTOM_LEFT || this == BOTTOM_CENTER || this == BOTTOM_RIGHT;
	}
}
