package dev.aurora.client.module;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A HUD element made of one or more lines of text, drawn Lunar-style in a translucent box. */
public abstract class TextHudModule extends HudModule {
	private static final int PAD_X = 5;
	private static final int PAD_Y = 4;
	private static final int MIN_BOX_WIDTH = 56;

	protected TextHudModule(String id, String name, String description, boolean enabledByDefault, float defaultX, float defaultY) {
		super(id, name, description, enabledByDefault, defaultX, defaultY);
	}

	protected abstract List<String> lines(boolean preview);

	private int textWidth(Font font, List<String> lines) {
		int w = 0;
		for (String line : lines) w = Math.max(w, font.width(line));
		return w;
	}

	@Override
	public int width(Font font, boolean preview) {
		int w = textWidth(font, lines(preview));
		return background.on() ? Math.max(MIN_BOX_WIDTH, w + PAD_X * 2) : w;
	}

	@Override
	public int height(Font font, boolean preview) {
		int n = Math.max(1, lines(preview).size());
		int h = n * (font.lineHeight + 1) - 1;
		return background.on() ? h + PAD_Y * 2 - 1 : h;
	}

	@Override
	public boolean hasContent() {
		return !lines(false).isEmpty();
	}

	@Override
	public void draw(GuiGraphicsExtractor g, Font font, boolean preview) {
		List<String> lines = lines(preview);
		int w = width(font, preview);
		boolean bg = background.on();
		if (bg) {
			g.fill(0, 0, w, height(font, preview), BOX_COLOR);
		}
		int y = bg ? PAD_Y : 0;
		for (int i = 0; i < lines.size(); i++) {
			String line = lines.get(i);
			int x = bg ? (w - font.width(line)) / 2 : 0;
			text(g, font, line, x, y, color.argb(i * 0.08f));
			y += font.lineHeight + 1;
		}
	}
}
