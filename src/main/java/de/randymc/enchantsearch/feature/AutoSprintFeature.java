package de.randymc.enchantsearch.feature;

import de.randymc.enchantsearch.KeyBindings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class AutoSprintFeature {

    private static boolean enabled = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(AutoSprintFeature::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.player == null) return;

        if (KeyBindings.AUTO_SPRINT != null && KeyBindings.AUTO_SPRINT.wasPressed()) {
            enabled = !enabled;
            client.inGameHud.setOverlayMessage(
                Text.literal(enabled ? "§aAuto-Sprint §7AN" : "§cAuto-Sprint §7AUS"), false
            );
        }

        if (enabled && client.player.input.movementForward > 0 && !client.player.isSprinting()) {
            client.player.setSprinting(true);
        }
    }

    public static boolean isEnabled() { return enabled; }
}
