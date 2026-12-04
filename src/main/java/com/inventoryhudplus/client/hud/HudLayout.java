package com.inventoryhudplus.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import com.inventoryhudplus.client.config.ConfigManager;
import com.inventoryhudplus.client.config.HudAnchor;
import com.inventoryhudplus.client.util.HudColors;

/**
 * Shared positioning, scaling and background helpers for all HUD
 * components. Components draw in local coordinates with their origin at
 * the top-left of their content box; {@link #place} converts that box
 * into a screen transform honoring anchor, offsets, right/bottom
 * alignment and scale.
 */
public final class HudLayout {
	/** Inner padding of the translucent background panel, in local px. */
	public static final int PADDING = 3;

	/** Base background color of HUD panels (near-black, vanilla tooltip style). */
	public static final int BACKGROUND_COLOR = 0x101010;

	private HudLayout() {
	}

	public record Placement(int x, int y, float scale) {
	}

	/**
	 * Computes where a component of the given local size must be drawn.
	 *
	 * @param scale per-component scale multiplier (combined with the global scale)
	 */
	public static Placement place(GuiGraphicsExtractor graphics, HudAnchor anchor, int offsetX, int offsetY,
			float scale, int width, int height) {
		float total = scale * ConfigManager.get().globalScale;
		int[] base = anchor.computeBase(graphics.guiWidth(), graphics.guiHeight());
		int x = base[0] + offsetX;
		int y = base[1] + offsetY;
		if (anchor.isRightAligned()) {
			x -= Math.round(width * total);
		}
		if (anchor.isBottom()) {
			y -= Math.round(height * total);
		}
		return new Placement(x, y, total);
	}

	/** Pushes the pose transform for a placement; pair with {@link #restore}. */
	public static void apply(GuiGraphicsExtractor graphics, Placement placement) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(placement.x(), placement.y());
		if (placement.scale() != 1.0f) {
			graphics.pose().scale(placement.scale(), placement.scale());
		}
	}

	public static void restore(GuiGraphicsExtractor graphics) {
		graphics.pose().popMatrix();
	}

	/**
	 * Draws the configurable translucent dark panel behind a component
	 * whose content box is {@code (x, y, width, height)} in local space.
	 */
	public static void drawBackground(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		var cfg = ConfigManager.get();
		if (!cfg.backgrounds || cfg.backgroundOpacity <= 0.0f) {
			return;
		}
		int alpha = Math.round(cfg.backgroundOpacity * 200.0f);
		graphics.fill(x - PADDING, y - PADDING, x + width + PADDING, y + height + PADDING,
				HudColors.withAlpha(BACKGROUND_COLOR, alpha));
	}

	/** Draws shadowed text and returns its width. */
	public static int drawText(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color) {
		graphics.text(font, text, x, y, color, true);
		return font.width(text);
	}

	/**
	 * True when the game HUD is visible and there is a live player to
	 * read data from. Used as the global render gate for all components.
	 */
	public static boolean canRender() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.player != null
				&& minecraft.level != null
				&& !minecraft.gui.hud.isHidden();
	}
}
