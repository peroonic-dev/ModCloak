package dev.modcloak.mixin;

import dev.modcloak.Cloak;
import dev.modcloak.Matcher;
import dev.modcloak.T;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class KickButtonMixin {
	@Shadow
	protected abstract void removeWidget(GuiEventListener widget);

	@Shadow
	protected abstract <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget);

	@Unique
	private AbstractWidget modcloak$button;
	@Unique
	private AbstractWidget modcloak$text;

	@Inject(method = "init(II)V", at = @At("TAIL"))
	private void modcloak$kick(int w, int h, CallbackInfo ci) {
		Object self = this;
		if (!(self instanceof DisconnectedScreen ds) || !Cloak.enabled()) {
			return;
		}
		if (modcloak$button != null) {
			removeWidget(modcloak$button);
			removeWidget(modcloak$text);
			modcloak$button = null;
		}
		if (Cloak.lastAddress() == null || Cloak.lastData() == null) {
			return;
		}
		String reason = ((DisconnectedScreenAccessor) ds).modcloak$details().reason().getString();
		Map<String, String> found = Matcher.find(reason);
		String low = reason.toLowerCase();
		boolean genericModKick = found.isEmpty() && (low.contains("mod") || low.contains("client") || low.contains("fabric") || low.contains("vanilla") || low.contains("disallowed") || low.contains("blacklisted") || low.contains("forbidden"));
		if (found.isEmpty() && !genericModKick) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		int bottomY = h / 2 + 20;
		for (var c : ((Screen) self).children()) {
			if (c instanceof AbstractWidget aw && aw.visible) {
				bottomY = Math.max(bottomY, aw.getY() + aw.getHeight());
			}
		}
		int textY = Math.min(bottomY + 12, h - 52);
		String msg = found.isEmpty()
			? T.t("Possible mod kick detected. Pick mods to disable for this server.", "Möglicher Mod-Kick erkannt. Wähle Mods zum Deaktivieren.", "Kick de mod détecté. Choisissez les mods à désactiver.", "Posible kick por mod. Elige qué mods desactivar.")
			: T.t("Found in the kick message: ", "In der Kick-Meldung gefunden: ", "Trouvé dans le message : ", "Encontrado en el mensaje: ") + String.join(", ", found.values());
		MultiLineTextWidget t = new MultiLineTextWidget(0, textY, Component.literal(msg), ((Screen) self).getFont());
		t.setMaxWidth(Math.min(320, w - 32));
		t.setCentered(true);
		t.setX((w - t.getWidth()) / 2);
		modcloak$text = addRenderableWidget(t);
		int by = Math.min(textY + t.getHeight() + 8, h - 28);
		String btnText = found.isEmpty()
			? T.t("Select mods to disable...", "Mods zum Deaktivieren wählen...", "Choisir les mods...", "Elegir mods...")
			: T.t("Reconnect and disable mods", "Neu verbinden und Mods deaktivieren", "Reconnecter et désactiver les mods", "Reconectar y desactivar mods");
		AbstractWidget b = Button.builder(Component.literal(btnText), btn -> {
			if (found.isEmpty()) {
				mc.gui.setScreen(new dev.modcloak.ConfigScreen((Screen) self));
				return;
			}
			Cloak.activate(found.keySet());
			var a = Cloak.lastAddress();
			ServerData d = Cloak.lastData();
			ConnectScreen.startConnecting(new TitleScreen(), mc, a, new ServerData(d.name, d.ip, ServerData.Type.OTHER), false, null);
		}).bounds(w / 2 - 100, by, 200, 20).build();
		modcloak$button = addRenderableWidget((Button) b);
	}
}
