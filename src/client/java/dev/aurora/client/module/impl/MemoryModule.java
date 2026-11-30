package dev.aurora.client.module.impl;

import dev.aurora.client.module.TextHudModule;
import java.util.List;

public final class MemoryModule extends TextHudModule {
	public MemoryModule() {
		super("memory", "Memory", "Shows how much RAM the game uses", false, 1f, 0.075f);
	}

	@Override
	protected List<String> lines(boolean preview) {
		Runtime rt = Runtime.getRuntime();
		long used = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
		long max = rt.maxMemory() / 1048576L;
		return List.of("Mem: " + (used * 100 / Math.max(1, max)) + "% (" + used + "MB)");
	}
}
