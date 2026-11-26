package de.randymc.enchantsearch;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

// Verwendet GLFW direkt statt Minecraft KeyBinding,
// damit die Klasse auf jeder Minecraft-Version funktioniert.
public class KeyBindings {

    public static void register() {
        // Nichts zu registrieren – wir lesen GLFW-Keys direkt per isDown().
    }

    public static boolean isDown(int glfwKey) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return false;
        var window = client.getWindow();
        if (window == null) return false;
        return GLFW.glfwGetKey(window.getHandle(), glfwKey) == GLFW.GLFW_PRESS;
    }

    // Tastenbelegung
    public static final int ZOOM       = GLFW.GLFW_KEY_C;
    public static final int FULLBRIGHT = GLFW.GLFW_KEY_F7;
    public static final int AUTO_SPRINT= GLFW.GLFW_KEY_F8;
}
