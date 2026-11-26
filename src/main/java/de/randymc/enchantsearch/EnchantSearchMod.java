package de.randymc.enchantsearch;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EnchantSearchMod implements ClientModInitializer {
    public static final String MOD_ID = "enchantsearch";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("RandyMC Enchant Search geladen!");
    }
}
