package com.inventoryhudplus.client.hud;

import net.minecraft.resources.Identifier;

import com.inventoryhudplus.client.InventoryHudPlusClient;

/**
 * Identifiers for every HUD element registered by Inventory HUD+.
 */
public final class HudIds {
	public static final Identifier ARMOR = Identifier.fromNamespaceAndPath(InventoryHudPlusClient.MOD_ID, "armor");
	public static final Identifier OFFHAND = Identifier.fromNamespaceAndPath(InventoryHudPlusClient.MOD_ID, "offhand");
	public static final Identifier EFFECTS = Identifier.fromNamespaceAndPath(InventoryHudPlusClient.MOD_ID, "effects");
	public static final Identifier COORDINATES = Identifier.fromNamespaceAndPath(InventoryHudPlusClient.MOD_ID, "coordinates");
	public static final Identifier STATS = Identifier.fromNamespaceAndPath(InventoryHudPlusClient.MOD_ID, "stats");

	private HudIds() {
	}
}
