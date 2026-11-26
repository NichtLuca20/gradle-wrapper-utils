package de.randymc.enchantsearch;

import de.randymc.enchantsearch.feature.*;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EnchantSearchMod implements ClientModInitializer {
    public static final String MOD_ID = "enchantsearch";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        KeyBindings.register();
        CoordinatesHud.register();
        ArmorHud.register();
        FullbrightFeature.register();
        AutoSprintFeature.register();
        AutoReconnectFeature.register();
        LOGGER.info("RandyMC QoL geladen!");
    }
}
