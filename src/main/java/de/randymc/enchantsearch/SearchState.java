package de.randymc.enchantsearch;

// Shared state between the container mixin and the slot-dimming mixin.
public class SearchState {
    public static String query = "";

    public static boolean isActive() {
        return !query.isEmpty();
    }

    public static void clear() {
        query = "";
    }
}
