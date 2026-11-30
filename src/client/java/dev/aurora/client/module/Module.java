package dev.aurora.client.module;

import dev.aurora.client.setting.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;

public abstract class Module {
	public enum Category {
		HUD("HUD"),
		UTILITY("Utility");

		public final String label;

		Category(String label) {
			this.label = label;
		}
	}

	public final String id;
	public final String name;
	public final String description;
	public final Category category;
	private final boolean enabledByDefault;
	private boolean enabled;
	private final List<Setting<?>> settings = new ArrayList<>();

	protected Module(String id, String name, String description, Category category, boolean enabledByDefault) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.category = category;
		this.enabledByDefault = enabledByDefault;
		this.enabled = enabledByDefault;
	}

	protected final <S extends Setting<?>> S add(S setting) {
		settings.add(setting);
		return setting;
	}

	/** For modules where an inherited setting has no effect, so it does not show up in the menu. */
	protected final void removeSetting(Setting<?> setting) {
		settings.remove(setting);
	}

	public List<Setting<?>> settings() {
		return Collections.unmodifiableList(settings);
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		if (this.enabled == enabled) return;
		this.enabled = enabled;
		if (enabled) onEnable();
		else onDisable();
	}

	public void toggle() {
		setEnabled(!enabled);
	}

	public void resetToDefaults() {
		setEnabled(enabledByDefault);
		settings.forEach(Setting::reset);
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	public void tick(Minecraft mc) {
	}
}
