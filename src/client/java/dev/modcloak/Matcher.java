package dev.modcloak;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public final class Matcher {
	private static final Set<String> SKIP = Set.of("minecraft", "java", "fabricloader", "modcloak", "fabric-api", "mixinextras");

	private Matcher() { }

	private static String norm(String s) {
		return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
	}

	public static Map<String, String> find(String reason) {
		Map<String, String> out = new LinkedHashMap<>();
		String text = " " + norm(reason) + " ";
		String compact = text.replace(" ", "");
		for (ModContainer m : FabricLoader.getInstance().getAllMods()) {
			String id = m.getMetadata().getId();
			if (SKIP.contains(id) || id.startsWith("fabric-") || m.getContainingMod().isPresent()) {
				continue;
			}
			String name = m.getMetadata().getName();
			if (hit(text, compact, id) || hit(text, compact, name)) {
				out.put(id, name);
			}
		}
		return out;
	}

	private static boolean hit(String text, String compact, String needle) {
		String n = norm(needle);
		if (n.length() < 4) {
			return false;
		}
		return text.contains(" " + n + " ") || (n.indexOf(' ') > 0 && compact.contains(n.replace(" ", "")));
	}
}
