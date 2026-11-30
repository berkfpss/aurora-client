package dev.aurora.client.module.impl;

import dev.aurora.client.module.TextHudModule;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class SpeedModule extends TextHudModule {
	private double lastX, lastZ, speed;
	private boolean hasLast;

	public SpeedModule() {
		super("speed", "Speed", "Shows your speed in blocks per second", false, 0.005f, 0.27f);
	}

	@Override
	public void tick(Minecraft mc) {
		if (mc.player == null) {
			hasLast = false;
			speed = 0;
			return;
		}
		double x = mc.player.getX(), z = mc.player.getZ();
		if (hasLast) {
			double dx = x - lastX, dz = z - lastZ;
			double current = Math.sqrt(dx * dx + dz * dz) * 20.0;
			// ignore teleports, smooth the rest
			speed = current > 100 ? 0 : speed * 0.5 + current * 0.5;
		}
		lastX = x;
		lastZ = z;
		hasLast = true;
	}

	@Override
	protected List<String> lines(boolean preview) {
		return List.of(String.format(Locale.ROOT, "%.2f b/s", speed));
	}
}
