package de.randymc.enchantsearch;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public class KeyBindings {

    public static KeyMapping ZOOM;
    public static KeyMapping FULLBRIGHT;
    public static KeyMapping AUTO_SPRINT;

    public static void register() {
        // KeyBindingHelper removed in Fabric API 0.164.0+26.3; KeyMapping auto-registers in vanilla MAP via constructor
        ZOOM = new KeyMapping("key.randymc.zoom", InputConstants.Type.KEYBOARD, 67, KeyMapping.Category.MISC);
        FULLBRIGHT = new KeyMapping("key.randymc.fullbright", InputConstants.Type.KEYBOARD, 296, KeyMapping.Category.MISC);
        AUTO_SPRINT = new KeyMapping("key.randymc.autosprint", InputConstants.Type.KEYBOARD, 297, KeyMapping.Category.MISC);
    }

    public static boolean isDown(KeyMapping keyMapping) {
        return keyMapping != null && keyMapping.isDown();
    }
}
