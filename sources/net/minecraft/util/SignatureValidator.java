package net.minecraft.util;

import com.mojang.authlib.services.ServicesKeyInfo;
import com.mojang.authlib.services.ServicesKeySet;
import com.mojang.authlib.services.ServicesKeyType;
import com.mojang.logging.LogUtils;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.util.Collection;
import java.util.Objects;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/SignatureValidator.class */
public interface SignatureValidator {
    public static final SignatureValidator NO_VALIDATION = payload, signature -> {
        return true;
    };
    public static final Logger LOGGER = LogUtils.getLogger();

    boolean validate(SignatureUpdater updater, byte[] signature);

    default boolean validate(final byte[] payload, final byte[] signature) {
        return validate(output -> {
            output.update(payload);
        }, signature);
    }

    private static boolean verifySignature(final SignatureUpdater updater, final byte[] signature, final Signature verifier) throws SignatureException {
        Objects.requireNonNull(verifier);
        updater.update(this::update);
        return verifier.verify(signature);
    }

    static SignatureValidator from(final PublicKey publicKey, final String algorithm) {
        return updater, signature -> {
            try {
                Signature verifier = Signature.getInstance(algorithm);
                verifier.initVerify(publicKey);
                return verifySignature(updater, signature, verifier);
            } catch (Exception e) {
                LOGGER.error("Failed to verify signature", e);
                return false;
            }
        };
    }

    static SignatureValidator from(final ServicesKeySet keySet, final ServicesKeyType type) {
        Collection<ServicesKeyInfo> keys = keySet.keys(type);
        if (keys.isEmpty()) {
            return null;
        }
        return updater, signature -> {
            return keys.stream().anyMatch(key -> {
                Signature verifier = key.signature();
                try {
                    return verifySignature(updater, signature, verifier);
                } catch (SignatureException e) {
                    LOGGER.error("Failed to verify Services signature", e);
                    return false;
                }
            });
        };
    }
}
