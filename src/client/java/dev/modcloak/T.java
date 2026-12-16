package dev.modcloak;

import net.minecraft.client.Minecraft;

public final class T {
	private T() { }

	public static String t(String en, String de, String fr, String es) {
		String l = Minecraft.getInstance().options == null ? "en_us" : Minecraft.getInstance().options.languageCode;
		if (l.startsWith("de")) return de;
		if (l.startsWith("fr")) return fr;
		if (l.startsWith("es")) return es;
		return en;
	}
}
