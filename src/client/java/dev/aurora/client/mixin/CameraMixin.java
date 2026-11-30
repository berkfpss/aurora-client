package dev.aurora.client.mixin;

import dev.aurora.client.module.impl.ZoomModule;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void aurora$applyZoom(float partialTick, CallbackInfoReturnable<Float> cir) {
		float divisor = ZoomModule.fovDivisor();
		if (divisor != 1f) {
			cir.setReturnValue(cir.getReturnValue() / divisor);
		}
	}
}
