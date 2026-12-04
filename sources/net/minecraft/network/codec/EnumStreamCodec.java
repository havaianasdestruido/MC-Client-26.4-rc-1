package net.minecraft.network.codec;

import io.netty.buffer.ByteBuf;
import java.lang.Enum;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.util.ByIdMap;

/* loaded from: client (1).jar:net/minecraft/network/codec/EnumStreamCodec.class */
public class EnumStreamCodec<T extends Enum<T>> implements StreamCodec<ByteBuf, T> {
    private final IntFunction<T> byId;
    private final StreamCodec<ByteBuf, T> delegate;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.network.codec.StreamEncoder
    public /* bridge */ /* synthetic */ void encode(final Object output, final Object value) {
        encode((ByteBuf) output, (ByteBuf) ((Enum) value));
    }

    private EnumStreamCodec(final IntFunction<T> byId, final StreamCodec<ByteBuf, T> delegate) {
        this.byId = byId;
        this.delegate = delegate;
    }

    public static <T extends Enum<T>> EnumStreamCodec<T> custom(final ToIntFunction<T> toId, final IntFunction<T> byId) {
        return new EnumStreamCodec<>(byId, ByteBufCodecs.idMapper(byId, toId));
    }

    public static <T extends Enum<T>> EnumStreamCodec<T> continuous(final Class<T> enumClass, final ToIntFunction<T> toId, final ByIdMap.OutOfBoundsStrategy strategy) {
        IntFunction<T> byId = ByIdMap.continuous(toId, enumClass.getEnumConstants(), strategy);
        return custom(toId, byId);
    }

    public static <T extends Enum<T>> EnumStreamCodec<T> sparse(final Class<T> enumClass, final ToIntFunction<T> toId, final T defaultEntry) {
        IntFunction<T> byId = ByIdMap.sparse(toId, enumClass.getEnumConstants(), defaultEntry);
        return custom(toId, byId);
    }

    @Override // net.minecraft.network.codec.StreamDecoder
    public T decode(final ByteBuf input) {
        return this.delegate.decode(input);
    }

    public void encode(final ByteBuf output, final T value) {
        this.delegate.encode(output, value);
    }

    public T byId(final int id) {
        return this.byId.apply(id);
    }
}
