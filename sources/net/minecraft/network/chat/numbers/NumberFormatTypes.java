package net.minecraft.network.chat.numbers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/network/chat/numbers/NumberFormatTypes.class */
public class NumberFormatTypes {
    public static final MapCodec<NumberFormat> MAP_CODEC = BuiltInRegistries.NUMBER_FORMAT_TYPE.byNameCodec().dispatchMap((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.mapCodec();
    });
    public static final Codec<NumberFormat> CODEC = MAP_CODEC.codec();
    public static final StreamCodec<RegistryFriendlyByteBuf, NumberFormat> STREAM_CODEC = ByteBufCodecs.registry(Registries.NUMBER_FORMAT_TYPE).dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.streamCodec();
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<NumberFormat>> OPTIONAL_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs::optional);

    public static void bootstrap(final WritableRegistry<NumberFormatType<?>> registry) {
        Registry.register((WritableRegistry<? super NumberFormatType<BlankFormat>>) registry, "blank", BlankFormat.TYPE);
        Registry.register((WritableRegistry<? super NumberFormatType<StyledFormat>>) registry, "styled", StyledFormat.TYPE);
        Registry.register((WritableRegistry<? super NumberFormatType<FixedFormat>>) registry, "fixed", FixedFormat.TYPE);
    }
}
