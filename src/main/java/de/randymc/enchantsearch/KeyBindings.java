package de.randymc.enchantsearch;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;

public class KeyBindings {

    public static void register() { }

    public static boolean isDown(int glfwKey) {
        Minecraft client = Minecraft.getInstance();
        if (client == null) return false;
        var window = client.getWindow();
        if (window == null) return false;
        return InputConstants.isKeyDown(window.getHandle(), glfwKey);
    }

    // Raw GLFW key codes (no LWJGL dependency needed)
    public static final int ZOOM        = 67;   // GLFW_KEY_C
    public static final int FULLBRIGHT  = 296;  // GLFW_KEY_F7
    public static final int AUTO_SPRINT = 297;  // GLFW_KEY_F8
}
