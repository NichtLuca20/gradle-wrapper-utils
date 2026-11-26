package de.randymc.enchantsearch;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyBinding ZOOM;
    public static KeyBinding FULLBRIGHT;
    public static KeyBinding AUTO_SPRINT;

    public static void register() {
        ZOOM = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.randymcqol.zoom",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "RandyMC QoL"
        ));
        FULLBRIGHT = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.randymcqol.fullbright",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_F7,
            "RandyMC QoL"
        ));
        AUTO_SPRINT = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.randymcqol.autosprint",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_F8,
            "RandyMC QoL"
        ));
    }
}
