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
		Map<String, String> found = Matcher.find(((DisconnectedScreenAccessor) ds).modcloak$details().reason().getString());
		if (found.isEmpty()) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		int by = h - 44;
		for (var c : ((Screen) self).children()) {
			if (c instanceof AbstractWidget aw && aw.visible && aw.getY() + aw.getHeight() > by - 40 && aw.getY() < h - 20) {
				by = Math.max(by, aw.getY() + aw.getHeight() + 4);
			}
		}
		by = Math.min(by, h - 24);
		MultiLineTextWidget t = new MultiLineTextWidget(w / 2 - 150, Math.max(4, by - 26), Component.literal(
			T.t("Found in the kick message: ", "In der Kick-Meldung gefunden: ", "Trouvé dans le message : ", "Encontrado en el mensaje: ") + String.join(", ", found.values())), ((Screen) self).getFont());
		t.setMaxWidth(300);
		t.setCentered(true);
		modcloak$text = addRenderableWidget(t);
		AbstractWidget b = Button.builder(Component.literal(T.t("Reconnect and hide mods", "Neu verbinden und Mods verstecken", "Reconnecter et cacher les mods", "Reconectar y ocultar mods")), btn -> {
			Cloak.activate(found.keySet());
			var a = Cloak.lastAddress();
			ServerData d = Cloak.lastData();
			ConnectScreen.startConnecting(new TitleScreen(), mc, a, new ServerData(d.name, d.ip, ServerData.Type.OTHER), false, null);
		}).bounds(w / 2 - 100, by, 200, 20).build();
		modcloak$button = addRenderableWidget((Button) b);
	}
}
