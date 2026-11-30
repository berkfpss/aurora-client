package dev.aurora.client.module.impl;

import dev.aurora.client.module.HudModule;
import dev.aurora.client.setting.BoolSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ArmorStatusModule extends HudModule {
	private static final EquipmentSlot[] SLOTS = {
		EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
	};
	private static final int ROW = 17;

	private final BoolSetting showHand = add(new BoolSetting("hand", "Show Held Item", true));
	private final BoolSetting percent = add(new BoolSetting("percent", "Durability as %", false));

	public ArmorStatusModule() {
		super("armor", "Armor Status", "Shows your armor and its durability", true, 1f, 0.62f);
		removeSetting(background); // items float freely, like vanilla
	}

	private List<ItemStack> items(boolean preview) {
		List<ItemStack> out = new ArrayList<>(5);
		LocalPlayer p = Minecraft.getInstance().player;
		if (p != null) {
			for (EquipmentSlot slot : SLOTS) {
				if (slot == EquipmentSlot.MAINHAND && !showHand.on()) continue;
				ItemStack s = p.getItemBySlot(slot);
				if (!s.isEmpty()) out.add(s);
			}
		}
		if (out.isEmpty() && preview) {
			out.add(new ItemStack(Items.DIAMOND_HELMET));
			out.add(new ItemStack(Items.DIAMOND_CHESTPLATE));
			out.add(new ItemStack(Items.DIAMOND_LEGGINGS));
			out.add(new ItemStack(Items.DIAMOND_BOOTS));
			if (showHand.on()) out.add(new ItemStack(Items.DIAMOND_SWORD));
		}
		return out;
	}

	private String label(ItemStack s) {
		if (s.isDamageableItem()) {
			int left = s.getMaxDamage() - s.getDamageValue();
			return percent.on() ? (left * 100 / Math.max(1, s.getMaxDamage())) + "%" : String.valueOf(left);
		}
		return s.getCount() > 1 ? String.valueOf(s.getCount()) : "";
	}

	@Override
	public boolean hasContent() {
		return !items(false).isEmpty();
	}

	@Override
	public int width(Font font, boolean preview) {
		int w = 0;
		for (ItemStack s : items(preview)) w = Math.max(w, font.width(label(s)));
		return 18 + Math.max(w, 20);
	}

	@Override
	public int height(Font font, boolean preview) {
		return Math.max(ROW, items(preview).size() * ROW);
	}

	@Override
	public void draw(GuiGraphicsExtractor g, Font font, boolean preview) {
		int y = 0;
		for (ItemStack s : items(preview)) {
			g.item(s, 0, y);
			String label = label(s);
			int c = color.argb();
			if (s.isDamageableItem() && !color.isChroma()) {
				float f = (s.getMaxDamage() - s.getDamageValue()) / (float) Math.max(1, s.getMaxDamage());
				if (f < 0.25f) c = 0xFFFF5C6C;
				else if (f < 0.5f) c = 0xFFFDE047;
			}
			text(g, font, label, 18, y + 4, c);
			y += ROW;
		}
	}
}
