package dev.modcloak;

import java.util.Locale;

public final class Os {
	private Os() { }

	public static void openUrl(String url) {
		try {
			String n = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
			if (n.contains("win")) {
				new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
			} else if (n.contains("mac")) {
				new ProcessBuilder("open", url).start();
			} else {
				new ProcessBuilder("xdg-open", url).start();
			}
		} catch (Exception ignored) {
			// kein Browser
		}
	}
}
