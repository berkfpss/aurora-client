package dev.aurora.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.aurora.client.AuroraClient;
import dev.aurora.client.config.Config;
import dev.aurora.client.module.HudModule;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.ModuleManager;
import dev.aurora.client.setting.BoolSetting;
import dev.aurora.client.setting.ColorSetting;
import dev.aurora.client.setting.NumberSetting;
import dev.aurora.client.setting.Setting;
import dev.aurora.client.util.Render;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

/** The Right Shift mod menu: a searchable grid of module cards with per-module options. */
public class ModMenuScreen extends Screen {
	// Palette
	static final int PANEL = 0xF20E0F14;
	static final int SURFACE = 0xFF17181F;
	static final int SURFACE_HOVER = 0xFF20222C;
	static final int RAISED = 0xFF262833;
	static final int RAISED_HOVER = 0xFF30333F;
	static final int ACCENT = 0xFF6C7CFF;
	static final int ACCENT_2 = 0xFFB07CFF;
	static final int TEXT = 0xFFF2F3F7;
	static final int MUTED = 0xFF8B8FA3;
	static final int ON = 0xFF2FBF71;
	static final int OFF = 0xFFE5484D;

	private static final int CARD_H = 64;
	private static final int GAP = 8;
	private static final int ROW_H = 22;

	private record Hit(int x, int y, int w, int h, int[] clip, Runnable left, Runnable right) {
		boolean contains(double mx, double my) {
			if (!Render.inside(mx, my, x, y, w, h)) return false;
			return clip == null || Render.inside(mx, my, clip[0], clip[1], clip[2], clip[3]);
		}
	}

	private final List<Hit> hits = new ArrayList<>();
	private final Map<Object, Float> anims = new IdentityHashMap<>();
	private final Map<Object, Float> hovers = new IdentityHashMap<>();
	private final long openedAt = Util.getMillis();
	private long lastFrame = Util.getMillis();
	private float dt;

	private String search = "";
	private Module.Category tab;
	private Module settingsFor;
	private float scroll;
	private float scrollTarget;
	private float maxScroll;

	private int px, py, pw, ph;

	public ModMenuScreen() {
		this(null);
	}

	public ModMenuScreen(Module openSettingsFor) {
		super(Component.literal("Aurora Client"));
		this.settingsFor = openSettingsFor;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 16, 460);
		ph = Math.min(height - 16, 300);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		extractBlurredBackground(g);
		float t = Render.easeOutCubic((Util.getMillis() - openedAt) / 250f);
		g.fill(0, 0, width, height, Render.withAlpha(0x99000000, t));
	}

	// ------------------------------------------------------------------ rendering

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		long now = Util.getMillis();
		dt = Math.min(0.1f, (now - lastFrame) / 1000f);
		lastFrame = now;
		hits.clear();

		float open = Render.easeOutCubic((now - openedAt) / 220f);
		var pose = g.pose();
		pose.pushMatrix();
		float s = 0.94f + 0.06f * open;
		pose.translate(width / 2f, height / 2f);
		pose.scale(s, s);
		pose.translate(-width / 2f, -height / 2f);

		Render.rounded(g, px, py, pw, ph, 6, PANEL);
		Render.roundedOutline(g, px, py, pw, ph, 6, 0x30FFFFFF);

		drawHeader(g, mouseX, mouseY);
		int gx = px + 14, gy = py + 62, gw = pw - 28, gh = ph - 62 - 38;
		scroll += (scrollTarget - scroll) * Math.min(1f, dt * 14f);
		if (settingsFor == null) drawGrid(g, mouseX, mouseY, gx, gy, gw, gh);
		else drawSettings(g, mouseX, mouseY, gx, gy, gw, gh);
		drawFooter(g, mouseX, mouseY);

		pose.popMatrix();
		super.extractRenderState(g, mouseX, mouseY, partialTick);
	}

	private void drawHeader(GuiGraphicsExtractor g, int mx, int my) {
		// Logo: per-letter gradient
		String logo = "AURORA";
		float lx = px + 14, scale = 1.6f;
		for (int i = 0; i < logo.length(); i++) {
			String ch = String.valueOf(logo.charAt(i));
			int c = Render.lerpColor(ACCENT, ACCENT_2, i / (float) (logo.length() - 1));
			Render.scaledText(g, font, ch, lx, py + 10, scale, c, true);
			lx += (font.width(ch) + 1) * scale;
		}
		Render.scaledText(g, font, "CLIENT", lx + 4, py + 15, 0.75f, MUTED, false);

		// Search box (always focused while on the grid)
		int sw = Math.min(140, pw / 3), sh = 16;
		int sx = px + pw - 14 - sw, sy = py + 9;
		boolean active = settingsFor == null;
		Render.rounded(g, sx, sy, sw, sh, 4, SURFACE);
		Render.roundedOutline(g, sx, sy, sw, sh, 4, active && !search.isEmpty() ? ACCENT : 0x22FFFFFF);
		g.text(font, "⌕", sx + 5, sy + 4, MUTED, false);
		String shown = search.isEmpty() ? "Search mods..." : search;
		boolean caret = active && (Util.getMillis() / 500) % 2 == 0;
		g.text(font, shown, sx + 7, sy + 4, search.isEmpty() ? 0xFF5E6274 : TEXT, false);
		if (caret) {
			int cx = sx + 7 + (search.isEmpty() ? 0 : font.width(search) + 1);
			g.fill(cx, sy + 3, cx + 1, sy + 13, TEXT);
		}

		Render.horizontalGradient(g, px + 14, py + 32, pw - 28, 1, Render.withAlpha(ACCENT, 0.9f), Render.withAlpha(ACCENT_2, 0.05f));

		// Category tabs
		int tx = px + 14, ty = py + 40;
		tx = tab(g, mx, my, tx, ty, "ALL", null);
		for (Module.Category c : Module.Category.values()) {
			tx = tab(g, mx, my, tx, ty, c.label.toUpperCase(Locale.ROOT), c);
		}
		long enabled = ModuleManager.all().stream().filter(Module::isEnabled).count();
		String count = enabled + " / " + ModuleManager.all().size() + " enabled";
		Render.scaledText(g, font, count, px + pw - 14 - font.width(count) * 0.75f, ty + 4, 0.75f, MUTED, false);
	}

	private int tab(GuiGraphicsExtractor g, int mx, int my, int x, int y, String label, Module.Category category) {
		int w = font.width(label) + 16, h = 14;
		boolean selected = settingsFor == null && tab == category;
		float hover = hover("tab:" + label, Render.inside(mx, my, x, y, w, h));
		int bg = selected ? ACCENT : Render.lerpColor(SURFACE, SURFACE_HOVER, hover);
		Render.rounded(g, x, y, w, h, 4, bg);
		g.text(font, label, x + 8, y + 3, selected ? TEXT : Render.lerpColor(MUTED, TEXT, hover), false);
		hits.add(new Hit(x, y, w, h, null, () -> {
			settingsFor = null;
			tab = category;
			scrollTarget = 0;
		}, null));
		return x + w + 4;
	}

	private List<Module> visibleModules() {
		String q = search.toLowerCase(Locale.ROOT).trim();
		List<Module> out = new ArrayList<>();
		for (Module m : ModuleManager.all()) {
			if (tab != null && m.category != tab) continue;
			if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q)) continue;
			out.add(m);
		}
		return out;
	}

	private void drawGrid(GuiGraphicsExtractor g, int mx, int my, int gx, int gy, int gw, int gh) {
		List<Module> modules = visibleModules();
		int cols = gw >= 330 ? 3 : 2;
		int cardW = (gw - GAP * (cols - 1)) / cols;
		int rows = (modules.size() + cols - 1) / cols;
		int contentH = Math.max(0, rows * (CARD_H + GAP) - GAP);
		clampScroll(contentH, gh);

		if (modules.isEmpty()) {
			g.centeredText(font, "No mods match \"" + search + "\"", gx + gw / 2, gy + gh / 2 - 4, MUTED);
			return;
		}

		int[] clip = {gx, gy, gw, gh};
		boolean mouseInGrid = Render.inside(mx, my, gx, gy, gw, gh);
		g.enableScissor(gx, gy, gx + gw, gy + gh);
		for (int i = 0; i < modules.size(); i++) {
			Module m = modules.get(i);
			int cx = gx + (i % cols) * (cardW + GAP);
			int cy = gy + (i / cols) * (CARD_H + GAP) - Math.round(scroll);
			if (cy + CARD_H < gy || cy > gy + gh) continue;
			drawCard(g, m, cx, cy, cardW, mouseInGrid ? mx : -1, mouseInGrid ? my : -1, clip);
		}
		g.disableScissor();
		drawScrollbar(g, gx + gw + 4, gy, gh, contentH);
	}

	private void drawCard(GuiGraphicsExtractor g, Module m, int x, int y, int w, int mx, int my, int[] clip) {
		float hover = hover(m, Render.inside(mx, my, x, y, w, CARD_H));
		float on = anim(m, m.isEnabled());

		Render.rounded(g, x, y, w, CARD_H, 5, Render.lerpColor(SURFACE, SURFACE_HOVER, hover));
		Render.roundedOutline(g, x, y, w, CARD_H, 5, Render.lerpColor(0x14FFFFFF, Render.withAlpha(ACCENT, 0.55f), on * 0.6f + hover * 0.4f));

		// Icon badge with the module's initial
		int bx = x + w / 2 - 9, by = y + 7;
		Render.rounded(g, bx, by, 18, 18, 4, Render.lerpColor(RAISED, ACCENT, on));
		String initial = m.name.substring(0, 1);
		g.text(font, initial, bx + 9 - font.width(initial) / 2 + 1, by + 5, TEXT, true);

		g.centeredText(font, m.name, x + w / 2, y + 29, TEXT);
		String desc = trim(m.description, (w - 10) / 0.65f);
		Render.centeredScaledText(g, font, desc, x + w / 2f, y + 40, 0.65f, MUTED, false);

		// Bottom bar: OPTIONS | ENABLED
		int barY = y + CARD_H - 15, barH = 11, inset = 5;
		int barW = w - inset * 2;
		int optW = Math.round(barW * 0.42f);
		int togW = barW - optW - 3;
		int ox = x + inset, tx = ox + optW + 3;

		float optHover = hover("opt", m, Render.inside(mx, my, ox, barY, optW, barH));
		Render.rounded(g, ox, barY, optW, barH, 3, Render.lerpColor(RAISED, RAISED_HOVER, optHover));
		Render.centeredScaledText(g, font, "OPTIONS", ox + optW / 2f, barY + 3, 0.65f, Render.lerpColor(MUTED, TEXT, optHover), false);

		int toggleColor = Render.lerpColor(OFF, ON, on);
		float togHover = hover("tog", m, Render.inside(mx, my, tx, barY, togW, barH));
		toggleColor = Render.lerpColor(toggleColor, 0xFFFFFFFF, togHover * 0.12f);
		Render.rounded(g, tx, barY, togW, barH, 3, toggleColor);
		Render.centeredScaledText(g, font, m.isEnabled() ? "ENABLED" : "DISABLED", tx + togW / 2f, barY + 3, 0.65f, TEXT, false);

		// Later hits win, so the specific buttons are added after the card body.
		hits.add(new Hit(x, y, w, CARD_H, clip, m::toggle, () -> openSettings(m)));
		hits.add(new Hit(ox, barY, optW, barH, clip, () -> openSettings(m), () -> openSettings(m)));
		hits.add(new Hit(tx, barY, togW, barH, clip, m::toggle, m::toggle));
	}

	private void openSettings(Module m) {
		settingsFor = m;
		scroll = scrollTarget = 0;
	}

	private void drawSettings(GuiGraphicsExtractor g, int mx, int my, int gx, int gy, int gw, int gh) {
		Module m = settingsFor;
		// Top bar: back, title, reset
		int bw = font.width("< BACK") + 14;
		float backHover = hover("back", Render.inside(mx, my, gx, gy, bw, 16));
		Render.rounded(g, gx, gy, bw, 16, 4, Render.lerpColor(SURFACE, SURFACE_HOVER, backHover));
		g.text(font, "< BACK", gx + 7, gy + 4, Render.lerpColor(MUTED, TEXT, backHover), false);
		hits.add(new Hit(gx, gy, bw, 16, null, () -> {
			settingsFor = null;
			scroll = scrollTarget = 0;
		}, null));

		g.centeredText(font, m.name, gx + gw / 2, gy + 4, TEXT);

		int rw = font.width("RESET") + 14, rx = gx + gw - rw;
		float resetHover = hover("reset", Render.inside(mx, my, rx, gy, rw, 16));
		Render.rounded(g, rx, gy, rw, 16, 4, Render.lerpColor(SURFACE, Render.withAlpha(OFF, 0.6f), resetHover));
		g.text(font, "RESET", rx + 7, gy + 4, Render.lerpColor(MUTED, TEXT, resetHover), false);
		hits.add(new Hit(rx, gy, rw, 16, null, m::resetToDefaults, null));

		int listY = gy + 24, listH = gh - 24;
		List<Setting<?>> settings = new ArrayList<>(m.settings());
		int rows = settings.size() + 1; // +1 for the enabled row
		int contentH = rows * (ROW_H + 4) - 4;
		clampScroll(contentH, listH);
		int[] clip = {gx, listY, gw, listH};
		boolean mouseIn = Render.inside(mx, my, gx, listY, gw, listH);
		int hmx = mouseIn ? mx : -1, hmy = mouseIn ? my : -1;

		g.enableScissor(gx, listY, gx + gw, listY + listH);
		int y = listY - Math.round(scroll);
		y = enabledRow(g, m, gx, y, gw, hmx, hmy, clip);
		for (Setting<?> s : settings) {
			y = settingRow(g, s, gx, y, gw, hmx, hmy, clip);
		}
		g.disableScissor();
		drawScrollbar(g, gx + gw + 4, listY, listH, contentH);
	}

	private int enabledRow(GuiGraphicsExtractor g, Module m, int x, int y, int w, int mx, int my, int[] clip) {
		Render.rounded(g, x, y, w, ROW_H, 4, SURFACE);
		g.text(font, "Enabled", x + 10, y + 7, TEXT, false);
		int sx = x + w - 10 - 24;
		drawSwitch(g, sx, y + 5, anim(m, m.isEnabled()));
		hits.add(new Hit(x, y, w, ROW_H, clip, m::toggle, m::toggle));
		return y + ROW_H + 4;
	}

	private int settingRow(GuiGraphicsExtractor g, Setting<?> s, int x, int y, int w, int mx, int my, int[] clip) {
		float hover = hover(s, Render.inside(mx, my, x, y, w, ROW_H));
		Render.rounded(g, x, y, w, ROW_H, 4, Render.lerpColor(SURFACE, SURFACE_HOVER, hover));
		g.text(font, s.name, x + 10, y + 7, TEXT, false);
		int right = x + w - 10;

		if (s instanceof BoolSetting b) {
			drawSwitch(g, right - 24, y + 5, anim(b, b.on()));
			hits.add(new Hit(x, y, w, ROW_H, clip, b::toggle, b::toggle));
		} else if (s instanceof NumberSetting n) {
			int box = 13, valueW = 36;
			int plusX = right - box, valueX = plusX - valueW, minusX = valueX - box;
			stepButton(g, "-", minusX, y + 4, box, mx, my);
			g.centeredText(font, n.display(), valueX + valueW / 2, y + 7, TEXT);
			stepButton(g, "+", plusX, y + 4, box, mx, my);
			hits.add(new Hit(minusX, y + 4, box, box, clip, () -> n.increment(-1), null));
			hits.add(new Hit(plusX, y + 4, box, box, clip, () -> n.increment(1), null));
		} else if (s instanceof ColorSetting c) {
			int sw = 30, sh = 11, sx = right - sw;
			Render.rounded(g, sx, y + 6, sw, sh, 3, c.argb());
			Render.roundedOutline(g, sx, y + 6, sw, sh, 3, 0x40FFFFFF);
			String name = c.colorName();
			Render.scaledText(g, font, name, sx - 6 - font.width(name) * 0.75f, y + 8, 0.75f, MUTED, false);
			hits.add(new Hit(x, y, w, ROW_H, clip, () -> c.cycle(1), () -> c.cycle(-1)));
		}
		return y + ROW_H + 4;
	}

	private void stepButton(GuiGraphicsExtractor g, String label, int x, int y, int size, int mx, int my) {
		float h = hover("step" + label, Render.inside(mx, my, x, y, size, size));
		Render.rounded(g, x, y, size, size, 3, Render.lerpColor(RAISED, ACCENT, h));
		g.text(font, label, x + (size - font.width(label)) / 2 + 1, y + 3, TEXT, false);
	}

	private void drawSwitch(GuiGraphicsExtractor g, int x, int y, float t) {
		int w = 24, h = 12;
		Render.rounded(g, x, y, w, h, 6, Render.lerpColor(0xFF3A3D4A, ON, t));
		int knob = 8;
		int kx = x + 2 + Math.round((w - knob - 4) * t);
		Render.rounded(g, kx, y + 2, knob, knob, 4, 0xFFFFFFFF);
	}

	private void drawScrollbar(GuiGraphicsExtractor g, int x, int y, int h, int contentH) {
		if (contentH <= h) return;
		int thumbH = Math.max(16, h * h / contentH);
		int thumbY = y + Math.round((h - thumbH) * (scroll / Math.max(1f, maxScroll)));
		g.fill(x, y, x + 2, y + h, 0x20FFFFFF);
		g.fill(x, thumbY, x + 2, thumbY + thumbH, Render.withAlpha(ACCENT, 0.9f));
	}

	private void drawFooter(GuiGraphicsExtractor g, int mx, int my) {
		int fy = py + ph - 28;
		g.fill(px + 14, fy - 6, px + pw - 14, fy - 5, 0x14FFFFFF);

		String label = "EDIT HUD LAYOUT";
		int bw = font.width(label) + 24, bh = 18;
		int bx = px + (pw - bw) / 2;
		float hover = hover("edit", Render.inside(mx, my, bx, fy, bw, bh));
		Render.rounded(g, bx, fy, bw, bh, 5, Render.lerpColor(ACCENT, ACCENT_2, hover));
		g.centeredText(font, label, bx + bw / 2, fy + 5, TEXT);
		hits.add(new Hit(bx, fy, bw, bh, null, () -> minecraft.gui.setScreen(new HudEditorScreen()), null));

		Render.scaledText(g, font, "v" + AuroraClient.VERSION, px + 14, fy + 7, 0.7f, 0xFF4E5263, false);
		String hint = "RSHIFT to close";
		Render.scaledText(g, font, hint, px + pw - 14 - font.width(hint) * 0.7f, fy + 7, 0.7f, 0xFF4E5263, false);
	}

	// ------------------------------------------------------------------ helpers

	private void clampScroll(int contentH, int viewH) {
		maxScroll = Math.max(0, contentH - viewH);
		scrollTarget = Math.max(0, Math.min(maxScroll, scrollTarget));
		scroll = Math.max(0, Math.min(maxScroll, scroll));
	}

	private float anim(Object key, boolean on) {
		float target = on ? 1f : 0f;
		float v = anims.getOrDefault(key, target);
		v += (target - v) * Math.min(1f, dt * 16f);
		anims.put(key, v);
		return v;
	}

	private final Map<String, Object> hoverKeys = new HashMap<>();

	private float hover(String prefix, Object owner, boolean hovered) {
		return hover(hoverKeys.computeIfAbsent(prefix + "@" + System.identityHashCode(owner), k -> new Object()), hovered);
	}

	private float hover(String key, boolean hovered) {
		return hover(hoverKeys.computeIfAbsent(key, k -> new Object()), hovered);
	}

	private float hover(Object key, boolean hovered) {
		float target = hovered ? 1f : 0f;
		float v = hovers.getOrDefault(key, 0f);
		v += (target - v) * Math.min(1f, dt * 20f);
		hovers.put(key, v);
		return v;
	}

	private String trim(String s, float maxWidth) {
		if (font.width(s) <= maxWidth) return s;
		String dots = "...";
		while (!s.isEmpty() && font.width(s + dots) > maxWidth) s = s.substring(0, s.length() - 1);
		return s.trim() + dots;
	}

	// ------------------------------------------------------------------ input

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int button = event.button();
		if (button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT) {
			return super.mouseClicked(event, doubleClick);
		}
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit hit = hits.get(i);
			if (!hit.contains(event.x(), event.y())) continue;
			Runnable action = button == InputConstants.MOUSE_BUTTON_LEFT ? hit.left() : hit.right();
			if (action != null) {
				action.run();
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		scrollTarget = Math.max(0, Math.min(maxScroll, scrollTarget - (float) scrollY * 28f));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (AuroraClient.menuKey != null && AuroraClient.menuKey.matches(event)) {
			onClose();
			return true;
		}
		if (event.key() == InputConstants.KEY_ESCAPE && settingsFor != null) {
			settingsFor = null;
			scroll = scrollTarget = 0;
			return true;
		}
		if (event.key() == InputConstants.KEY_BACKSPACE && settingsFor == null) {
			if (!search.isEmpty()) {
				search = search.substring(0, search.length() - 1);
				scrollTarget = 0;
			}
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (settingsFor == null && event.isAllowedChatCharacter() && search.length() < 24) {
			search += event.codepointAsString();
			scrollTarget = 0;
			return true;
		}
		return super.charTyped(event);
	}

	@Override
	public void removed() {
		Config.save();
		super.removed();
	}

	/** Lets the HUD editor reopen the menu straight on a module's options. */
	static void openFor(HudModule module) {
		net.minecraft.client.Minecraft.getInstance().gui.setScreen(new ModMenuScreen(module));
	}
}
