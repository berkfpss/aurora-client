package dev.aurora.client.module.impl;

import dev.aurora.client.module.TextHudModule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;

public final class PotionEffectsModule extends TextHudModule {
	private static final String[] ROMAN = {"", " II", " III", " IV", " V", " VI", " VII", " VIII", " IX", " X"};

	public PotionEffectsModule() {
		super("potions", "Potion Effects", "Lists your active effects and timers", true, 0.005f, 0.5f);
	}

	@Override
	protected List<String> lines(boolean preview) {
		List<String> out = new ArrayList<>();
		LocalPlayer p = Minecraft.getInstance().player;
		if (p != null) {
			for (MobEffectInstance e : p.getActiveEffects()) {
				String name = e.getEffect().value().getDisplayName().getString();
				int amp = e.getAmplifier();
				String level = amp >= 0 && amp < ROMAN.length ? ROMAN[amp] : " " + (amp + 1);
				out.add(name + level + "  " + duration(e));
			}
		}
		if (out.isEmpty() && preview) {
			out.add("Speed II  1:30");
			out.add("Strength  0:45");
		}
		return out;
	}

	private static String duration(MobEffectInstance e) {
		if (e.isInfiniteDuration()) return "**:**";
		int seconds = Math.max(0, e.getDuration() / 20);
		return (seconds / 60) + ":" + String.format("%02d", seconds % 60);
	}
}
