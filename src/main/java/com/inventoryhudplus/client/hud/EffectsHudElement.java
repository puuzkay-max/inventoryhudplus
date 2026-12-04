package com.inventoryhudplus.client.hud;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

import com.inventoryhudplus.client.config.ConfigManager;
import com.inventoryhudplus.client.config.ModConfig;
import com.inventoryhudplus.client.hud.HudDataCache.EffectRow;
import com.inventoryhudplus.client.util.HudColors;

/**
 * Potion Effects HUD: icon, name and remaining duration for every
 * active effect. Rows fade in and out smoothly (configurable), expired
 * effects disappear automatically, and all data comes from the per-tick
 * {@link HudDataCache} snapshot.
 */
public class EffectsHudElement implements HudElement {
	private static final int ICON_SIZE = 18;
	private static final int FADE_MS = 200;

	/** Roman numeral suffixes for amplifier levels 1..9. */
	private static final String[] ROMAN = {
			"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"
	};

	/** An effect tracked for animation: its latest row plus visibility timestamps. */
	private record Tracked(EffectRow row, long firstSeen, long lastSeen) {
	}

	/** Render-time pair of a row and its animation alpha. */
	private record RowDraw(EffectRow row, float alpha) {
	}

	private final Map<Holder<MobEffect>, Tracked> tracked = new HashMap<>();

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		ModConfig.EffectsConfig cfg = ConfigManager.get().effects;
		if (!cfg.enabled || !HudLayout.canRender()) {
			tracked.clear();
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		Font font = minecraft.font;
		long now = System.currentTimeMillis();
		boolean animations = ConfigManager.get().animations;

		// Merge the fresh snapshot into the tracked map.
		List<EffectRow> visible = HudDataCache.INSTANCE.effects;
		for (EffectRow row : visible) {
			Tracked previous = tracked.get(row.effect());
			if (previous == null) {
				tracked.put(row.effect(), new Tracked(row, now, now));
			} else {
				tracked.put(row.effect(), new Tracked(row, previous.firstSeen(), now));
			}
		}

		// Build the render list: active rows fading in + expired rows fading out.
		List<RowDraw> rows = new ArrayList<>(tracked.size());
		Iterator<Map.Entry<Holder<MobEffect>, Tracked>> iterator = tracked.entrySet().iterator();
		while (iterator.hasNext()) {
			Tracked state = iterator.next().getValue();
			boolean active = state.lastSeen() == now;
			if (!animations) {
				if (!active) {
					iterator.remove();
					continue;
				}
				rows.add(new RowDraw(state.row(), 1.0f));
				continue;
			}
			float alpha = active
					? Math.min(1.0f, (now - state.firstSeen()) / (float) FADE_MS)
					: Math.max(0.0f, 1.0f - (now - state.lastSeen()) / (float) FADE_MS);
			if (!active && alpha <= 0.0f) {
				iterator.remove();
				continue;
			}
			rows.add(new RowDraw(state.row(), alpha));
		}

		if (rows.isEmpty()) {
			return;
		}

		boolean detailed = ConfigManager.get().detailedLayout;
		int textWidth = 0;
		for (RowDraw draw : rows) {
			int width = font.width(draw.row().duration());
			if (detailed) {
				width = Math.max(width, font.width(effectLabel(draw.row(), cfg)));
			}
			textWidth = Math.max(textWidth, width);
		}

		int rowHeight = Math.max(ICON_SIZE, detailed ? font.lineHeight * 2 : ICON_SIZE);
		float spacing = ConfigManager.get().spacing;
		int width = cfg.showIcons ? ICON_SIZE + 5 + textWidth : textWidth;
		int height = rows.size() * rowHeight + (rows.size() - 1) * (int) spacing;

		HudLayout.Placement placement = HudLayout.place(graphics, cfg.anchor, cfg.offsetX, cfg.offsetY,
				cfg.scale, width, height);
		HudLayout.apply(graphics, placement);
		HudLayout.drawBackground(graphics, 0, 0, width, height);

		int y = 0;
		for (RowDraw draw : rows) {
			EffectRow row = draw.row();

			if (cfg.showIcons) {
				Identifier sprite = Hud.getMobEffectSprite(row.effect());
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, 0, y + 1, ICON_SIZE, ICON_SIZE);
			}

			int textX = cfg.showIcons ? ICON_SIZE + 5 : 0;
			if (detailed) {
				int textY = y + (rowHeight - font.lineHeight * 2) / 2;
				HudLayout.drawText(graphics, font, effectLabel(row, cfg), textX, textY,
						HudColors.scaledAlpha(cfg.textColor, draw.alpha()));
				HudLayout.drawText(graphics, font, row.duration(), textX, textY + font.lineHeight,
						HudColors.scaledAlpha(durationColor(row), draw.alpha()));
			} else {
				int textY = y + (ICON_SIZE - font.lineHeight) / 2 + 1;
				HudLayout.drawText(graphics, font, row.duration(), textX, textY,
						HudColors.scaledAlpha(durationColor(row), draw.alpha()));
			}

			y += rowHeight + (int) spacing;
		}

		HudLayout.restore(graphics);
	}

	private static String effectLabel(EffectRow row, ModConfig.EffectsConfig cfg) {
		String label = row.name();
		if (cfg.showAmplifier && row.amplifier() > 0) {
			label = label + " " + romanNumeral(row.amplifier());
		}
		return label;
	}

	private static String romanNumeral(int amplifier) {
		if (amplifier <= ROMAN.length) {
			return ROMAN[amplifier - 1];
		}
		return "x" + (amplifier + 1);
	}

	private static int durationColor(EffectRow row) {
		if (!ConfigManager.get().effects.colorizeDuration || row.durationSeconds() < 0) {
			return 0xFFFFFFFF;
		}
		int seconds = row.durationSeconds();
		if (seconds <= 10) {
			return 0xFFFF5555;
		}
		if (seconds <= 30) {
			return 0xFFFFFF55;
		}
		return 0xFFFFFFFF;
	}
}
