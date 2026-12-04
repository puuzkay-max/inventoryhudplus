package com.inventoryhudplus.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.KeyMapping;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inventoryhudplus.client.config.ConfigManager;
import com.inventoryhudplus.client.hud.HudDataCache;
import com.inventoryhudplus.client.hud.HudElements;
import com.inventoryhudplus.client.hud.HudIds;
import com.inventoryhudplus.client.screen.ConfigScreen;

/**
 * Client entrypoint for Inventory HUD+. Loads configuration, registers
 * the HUD elements, refreshes the per-tick data snapshot and opens the
 * config screen on the configured keybind.
 */
public class InventoryHudPlusClient implements ClientModInitializer {
	public static final String MOD_ID = "inventoryhudplus";
	public static final Logger LOGGER = LoggerFactory.getLogger("Inventory HUD+");

	/** GLFW key code for the letter N (GLFW_KEY_N). */
	private static final int DEFAULT_OPEN_KEY = 78;

	public static final KeyMapping OPEN_CONFIG =
			new KeyMapping("key.inventoryhudplus.open_config", DEFAULT_OPEN_KEY, KeyMapping.Category.MISC);

	@Override
	public void onInitializeClient() {
		ConfigManager.load();
		LOGGER.info("Inventory HUD+ initialized (config loaded from {})", ConfigManager.getConfigPath());

		HudElementRegistry.addLast(HudIds.ARMOR, HudElements.ARMOR);
		HudElementRegistry.addLast(HudIds.OFFHAND, HudElements.OFFHAND);
		HudElementRegistry.addLast(HudIds.EFFECTS, HudElements.EFFECTS);
		HudElementRegistry.addLast(HudIds.COORDINATES, HudElements.COORDINATES);
		HudElementRegistry.addLast(HudIds.STATS, HudElements.STATS);

		KeyMappingHelper.registerKeyMapping(OPEN_CONFIG);

		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
			HudDataCache.INSTANCE.tick(minecraft);
			while (OPEN_CONFIG.consumeClick()) {
				if (minecraft.player != null && minecraft.level != null) {
					minecraft.setScreenAndShow(new ConfigScreen(minecraft, minecraft.font));
				}
			}
		});
	}
}
