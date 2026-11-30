package dev.aurora.client.module.impl;

import dev.aurora.client.module.TextHudModule;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Drives the vanilla toggle-sprint option, so it behaves exactly like the game expects (no desync). */
public final class ToggleSprintModule extends TextHudModule {
	public ToggleSprintModule() {
		super("togglesprint", "Toggle Sprint", "Press sprint once to keep sprinting", false, 0.005f, 0.97f);
	}

	@Override
	public void tick(Minecraft mc) {
		if (!mc.options.toggleSprint().get()) mc.options.toggleSprint().set(true);
	}

	@Override
	protected void onDisable() {
		Minecraft mc = Minecraft.getInstance();
		if (mc != null && mc.options != null) {
			mc.options.toggleSprint().set(false);
			mc.options.keySprint.setDown(false);
		}
	}

	@Override
	protected List<String> lines(boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		if (preview || (mc.player != null && mc.options.keySprint.isDown())) return List.of("[Sprinting (Toggled)]");
		return List.of();
	}
}
