package dev.modcloak;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ConfigScreen extends Screen {
	private final Screen parent;
	private int page = 0;

	public ConfigScreen(Screen parent) {
		super(Component.literal("ModCloak"));
		this.parent = parent;
	}

	private static List<ModContainer> userMods() {
		List<ModContainer> out = new ArrayList<>();
		for (ModContainer m : FabricLoader.getInstance().getAllMods()) {
			String id = m.getMetadata().getId();
			if (id.equals("minecraft") || id.equals("java") || id.equals("fabricloader")
				|| id.equals("fabric-api") || id.startsWith("fabric-") || id.equals("mixinextras")
				|| id.equals("modcloak") || id.equals("modmenu") || id.equals("placeholder-api")) {
				continue;
			}
			out.add(m);
		}
		out.sort((a, b) -> a.getMetadata().getName().compareToIgnoreCase(b.getMetadata().getName()));
		return out;
	}

	@Override
	protected void init() {
		int cx = width / 2;
		MultiLineTextWidget titleW = new MultiLineTextWidget(0, 18, Component.literal("ModCloak — Fair-Play Per-Server Disabler"), font);
		titleW.setCentered(true);
		titleW.setX((width - titleW.getWidth()) / 2);
		addRenderableWidget(titleW);

		addRenderableWidget(Button.builder(label(), b -> {
			Cloak.setEnabled(!Cloak.enabled());
			b.setMessage(label());
		}).bounds(cx - 155, 38, 150, 20).build());

		addRenderableWidget(Button.builder(Component.literal(T.t("Re-enable All", "Alle wieder an", "Tout réactiver", "Reactivar todo")), b -> {
			Cloak.clear();
			rebuildWidgets();
		}).bounds(cx + 5, 38, 150, 20).build());

		List<ModContainer> mods = userMods();
		int perPage = Math.max(3, (height - 135) / 24);
		int maxPage = Math.max(0, (mods.size() - 1) / perPage);
		if (page > maxPage) page = maxPage;
		int start = page * perPage;
		int end = Math.min(mods.size(), start + perPage);

		int y = 68;
		for (int i = start; i < end; i++) {
			ModContainer m = mods.get(i);
			String id = m.getMetadata().getId();
			String name = m.getMetadata().getName();
			boolean disabled = Cloak.hidden().contains(id);
			String text = name + ": " + (disabled ? "DISABLED" : "Active");
			addRenderableWidget(Button.builder(Component.literal(text), b -> {
				Set<String> next = new LinkedHashSet<>(Cloak.hidden());
				if (next.contains(id)) {
					next.remove(id);
					Cloak.clear();
					if (!next.isEmpty()) Cloak.activate(next);
				} else {
					next.add(id);
					Cloak.activate(next);
				}
				rebuildWidgets();
			}).bounds(cx - 130, y, 260, 20).build());
			y += 24;
		}

		if (maxPage > 0) {
			Button prev = Button.builder(Component.literal("< Prev"), b -> { page = Math.max(0, page - 1); rebuildWidgets(); })
				.bounds(cx - 155, height - 54, 70, 20).build();
			prev.active = page > 0;
			addRenderableWidget(prev);

			Button next = Button.builder(Component.literal("Next >"), b -> { page = Math.min(maxPage, page + 1); rebuildWidgets(); })
				.bounds(cx + 85, height - 54, 70, 20).build();
			next.active = page < maxPage;
			addRenderableWidget(next);
		}

		addRenderableWidget(Button.builder(Component.literal(T.t("Done", "Fertig", "Terminé", "Listo")), b -> onClose())
			.bounds(cx - 80, height - 30, 160, 20).build());
	}

	private Component label() {
		return Component.literal("ModCloak: " + (Cloak.enabled() ? "ON" : "OFF"));
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
