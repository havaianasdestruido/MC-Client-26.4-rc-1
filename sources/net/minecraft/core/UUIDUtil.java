package net.minecraft.core;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import com.mojang.util.UndashedUuid;
import io.netty.buffer.ByteBuf;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/core/UUIDUtil.class */
public final class UUIDUtil {
    public static final Codec<UUID> CODEC = Codec.INT_STREAM.comapFlatMap(list -> {
        return Util.fixedSize(list, 4).map(UUIDUtil::uuidFromIntArray);
    }, uuid -> {
        return Arrays.stream(uuidToIntArray(uuid));
    });
    public static final Codec<Set<UUID>> CODEC_SET = Codec.list(CODEC).xmap((v1) -> {
        return new HashSet(v1);
    }, (v1) -> {
        return new ArrayList(v1);
    });
    public static final Codec<Set<UUID>> CODEC_LINKED_SET = Codec.list(CODEC).xmap((v1) -> {
        return new LinkedHashSet(v1);
    }, (v1) -> {
        return new ArrayList(v1);
    });
    public static final Codec<UUID> STRING_CODEC = Codec.STRING.comapFlatMap(s -> {
        try {
            return DataResult.success(UUID.fromString(s), Lifecycle.stable());
        } catch (IllegalArgumentException e) {
            return DataResult.error(() -> {
                return "Invalid UUID " + s + ": " + e.getMessage();
            });
        }
    }, (v0) -> {
        return v0.toString();
    });
    public static final Codec<UUID> AUTHLIB_CODEC = Codec.withAlternative(Codec.STRING.comapFlatMap(s -> {
        try {
            return DataResult.success(UndashedUuid.fromStringLenient(s), Lifecycle.stable());
        } catch (IllegalArgumentException e) {
            return DataResult.error(() -> {
                return "Invalid UUID " + s + ": " + e.getMessage();
            });
        }
    }, UndashedUuid::toString), CODEC);
    public static final Codec<UUID> LENIENT_CODEC = Codec.withAlternative(CODEC, STRING_CODEC);
    public static final StreamCodec<ByteBuf, UUID> STREAM_CODEC = new StreamCodec<ByteBuf, UUID>() { // from class: net.minecraft.core.UUIDUtil.1
        @Override // net.minecraft.network.codec.StreamDecoder
        public UUID decode(final ByteBuf input) {
            return FriendlyByteBuf.readUUID(input);
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final UUID value) {
            FriendlyByteBuf.writeUUID(output, value);
        }
    };
    public static final int UUID_BYTES = 16;
    private static final String UUID_PREFIX_OFFLINE_PLAYER = "OfflinePlayer:";

    private UUIDUtil() {
    }

    public static UUID uuidFromIntArray(final int[] intArray) {
        return new UUID((intArray[0] << 32) | (intArray[1] & 4294967295L), (intArray[2] << 32) | (intArray[3] & 4294967295L));
    }

    public static int[] uuidToIntArray(final UUID uuid) {
        long mostSignificantBits = uuid.getMostSignificantBits();
        long leastSignificantBits = uuid.getLeastSignificantBits();
        return leastMostToIntArray(mostSignificantBits, leastSignificantBits);
    }

    private static int[] leastMostToIntArray(final long mostSignificantBits, final long leastSignificantBits) {
        return new int[]{(int) (mostSignificantBits >> 32), (int) mostSignificantBits, (int) (leastSignificantBits >> 32), (int) leastSignificantBits};
    }

    public static byte[] uuidToByteArray(final UUID uuid) {
        byte[] bytes = new byte[16];
        ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).putLong(uuid.getMostSignificantBits()).putLong(uuid.getLeastSignificantBits());
        return bytes;
    }

    public static UUID readUUID(final Dynamic<?> input) {
        int[] intArray = input.asIntStream().toArray();
        if (intArray.length != 4) {
            throw new IllegalArgumentException("Could not read UUID. Expected int-array of length 4, got " + intArray.length + ".");
        }
        return uuidFromIntArray(intArray);
    }

    public static UUID createOfflinePlayerUUID(final String playerName) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + playerName).getBytes(StandardCharsets.UTF_8));
    }

    public static GameProfile createOfflineProfile(final String playerName) {
        UUID id = createOfflinePlayerUUID(playerName);
        return new GameProfile(id, playerName);
    }
}
