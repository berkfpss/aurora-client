package dev.aurora.client.setting;

import com.google.gson.JsonElement;

public abstract class Setting<T> {
	public final String key;
	public final String name;
	protected final T defaultValue;
	protected T value;

	protected Setting(String key, String name, T defaultValue) {
		this.key = key;
		this.name = name;
		this.defaultValue = defaultValue;
		this.value = defaultValue;
	}

	public T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
	}

	public void reset() {
		this.value = defaultValue;
	}

	public abstract JsonElement toJson();

	public abstract void fromJson(JsonElement json);
}
