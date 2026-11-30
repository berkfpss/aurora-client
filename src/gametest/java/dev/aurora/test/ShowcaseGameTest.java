package dev.aurora.test;

import com.mojang.blaze3d.platform.InputConstants;
import dev.aurora.client.AuroraClient;
import dev.aurora.client.gui.HudEditorScreen;
import dev.aurora.client.gui.ModMenuScreen;
import dev.aurora.client.module.HudModule;
import dev.aurora.client.module.ModuleManager;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.world.entity.player.ChatVisiblity;

/**
 * Captures the README screenshots in a real world at 1600x900. Only runs when AURORA_SHOWCASE=1,
 * so the regular test stays fast: {@code AURORA_SHOWCASE=1 ./gradlew runClientGameTest}
 */
public class ShowcaseGameTest implements FabricClientGameTest {
	private static final String SEED = "aurora";

	@Override
	public void runTest(ClientGameTestContext ctx) {
		if (!"1".equals(System.getenv("AURORA_SHOWCASE"))) return;

		ctx.getInput().resizeWindow(1600, 900);
		ctx.runOnClient(mc -> {
			mc.options.chatVisibility().set(ChatVisiblity.HIDDEN);
			mc.options.renderDistance().set(10);
			mc.options.bobView().set(false);
		});

		try (TestSingleplayerContext world = ctx.worldBuilder()
			.setUseConsistentSettings(false)
			.adjustSettings(s -> s.setSeed(SEED))
			.create()) {
			TestServerContext server = world.getServer();
			world.getConnection().waitForChunksRender(false);
			server.runCommand("time set 1500");
			server.runCommand("weather clear");
			server.runCommand("item replace entity @a armor.head with diamond_helmet");
			server.runCommand("item replace entity @a armor.chest with diamond_chestplate");
			server.runCommand("item replace entity @a armor.legs with iron_leggings");
			server.runCommand("item replace entity @a armor.feet with diamond_boots");
			server.runCommand("item replace entity @a weapon.mainhand with diamond_sword");
			server.runCommand("effect give @a speed 600 1 true");
			server.runCommand("effect give @a strength 300 0 true");
			server.runCommand("effect give @a resistance 450 0 true");
			// stand on a high point with a view
			server.runCommand("execute as @a at @s run tp @s ~ ~25 ~");
			server.runCommand("execute as @a at @s run fill ~-1 ~-1 ~-1 ~1 ~-1 ~1 minecraft:smooth_quartz");
			ctx.getInput().lookAt(135f, 8f);
			ctx.waitTicks(240);

			// 1. Hero: HUD in action, with W held and a few clicks so Keystrokes and CPS are live
			clearOverlays(ctx);
			for (int i = 0; i < 7; i++) {
				ctx.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
				ctx.waitTicks(2);
			}
			ctx.getInput().holdKey(o -> o.keyUp);
			ctx.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
			ctx.waitTicks(3);
			clearOverlays(ctx);
			ctx.takeScreenshot("showcase-hud");
			ctx.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
			ctx.getInput().releaseKey(o -> o.keyUp);
			ctx.getInput().lookAt(135f, 8f);
			ctx.waitTicks(30);

			// 2. Mod menu over the world
			clearOverlays(ctx);
			ctx.getInput().pressKey(AuroraClient.menuKey);
			ctx.waitForScreen(ModMenuScreen.class);
			ctx.waitTicks(20);
			ctx.takeScreenshot("showcase-menu");

			// 3. Options page
			ctx.setScreen(() -> new ModMenuScreen(ModuleManager.byId("keystrokes").orElseThrow()));
			ctx.waitTicks(20);
			ctx.takeScreenshot("showcase-options");

			// 4. HUD editor
			ctx.setScreen(HudEditorScreen::new);
			ctx.waitTicks(10);
			ctx.takeScreenshot("showcase-editor");
			ctx.setScreen(() -> null);
			ctx.waitTicks(10);

			// 5. Zoom, before and after
			clearOverlays(ctx);
			ctx.takeScreenshot("showcase-zoom-off");
			ctx.getInput().holdKey(AuroraClient.zoomKey);
			ctx.waitTicks(25);
			clearOverlays(ctx);
			ctx.takeScreenshot("showcase-zoom-on");
			ctx.getInput().releaseKey(AuroraClient.zoomKey);
			ctx.waitTicks(20);

			// 6. Customisation: chroma text, no backgrounds
			ctx.runOnClient(mc -> {
				for (HudModule m : ModuleManager.hud()) {
					m.background.set(false);
					while (!m.color.isChroma()) m.color.cycle(1);
				}
			});
			ctx.waitTicks(5);
			clearOverlays(ctx);
			ctx.takeScreenshot("showcase-chroma");
			ctx.runOnClient(mc -> ModuleManager.hud().forEach(m -> {
				m.background.reset();
				m.color.reset();
			}));
		}
	}

	private static void clearOverlays(ClientGameTestContext ctx) {
		ctx.runOnClient(mc -> mc.gui.toastManager().clear());
	}
}
