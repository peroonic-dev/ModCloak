package dev.modcloak.mixin;

import dev.modcloak.Cloak;
import dev.modcloak.Probe;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {
	@Inject(method = "getOrDefault", at = @At("HEAD"), cancellable = true)
	private void modcloak$probe(String key, String fallback, CallbackInfoReturnable<String> cir) {
		if (Cloak.active() && Probe.probing() && !Probe.isVanilla(key)) {
			cir.setReturnValue(fallback);
		}
	}

	@Inject(method = "has", at = @At("HEAD"), cancellable = true)
	private void modcloak$probeHas(String key, CallbackInfoReturnable<Boolean> cir) {
		if (Cloak.active() && Probe.probing() && !Probe.isVanilla(key)) {
			cir.setReturnValue(false);
		}
	}
}
