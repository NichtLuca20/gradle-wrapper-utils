package de.randymc.enchantsearch.feature;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.multiplayer.ServerData;

public class AutoReconnectFeature {

    public static String lastServerAddress = null;

    public static void register() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ServerData info = client.getCurrentServer();
            if (info != null) {
                lastServerAddress = info.ip;
            }
        });
    }
}
