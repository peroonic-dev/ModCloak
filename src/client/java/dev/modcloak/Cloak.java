package dev.modcloak;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class Cloak {
	private static volatile boolean enabled = true;
	private static volatile Set<String> hidden = Collections.emptySet();
	private static volatile String server = "";
	private static volatile ServerAddress lastAddress;
	private static volatile ServerData lastData;
	private static final Map<String, Set<String>> serverRules = new LinkedHashMap<>();

	private Cloak() {}

	public static boolean enabled() {
		return enabled;
	}

	public static void setEnabled(boolean e) {
		enabled = e;
		if (!e) clear();
		save();
	}

	public static boolean active() {
		return enabled && !hidden.isEmpty();
	}

	public static Set<String> hidden() {
		return hidden;
	}

	public static void activate(Set<String> ids) {
		Set<String> merged = new LinkedHashSet<>(hidden);
		merged.addAll(ids);
		hidden = merged;
		if (!server.isEmpty()) {
			synchronized (serverRules) {
				serverRules.put(server, new LinkedHashSet<>(merged));
			}
			save();
		}
	}

	public static void clear() {
		hidden = Collections.emptySet();
		if (!server.isEmpty()) {
			synchronized (serverRules) {
				serverRules.remove(server);
			}
			save();
		}
	}

	public static void joining(ServerAddress a, ServerData d) {
		String key = a.getHost().toLowerCase() + ":" + a.getPort();
		server = key;
		lastAddress = a;
		lastData = d;
		synchronized (serverRules) {
			Set<String> saved = serverRules.get(key);
			hidden = (enabled && saved != null) ? new LinkedHashSet<>(saved) : Collections.emptySet();
		}
	}

	public static ServerAddress lastAddress() {
		return lastAddress;
	}

	public static ServerData lastData() {
		return lastData;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("modcloak.json");
	}

	static void load() {
		try {
			if (!Files.exists(file())) return;
			JsonObject o = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
			enabled = !o.has("enabled") || o.get("enabled").getAsBoolean();
			if (o.has("servers") && o.get("servers").isJsonObject()) {
				JsonObject srv = o.getAsJsonObject("servers");
				synchronized (serverRules) {
					for (Map.Entry<String, JsonElement> e : srv.entrySet()) {
						if (!e.getValue().isJsonArray()) continue;
						Set<String> ids = new LinkedHashSet<>();
						for (JsonElement el : e.getValue().getAsJsonArray()) ids.add(el.getAsString());
						if (!ids.isEmpty()) serverRules.put(e.getKey(), ids);
					}
				}
			}
		} catch (Exception e) {
			System.out.println("[ModCloak] " + e);
		}
	}

	private static void save() {
		try {
			JsonObject o = new JsonObject();
			o.addProperty("enabled", enabled);
			JsonObject srv = new JsonObject();
			synchronized (serverRules) {
				for (Map.Entry<String, Set<String>> e : serverRules.entrySet()) {
					JsonArray arr = new JsonArray();
					for (String id : e.getValue()) arr.add(id);
					srv.add(e.getKey(), arr);
				}
			}
			o.add("servers", srv);
			Files.writeString(file(), o.toString());
		} catch (IOException e) {
			System.out.println("[ModCloak] " + e);
		}
	}
}
