package dev.modcloak.mixin;

import dev.modcloak.Cloak;
import net.minecraft.client.ClientBrandRetriever;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientBrandRetriever.class, priority = 2000)
public abstract class ClientBrandMixin {
	@Inject(method = "getClientModName", at = @At("RETURN"), cancellable = true)
	private static void modcloak$brand(CallbackInfoReturnable<String> cir) {
		if (Cloak.active()) {
			cir.setReturnValue(ClientBrandRetriever.VANILLA_NAME);
		}
	}
}
