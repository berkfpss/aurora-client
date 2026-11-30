package dev.aurora.client.module.impl;

import dev.aurora.client.module.TextHudModule;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class FpsModule extends TextHudModule {
	public FpsModule() {
		super("fps", "FPS", "Shows your frames per second", true, 0.005f, 0.01f);
	}

	@Override
	protected List<String> lines(boolean preview) {
		return List.of(Minecraft.getInstance().getFps() + " FPS");
	}
}
