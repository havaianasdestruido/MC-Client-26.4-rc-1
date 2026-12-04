package net.minecraft.world.entity.variant;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/variant/VariantUtils.class */
public class VariantUtils {
    public static final String TAG_VARIANT = "variant";

    public static <T> Holder<T> getDefaultOrAny(final RegistryAccess registryAccess, final ResourceKey<T> id) {
        Registry<T> registry = registryAccess.lookupOrThrow((ResourceKey) id.registryKey());
        Optional<Holder.Reference<T>> optional = registry.get(id);
        Objects.requireNonNull(registry);
        return (Holder) optional.or(this::getAny).orElseThrow();
    }

    public static <T> Holder<T> getAny(final RegistryAccess registryAccess, final ResourceKey<? extends Registry<T>> registryId) {
        return (Holder) registryAccess.lookupOrThrow((ResourceKey) registryId).getAny().orElseThrow();
    }

    public static <T> void writeVariant(final ValueOutput output, final Holder<T> holder) {
        holder.unwrapKey().ifPresent(k -> {
            output.store(TAG_VARIANT, Identifier.CODEC, k.identifier());
        });
    }

    public static <T> Optional<Holder<T>> readVariant(final ValueInput input, final ResourceKey<? extends Registry<T>> registryId) {
        Optional map = input.read(TAG_VARIANT, Identifier.CODEC).map(id -> {
            return ResourceKey.create(registryId, id);
        });
        HolderGetter.Provider lookup = input.lookup();
        Objects.requireNonNull(lookup);
        return map.flatMap(this::get);
    }

    public static <T extends PriorityProvider<SpawnContext, ?>> Optional<Holder.Reference<T>> selectVariantToSpawn(final SpawnContext context, final ResourceKey<Registry<T>> variantRegistry) {
        ServerLevelAccessor level = context.level();
        return PriorityProvider.pick(level.registryAccess().lookupOrThrow((ResourceKey) variantRegistry).listElements(), (v0) -> {
            return v0.value();
        }, level.getRandom(), context);
    }
}
