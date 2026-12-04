package com.inventoryhudplus.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Loads and saves {@link ModConfig} as JSON in the standard config
 * directory. All IO errors are swallowed and reported so a broken
 * config file can never crash the game.
 */
public final class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String FILE_NAME = "inventoryhudplus.json";

	private static ModConfig config;

	private ConfigManager() {
	}

	/** Returns the active config, loading it first if necessary. */
	public static ModConfig get() {
		if (config == null) {
			load();
		}
		return config;
	}

	public static Path getConfigPath() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	public static synchronized void load() {
		Path path = getConfigPath();
		ModConfig loaded = null;

		if (Files.exists(path)) {
			try {
				loaded = GSON.fromJson(Files.readString(path), ModConfig.class);
			} catch (Exception e) {
				System.err.println("[Inventory HUD+] Failed to read config, using defaults: " + e);
				backupBrokenFile(path);
				loaded = null;
			}
		}

		if (loaded == null) {
			loaded = new ModConfig();
			// First run: materialize the config file with defaults.
			config = loaded;
			save();
		}

		loaded.repair();
		loaded.sanitize();
		config = loaded;
	}

	public static synchronized void save() {
		if (config == null) {
			return;
		}
		try {
			Path path = getConfigPath();
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(config));
		} catch (IOException e) {
			System.err.println("[Inventory HUD+] Failed to save config: " + e);
		}
	}

	/** Resets every setting to its default and persists the change. */
	public static synchronized void resetToDefaults() {
		config = new ModConfig();
		save();
	}

	private static void backupBrokenFile(Path path) {
		try {
			Files.copy(path, path.resolveSibling(FILE_NAME + ".broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException ignored) {
			// Best effort only; the config dir may be read-only.
		}
	}
}
