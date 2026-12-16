package dev.modcloak;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.locale.Language;

public final class Probe {
	private static Set<String> vanilla;

	private Probe() { }

	private static synchronized Set<String> vanilla() {
		if (vanilla == null) {
			Set<String> keys = new HashSet<>();
			try (InputStream in = Language.class.getResourceAsStream("/assets/minecraft/lang/en_us.json")) {
				if (in != null) {
					Language.loadFromJson(in, (k, v) -> keys.add(k));
				}
			} catch (Exception ignored) {
				// leer lassen: dann greift der Schutz nicht
			}
			vanilla = keys;
		}
		return vanilla;
	}

	public static boolean isVanilla(String key) {
		return vanilla().contains(key);
	}

	public static boolean probing() {
		if (vanilla().isEmpty()) {
			return false;
		}
		Screen s = Minecraft.getInstance().gui.screen();
		return s instanceof AbstractSignEditScreen || s instanceof AnvilScreen || s instanceof BookEditScreen;
	}
}
