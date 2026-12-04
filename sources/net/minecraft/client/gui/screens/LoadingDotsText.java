package net.minecraft.client.gui.screens;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/LoadingDotsText.class */
public class LoadingDotsText {
    private static final String[] FRAMES = {"O o o", "o O o", "o o O", "o O o"};
    private static final long INTERVAL_MS = 300;

    public static String get(final long timeMs) {
        int index = (int) ((timeMs / INTERVAL_MS) % FRAMES.length);
        return FRAMES[index];
    }
}
