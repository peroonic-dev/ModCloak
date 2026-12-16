package dev.modcloak;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ConfigScreen extends Screen {
	private final Screen parent;

	public ConfigScreen(Screen parent) {
		super(Component.literal("ModCloak"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int cx = width / 2, y = height / 2 - 60;
		addRenderableWidget(new StringWidget(cx - 150, y, 300, 12, Component.literal("ModCloak"), font));
		var info = new MultiLineTextWidget(cx - 150, y + 18, Component.literal(T.t(
			"Kicked for a mod? ModCloak finds it in the kick message and offers to rejoin with that mod hidden from the server.",
			"Wegen einer Mod gekickt? ModCloak findet sie in der Kick-Meldung und verbindet neu, mit dieser Mod vor dem Server versteckt.",
			"Expulsé à cause d'un mod ? ModCloak le trouve dans le message et reconnecte avec ce mod caché du serveur.",
			"¿Expulsado por un mod? ModCloak lo encuentra en el mensaje y reconecta con ese mod oculto del servidor.")), font);
		info.setMaxWidth(300);
		info.setCentered(true);
		addRenderableWidget(info);
		addRenderableWidget(Button.builder(label(), b -> {
			Cloak.setEnabled(!Cloak.enabled());
			b.setMessage(label());
		}).bounds(cx - 100, y + 62, 200, 20).build());
		var now = Cloak.hidden().isEmpty() ? T.t("Nothing hidden right now.", "Gerade wird nichts versteckt.", "Rien de caché pour l'instant.", "Ahora no se oculta nada.") : T.t("Hidden now: ", "Gerade versteckt: ", "Caché : ", "Oculto: ") + String.join(", ", Cloak.hidden());
		var st = new MultiLineTextWidget(cx - 150, y + 90, Component.literal(now), font);
		st.setMaxWidth(300);
		st.setCentered(true);
		addRenderableWidget(st);
		addRenderableWidget(Button.builder(Component.literal(T.t("Done", "Fertig", "Terminé", "Listo")), b -> onClose()).bounds(cx - 100, y + 120, 200, 20).build());
		// Eine ruhige Zeile unten, keine Werbung im Spiel selbst.
		addRenderableWidget(Button.builder(Component.literal(T.t("Also by the WRLD Client team", "Auch vom WRLD-Client-Team", "Aussi par l'équipe WRLD Client", "También del equipo de WRLD Client")), b -> Os.openUrl("https://wrldclient.roonicstudios.de")).bounds(cx - 100, height - 28, 200, 16).build());
	}

	private Component label() {
		return Component.literal(T.t("Cloak: ", "Cloak: ", "Cloak : ", "Cloak: ") + (Cloak.enabled() ? "ON" : "OFF"));
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
