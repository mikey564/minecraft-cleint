package dev.cosmic.util;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Reads keys straight from GLFW so we don't depend on Minecraft's KeyBinding API. */
public class KeyUtil {
    public static boolean down(int key) {
        if (key < 0) return false;
        long h = MinecraftClient.getInstance().getWindow().getHandle();
        return GLFW.glfwGetKey(h, key) == GLFW.GLFW_PRESS;
    }

    public static String name(int key) {
        if (key < 0) return "NONE";
        switch (key) {
            case 344: return "RSHIFT"; case 340: return "LSHIFT"; case 345: return "RCTRL"; case 341: return "LCTRL";
            case 346: return "RALT"; case 342: return "LALT"; case 32: return "SPACE"; case 258: return "TAB";
            case 257: return "ENTER"; case 259: return "BACKSPACE"; case 261: return "DELETE"; case 260: return "INSERT";
            case 268: return "HOME"; case 269: return "END"; case 266: return "PGUP"; case 267: return "PGDN";
            case 262: return "RIGHT"; case 263: return "LEFT"; case 264: return "DOWN"; case 265: return "UP";
            default:
        }
        if (key >= 290 && key <= 301) return "F" + (key - 289);
        String n = GLFW.glfwGetKeyName(key, 0);
        return n == null ? "KEY" + key : n.toUpperCase();
    }
}
