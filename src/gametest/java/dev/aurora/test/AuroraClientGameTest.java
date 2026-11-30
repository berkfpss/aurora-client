package dev.aurora.test;

import com.mojang.blaze3d.platform.InputConstants;
import dev.aurora.client.AuroraClient;
import dev.aurora.client.gui.HudEditorScreen;
import dev.aurora.client.gui.ModMenuScreen;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.ModuleManager;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Boots a real client, joins a world and exercises the HUD, the Right Shift menu, the HUD editor and zoom. */
public class AuroraClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext ctx) {
		try (TestSingleplayerContext world = ctx.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("time set day");
			world.getServer().runCommand("weather clear");
			world.getServer().runCommand("item replace entity @a armor.head with diamond_helmet");
			world.getServer().runCommand("item replace entity @a armor.chest with diamond_chestplate");
			world.getServer().runCommand("item replace entity @a armor.legs with iron_leggings");
			world.getServer().runCommand("item replace entity @a armor.feet with diamond_boots");
			world.getServer().runCommand("item replace entity @a weapon.mainhand with diamond_sword");
			world.getServer().runCommand("effect give @a speed 300 1");
			world.getServer().runCommand("effect give @a strength 120 0");
			ctx.waitTicks(40);
			ctx.takeScreenshot("1-hud");

			// Right Shift opens the menu
			ctx.getInput().pressKey(AuroraClient.menuKey);
			ctx.waitForScreen(ModMenuScreen.class);
			ctx.waitTicks(15);
			ctx.takeScreenshot("2-menu");

			// Search filters cards
			ctx.getInput().typeChars("co");
			ctx.waitTicks(5);
			ctx.takeScreenshot("3-search");
			ctx.getInput().pressKey(InputConstants.KEY_BACKSPACE);
			ctx.getInput().pressKey(InputConstants.KEY_BACKSPACE);

			// Toggling through the module API and the options page
			Module zoom = ModuleManager.all().stream().filter(m -> m.id.equals("zoom")).findFirst().orElseThrow();
			Module fps = ModuleManager.all().stream().filter(m -> m.id.equals("fps")).findFirst().orElseThrow();
			ctx.setScreen(() -> new ModMenuScreen(fps));
			ctx.waitTicks(15);
			ctx.takeScreenshot("4-options");

			// Right Shift again closes it
			ctx.setScreen(ModMenuScreen::new);
			ctx.waitTicks(5);
			ctx.getInput().pressKey(AuroraClient.menuKey);
			ctx.waitFor(mc -> mc.gui.screen() == null);

			// HUD editor
			ctx.setScreen(HudEditorScreen::new);
			ctx.waitTicks(5);
			ctx.takeScreenshot("5-editor");
			ctx.setScreen(() -> null);

			// Zoom
			if (!zoom.isEnabled()) throw new AssertionError("Zoom should be enabled by default");
			world.getServer().runCommand("execute as @a at @s run fill ~-1 ~ ~12 ~1 ~3 ~12 gold_block");
			world.getServer().runCommand("execute as @a at @s run setblock ~ ~1 ~11 diamond_block");
			ctx.waitTicks(10);
			ctx.takeScreenshot("6-before-zoom");
			ctx.getInput().holdKey(AuroraClient.zoomKey);
			ctx.waitTicks(20);
			float fov = ctx.computeOnClient(mc -> mc.gameRenderer.mainCamera().getFov());
			int optionFov = ctx.computeOnClient(mc -> mc.options.fov().get());
			if (fov > optionFov / 2f) throw new AssertionError("Zoom did not narrow the FOV: " + fov);
			ctx.takeScreenshot("7-zoom");
			ctx.getInput().releaseKey(AuroraClient.zoomKey);

			// Every module can be toggled off and on without throwing
			ctx.runOnClient(mc -> {
				for (Module m : ModuleManager.all()) {
					boolean was = m.isEnabled();
					m.toggle();
					m.toggle();
					if (m.isEnabled() != was) throw new AssertionError("Toggle broke " + m.id);
				}
			});
			ctx.waitTicks(5);
		}
	}
}
