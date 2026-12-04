package com.inventoryhudplus.client.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

/**
 * Holds the single instance of every HUD element so the config screen
 * can render the live HUD for its preview using the exact same code
 * path as in-game rendering.
 */
public final class HudElements {
	public static final HudElement ARMOR = new ArmorHudElement();
	public static final HudElement OFFHAND = new OffhandHudElement();
	public static final HudElement EFFECTS = new EffectsHudElement();
	public static final HudElement COORDINATES = new CoordinatesHudElement();
	public static final HudElement STATS = new StatsHudElement();

	/** All elements in registration order. */
	public static final HudElement[] ALL = { ARMOR, OFFHAND, EFFECTS, COORDINATES, STATS };

	private HudElements() {
	}
}
