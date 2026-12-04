package com.inventoryhudplus.client.screen;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.inventoryhudplus.client.config.ConfigManager;
import com.inventoryhudplus.client.config.HudAnchor;
import com.inventoryhudplus.client.config.ModConfig;
import com.inventoryhudplus.client.hud.HudElements;
import com.inventoryhudplus.client.hud.HudLayout;

/**
 * Tabbed configuration screen for Inventory HUD+. Every change applies
 * immediately (the live HUD preview uses the real rendering code) and
 * is persisted to the config file when the screen closes.
 */
public class ConfigScreen extends Screen {
	private static final int PADDING = 8;
	private static final int CONTROL_HEIGHT = 20;
	private static final int ROW_HEIGHT = 24;

	/** Chat-style text color presets offered in every module tab. */
	private static final int[] TEXT_COLORS = {
			0xFFFFFFFF, 0xFFC6C6C6, 0xFFFFAA00, 0xFFFFFF55,
			0xFF55FF55, 0xFF55FFFF, 0xFFFF55FF, 0xFFFF5555
	};
	private static final String[] TEXT_COLOR_NAMES = {
			"White", "Light Gray", "Gold", "Yellow",
			"Green", "Aqua", "Pink", "Red"
	};

	private enum Tab {
		GENERAL("General"),
		ARMOR("Armor"),
		OFFHAND("Offhand"),
		EFFECTS("Effects"),
		COORDINATES("Coordinates"),
		STATS("Stats");

		private final String displayName;

		Tab(String displayName) {
			this.displayName = displayName;
		}
	}

	private Tab activeTab = Tab.GENERAL;

	public ConfigScreen(Minecraft minecraft, Font font) {
		super(minecraft, font, Component.literal("Inventory HUD+ Settings"));
	}

	@Override
	protected void init() {
		buildTabBar();
		buildContent();
	}

	private void buildTabBar() {
		Tab[] tabs = Tab.values();
		int tabWidth = Math.min(84, (this.width - PADDING * 2) / tabs.length - 4);
		int x = PADDING;
		int y = 40;
		for (Tab tab : tabs) {
			Button button = Button.builder(Component.literal(tab.displayName), pressed -> switchTab(tab))
					.bounds(x, y, tabWidth, CONTROL_HEIGHT)
					.build();
			button.active = tab != activeTab;
			addRenderableWidget(button);
			x += tabWidth + 4;
		}
	}

	private void switchTab(Tab tab) {
		activeTab = tab;
		rebuildWidgets();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		// Live HUD preview: exact same rendering path as in-game.
		renderLiveHud(graphics);

		// Soft backdrop panel behind the controls.
		graphics.fill(PADDING - 2, 32, this.width - PADDING + 2, this.height - PADDING + 2, 0x55000000);

		graphics.centeredText(this.font, this.title, this.width / 2, 14, 0xFFFFFFFF);

		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	private void renderLiveHud(GuiGraphicsExtractor graphics) {
		if (this.minecraft.player == null || this.minecraft.level == null) {
			return;
		}
		for (var element : HudElements.ALL) {
			element.extractRenderState(graphics, DeltaTracker.ZERO);
		}
	}

	// ------------------------------------------------------------------
	// Tab content builders
	// ------------------------------------------------------------------

	private void buildContent() {
		int columnWidth = Math.min(250, this.width / 2 - 16);
		int halfWidth = (columnWidth - 6) / 2;
		int x = PADDING + 4;
		int y = 56;

		switch (activeTab) {
			case GENERAL -> buildGeneralTab(x, y, columnWidth, halfWidth);
			case ARMOR -> buildModuleTab(x, y, columnWidth, halfWidth,
					"Armor", ConfigManager.get().armor, this::buildArmorOptions);
			case OFFHAND -> buildModuleTab(x, y, columnWidth, halfWidth,
					"Offhand", ConfigManager.get().offhand, this::buildOffhandOptions);
			case EFFECTS -> buildModuleTab(x, y, columnWidth, halfWidth,
					"Effects", ConfigManager.get().effects, this::buildEffectsOptions);
			case COORDINATES -> buildModuleTab(x, y, columnWidth, halfWidth,
					"Coordinates", ConfigManager.get().coordinates, this::buildCoordinatesOptions);
			case STATS -> buildModuleTab(x, y, columnWidth, halfWidth,
					"Stats", ConfigManager.get().stats, this::buildStatsOptions);
		}
	}

	private void buildGeneralTab(int x, int y, int columnWidth, int halfWidth) {
		ModConfig cfg = ConfigManager.get();
		int row = y;
		addPairToggles(x, row, halfWidth,
				new ToggleSpec("Animations", () -> cfg.animations, v -> cfg.animations = v),
				new ToggleSpec("Backgrounds", () -> cfg.backgrounds, v -> cfg.backgrounds = v));
		row += ROW_HEIGHT;
		row = addSlider(x, row, columnWidth, "Opacity", 0.0f, 1.0f,
				() -> cfg.backgroundOpacity, v -> cfg.backgroundOpacity = v,
				value -> Math.round(value * 100.0f) + "%");
		row = addSlider(x, row, columnWidth, "Scale", 0.5f, 2.0f,
				() -> cfg.globalScale, v -> cfg.globalScale = v,
				value -> String.format("%.2fx", value));
		row = addCycle(x, row, columnWidth, "Layout",
				new String[]{"Detailed", "Compact"},
				() -> cfg.detailedLayout ? 0 : 1,
				index -> cfg.detailedLayout = index == 0);
		row = addSlider(x, row, columnWidth, "Spacing", 0.0f, 8.0f,
				() -> (float) cfg.spacing, v -> cfg.spacing = Math.round(v),
				value -> Math.round(value) + " px");
		row = addCycle(x, row, columnWidth, "Text Color",
				TEXT_COLOR_NAMES,
				() -> indexOfColor(cfg.textColor),
				index -> cfg.textColor = TEXT_COLORS[index]);
		addButton(x, row + 6, columnWidth, "Reset Everything",
				button -> {
					ConfigManager.resetToDefaults();
					rebuildWidgets();
				});
	}

	private interface ModuleOptionsBuilder {
		int build(int x, int row, int columnWidth, int halfWidth);
	}

	private void buildModuleTab(int x, int y, int columnWidth, int halfWidth,
			String moduleName, ModConfig.HudModule moduleConfig, ModuleOptionsBuilder options) {
		int row = y;

		row = addAnchorCycle(x, row, columnWidth, moduleConfig);
		row = addPairSliders(x, row, halfWidth,
				"X", -200.0f, 200.0f,
				moduleConfig::getOffsetX, v -> moduleConfig.setOffsetX(Math.round(v)),
				"Y", -200.0f, 200.0f,
				moduleConfig::getOffsetY, v -> moduleConfig.setOffsetY(Math.round(v)));
		row = addSlider(x, row, columnWidth, "Scale", 0.5f, 2.0f,
				moduleConfig::getScale, moduleConfig::setScale,
				value -> String.format("%.2fx", value));
		row = options.build(x, row, columnWidth, halfWidth);
		addButton(x, row + 4, columnWidth, "Reset " + moduleName + " Tab",
				button -> {
					resetModule(moduleConfig);
					rebuildWidgets();
				});
	}

	private int addAnchorCycle(int x, int y, int columnWidth, ModConfig.HudModule moduleConfig) {
		String[] names = new String[HudAnchor.values().length];
		for (int i = 0; i < names.length; i++) {
			names[i] = prettyAnchor(HudAnchor.values()[i]);
		}
		return addCycle(x, y, columnWidth, "Position", names,
				() -> moduleConfig.getAnchor().ordinal(),
				index -> moduleConfig.setAnchor(HudAnchor.values()[index]));
	}

	private int buildArmorOptions(int x, int row, int columnWidth, int halfWidth) {
		ModConfig.ArmorConfig cfg = ConfigManager.get().armor;
		addPairToggles(x, row, halfWidth,
				new ToggleSpec("Durability", () -> cfg.showDurability, v -> cfg.showDurability = v),
				new ToggleSpec("Percent", () -> cfg.showPercentage, v -> cfg.showPercentage = v));
		addToggle(x, row + ROW_HEIGHT, columnWidth, "Hide Empty Slots",
				() -> cfg.hideEmpty, v -> cfg.hideEmpty = v);
		addColorCycle(x, row + ROW_HEIGHT * 2, columnWidth, () -> cfg.textColor, c -> cfg.textColor = c);
		return row + ROW_HEIGHT * 3;
	}

	private int buildOffhandOptions(int x, int row, int columnWidth, int halfWidth) {
		ModConfig.OffhandConfig cfg = ConfigManager.get().offhand;
		addPairToggles(x, row, halfWidth,
				new ToggleSpec("Count", () -> cfg.showCount, v -> cfg.showCount = v),
				new ToggleSpec("Durability", () -> cfg.showDurability, v -> cfg.showDurability = v));
		addPairToggles(x, row + ROW_HEIGHT, halfWidth,
				new ToggleSpec("Percent", () -> cfg.showPercentage, v -> cfg.showPercentage = v),
				new ToggleSpec("Name", () -> cfg.showName, v -> cfg.showName = v));
		addColorCycle(x, row + ROW_HEIGHT * 2, columnWidth, () -> cfg.textColor, c -> cfg.textColor = c);
		return row + ROW_HEIGHT * 3;
	}

	private int buildEffectsOptions(int x, int row, int columnWidth, int halfWidth) {
		ModConfig.EffectsConfig cfg = ConfigManager.get().effects;
		addPairToggles(x, row, halfWidth,
				new ToggleSpec("Icons", () -> cfg.showIcons, v -> cfg.showIcons = v),
				new ToggleSpec("Amplifier", () -> cfg.showAmplifier, v -> cfg.showAmplifier = v));
		addToggle(x, row + ROW_HEIGHT, columnWidth, "Colorize Duration",
				() -> cfg.colorizeDuration, v -> cfg.colorizeDuration = v);
		addColorCycle(x, row + ROW_HEIGHT * 2, columnWidth, () -> cfg.textColor, c -> cfg.textColor = c);
		return row + ROW_HEIGHT * 3;
	}

	private int buildCoordinatesOptions(int x, int row, int columnWidth, int halfWidth) {
		ModConfig.CoordinatesConfig cfg = ConfigManager.get().coordinates;
		addPairToggles(x, row, halfWidth,
				new ToggleSpec("Show X", () -> cfg.showX, v -> cfg.showX = v),
				new ToggleSpec("Show Y", () -> cfg.showY, v -> cfg.showY = v));
		addPairToggles(x, row + ROW_HEIGHT, halfWidth,
				new ToggleSpec("Show Z", () -> cfg.showZ, v -> cfg.showZ = v),
				new ToggleSpec("Biome", () -> cfg.showBiome, v -> cfg.showBiome = v));
		addToggle(x, row + ROW_HEIGHT * 2, columnWidth, "Facing Direction",
				() -> cfg.showFacing, v -> cfg.showFacing = v);
		addColorCycle(x, row + ROW_HEIGHT * 3, columnWidth, () -> cfg.textColor, c -> cfg.textColor = c);
		return row + ROW_HEIGHT * 4;
	}

	private int buildStatsOptions(int x, int row, int columnWidth, int halfWidth) {
		ModConfig.StatsConfig cfg = ConfigManager.get().stats;
		addPairToggles(x, row, halfWidth,
				new ToggleSpec("Health", () -> cfg.showHealth, v -> cfg.showHealth = v),
				new ToggleSpec("Hunger", () -> cfg.showHunger, v -> cfg.showHunger = v));
		addPairToggles(x, row + ROW_HEIGHT, halfWidth,
				new ToggleSpec("Saturation", () -> cfg.showSaturation, v -> cfg.showSaturation = v),
				new ToggleSpec("Bars", () -> !cfg.numericStyle, v -> cfg.numericStyle = !v));
		addColorCycle(x, row + ROW_HEIGHT * 2, columnWidth, () -> cfg.textColor, c -> cfg.textColor = c);
		return row + ROW_HEIGHT * 3;
	}

	// ------------------------------------------------------------------
	// Widget factory helpers
	// ------------------------------------------------------------------

	private record ToggleSpec(String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
	}

	private void addPairToggles(int x, int y, int halfWidth, ToggleSpec left, ToggleSpec right) {
		addToggle(x, y, halfWidth, left.label(), left.getter(), left.setter());
		addToggle(x + halfWidth + 6, y, halfWidth, right.label(), right.getter(), right.setter());
	}

	private CycleButton<Boolean> addToggle(int x, int y, int width, String label,
			Supplier<Boolean> getter, Consumer<Boolean> setter) {
		return addRenderableWidget(CycleButton.onOffBuilder(getter.get())
				.create(x, y, width, CONTROL_HEIGHT, Component.literal(label), (button, value) -> setter.accept(value)));
	}

	private int addPairSliders(int x, int y, int halfWidth,
			String leftLabel, float leftMin, float leftMax,
			Supplier<Integer> leftGetter, Consumer<Float> leftSetter,
			String rightLabel, float rightMin, float rightMax,
			Supplier<Integer> rightGetter, Consumer<Float> rightSetter) {
		addLabeledSlider(x, y, halfWidth, leftLabel, leftMin, leftMax,
				() -> leftGetter.get().floatValue(), leftSetter, value -> Math.round(value) + "");
		addLabeledSlider(x + halfWidth + 6, y, halfWidth, rightLabel, rightMin, rightMax,
				() -> rightGetter.get().floatValue(), rightSetter, value -> Math.round(value) + "");
		return y + ROW_HEIGHT;
	}

	private int addSlider(int x, int y, int width, String label, float min, float max,
			Supplier<Float> getter, Consumer<Float> setter, java.util.function.Function<Float, String> formatter) {
		addLabeledSlider(x, y, width, label, min, max, getter, setter, formatter);
		return y + ROW_HEIGHT;
	}

	private void addLabeledSlider(int x, int y, int width, String label, float min, float max,
			Supplier<Float> getter, Consumer<Float> setter, java.util.function.Function<Float, String> formatter) {
		addRenderableWidget(new LabeledSlider(x, y, width, CONTROL_HEIGHT, label, getter.get(), min, max,
				setter, formatter));
	}

	private int addCycle(int x, int y, int width, String label, String[] values,
			Supplier<Integer> getter, Consumer<Integer> setter) {
		addRenderableWidget(CycleButton.<Integer>builder(
						index -> Component.literal(values[index]),
						getter::get)
				.withValues(java.util.Arrays.asList(indexArray(values.length)))
				.create(x, y, width, CONTROL_HEIGHT, Component.literal(label),
						(button, value) -> setter.accept(value)));
		return y + ROW_HEIGHT;
	}

	private void addColorCycle(int x, int y, int width, Supplier<Integer> getter, Consumer<Integer> setter) {
		addCycle(x, y, width, "Text Color", TEXT_COLOR_NAMES,
				() -> indexOfColor(getter.get()),
				index -> setter.accept(TEXT_COLORS[index]));
	}

	private void addButton(int x, int y, int width, String label, Consumer<Button> onPress) {
		addRenderableWidget(Button.builder(Component.literal(label), onPress::accept)
				.bounds(x, y, width, CONTROL_HEIGHT)
				.build());
	}

	// ------------------------------------------------------------------
	// Misc helpers
	// ------------------------------------------------------------------

	private static Integer[] indexArray(int size) {
		Integer[] indices = new Integer[size];
		for (int i = 0; i < size; i++) {
			indices[i] = i;
		}
		return indices;
	}

	private static int indexOfColor(int color) {
		for (int i = 0; i < TEXT_COLORS.length; i++) {
			if (TEXT_COLORS[i] == color) {
				return i;
			}
		}
		return 0;
	}

	private static String prettyAnchor(HudAnchor anchor) {
		String[] words = anchor.name().toLowerCase(java.util.Locale.ROOT).split("_");
		StringBuilder builder = new StringBuilder();
		for (String word : words) {
			if (!builder.isEmpty()) {
				builder.append(' ');
			}
			builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
		}
		return builder.toString();
	}

	private void resetModule(Object moduleConfig) {
		ModConfig defaults = new ModConfig();
		if (moduleConfig instanceof ModConfig.ArmorConfig armor) {
			copyModuleState(defaults.armor, armor);
		} else if (moduleConfig instanceof ModConfig.OffhandConfig offhand) {
			copyModuleState(defaults.offhand, offhand);
		} else if (moduleConfig instanceof ModConfig.EffectsConfig effects) {
			copyModuleState(defaults.effects, effects);
		} else if (moduleConfig instanceof ModConfig.CoordinatesConfig coordinates) {
			copyModuleState(defaults.coordinates, coordinates);
		} else if (moduleConfig instanceof ModConfig.StatsConfig stats) {
			copyModuleState(defaults.stats, stats);
		}
	}

	private void copyModuleState(ModConfig.ArmorConfig source, ModConfig.ArmorConfig target) {
		target.enabled = source.enabled;
		target.anchor = source.anchor;
		target.offsetX = source.offsetX;
		target.offsetY = source.offsetY;
		target.scale = source.scale;
		target.hideEmpty = source.hideEmpty;
		target.showDurability = source.showDurability;
		target.showPercentage = source.showPercentage;
		target.textColor = source.textColor;
	}

	private void copyModuleState(ModConfig.OffhandConfig source, ModConfig.OffhandConfig target) {
		target.enabled = source.enabled;
		target.anchor = source.anchor;
		target.offsetX = source.offsetX;
		target.offsetY = source.offsetY;
		target.scale = source.scale;
		target.showCount = source.showCount;
		target.showDurability = source.showDurability;
		target.showPercentage = source.showPercentage;
		target.showName = source.showName;
		target.textColor = source.textColor;
	}

	private void copyModuleState(ModConfig.EffectsConfig source, ModConfig.EffectsConfig target) {
		target.enabled = source.enabled;
		target.anchor = source.anchor;
		target.offsetX = source.offsetX;
		target.offsetY = source.offsetY;
		target.scale = source.scale;
		target.showAmplifier = source.showAmplifier;
		target.showIcons = source.showIcons;
		target.colorizeDuration = source.colorizeDuration;
		target.textColor = source.textColor;
	}

	private void copyModuleState(ModConfig.CoordinatesConfig source, ModConfig.CoordinatesConfig target) {
		target.enabled = source.enabled;
		target.anchor = source.anchor;
		target.offsetX = source.offsetX;
		target.offsetY = source.offsetY;
		target.scale = source.scale;
		target.showX = source.showX;
		target.showY = source.showY;
		target.showZ = source.showZ;
		target.showBiome = source.showBiome;
		target.showFacing = source.showFacing;
		target.textColor = source.textColor;
	}

	private void copyModuleState(ModConfig.StatsConfig source, ModConfig.StatsConfig target) {
		target.enabled = source.enabled;
		target.anchor = source.anchor;
		target.offsetX = source.offsetX;
		target.offsetY = source.offsetY;
		target.scale = source.scale;
		target.showHealth = source.showHealth;
		target.showHunger = source.showHunger;
		target.showSaturation = source.showSaturation;
		target.numericStyle = source.numericStyle;
		target.textColor = source.textColor;
	}

	@Override
	public void onClose() {
		ConfigManager.save();
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
