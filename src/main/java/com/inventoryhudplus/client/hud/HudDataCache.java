package com.inventoryhudplus.client.hud;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.food.FoodData;

/**
 * Snapshot of all HUD-relevant player data, refreshed once per client
 * tick instead of on every frame. Rendering code only reads these
 * cached values, so no strings, lists or component lookups are
 * performed during rendering.
 */
public final class HudDataCache {
	public static final HudDataCache INSTANCE = new HudDataCache();

	/** One row of the potion effects HUD, rebuilt each tick. */
	public record EffectRow(
			Holder<MobEffect> effect,
			String name,
			String duration,
			int durationSeconds,
			int amplifier,
			boolean beneficial,
			boolean harmful,
			boolean ambient) {
	}

	// --- Coordinates ---
	public int posX;
	public int posY;
	public int posZ;
	public String biomeName = "";
	public String facing = "";

	// --- Stats ---
	public float health;
	public float maxHealth;
	public int foodLevel;
	public float saturation;

	// --- Effects (sorted by vanilla ordering) ---
	public List<EffectRow> effects = List.of();

	private HudDataCache() {
	}

	/** Refreshes the whole snapshot. Called from the client tick event. */
	public void tick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		ClientLevel level = minecraft.level;

		if (player == null || level == null) {
			effects = List.of();
			biomeName = "";
			facing = "";
			return;
		}

		tickCoordinates(player, level);
		tickStats(player);
		tickEffects(player, level);
	}

	private void tickCoordinates(LocalPlayer player, ClientLevel level) {
		BlockPos pos = player.blockPosition();
		posX = pos.getX();
		posY = pos.getY();
		posZ = pos.getZ();

		Holder<net.minecraft.world.level.biome.Biome> biome = level.getBiomeManager().getBiome(pos);
		biomeName = biome.unwrapKey()
				.map(key -> Component.translatable(key.identifier().toLanguageKey("biome")).getString())
				.orElse("");

		Direction direction = player.getDirection();
		String raw = direction.getName();
		facing = Character.toUpperCase(raw.charAt(0)) + raw.substring(1);
	}

	private void tickStats(LocalPlayer player) {
		health = player.getHealth();
		maxHealth = player.getMaxHealth();
		FoodData foodData = player.getFoodData();
		foodLevel = foodData.getFoodLevel();
		saturation = foodData.getSaturationLevel();
	}

	private void tickEffects(LocalPlayer player, ClientLevel level) {
		if (player.getActiveEffects().isEmpty()) {
			if (!effects.isEmpty()) {
				effects = List.of();
			}
			return;
		}

		List<MobEffectInstance> instances = new ArrayList<>(player.getActiveEffects());
		instances.sort(null);

		float tickrate = level.tickRateManager().tickrate();
		List<EffectRow> rows = new ArrayList<>(instances.size());
		for (MobEffectInstance instance : instances) {
			if (!instance.showIcon()) {
				continue;
			}
			MobEffect effect = instance.getEffect().value();
			int seconds = instance.isInfiniteDuration() ? -1 : Math.max(0, instance.getDuration() / 20);
			rows.add(new EffectRow(
					instance.getEffect(),
					effect.getDisplayName().getString(),
					MobEffectUtil.formatDuration(instance, 1.0f, tickrate).getString(),
					seconds,
					instance.getAmplifier(),
					effect.isBeneficial(),
					effect.getCategory() == MobEffectCategory.HARMFUL,
					instance.isAmbient()));
		}
		effects = List.copyOf(rows);
	}
}
