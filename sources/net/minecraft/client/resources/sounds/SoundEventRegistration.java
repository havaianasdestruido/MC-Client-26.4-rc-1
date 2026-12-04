package net.minecraft.client.resources.sounds;

import java.util.List;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/SoundEventRegistration.class */
public class SoundEventRegistration {
    private final List<Sound> sounds;
    private final boolean replace;
    private final String subtitle;

    public SoundEventRegistration(final List<Sound> sounds, final boolean replace, final String subtitle) {
        this.sounds = sounds;
        this.replace = replace;
        this.subtitle = subtitle;
    }

    public List<Sound> getSounds() {
        return this.sounds;
    }

    public boolean isReplace() {
        return this.replace;
    }

    public Component getSubtitle() {
        if (this.subtitle == null) {
            return null;
        }
        return Component.translatable(this.subtitle);
    }
}
