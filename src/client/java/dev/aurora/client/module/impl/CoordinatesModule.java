package dev.aurora.client.module.impl;

import dev.aurora.client.module.TextHudModule;
import dev.aurora.client.setting.BoolSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;

public final class CoordinatesModule extends TextHudModule {
	private final BoolSetting showDirection = add(new BoolSetting("direction", "Show Direction", true));

	public CoordinatesModule() {
		super("coordinates", "Coordinates", "Shows your XYZ position and facing", true, 0.005f, 0.205f);
	}

	@Override
	protected List<String> lines(boolean preview) {
		LocalPlayer p = Minecraft.getInstance().player;
		List<String> out = new ArrayList<>(4);
		if (p == null) {
			out.add("X: 0");
			out.add("Y: 64");
			out.add("Z: 0");
			if (showDirection.on()) out.add("North (-Z)");
			return out;
		}
		out.add("X: " + p.getBlockX());
		out.add("Y: " + p.getBlockY());
		out.add("Z: " + p.getBlockZ());
		if (showDirection.on()) out.add(facing(p.getDirection()));
		return out;
	}

	private static String facing(Direction d) {
		return switch (d) {
			case NORTH -> "North (-Z)";
			case SOUTH -> "South (+Z)";
			case WEST -> "West (-X)";
			case EAST -> "East (+X)";
			default -> d.getName();
		};
	}
}
