package de.randymc.enchantsearch.feature;

import de.randymc.enchantsearch.KeyBindings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class FullbrightFeature {

    private static boolean enabled = false;
    private static double savedGamma = 1.0;
    private static boolean f7WasDown = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(FullbrightFeature::tick);
    }

    private static void tick(Minecraft client) {
        if (client.player == null) return;
        boolean f7Down = KeyBindings.isDown(KeyBindings.FULLBRIGHT);
        if (f7Down && !f7WasDown) toggle(client);
        f7WasDown = f7Down;
    }

    private static void toggle(Minecraft client) {
        enabled = !enabled;
        if (enabled) {
            savedGamma = client.options.gamma().get();
            client.options.gamma().set(10.0);
        } else {
            client.options.gamma().set(savedGamma);
        }
        client.gui.setOverlayMessage(
            Component.literal(enabled ? "§aFullbright §7AN" : "§cFullbright §7AUS"), false
        );
    }

    public static boolean isEnabled() { return enabled; }
}
