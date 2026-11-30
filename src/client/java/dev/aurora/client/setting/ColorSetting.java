package dev.aurora.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/** A colour picked from a curated palette. The last entry is an animated "Chroma" rainbow. */
public final class ColorSetting extends Setting<Integer> {
	private static final int[] COLORS = {
		0xFFFFFFFF, 0xFF7C8CFF, 0xFF55E6FF, 0xFF4ADE80, 0xFFFDE047,
		0xFFFFA24C, 0xFFFF5C6C, 0xFFFF7AD9, 0xFFB98CFF, 0xFFA3A3A3
	};
	private static final String[] NAMES = {
		"White", "Aurora", "Aqua", "Green", "Yellow", "Orange", "Red", "Pink", "Purple", "Gray"
	};
	private static final int CHROMA = COLORS.length;

	public ColorSetting(String key, String name, int defaultIndex) {
		super(key, name, defaultIndex);
	}

	public void cycle(int direction) {
		int count = COLORS.length + 1;
		value = Math.floorMod(value + direction, count);
	}

	public boolean isChroma() {
		return value == CHROMA;
	}

	public String colorName() {
		return isChroma() ? "Chroma" : NAMES[value];
	}

	public int argb() {
		return argb(0);
	}

	/** @param offset phase offset so chroma text can ripple across lines. */
	public int argb(float offset) {
		if (isChroma()) {
			float hue = ((Util.getMillis() % 4000L) / 4000f + offset) % 1f;
			return 0xFF000000 | Mth.hsvToRgb(hue, 0.6f, 1f);
		}
		return COLORS[value];
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(value);
	}

	@Override
	public void fromJson(JsonElement json) {
		if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
			int v = json.getAsInt();
			if (v >= 0 && v <= CHROMA) value = v;
		}
	}
}
