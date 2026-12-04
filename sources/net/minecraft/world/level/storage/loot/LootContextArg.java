package net.minecraft.world.level.storage.loot;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootContextArg.class */
public interface LootContextArg<R> {
    public static final Codec<LootContextArg<Object>> ENTITY_OR_BLOCK = createArgCodec(builder -> {
        return builder.anyOf(LootContext.EntityTarget.values()).anyOf(LootContext.BlockEntityTarget.values());
    });

    R get(LootContext context);

    ContextKey<?> contextParam();

    /* JADX WARN: Multi-variable type inference failed */
    static <U> LootContextArg<U> cast(final LootContextArg<? extends U> original) {
        return original;
    }

    static <R> LootContextArg<R> of(final ContextKey<? extends R> contextParam) {
        return () -> {
            return contextParam;
        };
    }

    static <R> Codec<LootContextArg<R>> createArgCodec(final UnaryOperator<ArgCodecBuilder<R>> consumer) {
        return ((ArgCodecBuilder) consumer.apply(new ArgCodecBuilder<>())).build();
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootContextArg$Getter.class */
    public interface Getter<T, R> extends LootContextArg<R> {
        R get(T value);

        @Override // net.minecraft.world.level.storage.loot.LootContextArg
        ContextKey<? extends T> contextParam();

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.world.level.storage.loot.LootContextArg
        default R get(final LootContext context) {
            Object optional = context.getOptional(contextParam());
            if (optional != null) {
                return (R) get((Getter<T, R>) optional);
            }
            return null;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootContextArg$SimpleGetter.class */
    public interface SimpleGetter<T> extends LootContextArg<T> {
        @Override // net.minecraft.world.level.storage.loot.LootContextArg
        ContextKey<? extends T> contextParam();

        @Override // net.minecraft.world.level.storage.loot.LootContextArg
        default T get(final LootContext context) {
            return (T) context.getOptional(contextParam());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootContextArg$ArgCodecBuilder.class */
    public static final class ArgCodecBuilder<R> {
        private final ExtraCodecs.LateBoundIdMapper<String, LootContextArg<R>> sources = new ExtraCodecs.LateBoundIdMapper<>();

        private ArgCodecBuilder() {
        }

        public <T> ArgCodecBuilder<R> anyOf(final T[] targets, final Function<T, String> nameGetter, final Function<T, ? extends LootContextArg<R>> argFactory) {
            for (T target : targets) {
                this.sources.put(nameGetter.apply(target), argFactory.apply(target));
            }
            return this;
        }

        public <T extends StringRepresentable> ArgCodecBuilder<R> anyOf(final T[] targets, final Function<T, ? extends LootContextArg<R>> argFactory) {
            return anyOf(targets, (v0) -> {
                return v0.getSerializedName();
            }, argFactory);
        }

        public <T extends StringRepresentable & LootContextArg<? extends R>> ArgCodecBuilder<R> anyOf(final T[] targets) {
            return anyOf(targets, x$0 -> {
                return LootContextArg.cast((LootContextArg) x$0);
            });
        }

        public ArgCodecBuilder<R> anyEntity(final Function<? super ContextKey<? extends Entity>, ? extends LootContextArg<R>> function) {
            return anyOf(LootContext.EntityTarget.values(), target -> {
                return (LootContextArg) function.apply(target.contextParam());
            });
        }

        public ArgCodecBuilder<R> anyBlockEntity(final Function<? super ContextKey<? extends BlockEntity>, ? extends LootContextArg<R>> function) {
            return anyOf(LootContext.BlockEntityTarget.values(), target -> {
                return (LootContextArg) function.apply(target.contextParam());
            });
        }

        public ArgCodecBuilder<R> anyItemStack(final Function<? super ContextKey<? extends ItemInstance>, ? extends LootContextArg<R>> function) {
            return anyOf(LootContext.ItemStackTarget.values(), target -> {
                return (LootContextArg) function.apply(target.contextParam());
            });
        }

        public ArgCodecBuilder<R> or(final String name, final LootContextArg<R> arg) {
            this.sources.put(name, arg);
            return this;
        }

        private Codec<LootContextArg<R>> build() {
            return this.sources.codec(Codec.STRING);
        }
    }
}
