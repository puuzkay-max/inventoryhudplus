package com.inventoryhudplus.client.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import com.inventoryhudplus.client.config.ConfigManager;
import com.inventoryhudplus.client.config.ModConfig;

/**
 * Coordinates HUD: X/Y/Z position, biome and facing direction, each
 * individually toggleable. Axis labels use the classic red/green/blue
 * coloring; all values come from the per-tick {@link HudDataCache}.
 */
public class CoordinatesHudElement implements HudElement {
	private static final int LABEL_COLOR_X = 0xFFFF5555;
	private static final int LABEL_COLOR_Y = 0xFF55FF55;
	private static final int LABEL_COLOR_Z = 0xFF5555FF;
	private static final int LABEL_COLOR_INFO = 0xFFAAAAAA;

	private record Line(String label, String value, int labelColor) {
		int width(Font font) {
			return font.width(label) + font.width(" ") + font.width(value);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		ModConfig.CoordinatesConfig cfg = ConfigManager.get().coordinates;
		if (!cfg.enabled || !HudLayout.canRender()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		Font font = minecraft.font;
		HudDataCache cache = HudDataCache.INSTANCE;

		Line[] lines = new Line[5];
		int count = 0;
		if (cfg.showX) {
			lines[count++] = new Line("X", String.valueOf(cache.posX), LABEL_COLOR_X);
		}
		if (cfg.showY) {
			lines[count++] = new Line("Y", String.valueOf(cache.posY), LABEL_COLOR_Y);
		}
		if (cfg.showZ) {
			lines[count++] = new Line("Z", String.valueOf(cache.posZ), LABEL_COLOR_Z);
		}
		if (cfg.showBiome && !cache.biomeName.isEmpty()) {
			lines[count++] = new Line("Biome", cache.biomeName, LABEL_COLOR_INFO);
		}
		if (cfg.showFacing && !cache.facing.isEmpty()) {
			lines[count++] = new Line("Facing", cache.facing, LABEL_COLOR_INFO);
		}

		if (count == 0) {
			return;
		}

		int textWidth = 0;
		for (int i = 0; i < count; i++) {
			textWidth = Math.max(textWidth, lines[i].width(font));
		}

		float spacing = ConfigManager.get().spacing;
		int width = textWidth;
		int height = count * font.lineHeight + (count - 1) * (int) spacing;

		HudLayout.Placement placement = HudLayout.place(graphics, cfg.anchor, cfg.offsetX, cfg.offsetY,
				cfg.scale, width, height);
		HudLayout.apply(graphics, placement);
		HudLayout.drawBackground(graphics, 0, 0, width, height);

		int textColor = cfg.textColor;
		int y = 0;
		for (int i = 0; i < count; i++) {
			Line line = lines[i];
			int labelWidth = HudLayout.drawText(graphics, font, line.label(), 0, y, line.labelColor());
			HudLayout.drawText(graphics, font, " ", labelWidth, y, textColor);
			// Right-align the value column for tidy reading.
			int valueWidth = font.width(line.value());
			HudLayout.drawText(graphics, font, line.value(), width - valueWidth, y, textColor);
			y += font.lineHeight + (int) spacing;
		}

		HudLayout.restore(graphics);
	}
}
