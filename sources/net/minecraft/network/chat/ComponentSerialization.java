package net.minecraft.network.chat;

import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapEncoder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.ObjectContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.Display;

/* loaded from: client (1).jar:net/minecraft/network/chat/ComponentSerialization.class */
public class ComponentSerialization {
    public static final Codec<Component> CODEC = Codec.recursive("Component", ComponentSerialization::createCodec);
    public static final StreamCodec<RegistryFriendlyByteBuf, Component> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Component>> OPTIONAL_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs::optional);
    public static final StreamCodec<RegistryFriendlyByteBuf, Component> TRUSTED_STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistriesTrusted(CODEC);
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Component>> TRUSTED_OPTIONAL_STREAM_CODEC = TRUSTED_STREAM_CODEC.apply(ByteBufCodecs::optional);
    public static final StreamCodec<ByteBuf, Component> TRUSTED_CONTEXT_FREE_STREAM_CODEC = ByteBufCodecs.fromCodecTrusted(CODEC);

    public static Codec<Component> flatRestrictedCodec(final int maxFlatSize) {
        return new Codec<Component>() { // from class: net.minecraft.network.chat.ComponentSerialization.1
            public /* bridge */ /* synthetic */ DataResult encode(final Object input, final DynamicOps ops, final Object prefix) {
                return encode((Component) input, (DynamicOps<DynamicOps>) ops, (DynamicOps) prefix);
            }

            public <T> DataResult<Pair<Component, T>> decode(final DynamicOps<T> ops, final T input) {
                DataResult decode = ComponentSerialization.CODEC.decode(ops, input);
                int i = maxFlatSize;
                return decode.flatMap(pair -> {
                    if (isTooLarge(ops, (Component) pair.getFirst())) {
                        return DataResult.error(() -> {
                            return "Component was too large: greater than max size " + i;
                        });
                    }
                    return DataResult.success(pair);
                });
            }

            public <T> DataResult<T> encode(final Component input, final DynamicOps<T> ops, final T prefix) {
                return ComponentSerialization.CODEC.encodeStart(ops, input);
            }

            private <T> boolean isTooLarge(final DynamicOps<T> ops, final Component input) {
                DataResult<JsonElement> json = ComponentSerialization.CODEC.encodeStart(asJsonOps(ops), input);
                return json.isSuccess() && GsonHelper.encodesLongerThan((JsonElement) json.getOrThrow(), maxFlatSize);
            }

            private static <T> DynamicOps<JsonElement> asJsonOps(final DynamicOps<T> ops) {
                if (ops instanceof RegistryOps) {
                    RegistryOps<T> registryOps = (RegistryOps) ops;
                    return registryOps.withParent(JsonOps.INSTANCE);
                }
                return JsonOps.INSTANCE;
            }
        };
    }

    private static MutableComponent createFromList(final List<Component> list) {
        MutableComponent result = list.get(0).copy();
        for (int i = 1; i < list.size(); i++) {
            result.append(list.get(i));
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/network/chat/ComponentSerialization$StrictEither.class */
    public static class StrictEither<T> extends MapCodec<T> {
        private final String typeFieldName;
        private final MapCodec<T> typed;
        private final MapCodec<T> fuzzy;

        public StrictEither(final String typeFieldName, final MapCodec<T> typed, final MapCodec<T> fuzzy) {
            this.typeFieldName = typeFieldName;
            this.typed = typed;
            this.fuzzy = fuzzy;
        }

        public <O> DataResult<T> decode(final DynamicOps<O> ops, final MapLike<O> input) {
            if (input.get(this.typeFieldName) != null) {
                return this.typed.decode(ops, input);
            }
            return this.fuzzy.decode(ops, input);
        }

        public <O> RecordBuilder<O> encode(final T input, final DynamicOps<O> ops, final RecordBuilder<O> prefix) {
            return this.fuzzy.encode(input, ops, prefix);
        }

        public <T1> Stream<T1> keys(final DynamicOps<T1> ops) {
            return Stream.concat(this.typed.keys(ops), this.fuzzy.keys(ops)).distinct();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/network/chat/ComponentSerialization$FuzzyCodec.class */
    public static class FuzzyCodec<T> extends MapCodec<T> {
        private final Collection<MapCodec<? extends T>> codecs;
        private final Function<T, ? extends MapEncoder<? extends T>> encoderGetter;

        public FuzzyCodec(final Collection<MapCodec<? extends T>> codecs, final Function<T, ? extends MapEncoder<? extends T>> encoderGetter) {
            this.codecs = codecs;
            this.encoderGetter = encoderGetter;
        }

        public <S> DataResult<T> decode(final DynamicOps<S> ops, final MapLike<S> input) {
            for (MapDecoder<? extends T> codec : this.codecs) {
                DataResult<T> decode = codec.decode(ops, input);
                if (decode.result().isPresent()) {
                    return decode;
                }
            }
            return DataResult.error(() -> {
                return "No matching codec found";
            });
        }

        public <S> RecordBuilder<S> encode(final T input, final DynamicOps<S> ops, final RecordBuilder<S> prefix) {
            return this.encoderGetter.apply(input).encode(input, ops, prefix);
        }

        public <S> Stream<S> keys(final DynamicOps<S> ops) {
            return this.codecs.stream().flatMap(c -> {
                return c.keys(ops);
            }).distinct();
        }

        public String toString() {
            return "FuzzyCodec[" + String.valueOf(this.codecs) + "]";
        }
    }

    public static <T> MapCodec<T> createLegacyComponentMatcher(final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends T>> types, final Function<T, MapCodec<? extends T>> codecGetter, final String typeFieldName) {
        MapCodec<T> compactCodec = new FuzzyCodec<>(types.values(), codecGetter);
        MapCodec<T> discriminatorCodec = types.codec(Codec.STRING).dispatchMap(typeFieldName, codecGetter, c -> {
            return c;
        });
        MapCodec<T> contentsCodec = new StrictEither<>(typeFieldName, discriminatorCodec, compactCodec);
        return ExtraCodecs.orCompressed(contentsCodec, discriminatorCodec);
    }

    private static Codec<Component> createCodec(final Codec<Component> topSerializer) {
        ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ComponentContents>> contentTypes = new ExtraCodecs.LateBoundIdMapper<>();
        bootstrap(contentTypes);
        MapCodec<ComponentContents> compressedContentsCodec = createLegacyComponentMatcher(contentTypes, (v0) -> {
            return v0.codec();
        }, ChunkRegionIoEvent.Fields.TYPE);
        Codec<Component> fullCodec = RecordCodecBuilder.create(i -> {
            return i.group(compressedContentsCodec.forGetter((v0) -> {
                return v0.getContents();
            }), ExtraCodecs.nonEmptyList(topSerializer.listOf()).optionalFieldOf("extra", List.of()).forGetter((v0) -> {
                return v0.getSiblings();
            }), Style.Serializer.MAP_CODEC.forGetter((v0) -> {
                return v0.getStyle();
            })).apply(i, MutableComponent::new);
        });
        return Codec.either(Codec.either(Codec.STRING, ExtraCodecs.nonEmptyList(topSerializer.listOf())), fullCodec).xmap(specialOrComponent -> {
            return (Component) specialOrComponent.map(special -> {
                return (Component) special.map(Component::literal, ComponentSerialization::createFromList);
            }, c -> {
                return c;
            });
        }, component -> {
            String text = component.tryCollapseToString();
            return text != null ? Either.left(Either.left(text)) : Either.right(component);
        });
    }

    private static void bootstrap(final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ComponentContents>> contentTypes) {
        contentTypes.put(Display.TextDisplay.TAG_TEXT, PlainTextContents.MAP_CODEC);
        contentTypes.put("translatable", TranslatableContents.MAP_CODEC);
        contentTypes.put("keybind", KeybindContents.MAP_CODEC);
        contentTypes.put("score", ScoreContents.MAP_CODEC);
        contentTypes.put("selector", SelectorContents.MAP_CODEC);
        contentTypes.put("nbt", NbtContents.MAP_CODEC);
        contentTypes.put("object", ObjectContents.MAP_CODEC);
    }
}
