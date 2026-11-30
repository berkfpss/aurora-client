package dev.aurora.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting<Double> {
	public final double min;
	public final double max;
	public final double step;
	private final String suffix;

	public NumberSetting(String key, String name, double defaultValue, double min, double max, double step, String suffix) {
		super(key, name, defaultValue);
		this.min = min;
		this.max = max;
		this.step = step;
		this.suffix = suffix;
	}

	public float floatValue() {
		return value.floatValue();
	}

	@Override
	public void set(Double v) {
		double snapped = Math.round(v / step) * step;
		this.value = Math.max(min, Math.min(max, snapped));
	}

	public void increment(int direction) {
		set(value + direction * step);
	}

	public String display() {
		String number = step >= 1 ? String.valueOf(Math.round(value)) : String.format(java.util.Locale.ROOT, "%.1f", value);
		return number + suffix;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(value);
	}

	@Override
	public void fromJson(JsonElement json) {
		if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
			set(json.getAsDouble());
		}
	}
}
