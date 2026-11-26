package de.randymc.enchantsearch;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

public class KeyBindings {

    public static KeyMapping ZOOM;
    public static KeyMapping FULLBRIGHT;
    public static KeyMapping AUTO_SPRINT;

    public static void register() {
        ZOOM = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.randymc.zoom", InputConstants.Type.KEYSYM, 67, "key.categories.misc")
        );
        FULLBRIGHT = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.randymc.fullbright", InputConstants.Type.KEYSYM, 296, "key.categories.misc")
        );
        AUTO_SPRINT = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.randymc.autosprint", InputConstants.Type.KEYSYM, 297, "key.categories.misc")
        );
    }

    public static boolean isDown(KeyMapping keyMapping) {
        return keyMapping != null && keyMapping.isDown();
    }
}
