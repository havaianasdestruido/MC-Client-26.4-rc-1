package net.minecraft.client.gui.screens.social;

import com.mojang.authlib.services.response.PresenceResponse;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/PresenceAwareScreen.class */
public interface PresenceAwareScreen {
    void applyPresenceUpdate(PresenceResponse latestPresence);
}
