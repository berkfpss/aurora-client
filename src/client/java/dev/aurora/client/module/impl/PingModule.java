package dev.aurora.client.module.impl;

import dev.aurora.client.module.TextHudModule;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class PingModule extends TextHudModule {
	public PingModule() {
		super("ping", "Ping", "Shows your latency to the server", true, 0.005f, 0.14f);
	}

	@Override
	protected List<String> lines(boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		int ping = 0;
		ClientPacketListener connection = mc.getConnection();
		if (connection != null && mc.player != null) {
			PlayerInfo info = connection.getPlayerInfo(mc.player.getUUID());
			if (info != null) ping = info.getLatency();
		}
		return List.of(ping + " ms");
	}
}
