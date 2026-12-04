package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Objects;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/Signer.class */
public interface Signer {
    public static final Logger LOGGER = LogUtils.getLogger();

    byte[] sign(SignatureUpdater updater);

    default byte[] sign(final byte[] payload) {
        return sign(output -> {
            output.update(payload);
        });
    }

    static Signer from(final PrivateKey privateKey, final String algorithm) {
        return updater -> {
            try {
                Signature signer = Signature.getInstance(algorithm);
                signer.initSign(privateKey);
                Objects.requireNonNull(signer);
                updater.update(this::update);
                return signer.sign();
            } catch (Exception e) {
                throw new IllegalStateException("Failed to sign message", e);
            }
        };
    }
}
