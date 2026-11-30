package dev.aurora.client.module;

import dev.aurora.client.module.impl.ArmorStatusModule;
import dev.aurora.client.module.impl.ClockModule;
import dev.aurora.client.module.impl.CoordinatesModule;
import dev.aurora.client.module.impl.CpsModule;
import dev.aurora.client.module.impl.FpsModule;
import dev.aurora.client.module.impl.KeystrokesModule;
import dev.aurora.client.module.impl.MemoryModule;
import dev.aurora.client.module.impl.PingModule;
import dev.aurora.client.module.impl.PotionEffectsModule;
import dev.aurora.client.module.impl.SpeedModule;
import dev.aurora.client.module.impl.ToggleSprintModule;
import dev.aurora.client.module.impl.ZoomModule;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
	private static final List<Module> MODULES = new ArrayList<>();
	private static final List<HudModule> HUD = new ArrayList<>();

	private ModuleManager() {
	}

	public static void init() {
		if (!MODULES.isEmpty()) return;
		register(new FpsModule());
		register(new CpsModule());
		register(new KeystrokesModule());
		register(new CoordinatesModule());
		register(new ArmorStatusModule());
		register(new PotionEffectsModule());
		register(new PingModule());
		register(new ToggleSprintModule());
		register(new ZoomModule());
		register(new ClockModule());
		register(new SpeedModule());
		register(new MemoryModule());
	}

	private static void register(Module module) {
		MODULES.add(module);
		if (module instanceof HudModule hud) HUD.add(hud);
	}

	public static List<Module> all() {
		return Collections.unmodifiableList(MODULES);
	}

	public static java.util.Optional<Module> byId(String id) {
		return MODULES.stream().filter(m -> m.id.equals(id)).findFirst();
	}

	public static List<HudModule> hud() {
		return Collections.unmodifiableList(HUD);
	}
}
