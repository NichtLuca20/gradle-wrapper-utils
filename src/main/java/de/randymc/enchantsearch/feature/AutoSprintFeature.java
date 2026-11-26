package de.randymc.enchantsearch.feature;

import de.randymc.enchantsearch.KeyBindings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class AutoSprintFeature {

    private static boolean enabled = false;
    private static boolean f8WasDown = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(AutoSprintFeature::tick);
    }

    private static void tick(Minecraft client) {
        if (client.player == null) return;

        boolean f8Down = KeyBindings.isDown(KeyBindings.AUTO_SPRINT);
        if (f8Down && !f8WasDown) {
            enabled = !enabled;
            client.gui.setOverlayMessage(
                Component.literal(enabled ? "§aAuto-Sprint §7AN" : "§cAuto-Sprint §7AUS"), false
            );
        }
        f8WasDown = f8Down;

        if (enabled && client.player.input.forwardImpulse > 0 && !client.player.isSprinting()) {
            client.player.setSprinting(true);
        }
    }

    public static boolean isEnabled() { return enabled; }
}
