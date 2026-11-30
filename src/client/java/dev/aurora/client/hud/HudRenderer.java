package dev.aurora.client.hud;

import dev.aurora.client.AuroraClient;
import dev.aurora.client.config.Config;
import dev.aurora.client.gui.HudEditorScreen;
import java.util.ArrayList;
import java.util.List;
import dev.aurora.client.module.HudModule;
import dev.aurora.client.module.ModuleManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class HudRenderer {
	private HudRenderer() {
	}

	private static final String[] LEFT_COLUMN = {"fps", "cps", "ping", "coordinates", "speed", "potions"};
	private static final String[] RIGHT_COLUMN = {"clock", "memory", "keystrokes", "armor"};
	private static final int MARGIN = 2;
	private static final int SPACING = 3;

	/** Set when there is no saved layout yet, so the first frame arranges everything to fit this screen. */
	private static boolean needsLayout;

	public static void requestAutoLayout() {
		needsLayout = true;
	}

	/** Stacks the elements in two tidy columns using their real sizes, so nothing overlaps at any GUI scale. */
	public static void autoLayout(Font font, int screenW, int screenH) {
		stack(font, screenW, screenH, false, LEFT_COLUMN);
		stack(font, screenW, screenH, true, RIGHT_COLUMN);
		ModuleManager.byId("togglesprint").ifPresent(m -> {
			if (m instanceof HudModule hud) {
				hud.x = 0f;
				hud.y = 1f;
			}
		});
	}

	private static void stack(Font font, int screenW, int screenH, boolean right, String... ids) {
		List<HudModule> ordered = new ArrayList<>();
		// enabled ones first so they get the top slots; disabled ones queue up below for later
		for (boolean enabledPass : new boolean[] {true, false}) {
			for (String id : ids) {
				ModuleManager.byId(id).filter(m -> m instanceof HudModule && m.isEnabled() == enabledPass)
					.ifPresent(m -> ordered.add((HudModule) m));
			}
		}
		int y = MARGIN;
		for (HudModule m : ordered) {
			float s = m.scale.floatValue();
			int w = Math.round(m.width(font, true) * s);
			int h = Math.round(m.height(font, true) * s);
			int x = right ? screenW - w - MARGIN : MARGIN;
			m.x = screenW - w <= 0 ? 0f : Math.max(0f, Math.min(1f, x / (float) (screenW - w)));
			m.y = screenH - h <= 0 ? 0f : Math.max(0f, Math.min(1f, y / (float) (screenH - h)));
			y += h + SPACING;
		}
	}

	public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.gui.hud.isHidden() || mc.gui.screen() instanceof HudEditorScreen) return;
		if (needsLayout) {
			needsLayout = false;
			autoLayout(mc.font, g.guiWidth(), g.guiHeight());
			Config.save();
		}
		for (HudModule module : ModuleManager.hud()) {
			if (!module.isEnabled()) continue;
			try {
				if (module.hasContent()) drawModule(g, mc.font, module, false);
			} catch (Exception e) {
				// One broken element must never take the whole HUD (or the game) down.
				AuroraClient.LOG.error("HUD module {} failed, disabling it", module.id, e);
				module.setEnabled(false);
			}
		}
	}

	/** @return {x, y, width, height} of the module on screen, after scaling. */
	public static int[] bounds(HudModule m, Font font, int screenW, int screenH, boolean preview) {
		float s = m.scale.floatValue();
		int w = Math.round(m.width(font, preview) * s);
		int h = Math.round(m.height(font, preview) * s);
		int x = Math.round(m.x * Math.max(0, screenW - w));
		int y = Math.round(m.y * Math.max(0, screenH - h));
		return new int[] {x, y, w, h};
	}

	public static void drawModule(GuiGraphicsExtractor g, Font font, HudModule m, boolean preview) {
		int[] b = bounds(m, font, g.guiWidth(), g.guiHeight(), preview);
		float s = m.scale.floatValue();
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(b[0], b[1]);
		pose.scale(s, s);
		m.draw(g, font, preview);
		pose.popMatrix();
	}
}
