package com.inventoryhudplus.client.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

import com.inventoryhudplus.client.config.ConfigManager;
import com.inventoryhudplus.client.config.ModConfig;
import com.inventoryhudplus.client.util.DurabilityColors;

/**
 * Offhand HUD: shows the item currently in the offhand slot with its
 * count, durability and (optionally) display name. Rendered from live
 * player state every frame, so it updates the instant the item changes.
 */
public class OffhandHudElement implements HudElement {
	private static final int ICON_SIZE = 16;
	private static final int TEXT_GAP = 4;

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		ModConfig.OffhandConfig cfg = ConfigManager.get().offhand;
		if (!cfg.enabled || !HudLayout.canRender()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		Font font = minecraft.font;
		ItemStack stack = player.getOffhandItem();

		if (stack.isEmpty()) {
			return;
		}

		boolean damageable = stack.isDamageableItem();
		float fraction = damageable ? ArmorHudElement.durabilityFraction(stack) : 1.0f;

		// Measure the content box.
		String countText = cfg.showCount && stack.getCount() > 1 ? "x" + stack.getCount() : null;
		String durabilityText = cfg.showDurability && damageable
				? ArmorHudElement.formatDurability(stack)
				: null;
		String percentText = cfg.showDurability && damageable && cfg.showPercentage
				? ArmorHudElement.formatPercent(fraction)
				: null;
		String nameText = cfg.showName ? stack.getHoverName().getString() : null;

		int textWidth = 0;
		int lines = 0;
		if (durabilityText != null) {
			int line = font.width(durabilityText);
			if (percentText != null) {
				line += font.width(" ") + font.width(percentText);
			}
			textWidth = Math.max(textWidth, line);
			lines++;
		} else if (percentText != null) {
			textWidth = Math.max(textWidth, font.width(percentText));
			lines++;
		}
		if (countText != null) {
			textWidth = Math.max(textWidth, font.width(countText));
		}
		if (nameText != null) {
			textWidth = Math.max(textWidth, font.width(nameText));
			lines++;
		}

		int width = ICON_SIZE + (textWidth > 0 ? TEXT_GAP + textWidth : 0);
		int spacing = ConfigManager.get().spacing;
		int height = ICON_SIZE;
		if (lines > 1) {
			height = ICON_SIZE + (int) spacing + (lines - 1) * font.lineHeight;
		}

		HudLayout.Placement placement = HudLayout.place(graphics, cfg.anchor, cfg.offsetX, cfg.offsetY,
				cfg.scale, width, height);
		HudLayout.apply(graphics, placement);
		HudLayout.drawBackground(graphics, 0, 0, width, height);

		graphics.item(stack, 0, 0);
		graphics.itemDecorations(font, stack, 0, 0);

		int textX = ICON_SIZE + TEXT_GAP;
		int textColor = cfg.textColor;
		int y = 0;

		if (nameText != null) {
			HudLayout.drawText(graphics, font, nameText, textX, y, textColor);
			y += font.lineHeight;
		}

		int statY = nameText != null ? y : (ICON_SIZE - font.lineHeight) / 2 + 1;
		if (durabilityText != null) {
			int color = DurabilityColors.forFraction(fraction);
			int drawn = HudLayout.drawText(graphics, font, durabilityText, textX, statY, color);
			if (percentText != null) {
				HudLayout.drawText(graphics, font, " ", textX + drawn, statY, textColor);
				HudLayout.drawText(graphics, font, percentText, textX + drawn + font.width(" "), statY,
						color);
			}
		} else if (percentText != null) {
			HudLayout.drawText(graphics, font, percentText, textX, statY, DurabilityColors.forFraction(fraction));
		} else if (countText != null && nameText == null) {
			HudLayout.drawText(graphics, font, countText, textX, statY, textColor);
		}

		HudLayout.restore(graphics);
	}
}
