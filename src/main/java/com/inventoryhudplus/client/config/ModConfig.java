package com.inventoryhudplus.client.config;

/**
 * Serializable configuration model for Inventory HUD+.
 * Instances are serialized to JSON with Gson; fields absent in the file
 * keep their defaults, and {@link #repair()} re-creates any null
 * subsections after loading older or hand-edited files.
 */
public class ModConfig {
	// --- Global settings ---
	public boolean animations = true;
	public boolean backgrounds = true;
	/** Background opacity, 0..1. */
	public float backgroundOpacity = 0.55f;
	/** Global HUD scale multiplier, 0.5..2.0. */
	public float globalScale = 1.0f;
	/** true = detailed layout, false = compact layout. */
	public boolean detailedLayout = true;
	/** Extra vertical gap between rows/items within a component, 0..8 px. */
	public int spacing = 2;
	/** Text color (ARGB) used for labels and values by default. */
	public int textColor = 0xFFFFFFFF;

	// --- Modules ---
	public ArmorConfig armor = new ArmorConfig();
	public OffhandConfig offhand = new OffhandConfig();
	public EffectsConfig effects = new EffectsConfig();
	public CoordinatesConfig coordinates = new CoordinatesConfig();
	public StatsConfig stats = new StatsConfig();

	/**
	 * Shared position state exposed by every module config so generic UI
	 * code (anchor/offset/scale editors) can drive any module uniformly.
	 */
	public interface HudModule {
		HudAnchor getAnchor();

		void setAnchor(HudAnchor anchor);

		int getOffsetX();

		void setOffsetX(int offsetX);

		int getOffsetY();

		void setOffsetY(int offsetY);

		float getScale();

		void setScale(float scale);
	}

	public static class ArmorConfig implements HudModule {
		public boolean enabled = true;
		public HudAnchor anchor = HudAnchor.TOP_LEFT;
		public int offsetX = 4;
		public int offsetY = 4;
		public float scale = 1.0f;
		/** Hide slots whose armor piece is empty. */
		public boolean hideEmpty = true;
		public boolean showDurability = true;
		public boolean showPercentage = true;
		public int textColor = 0xFFFFFFFF;

		@Override
		public HudAnchor getAnchor() { return anchor; }
		@Override
		public void setAnchor(HudAnchor value) { anchor = value; }
		@Override
		public int getOffsetX() { return offsetX; }
		@Override
		public void setOffsetX(int value) { offsetX = value; }
		@Override
		public int getOffsetY() { return offsetY; }
		@Override
		public void setOffsetY(int value) { offsetY = value; }
		@Override
		public float getScale() { return scale; }
		@Override
		public void setScale(float value) { scale = value; }
	}

	public static class OffhandConfig implements HudModule {
		public boolean enabled = true;
		public HudAnchor anchor = HudAnchor.BOTTOM_LEFT;
		public int offsetX = 4;
		public int offsetY = -60;
		public float scale = 1.0f;
		public boolean showCount = true;
		public boolean showDurability = true;
		public boolean showPercentage = true;
		public boolean showName = false;
		public int textColor = 0xFFFFFFFF;

		@Override
		public HudAnchor getAnchor() { return anchor; }
		@Override
		public void setAnchor(HudAnchor value) { anchor = value; }
		@Override
		public int getOffsetX() { return offsetX; }
		@Override
		public void setOffsetX(int value) { offsetX = value; }
		@Override
		public int getOffsetY() { return offsetY; }
		@Override
		public void setOffsetY(int value) { offsetY = value; }
		@Override
		public float getScale() { return scale; }
		@Override
		public void setScale(float value) { scale = value; }
	}

	public static class EffectsConfig implements HudModule {
		public boolean enabled = true;
		public HudAnchor anchor = HudAnchor.TOP_RIGHT;
		public int offsetX = -4;
		public int offsetY = 4;
		public float scale = 1.0f;
		/** Show amplifier as Roman numerals (e.g. "II"). */
		public boolean showAmplifier = true;
		/** Draw the vanilla-style effect icon. */
		public boolean showIcons = true;
		/** Colorize the duration text by remaining time. */
		public boolean colorizeDuration = true;
		public int textColor = 0xFFFFFFFF;

		@Override
		public HudAnchor getAnchor() { return anchor; }
		@Override
		public void setAnchor(HudAnchor value) { anchor = value; }
		@Override
		public int getOffsetX() { return offsetX; }
		@Override
		public void setOffsetX(int value) { offsetX = value; }
		@Override
		public int getOffsetY() { return offsetY; }
		@Override
		public void setOffsetY(int value) { offsetY = value; }
		@Override
		public float getScale() { return scale; }
		@Override
		public void setScale(float value) { scale = value; }
	}

	public static class CoordinatesConfig implements HudModule {
		public boolean enabled = true;
		public HudAnchor anchor = HudAnchor.TOP_LEFT;
		public int offsetX = 4;
		public int offsetY = 110;
		public float scale = 1.0f;
		public boolean showX = true;
		public boolean showY = true;
		public boolean showZ = true;
		public boolean showBiome = true;
		public boolean showFacing = true;
		public int textColor = 0xFFFFFFFF;

		@Override
		public HudAnchor getAnchor() { return anchor; }
		@Override
		public void setAnchor(HudAnchor value) { anchor = value; }
		@Override
		public int getOffsetX() { return offsetX; }
		@Override
		public void setOffsetX(int value) { offsetX = value; }
		@Override
		public int getOffsetY() { return offsetY; }
		@Override
		public void setOffsetY(int value) { offsetY = value; }
		@Override
		public float getScale() { return scale; }
		@Override
		public void setScale(float value) { scale = value; }
	}

	public static class StatsConfig implements HudModule {
		public boolean enabled = true;
		public HudAnchor anchor = HudAnchor.BOTTOM_RIGHT;
		public int offsetX = -4;
		public int offsetY = -60;
		public float scale = 1.0f;
		public boolean showHealth = true;
		public boolean showHunger = true;
		public boolean showSaturation = false;
		/** true = numeric text, false = mini bars. */
		public boolean numericStyle = true;
		public int textColor = 0xFFFFFFFF;

		@Override
		public HudAnchor getAnchor() { return anchor; }
		@Override
		public void setAnchor(HudAnchor value) { anchor = value; }
		@Override
		public int getOffsetX() { return offsetX; }
		@Override
		public void setOffsetX(int value) { offsetX = value; }
		@Override
		public int getOffsetY() { return offsetY; }
		@Override
		public void setOffsetY(int value) { offsetY = value; }
		@Override
		public float getScale() { return scale; }
		@Override
		public void setScale(float value) { scale = value; }
	}

	/**
	 * Ensures all nested config objects exist. Called after loading so
	 * files written by older versions or edited by hand never cause NPEs.
	 */
	public void repair() {
		if (armor == null) armor = new ArmorConfig();
		if (offhand == null) offhand = new OffhandConfig();
		if (effects == null) effects = new EffectsConfig();
		if (coordinates == null) coordinates = new CoordinatesConfig();
		if (stats == null) stats = new StatsConfig();
	}

	/** Clamps all ranges so a corrupted file can't break rendering. */
	public void sanitize() {
		backgroundOpacity = clamp(backgroundOpacity, 0.0f, 1.0f);
		globalScale = clamp(globalScale, 0.5f, 2.0f);
		spacing = Math.round(clamp(spacing, 0, 8));
		clampModule(armor);
		clampModule(offhand);
		clampModule(effects);
		clampModule(coordinates);
		clampModule(stats);
	}

	private static void clampModule(ModConfig.ArmorConfig m) { m.scale = clamp(m.scale, 0.5f, 2.0f); }
	private static void clampModule(ModConfig.OffhandConfig m) { m.scale = clamp(m.scale, 0.5f, 2.0f); }
	private static void clampModule(ModConfig.EffectsConfig m) { m.scale = clamp(m.scale, 0.5f, 2.0f); }
	private static void clampModule(ModConfig.CoordinatesConfig m) { m.scale = clamp(m.scale, 0.5f, 2.0f); }
	private static void clampModule(ModConfig.StatsConfig m) { m.scale = clamp(m.scale, 0.5f, 2.0f); }

	private static float clamp(float value, float min, float max) {
		return Math.max(min, Math.min(max, value));
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
