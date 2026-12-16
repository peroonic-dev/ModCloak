package dev.modcloak.mixin;

import dev.modcloak.Cloak;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
	@Shadow
	@Final
	private String name;

	@Shadow
	@Final
	private KeyMapping.Category category;

	@Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
	private void modcloak$blockDown(CallbackInfoReturnable<Boolean> cir) {
		if (Cloak.isKeyBlocked(this.name, String.valueOf(this.category))) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "consumeClick", at = @At("HEAD"), cancellable = true)
	private void modcloak$blockConsume(CallbackInfoReturnable<Boolean> cir) {
		if (Cloak.isKeyBlocked(this.name, String.valueOf(this.category))) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "setDown", at = @At("HEAD"), cancellable = true)
	private void modcloak$blockSetDown(boolean down, CallbackInfo ci) {
		if (down && Cloak.isKeyBlocked(this.name, String.valueOf(this.category))) {
			ci.cancel();
		}
	}
}
