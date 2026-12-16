package dev.modcloak;

import net.fabricmc.api.ClientModInitializer;

public final class ModCloak implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Cloak.load();
	}
}
