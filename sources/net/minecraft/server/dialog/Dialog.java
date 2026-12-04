package net.minecraft.server.dialog;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.dialog.action.Action;
import net.minecraft.util.ExtraCodecs;

/* loaded from: client (1).jar:net/minecraft/server/dialog/Dialog.class */
public interface Dialog {
    public static final Codec<Integer> WIDTH_CODEC = ExtraCodecs.intRange(1, 1024);
    public static final Codec<Dialog> DIRECT_CODEC = BuiltInRegistries.DIALOG_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });
    public static final Codec<Holder<Dialog>> CODEC = RegistryCodecs.holder(Registries.DIALOG, DIRECT_CODEC);
    public static final Codec<HolderSet<Dialog>> LIST_CODEC = RegistryCodecs.holderSet(Registries.DIALOG, DIRECT_CODEC);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Dialog>> STREAM_CODEC = ByteBufCodecs.holder(Registries.DIALOG, ByteBufCodecs.fromCodecWithRegistriesTrusted(DIRECT_CODEC));
    public static final StreamCodec<ByteBuf, Dialog> CONTEXT_FREE_STREAM_CODEC = ByteBufCodecs.fromCodecTrusted(DIRECT_CODEC);

    CommonDialogData common();

    MapCodec<? extends Dialog> codec();

    Optional<Action> onCancel();
}
