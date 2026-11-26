package de.randymc.enchantsearch.feature;

import de.randymc.enchantsearch.KeyBindings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class FullbrightFeature {

    private static boolean enabled = false;
    private static double savedGamma = 1.0;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(FullbrightFeature::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.player == null) return;
        if (KeyBindings.FULLBRIGHT != null && KeyBindings.FULLBRIGHT.wasPressed()) {
            toggle(client);
        }
    }

    private static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (enabled) {
            savedGamma = client.options.getGamma().getValue();
            client.options.getGamma().setValue(10.0);
        } else {
            client.options.getGamma().setValue(savedGamma);
        }
        client.inGameHud.setOverlayMessage(
            Text.literal(enabled ? "§aFullbright §7AN" : "§cFullbright §7AUS"), false
        );
    }

    public static boolean isEnabled() { return enabled; }
}
