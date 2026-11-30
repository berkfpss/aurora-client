package dev.aurora.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aurora.client.AuroraClient;
import dev.aurora.client.hud.HudRenderer;
import dev.aurora.client.module.HudModule;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.ModuleManager;
import dev.aurora.client.setting.Setting;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

/** Stores module state in config/aurora-client.json. A broken file is backed up and replaced with defaults. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private Config() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("aurora-client.json");
	}

	public static void load() {
		Path path = file();
		if (!Files.exists(path)) {
			HudRenderer.requestAutoLayout();
			return;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
			JsonObject modules = root.has("modules") ? root.getAsJsonObject("modules") : new JsonObject();
			for (Module module : ModuleManager.all()) {
				if (!modules.has(module.id)) continue;
				JsonObject obj = modules.getAsJsonObject(module.id);
				if (obj.has("settings")) {
					JsonObject settings = obj.getAsJsonObject("settings");
					for (Setting<?> s : module.settings()) {
						JsonElement value = settings.get(s.key);
						if (value != null) s.fromJson(value);
					}
				}
				if (module instanceof HudModule hud) {
					if (obj.has("x")) hud.x = clamp01(obj.get("x").getAsFloat());
					if (obj.has("y")) hud.y = clamp01(obj.get("y").getAsFloat());
				}
				// Set enabled last so onEnable/onDisable see the loaded settings.
				if (obj.has("enabled")) module.setEnabled(obj.get("enabled").getAsBoolean());
			}
		} catch (Exception e) {
			AuroraClient.LOG.warn("Could not read {}, using defaults", path, e);
			ModuleManager.all().forEach(Module::resetToDefaults);
			HudRenderer.requestAutoLayout();
			try {
				Files.copy(path, path.resolveSibling("aurora-client.json.broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
			}
		}
	}

	public static void save() {
		JsonObject modules = new JsonObject();
		for (Module module : ModuleManager.all()) {
			JsonObject obj = new JsonObject();
			obj.addProperty("enabled", module.isEnabled());
			if (module instanceof HudModule hud) {
				obj.addProperty("x", hud.x);
				obj.addProperty("y", hud.y);
			}
			JsonObject settings = new JsonObject();
			for (Setting<?> s : module.settings()) settings.add(s.key, s.toJson());
			obj.add("settings", settings);
			modules.add(module.id, obj);
		}
		JsonObject root = new JsonObject();
		root.addProperty("version", AuroraClient.VERSION);
		root.add("modules", modules);
		Path path = file();
		try {
			Files.createDirectories(path.getParent());
			Path tmp = path.resolveSibling("aurora-client.json.tmp");
			Files.writeString(tmp, GSON.toJson(root), StandardCharsets.UTF_8);
			Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			AuroraClient.LOG.error("Could not save {}", path, e);
		}
	}

	private static float clamp01(float v) {
		return Float.isNaN(v) ? 0f : Math.max(0f, Math.min(1f, v));
	}
}
