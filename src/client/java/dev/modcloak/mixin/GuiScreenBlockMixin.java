package dev.modcloak.mixin;

import dev.modcloak.Cloak;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiScreenBlockMixin {
	@Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
	private void modcloak$guardScreen(Screen screen, CallbackInfo ci) {
		if (screen instanceof TitleScreen) {
			Cloak.onDisconnect();
			return;
		}
		if (screen != null && Cloak.isClassBlocked(screen.getClass())) {
			ci.cancel();
		}
	}
}
