package com.inventoryhudplus.client.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import com.inventoryhudplus.client.config.ConfigManager;
import com.inventoryhudplus.client.config.ModConfig;

/**
 * Food and Health HUD: current health, hunger and optionally
 * saturation. Supports a numeric style (labeled values) and a mini bar
 * style (10 segments each). All values come from the per-tick
 * {@link HudDataCache}.
 */
public class StatsHudElement implements HudElement {
	private static final int COLOR_HEALTH = 0xFFFF3D3D;
	private static final int COLOR_HUNGER = 0xFFC46A2B;
	private static final int COLOR_SATURATION = 0xFFFFE066;
	private static final int COLOR_TRACK = 0x55000000;
	private static final int BAR_SEGMENTS = 10;
	private static final int BAR_SEGMENT_WIDTH = 8;
	private static final int BAR_SEGMENT_GAP = 1;
	private static final int BAR_HEIGHT = 6;

	private record Stat(String label, float fraction, String value, int color) {
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		ModConfig.StatsConfig cfg = ConfigManager.get().stats;
		if (!cfg.enabled || !HudLayout.canRender()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		Font font = minecraft.font;
		HudDataCache cache = HudDataCache.INSTANCE;

		Stat[] stats = new Stat[3];
		int count = 0;
		if (cfg.showHealth && cache.maxHealth > 0) {
			stats[count++] = new Stat("HP", cache.health / cache.maxHealth,
					formatOneDecimal(cache.health) + "/" + formatOneDecimal(cache.maxHealth), COLOR_HEALTH);
		}
		if (cfg.showHunger) {
			stats[count++] = new Stat("Food", cache.foodLevel / 20.0f,
					cache.foodLevel + "/20", COLOR_HUNGER);
		}
		if (cfg.showSaturation) {
			stats[count++] = new Stat("Sat", Math.min(1.0f, cache.saturation / 20.0f),
					formatOneDecimal(cache.saturation), COLOR_SATURATION);
		}

		if (count == 0) {
			return;
		}

		boolean numeric = cfg.numericStyle;
		int labelWidth = 0;
		int valueWidth = 0;
		for (int i = 0; i < count; i++) {
			labelWidth = Math.max(labelWidth, font.width(stats[i].label()));
			valueWidth = Math.max(valueWidth, font.width(stats[i].value()));
		}

		float spacing = ConfigManager.get().spacing;
		int rowWidth;
		int rowHeight;
		if (numeric) {
			rowWidth = labelWidth + font.width(" ") + valueWidth;
			rowHeight = font.lineHeight;
		} else {
			rowWidth = labelWidth + font.width(" ") + BAR_SEGMENTS * BAR_SEGMENT_WIDTH
					+ (BAR_SEGMENTS - 1) * BAR_SEGMENT_GAP;
			rowHeight = Math.max(font.lineHeight, BAR_HEIGHT);
		}
		int width = rowWidth;
		int height = count * rowHeight + (count - 1) * (int) spacing;

		HudLayout.Placement placement = HudLayout.place(graphics, cfg.anchor, cfg.offsetX, cfg.offsetY,
				cfg.scale, width, height);
		HudLayout.apply(graphics, placement);
		HudLayout.drawBackground(graphics, 0, 0, width, height);

		int textColor = cfg.textColor;
		int y = 0;
		for (int i = 0; i < count; i++) {
			Stat stat = stats[i];
			int textY = y + (rowHeight - font.lineHeight) / 2 + 1;
			int drawn = HudLayout.drawText(graphics, font, stat.label(), 0, textY, stat.color());
			HudLayout.drawText(graphics, font, " ", drawn, textY, textColor);

			if (numeric) {
				HudLayout.drawText(graphics, font, stat.value(), width - valueWidth, textY, textColor);
			} else {
				int barX = labelWidth + font.width(" ");
				for (int segment = 0; segment < BAR_SEGMENTS; segment++) {
					int segmentX = barX + segment * (BAR_SEGMENT_WIDTH + BAR_SEGMENT_GAP);
					graphics.fill(segmentX, y, segmentX + BAR_SEGMENT_WIDTH, y + BAR_HEIGHT, COLOR_TRACK);
					float fill = stat.fraction() * BAR_SEGMENTS - segment;
					if (fill > 0.0f) {
						int fillWidth = Math.round(Math.min(1.0f, fill) * BAR_SEGMENT_WIDTH);
						graphics.fill(segmentX, y, segmentX + fillWidth, y + BAR_HEIGHT, stat.color());
					}
				}
			}
			y += rowHeight + (int) spacing;
		}

		HudLayout.restore(graphics);
	}

	private static String formatOneDecimal(float value) {
		return String.format("%.1f", value);
	}
}
