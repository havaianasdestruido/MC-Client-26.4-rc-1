package net.minecraft.world.level.storage.loot;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootParams.class */
public class LootParams {
    private final ServerLevel level;
    private final ContextMap params;
    private final Map<Identifier, DynamicDrop> dynamicDrops;
    private final float luck;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootParams$DynamicDrop.class */
    public interface DynamicDrop {
        void add(Consumer<ItemStack> output);
    }

    public LootParams(final ServerLevel level, final ContextMap params, final Map<Identifier, DynamicDrop> dynamicDrops, final float luck) {
        this.level = level;
        this.params = params;
        this.dynamicDrops = dynamicDrops;
        this.luck = luck;
    }

    public ServerLevel getLevel() {
        return this.level;
    }

    public ContextMap contextMap() {
        return this.params;
    }

    public void addDynamicDrops(final Identifier location, final Consumer<ItemStack> output) {
        DynamicDrop dynamicDrop = this.dynamicDrops.get(location);
        if (dynamicDrop != null) {
            dynamicDrop.add(output);
        }
    }

    public float getLuck() {
        return this.luck;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootParams$Builder.class */
    public static class Builder {
        private final ServerLevel level;
        private final ContextMap.Builder params = ContextMap.builder();
        private final Map<Identifier, DynamicDrop> dynamicDrops = new HashMap();
        private float luck;

        public Builder(final ServerLevel level) {
            this.level = level;
        }

        public ServerLevel getLevel() {
            return this.level;
        }

        public <T> Builder withParameter(final ContextKey<T> param, final T value) {
            this.params.set(param, value);
            return this;
        }

        public <T> Builder withOptionalParameter(final ContextKey<T> param, final T value) {
            this.params.set(param, value);
            return this;
        }

        public <T> T getParameter(final ContextKey<T> param) {
            T value = (T) this.params.get(param);
            if (value == null) {
                throw new NoSuchElementException(param.name().toString());
            }
            return value;
        }

        public <T> T getOptionalParameter(final ContextKey<T> param) {
            return (T) this.params.get(param);
        }

        public Builder withDynamicDrop(final Identifier location, final DynamicDrop dynamicDrop) {
            DynamicDrop prev = this.dynamicDrops.put(location, dynamicDrop);
            if (prev != null) {
                throw new IllegalStateException("Duplicated dynamic drop '" + String.valueOf(this.dynamicDrops) + "'");
            }
            return this;
        }

        public Builder withLuck(final float luck) {
            this.luck = luck;
            return this;
        }

        public LootParams create(final ContextKeySet contextKeySet) {
            ContextMap keySet = this.params.buildAndValidate(contextKeySet);
            return new LootParams(this.level, keySet, this.dynamicDrops, this.luck);
        }
    }
}
