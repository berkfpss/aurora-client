package dev.aurora.client.module.impl;

import dev.aurora.client.module.TextHudModule;
import dev.aurora.client.setting.BoolSetting;
import dev.aurora.client.util.CpsTracker;
import java.util.List;

public final class CpsModule extends TextHudModule {
	private final BoolSetting showRight = add(new BoolSetting("right", "Show Right Click", false));

	public CpsModule() {
		super("cps", "CPS", "Shows your clicks per second", true, 0.005f, 0.075f);
	}

	@Override
	protected List<String> lines(boolean preview) {
		if (showRight.on()) return List.of(CpsTracker.left() + " | " + CpsTracker.right() + " CPS");
		return List.of(CpsTracker.left() + " CPS");
	}
}
