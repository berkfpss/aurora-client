package dev.aurora.client.module.impl;

import dev.aurora.client.module.TextHudModule;
import dev.aurora.client.setting.BoolSetting;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public final class ClockModule extends TextHudModule {
	private static final DateTimeFormatter H24 = DateTimeFormatter.ofPattern("HH:mm");
	private static final DateTimeFormatter H12 = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
	private final BoolSetting twelveHour = add(new BoolSetting("12h", "12-Hour Format", false));

	public ClockModule() {
		super("clock", "Clock", "Shows your real-world time", false, 1f, 0.01f);
	}

	@Override
	protected List<String> lines(boolean preview) {
		return List.of(LocalTime.now().format(twelveHour.on() ? H12 : H24));
	}
}
