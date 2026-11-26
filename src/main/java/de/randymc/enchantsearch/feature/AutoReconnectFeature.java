package de.randymc.enchantsearch.feature;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.network.ServerInfo;

public class AutoReconnectFeature {

    // Stored by the connection listener so DisconnectedScreenMixin can use it.
    public static String lastServerAddress = null;
    public static int    lastServerPort    = 25565;

    public static void register() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ServerInfo info = client.getCurrentServerEntry();
            if (info != null) {
                String[] parts = info.address.split(":");
                lastServerAddress = parts[0];
                lastServerPort    = parts.length > 1 ? Integer.parseInt(parts[1]) : 25565;
            }
        });
    }
}
