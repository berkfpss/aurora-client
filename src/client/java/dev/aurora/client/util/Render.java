package dev.aurora.client.util;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Render {
	private Render() {
	}

	/** Filled rectangle with anti-alias-free rounded corners. */
	public static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
		if (w <= 0 || h <= 0) return;
		r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
		if (r == 0) {
			g.fill(x, y, x + w, y + h, color);
			return;
		}
		g.fill(x, y + r, x + w, y + h - r, color);
		for (int i = 0; i < r; i++) {
			double dy = r - i - 0.5;
			int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
			g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
			g.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
		}
	}

	/** 1px outline following the same rounded shape. */
	public static void roundedOutline(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
		r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
		g.fill(x + r, y, x + w - r, y + 1, color);
		g.fill(x + r, y + h - 1, x + w - r, y + h, color);
		g.fill(x, y + r, x + 1, y + h - r, color);
		g.fill(x + w - 1, y + r, x + w, y + h - r, color);
		int prev = r;
		for (int i = 0; i < r; i++) {
			double dy = r - i - 0.5;
			int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
			// span from this row's edge to where the previous row started, so the curve has no gaps
			int from = inset, to = Math.max(inset + 1, i == 0 ? r : prev);
			g.fill(x + from, y + i, x + to, y + i + 1, color);
			g.fill(x + w - to, y + i, x + w - from, y + i + 1, color);
			g.fill(x + from, y + h - 1 - i, x + to, y + h - i, color);
			g.fill(x + w - to, y + h - 1 - i, x + w - from, y + h - i, color);
			prev = inset;
		}
	}

	/** Left-to-right gradient built from thin vertical strips. */
	public static void horizontalGradient(GuiGraphicsExtractor g, int x, int y, int w, int h, int from, int to) {
		int step = 2;
		for (int i = 0; i < w; i += step) {
			float t = w <= 1 ? 0 : i / (float) (w - 1);
			g.fill(x + i, y, Math.min(x + w, x + i + step), y + h, lerpColor(from, to, t));
		}
	}

	public static void scaledText(GuiGraphicsExtractor g, Font font, String s, float x, float y, float scale, int color, boolean shadow) {
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.scale(scale, scale);
		g.text(font, s, 0, 0, color, shadow);
		pose.popMatrix();
	}

	public static void centeredScaledText(GuiGraphicsExtractor g, Font font, String s, float cx, float y, float scale, int color, boolean shadow) {
		scaledText(g, font, s, cx - font.width(s) * scale / 2f, y, scale, color, shadow);
	}

	public static int lerpColor(int a, int b, float t) {
		t = Math.max(0f, Math.min(1f, t));
		int aa = a >>> 24, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
		int ba = b >>> 24, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
		return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
			| ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
	}

	public static int withAlpha(int color, float alpha) {
		int a = (int) ((color >>> 24) * Math.max(0f, Math.min(1f, alpha)));
		return (a << 24) | (color & 0xFFFFFF);
	}

	public static float easeOutCubic(float t) {
		t = Math.max(0f, Math.min(1f, t));
		float f = 1f - t;
		return 1f - f * f * f;
	}

	public static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}
}
