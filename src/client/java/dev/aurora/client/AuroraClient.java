package dev.aurora.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.aurora.client.config.Config;
import dev.aurora.client.gui.ModMenuScreen;
import dev.aurora.client.hud.HudRenderer;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AuroraClient implements ClientModInitializer {
	public static final String MOD_ID = "aurora";
	public static final String VERSION = FabricLoader.getInstance().getModContainer(MOD_ID)
		.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");
	public static final Logger LOG = LoggerFactory.getLogger("Aurora Client");

	public static KeyMapping menuKey;
	public static KeyMapping zoomKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.aurora.menu", InputConstants.KEY_RSHIFT, category));
		zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.aurora.zoom", InputConstants.KEY_C, category));

		ModuleManager.init();
		Config.load();

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "hud"), HudRenderer::render);
		ClientTickEvents.END_CLIENT_TICK.register(AuroraClient::tick);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());

		LOG.info("Aurora Client {} loaded with {} modules", VERSION, ModuleManager.all().size());
	}

	private static void tick(Minecraft mc) {
		while (menuKey.consumeClick()) {
			if (mc.gui.screen() == null) {
				mc.gui.setScreen(new ModMenuScreen());
			}
		}
		for (Module module : ModuleManager.all()) {
			if (module.isEnabled()) {
				try {
					module.tick(mc);
				} catch (Exception e) {
					LOG.error("Module {} failed to tick", module.id, e);
				}
			}
		}
	}
}
