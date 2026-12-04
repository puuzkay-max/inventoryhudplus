package com.inventoryhudplus.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import com.inventoryhudplus.client.config.ConfigManager;
import com.inventoryhudplus.client.config.ModConfig;
import com.inventoryhudplus.client.util.DurabilityColors;

/**
 * Armor HUD: shows the four equipped armor pieces with durability.
 * Detailed layout shows remaining/max durability plus percentage;
 * compact layout shows only the percentage.
 */
public class ArmorHudElement implements HudElement {
	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.HEAD,
			EquipmentSlot.CHEST,
			EquipmentSlot.LEGS,
			EquipmentSlot.FEET
	};

	private static final int ICON_SIZE = 16;
	private static final int TEXT_GAP = 4;

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		ModConfig.ArmorConfig cfg = ConfigManager.get().armor;
		if (!cfg.enabled || !HudLayout.canRender()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		Font font = minecraft.font;
		boolean detailed = ConfigManager.get().detailedLayout;

		// Gather visible rows first so the content box can be measured.
		ItemStack[] stacks = new ItemStack[SLOTS.length];
		String[] labels = new String[SLOTS.length];
		int[] colors = new int[SLOTS.length];
		int visibleRows = 0;
		int textWidth = 0;

		for (int i = 0; i < SLOTS.length; i++) {
			ItemStack stack = player.getItemBySlot(SLOTS[i]);
			if (stack.isEmpty()) {
				continue;
			}
			float fraction = durabilityFraction(stack);
			stacks[visibleRows] = stack;
			labels[visibleRows] = cfg.showPercentage ? formatPercent(fraction) : null;
			colors[visibleRows] = DurabilityColors.forFraction(fraction);
			if (detailed && cfg.showDurability) {
				String durability = formatDurability(stack);
				int width = font.width(durability);
				if (cfg.showPercentage) {
					width += font.width(" ") + font.width(labels[visibleRows]);
				}
				textWidth = Math.max(textWidth, width);
			} else if (cfg.showPercentage) {
				textWidth = Math.max(textWidth, font.width(labels[visibleRows]));
			}
			visibleRows++;
		}

		if (visibleRows == 0) {
			return;
		}

		float spacing = ConfigManager.get().spacing;
		int rowHeight = ICON_SIZE + (int) spacing;
		int width = ICON_SIZE + (textWidth > 0 ? TEXT_GAP + textWidth : 0);
		int height = visibleRows * ICON_SIZE + (visibleRows - 1) * (int) spacing;

		HudLayout.Placement placement = HudLayout.place(graphics, cfg.anchor, cfg.offsetX, cfg.offsetY,
				cfg.scale, width, height);
		HudLayout.apply(graphics, placement);
		HudLayout.drawBackground(graphics, 0, 0, width, height);

		int textColor = cfg.textColor;
		int y = 0;
		for (int i = 0; i < visibleRows; i++) {
			graphics.item(stacks[i], 0, y);

			int textX = ICON_SIZE + TEXT_GAP;
			int textY = y + (ICON_SIZE - font.lineHeight) / 2 + 1;

			if (detailed && cfg.showDurability) {
				String durability = formatDurability(stacks[i]);
				int drawn = HudLayout.drawText(graphics, font, durability, textX, textY, colors[i]);
				if (cfg.showPercentage && labels[i] != null) {
					HudLayout.drawText(graphics, font, " ", textX + drawn, textY, textColor);
					HudLayout.drawText(graphics, font, labels[i], textX + drawn + font.width(" "),
							textY, textColor);
				}
			} else if (cfg.showPercentage && labels[i] != null) {
				HudLayout.drawText(graphics, font, labels[i], textX, textY, colors[i]);
			}

			y += rowHeight;
		}

		HudLayout.restore(graphics);
	}

	static float durabilityFraction(ItemStack stack) {
		int max = stack.getMaxDamage();
		if (max <= 0) {
			return 1.0f;
		}
		return 1.0f - (float) stack.getDamageValue() / max;
	}

	static String formatPercent(float fraction) {
		return Math.round(fraction * 100.0f) + "%";
	}

	static String formatDurability(ItemStack stack) {
		return (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage();
	}
}
