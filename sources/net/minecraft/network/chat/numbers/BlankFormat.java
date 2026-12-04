package net.minecraft.network.chat.numbers;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/network/chat/numbers/BlankFormat.class */
public class BlankFormat implements NumberFormat {
    public static final BlankFormat INSTANCE = new BlankFormat();
    public static final NumberFormatType<BlankFormat> TYPE = new NumberFormatType<BlankFormat>() { // from class: net.minecraft.network.chat.numbers.BlankFormat.1
        private static final MapCodec<BlankFormat> CODEC = MapCodec.unit(BlankFormat.INSTANCE);
        private static final StreamCodec<RegistryFriendlyByteBuf, BlankFormat> STREAM_CODEC = StreamCodec.unit(BlankFormat.INSTANCE);

        @Override // net.minecraft.network.chat.numbers.NumberFormatType
        public MapCodec<BlankFormat> mapCodec() {
            return CODEC;
        }

        @Override // net.minecraft.network.chat.numbers.NumberFormatType
        public StreamCodec<RegistryFriendlyByteBuf, BlankFormat> streamCodec() {
            return STREAM_CODEC;
        }
    };

    private BlankFormat() {
    }

    @Override // net.minecraft.network.chat.numbers.NumberFormat
    public MutableComponent format(final int value) {
        return Component.empty();
    }

    @Override // net.minecraft.network.chat.numbers.NumberFormat
    public NumberFormatType<BlankFormat> type() {
        return TYPE;
    }
}
