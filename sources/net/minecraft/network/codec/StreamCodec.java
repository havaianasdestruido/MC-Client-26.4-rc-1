package net.minecraft.network.codec;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.util.Function10;
import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.util.Function12;
import com.mojang.datafixers.util.Function13;
import com.mojang.datafixers.util.Function14;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.util.Function8;
import com.mojang.datafixers.util.Function9;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/* loaded from: client (1).jar:net/minecraft/network/codec/StreamCodec.class */
public interface StreamCodec<B, V> extends StreamEncoder<B, V>, StreamDecoder<B, V> {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/network/codec/StreamCodec$CodecOperation.class */
    public interface CodecOperation<B, S, T> {
        StreamCodec<B, T> apply(StreamCodec<B, S> original);
    }

    static <B, V> StreamCodec<B, V> of(final StreamEncoder<B, V> encoder, final StreamDecoder<B, V> decoder) {
        return new StreamCodec<B, V>() { // from class: net.minecraft.network.codec.StreamCodec.1
            @Override // net.minecraft.network.codec.StreamDecoder
            public V decode(final B input) {
                return (V) StreamDecoder.this.decode(input);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final V value) {
                encoder.encode(output, value);
            }
        };
    }

    static <B, V> StreamCodec<B, V> ofMember(final StreamMemberEncoder<B, V> encoder, final StreamDecoder<B, V> decoder) {
        return new StreamCodec<B, V>() { // from class: net.minecraft.network.codec.StreamCodec.2
            @Override // net.minecraft.network.codec.StreamDecoder
            public V decode(final B input) {
                return (V) StreamDecoder.this.decode(input);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final V value) {
                encoder.encode(value, output);
            }
        };
    }

    static <B, V> StreamCodec<B, V> unit(final V instance) {
        return new StreamCodec<B, V>() { // from class: net.minecraft.network.codec.StreamCodec.3
            @Override // net.minecraft.network.codec.StreamDecoder
            public V decode(final B input) {
                return (V) instance;
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final V value) {
                if (!value.equals(instance)) {
                    throw new IllegalStateException("Can't encode '" + String.valueOf(value) + "', expected '" + String.valueOf(instance) + "'");
                }
            }
        };
    }

    default <O> StreamCodec<B, O> apply(final CodecOperation<B, V, O> operation) {
        return operation.apply(this);
    }

    default <O> StreamCodec<B, O> map(final Function<? super V, ? extends O> to, final Function<? super O, ? extends V> from) {
        return new StreamCodec<B, O>(this) { // from class: net.minecraft.network.codec.StreamCodec.4
            final /* synthetic */ StreamCodec this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.network.codec.StreamDecoder
            public O decode(final B input) {
                return (O) to.apply(this.this$0.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final O value) {
                this.this$0.encode(output, from.apply(value));
            }
        };
    }

    default <O extends ByteBuf> StreamCodec<O, V> mapStream(final Function<O, ? extends B> operation) {
        return (StreamCodec<O, V>) new StreamCodec<O, V>(this) { // from class: net.minecraft.network.codec.StreamCodec.5
            final /* synthetic */ StreamCodec this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            /* JADX WARN: Incorrect types in method signature: (TO;)TV; */
            @Override // net.minecraft.network.codec.StreamDecoder
            public Object decode(final ByteBuf input) {
                return this.this$0.decode(operation.apply(input));
            }

            /* JADX WARN: Incorrect types in method signature: (TO;TV;)V */
            /* JADX WARN: Multi-variable type inference failed */
            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final ByteBuf output, final Object value) {
                this.this$0.encode(operation.apply(output), value);
            }
        };
    }

    default <U> StreamCodec<B, U> dispatch(final Function<? super U, ? extends V> type, final Function<? super V, ? extends StreamCodec<? super B, ? extends U>> codec) {
        return new StreamCodec<B, U>(this) { // from class: net.minecraft.network.codec.StreamCodec.6
            final /* synthetic */ StreamCodec this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            /* JADX WARN: Type inference failed for: r0v8, types: [U, java.lang.Object] */
            @Override // net.minecraft.network.codec.StreamDecoder
            public U decode(final B input) {
                V key = this.this$0.decode(input);
                StreamCodec<? super B, ? extends U> valueCodec = (StreamCodec) codec.apply(key);
                return valueCodec.decode(input);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final U value) {
                Object apply = type.apply(value);
                StreamCodec<B, U> valueCodec = (StreamCodec) codec.apply(apply);
                this.this$0.encode(output, apply);
                valueCodec.encode(output, value);
            }
        };
    }

    static <B, C, T1> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final Function<T1, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.7
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
            }
        };
    }

    static <B, C, T1, T2> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final BiFunction<T1, T2, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.8
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final Function3<T1, T2, T3, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.9
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final Function4<T1, T2, T3, T4, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.10
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final Function5<T1, T2, T3, T4, T5, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.11
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final StreamCodec<? super B, T6> codec6, final Function<C, T6> getter6, final Function6<T1, T2, T3, T4, T5, T6, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.12
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input), codec6.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
                codec6.encode(output, getter6.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final StreamCodec<? super B, T6> codec6, final Function<C, T6> getter6, final StreamCodec<? super B, T7> codec7, final Function<C, T7> getter7, final Function7<T1, T2, T3, T4, T5, T6, T7, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.13
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input), codec6.decode(input), codec7.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
                codec6.encode(output, getter6.apply(value));
                codec7.encode(output, getter7.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final StreamCodec<? super B, T6> codec6, final Function<C, T6> getter6, final StreamCodec<? super B, T7> codec7, final Function<C, T7> getter7, final StreamCodec<? super B, T8> codec8, final Function<C, T8> getter8, final Function8<T1, T2, T3, T4, T5, T6, T7, T8, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.14
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input), codec6.decode(input), codec7.decode(input), codec8.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
                codec6.encode(output, getter6.apply(value));
                codec7.encode(output, getter7.apply(value));
                codec8.encode(output, getter8.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final StreamCodec<? super B, T6> codec6, final Function<C, T6> getter6, final StreamCodec<? super B, T7> codec7, final Function<C, T7> getter7, final StreamCodec<? super B, T8> codec8, final Function<C, T8> getter8, final StreamCodec<? super B, T9> codec9, final Function<C, T9> getter9, final Function9<T1, T2, T3, T4, T5, T6, T7, T8, T9, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.15
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input), codec6.decode(input), codec7.decode(input), codec8.decode(input), codec9.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
                codec6.encode(output, getter6.apply(value));
                codec7.encode(output, getter7.apply(value));
                codec8.encode(output, getter8.apply(value));
                codec9.encode(output, getter9.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final StreamCodec<? super B, T6> codec6, final Function<C, T6> getter6, final StreamCodec<? super B, T7> codec7, final Function<C, T7> getter7, final StreamCodec<? super B, T8> codec8, final Function<C, T8> getter8, final StreamCodec<? super B, T9> codec9, final Function<C, T9> getter9, final StreamCodec<? super B, T10> codec10, final Function<C, T10> getter10, final Function10<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.16
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input), codec6.decode(input), codec7.decode(input), codec8.decode(input), codec9.decode(input), codec10.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
                codec6.encode(output, getter6.apply(value));
                codec7.encode(output, getter7.apply(value));
                codec8.encode(output, getter8.apply(value));
                codec9.encode(output, getter9.apply(value));
                codec10.encode(output, getter10.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final StreamCodec<? super B, T6> codec6, final Function<C, T6> getter6, final StreamCodec<? super B, T7> codec7, final Function<C, T7> getter7, final StreamCodec<? super B, T8> codec8, final Function<C, T8> getter8, final StreamCodec<? super B, T9> codec9, final Function<C, T9> getter9, final StreamCodec<? super B, T10> codec10, final Function<C, T10> getter10, final StreamCodec<? super B, T11> codec11, final Function<C, T11> getter11, final Function11<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.17
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input), codec6.decode(input), codec7.decode(input), codec8.decode(input), codec9.decode(input), codec10.decode(input), codec11.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
                codec6.encode(output, getter6.apply(value));
                codec7.encode(output, getter7.apply(value));
                codec8.encode(output, getter8.apply(value));
                codec9.encode(output, getter9.apply(value));
                codec10.encode(output, getter10.apply(value));
                codec11.encode(output, getter11.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final StreamCodec<? super B, T6> codec6, final Function<C, T6> getter6, final StreamCodec<? super B, T7> codec7, final Function<C, T7> getter7, final StreamCodec<? super B, T8> codec8, final Function<C, T8> getter8, final StreamCodec<? super B, T9> codec9, final Function<C, T9> getter9, final StreamCodec<? super B, T10> codec10, final Function<C, T10> getter10, final StreamCodec<? super B, T11> codec11, final Function<C, T11> getter11, final StreamCodec<? super B, T12> codec12, final Function<C, T12> getter12, final Function12<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.18
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input), codec6.decode(input), codec7.decode(input), codec8.decode(input), codec9.decode(input), codec10.decode(input), codec11.decode(input), codec12.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
                codec6.encode(output, getter6.apply(value));
                codec7.encode(output, getter7.apply(value));
                codec8.encode(output, getter8.apply(value));
                codec9.encode(output, getter9.apply(value));
                codec10.encode(output, getter10.apply(value));
                codec11.encode(output, getter11.apply(value));
                codec12.encode(output, getter12.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final StreamCodec<? super B, T6> codec6, final Function<C, T6> getter6, final StreamCodec<? super B, T7> codec7, final Function<C, T7> getter7, final StreamCodec<? super B, T8> codec8, final Function<C, T8> getter8, final StreamCodec<? super B, T9> codec9, final Function<C, T9> getter9, final StreamCodec<? super B, T10> codec10, final Function<C, T10> getter10, final StreamCodec<? super B, T11> codec11, final Function<C, T11> getter11, final StreamCodec<? super B, T12> codec12, final Function<C, T12> getter12, final StreamCodec<? super B, T13> codec13, final Function<C, T13> getter13, final Function13<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.19
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input), codec6.decode(input), codec7.decode(input), codec8.decode(input), codec9.decode(input), codec10.decode(input), codec11.decode(input), codec12.decode(input), codec13.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
                codec6.encode(output, getter6.apply(value));
                codec7.encode(output, getter7.apply(value));
                codec8.encode(output, getter8.apply(value));
                codec9.encode(output, getter9.apply(value));
                codec10.encode(output, getter10.apply(value));
                codec11.encode(output, getter11.apply(value));
                codec12.encode(output, getter12.apply(value));
                codec13.encode(output, getter13.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14> StreamCodec<B, C> composite(final StreamCodec<? super B, T1> codec1, final Function<C, T1> getter1, final StreamCodec<? super B, T2> codec2, final Function<C, T2> getter2, final StreamCodec<? super B, T3> codec3, final Function<C, T3> getter3, final StreamCodec<? super B, T4> codec4, final Function<C, T4> getter4, final StreamCodec<? super B, T5> codec5, final Function<C, T5> getter5, final StreamCodec<? super B, T6> codec6, final Function<C, T6> getter6, final StreamCodec<? super B, T7> codec7, final Function<C, T7> getter7, final StreamCodec<? super B, T8> codec8, final Function<C, T8> getter8, final StreamCodec<? super B, T9> codec9, final Function<C, T9> getter9, final StreamCodec<? super B, T10> codec10, final Function<C, T10> getter10, final StreamCodec<? super B, T11> codec11, final Function<C, T11> getter11, final StreamCodec<? super B, T12> codec12, final Function<C, T12> getter12, final StreamCodec<? super B, T13> codec13, final Function<C, T13> getter13, final StreamCodec<? super B, T14> codec14, final Function<C, T14> getter14, final Function14<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, C> constructor) {
        return new StreamCodec<B, C>() { // from class: net.minecraft.network.codec.StreamCodec.20
            @Override // net.minecraft.network.codec.StreamDecoder
            public C decode(final B input) {
                return (C) constructor.apply(StreamCodec.this.decode(input), codec2.decode(input), codec3.decode(input), codec4.decode(input), codec5.decode(input), codec6.decode(input), codec7.decode(input), codec8.decode(input), codec9.decode(input), codec10.decode(input), codec11.decode(input), codec12.decode(input), codec13.decode(input), codec14.decode(input));
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final C value) {
                StreamCodec.this.encode(output, getter1.apply(value));
                codec2.encode(output, getter2.apply(value));
                codec3.encode(output, getter3.apply(value));
                codec4.encode(output, getter4.apply(value));
                codec5.encode(output, getter5.apply(value));
                codec6.encode(output, getter6.apply(value));
                codec7.encode(output, getter7.apply(value));
                codec8.encode(output, getter8.apply(value));
                codec9.encode(output, getter9.apply(value));
                codec10.encode(output, getter10.apply(value));
                codec11.encode(output, getter11.apply(value));
                codec12.encode(output, getter12.apply(value));
                codec13.encode(output, getter13.apply(value));
                codec14.encode(output, getter14.apply(value));
            }
        };
    }

    static <B, T> StreamCodec<B, T> recursive(final UnaryOperator<StreamCodec<B, T>> factory) {
        return new StreamCodec<B, T>() { // from class: net.minecraft.network.codec.StreamCodec.21
            private final Supplier<StreamCodec<B, T>> inner;

            {
                UnaryOperator unaryOperator = factory;
                this.inner = Suppliers.memoize(() -> {
                    return (StreamCodec) unaryOperator.apply(this);
                });
            }

            @Override // net.minecraft.network.codec.StreamDecoder
            public T decode(final B input) {
                return this.inner.get().decode(input);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final B output, final T value) {
                this.inner.get().encode(output, value);
            }
        };
    }

    /* JADX WARN: Multi-variable type inference failed */
    default <S extends B> StreamCodec<S, V> cast() {
        return this;
    }
}
