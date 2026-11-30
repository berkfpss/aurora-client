package dev.aurora.client.module.impl;

import dev.aurora.client.module.HudModule;
import dev.aurora.client.setting.BoolSetting;
import dev.aurora.client.util.CpsTracker;
import dev.aurora.client.util.Render;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;

public final class KeystrokesModule extends HudModule {
	private static final int KEY = 22;
	private static final int GAP = 2;
	private static final int WIDTH = KEY * 3 + GAP * 2;
	private static final int MOUSE_H = 20;
	private static final int SPACE_H = 12;
	private static final int IDLE_BG = 0x70000000;
	private static final int PRESSED_BG = 0xD0FFFFFF;

	private final BoolSetting showMouse = add(new BoolSetting("mouse", "Show Mouse Buttons", true));
	private final BoolSetting showSpace = add(new BoolSetting("space", "Show Space Bar", true));

	/** Press animation progress per key: W, A, S, D, LMB, RMB, SPACE. */
	private final float[] anim = new float[7];
	private long lastFrame = Util.getMillis();

	public KeystrokesModule() {
		super("keystrokes", "Keystrokes", "Shows WASD, mouse and space presses", true, 1f, 0.32f);
	}

	@Override
	public int width(Font font, boolean preview) {
		return WIDTH;
	}

	@Override
	public int height(Font font, boolean preview) {
		int h = KEY * 2 + GAP;
		if (showMouse.on()) h += GAP + MOUSE_H;
		if (showSpace.on()) h += GAP + SPACE_H;
		return h;
	}

	@Override
	public void draw(GuiGraphicsExtractor g, Font font, boolean preview) {
		Options o = Minecraft.getInstance().options;
		long now = Util.getMillis();
		float dt = Math.min(0.1f, (now - lastFrame) / 1000f);
		lastFrame = now;

		boolean[] down = {
			o.keyUp.isDown(), o.keyLeft.isDown(), o.keyDown.isDown(), o.keyRight.isDown(),
			o.keyAttack.isDown(), o.keyUse.isDown(), o.keyJump.isDown()
		};
		for (int i = 0; i < anim.length; i++) {
			float target = down[i] ? 1f : 0f;
			anim[i] += (target - anim[i]) * Math.min(1f, dt * 18f);
		}

		key(g, font, label(o.keyUp), KEY + GAP, 0, KEY, KEY, anim[0]);
		int row2 = KEY + GAP;
		key(g, font, label(o.keyLeft), 0, row2, KEY, KEY, anim[1]);
		key(g, font, label(o.keyDown), KEY + GAP, row2, KEY, KEY, anim[2]);
		key(g, font, label(o.keyRight), (KEY + GAP) * 2, row2, KEY, KEY, anim[3]);

		int y = row2 + KEY + GAP;
		if (showMouse.on()) {
			int half = (WIDTH - GAP) / 2;
			mouse(g, font, "LMB", CpsTracker.left(), 0, y, half, anim[4]);
			mouse(g, font, "RMB", CpsTracker.right(), half + GAP, y, WIDTH - half - GAP, anim[5]);
			y += MOUSE_H + GAP;
		}
		if (showSpace.on()) {
			float t = anim[6];
			g.fill(0, y, WIDTH, y + SPACE_H, Render.lerpColor(idleBg(), PRESSED_BG, t));
			int bar = Render.lerpColor(color.argb(), 0xFF111111, t);
			g.fill(WIDTH / 2 - 12, y + SPACE_H / 2, WIDTH / 2 + 12, y + SPACE_H / 2 + 1, bar);
		}
	}

	private void key(GuiGraphicsExtractor g, Font font, String label, int x, int y, int w, int h, float t) {
		g.fill(x, y, x + w, y + h, Render.lerpColor(idleBg(), PRESSED_BG, t));
		int c = Render.lerpColor(color.argb(), 0xFF111111, t);
		g.text(font, label, x + (w - font.width(label)) / 2 + 1, y + (h - font.lineHeight) / 2 + 1, c, shadow.on() && t < 0.5f);
	}

	private void mouse(GuiGraphicsExtractor g, Font font, String label, int cps, int x, int y, int w, float t) {
		g.fill(x, y, x + w, y + MOUSE_H, Render.lerpColor(idleBg(), PRESSED_BG, t));
		int c = Render.lerpColor(color.argb(), 0xFF111111, t);
		boolean sh = shadow.on() && t < 0.5f;
		g.text(font, label, x + (w - font.width(label)) / 2 + 1, y + 3, c, sh);
		String cpsText = cps + " CPS";
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x + w / 2f, y + 13f);
		pose.scale(0.6f, 0.6f);
		g.text(font, cpsText, -font.width(cpsText) / 2, 0, c, false);
		pose.popMatrix();
	}

	/** With Background off, idle keys are invisible (only their labels show) and still flash white when pressed. */
	private int idleBg() {
		return background.on() ? IDLE_BG : 0x00FFFFFF;
	}

	private static String label(KeyMapping mapping) {
		String s = mapping.getTranslatedKeyMessage().getString();
		if (s.length() > 3) s = s.substring(0, 1);
		return s.toUpperCase(java.util.Locale.ROOT);
	}
}
