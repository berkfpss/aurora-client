package dev.aurora.client.module.impl;

import dev.aurora.client.AuroraClient;
import dev.aurora.client.module.Module;
import dev.aurora.client.setting.BoolSetting;
import dev.aurora.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;

/** Hold the zoom key (C by default) to zoom in. Scroll while zooming to adjust. */
public final class ZoomModule extends Module {
	private static ZoomModule instance;

	private final NumberSetting factor = add(new NumberSetting("factor", "Zoom Level", 4.0, 2.0, 10.0, 0.5, "x"));
	private final BoolSetting smooth = add(new BoolSetting("smooth", "Smooth Zoom", true));
	private final BoolSetting scroll = add(new BoolSetting("scroll", "Scroll to Adjust", true));

	private float current = 1f;
	private float scrollFactor = -1f;
	private long lastUpdate = Util.getMillis();

	public ZoomModule() {
		super("zoom", "Zoom", "Hold C to zoom in, scroll to adjust", Category.UTILITY, true);
		instance = this;
	}

	private boolean active() {
		Minecraft mc = Minecraft.getInstance();
		return isEnabled() && mc.player != null && mc.gui.screen() == null
			&& AuroraClient.zoomKey != null && AuroraClient.zoomKey.isDown();
	}

	/** Divides the FOV. 1 = no zoom. Called from CameraMixin. */
	public static float fovDivisor() {
		ZoomModule z = instance;
		if (z == null) return 1f;
		long now = Util.getMillis();
		float dt = Math.min(0.1f, (now - z.lastUpdate) / 1000f);
		z.lastUpdate = now;

		boolean active = z.active();
		if (!active) z.scrollFactor = -1f;
		float target = active ? (z.scrollFactor > 0 ? z.scrollFactor : z.factor.floatValue()) : 1f;
		if (z.smooth.on()) {
			z.current += (target - z.current) * Math.min(1f, dt * 14f);
			if (Math.abs(z.current - target) < 0.01f) z.current = target;
		} else {
			z.current = target;
		}
		return z.current;
	}

	/** @return true if the scroll was used for zooming and should not change the hotbar slot. */
	public static boolean handleScroll(double amount) {
		ZoomModule z = instance;
		if (z == null || !z.active() || !z.scroll.on() || amount == 0) return false;
		float base = z.scrollFactor > 0 ? z.scrollFactor : z.factor.floatValue();
		z.scrollFactor = Math.max(1.5f, Math.min(50f, base * (amount > 0 ? 1.25f : 0.8f)));
		return true;
	}
}
