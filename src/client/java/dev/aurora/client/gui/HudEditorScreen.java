package dev.aurora.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.aurora.client.config.Config;
import dev.aurora.client.hud.HudRenderer;
import dev.aurora.client.module.HudModule;
import dev.aurora.client.module.ModuleManager;
import dev.aurora.client.util.Render;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag HUD elements around, scroll to resize, right-click for options. Snaps to edges and centre lines. */
public class HudEditorScreen extends Screen {
	private static final int SNAP = 5;

	private HudModule dragging;
	private double grabX, grabY;
	private boolean snapCenterX, snapCenterY;

	public HudEditorScreen() {
		super(Component.literal("Edit HUD Layout"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		g.fill(0, 0, width, height, 0x55000000);
	}

	private List<HudModule> enabled() {
		return ModuleManager.hud().stream().filter(HudModule::isEnabled).toList();
	}

	private HudModule moduleAt(double mx, double my) {
		List<HudModule> list = enabled();
		for (int i = list.size() - 1; i >= 0; i--) {
			HudModule m = list.get(i);
			int[] b = HudRenderer.bounds(m, font, width, height, true);
			if (Render.inside(mx, my, b[0] - 2, b[1] - 2, b[2] + 4, b[3] + 4)) return m;
		}
		return null;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		if (dragging != null) {
			if (snapCenterX) g.fill(width / 2, 0, width / 2 + 1, height, 0x806C7CFF);
			if (snapCenterY) g.fill(0, height / 2, width, height / 2 + 1, 0x806C7CFF);
		}

		HudModule hovered = dragging != null ? dragging : moduleAt(mouseX, mouseY);
		for (HudModule m : enabled()) {
			int[] b = HudRenderer.bounds(m, font, width, height, true);
			boolean active = m == hovered;
			g.fill(b[0] - 2, b[1] - 2, b[0] + b[2] + 2, b[1] + b[3] + 2, active ? 0x306C7CFF : 0x18FFFFFF);
			HudRenderer.drawModule(g, font, m, true);
			Render.roundedOutline(g, b[0] - 2, b[1] - 2, b[2] + 4, b[3] + 4, 1, active ? ModMenuScreen.ACCENT : 0x50FFFFFF);
			if (active) {
				String tag = m.name + "  " + m.scale.display();
				int ty = b[1] - 13 < 2 ? b[1] + b[3] + 4 : b[1] - 13;
				int tx = Math.max(2, Math.min(width - font.width(tag) - 8, b[0] - 2));
				Render.rounded(g, tx, ty, font.width(tag) + 6, 11, 2, 0xE00E0F14);
				g.text(font, tag, tx + 3, ty + 2, 0xFFFFFFFF, false);
			}
		}

		String hint = "Drag: move  •  Scroll: resize  •  Right-click: options  •  R: reset  •  ESC: save";
		float hs = Math.min(1f, (width - 24) / (float) font.width(hint));
		int hw = Math.round(font.width(hint) * hs) + 16, hh = Math.round(font.lineHeight * hs) + 7;
		int hx = (width - hw) / 2, hy = height - hh - 6;
		Render.rounded(g, hx, hy, hw, hh, 4, 0xD00E0F14);
		Render.centeredScaledText(g, font, hint, width / 2f, hy + 4, hs, 0xFFB8BCCB, false);
		super.extractRenderState(g, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		HudModule m = moduleAt(event.x(), event.y());
		if (m != null && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			int[] b = HudRenderer.bounds(m, font, width, height, true);
			dragging = m;
			grabX = event.x() - b[0];
			grabY = event.y() - b[1];
			return true;
		}
		if (m != null && event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
			ModMenuScreen.openFor(m);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging == null) return super.mouseDragged(event, dx, dy);
		int[] b = HudRenderer.bounds(dragging, font, width, height, true);
		int w = b[2], h = b[3];
		double nx = event.x() - grabX, ny = event.y() - grabY;

		snapCenterX = Math.abs(nx + w / 2.0 - width / 2.0) < SNAP;
		snapCenterY = Math.abs(ny + h / 2.0 - height / 2.0) < SNAP;
		if (snapCenterX) nx = width / 2.0 - w / 2.0;
		if (snapCenterY) ny = height / 2.0 - h / 2.0;
		if (nx < SNAP) nx = 0;
		if (ny < SNAP) ny = 0;
		if (nx + w > width - SNAP) nx = width - w;
		if (ny + h > height - SNAP) ny = height - h;

		dragging.x = width - w <= 0 ? 0f : (float) Math.max(0, Math.min(1, nx / (width - w)));
		dragging.y = height - h <= 0 ? 0f : (float) Math.max(0, Math.min(1, ny / (height - h)));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		snapCenterX = snapCenterY = false;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		HudModule m = moduleAt(mouseX, mouseY);
		if (m != null && scrollY != 0) {
			m.scale.increment(scrollY > 0 ? 1 : -1);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == InputConstants.KEY_R) {
			for (HudModule m : ModuleManager.hud()) m.scale.reset();
			HudRenderer.autoLayout(font, width, height);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(new ModMenuScreen());
	}

	@Override
	public void removed() {
		Config.save();
		super.removed();
	}
}
