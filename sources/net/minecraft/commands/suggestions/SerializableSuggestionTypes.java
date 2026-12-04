package net.minecraft.commands.suggestions;

import com.mojang.serialization.Codec;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/commands/suggestions/SerializableSuggestionTypes.class */
public class SerializableSuggestionTypes {
    public static final Codec<SerializableCustomSuggestion> CODEC = BuiltInRegistries.COMMAND_SUGGESTION_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.codec();
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, SerializableCustomSuggestion> STREAM_CODEC = ByteBufCodecs.registry(Registries.COMMAND_SUGGESTION_TYPE).dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.streamCodec();
    });

    public static void bootstrap(final WritableRegistry<SerializableCustomSuggestion.Type<?>> registry) {
        Registry.register((WritableRegistry<? super SerializableCustomSuggestion.Type<AskServer>>) registry, "ask_server", AskServer.TYPE);
        Registry.register((WritableRegistry<? super SerializableCustomSuggestion.Type<SuggestAvailableSounds>>) registry, "available_sounds", SuggestAvailableSounds.TYPE);
        Registry.register((WritableRegistry<? super SerializableCustomSuggestion.Type<SuggestSummonableEntities>>) registry, "summonable_entities", SuggestSummonableEntities.TYPE);
        Registry.register((WritableRegistry<? super SerializableCustomSuggestion.Type<SuggestPostEffects>>) registry, "post_effects", SuggestPostEffects.TYPE);
        Registry.register((WritableRegistry<? super SerializableCustomSuggestion.Type<SuggestLiteralString>>) registry, "literal", SuggestLiteralString.TYPE);
    }
}
