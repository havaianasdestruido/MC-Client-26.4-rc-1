package net.minecraft.server.jsonrpc.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/api/ReferenceUtil.class */
public class ReferenceUtil {
    public static final Codec<URI> REFERENCE_CODEC = Codec.STRING.comapFlatMap(string -> {
        try {
            return DataResult.success(new URI(string));
        } catch (URISyntaxException e) {
            Objects.requireNonNull(e);
            return DataResult.error(this::getMessage);
        }
    }, (v0) -> {
        return v0.toString();
    });

    public static URI createLocalReference(final String typeId) {
        return URI.create("#/components/schemas/" + typeId);
    }
}
