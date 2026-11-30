package dev.aurora.client.module;

import dev.aurora.client.setting.BoolSetting;
import dev.aurora.client.setting.ColorSetting;
import dev.aurora.client.setting.NumberSetting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * A module that draws something on the HUD. Its position is stored as a fraction (0..1) of the
 * free space on screen, so elements stay anchored to the same edge when the window is resized.
 */
public abstract class HudModule extends Module {
	public static final int BOX_COLOR = 0x70000000;

	private final float defaultX;
	private final float defaultY;
	public float x;
	public float y;

	public final BoolSetting background = add(new BoolSetting("background", "Background", true));
	public final BoolSetting shadow = add(new BoolSetting("shadow", "Text Shadow", true));
	public final ColorSetting color = add(new ColorSetting("color", "Text Color", 0));
	public final NumberSetting scale = add(new NumberSetting("scale", "Scale", 1.0, 0.5, 2.0, 0.1, "x"));

	protected HudModule(String id, String name, String description, boolean enabledByDefault, float defaultX, float defaultY) {
		super(id, name, description, Category.HUD, enabledByDefault);
		this.defaultX = defaultX;
		this.defaultY = defaultY;
		this.x = defaultX;
		this.y = defaultY;
	}

	public void resetPosition() {
		x = defaultX;
		y = defaultY;
	}

	@Override
	public void resetToDefaults() {
		super.resetToDefaults();
		resetPosition();
	}

	/** Unscaled width in GUI pixels. */
	public abstract int width(Font font, boolean preview);

	/** Unscaled height in GUI pixels. */
	public abstract int height(Font font, boolean preview);

	/** Draws the element with its top-left corner at 0,0 (the caller applies position and scale). */
	public abstract void draw(GuiGraphicsExtractor g, Font font, boolean preview);

	/** Whether there is anything to show right now. The HUD editor always shows a preview. */
	public boolean hasContent() {
		return true;
	}

	protected void text(GuiGraphicsExtractor g, Font font, String s, int x, int y, int color) {
		g.text(font, s, x, y, color, shadow.on());
	}
}
