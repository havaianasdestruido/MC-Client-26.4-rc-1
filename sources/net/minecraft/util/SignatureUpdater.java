package net.minecraft.util;

import java.security.SignatureException;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/util/SignatureUpdater.class */
public interface SignatureUpdater {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/util/SignatureUpdater$Output.class */
    public interface Output {
        void update(byte[] payload) throws SignatureException;
    }

    void update(Output output) throws SignatureException;
}
