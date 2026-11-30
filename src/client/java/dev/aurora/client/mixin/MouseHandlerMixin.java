package dev.aurora.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.aurora.client.module.impl.ZoomModule;
import dev.aurora.client.util.CpsTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow @Final private Minecraft minecraft;

	@Inject(method = "onButton", at = @At("HEAD"))
	private void aurora$countClicks(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
		if (action != InputConstants.PRESS || minecraft.gui.screen() != null) return;
		if (info.button() == InputConstants.MOUSE_BUTTON_LEFT) CpsTracker.onLeftClick();
		else if (info.button() == InputConstants.MOUSE_BUTTON_RIGHT) CpsTracker.onRightClick();
	}

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void aurora$zoomScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
		if (ZoomModule.handleScroll(yOffset)) ci.cancel();
	}
}
