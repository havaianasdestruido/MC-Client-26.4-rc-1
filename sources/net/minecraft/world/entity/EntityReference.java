package net.minecraft.world.entity;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.UUIDLookup;
import net.minecraft.world.level.entity.UniquelyIdentifyable;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Contract;

/* loaded from: client (1).jar:net/minecraft/world/entity/EntityReference.class */
public final class EntityReference<StoredEntityType extends UniquelyIdentifyable> {
    private static final Codec<? extends EntityReference<?>> CODEC = UUIDUtil.CODEC.xmap(EntityReference::new, (v0) -> {
        return v0.getUUID();
    });
    private static final StreamCodec<ByteBuf, ? extends EntityReference<?>> STREAM_CODEC = UUIDUtil.STREAM_CODEC.map(EntityReference::new, (v0) -> {
        return v0.getUUID();
    });
    private Either<UUID, StoredEntityType> entity;

    public static <Type extends UniquelyIdentifyable> Codec<EntityReference<Type>> codec() {
        return (Codec<EntityReference<Type>>) CODEC;
    }

    public static <Type extends UniquelyIdentifyable> StreamCodec<ByteBuf, EntityReference<Type>> streamCodec() {
        return (StreamCodec<ByteBuf, EntityReference<Type>>) STREAM_CODEC;
    }

    private EntityReference(final StoredEntityType entity) {
        this.entity = Either.right(entity);
    }

    private EntityReference(final UUID uuid) {
        this.entity = Either.left(uuid);
    }

    @Contract("!null -> !null; null -> null")
    public static <T extends UniquelyIdentifyable> EntityReference<T> of(final T entity) {
        if (entity != null) {
            return new EntityReference<>(entity);
        }
        return null;
    }

    public static <T extends UniquelyIdentifyable> EntityReference<T> of(final UUID uuid) {
        return new EntityReference<>(uuid);
    }

    public UUID getUUID() {
        return (UUID) this.entity.map(uuid -> {
            return uuid;
        }, (v0) -> {
            return v0.getUUID();
        });
    }

    public StoredEntityType getEntity(final UUIDLookup<? extends UniquelyIdentifyable> lookup, final Class<StoredEntityType> clazz) {
        StoredEntityType resolved;
        Optional<StoredEntityType> stored = this.entity.right();
        if (stored.isPresent()) {
            StoredEntityType storedEntity = stored.get();
            if (storedEntity.isRemoved()) {
                this.entity = Either.left(storedEntity.getUUID());
            } else {
                return storedEntity;
            }
        }
        Optional<UUID> uuid = this.entity.left();
        if (uuid.isPresent() && (resolved = resolve(lookup.lookup(uuid.get()), clazz)) != null && !resolved.isRemoved()) {
            this.entity = Either.right(resolved);
            return resolved;
        }
        return null;
    }

    public StoredEntityType getEntity(final Level level, final Class<StoredEntityType> clazz) {
        if (Player.class.isAssignableFrom(clazz)) {
            Objects.requireNonNull(level);
            return getEntity(this::getPlayerInAnyDimension, clazz);
        }
        Objects.requireNonNull(level);
        return getEntity(this::getEntityInAnyDimension, clazz);
    }

    private StoredEntityType resolve(final UniquelyIdentifyable entity, final Class<StoredEntityType> clazz) {
        if (entity != null && clazz.isAssignableFrom(entity.getClass())) {
            return clazz.cast(entity);
        }
        return null;
    }

    public boolean matches(final StoredEntityType entity) {
        return getUUID().equals(entity.getUUID());
    }

    public void store(final ValueOutput output, final String key) {
        output.store(key, UUIDUtil.CODEC, getUUID());
    }

    public static void store(final EntityReference<?> reference, final ValueOutput output, final String key) {
        if (reference != null) {
            reference.store(output, key);
        }
    }

    public static <StoredEntityType extends UniquelyIdentifyable> StoredEntityType get(final EntityReference<StoredEntityType> reference, final Level level, final Class<StoredEntityType> clazz) {
        if (reference != null) {
            return reference.getEntity(level, clazz);
        }
        return null;
    }

    public static Entity getEntity(final EntityReference<Entity> reference, final Level level) {
        return (Entity) get(reference, level, Entity.class);
    }

    public static LivingEntity getLivingEntity(final EntityReference<LivingEntity> reference, final Level level) {
        return (LivingEntity) get(reference, level, LivingEntity.class);
    }

    public static Player getPlayer(final EntityReference<Player> reference, final Level level) {
        return (Player) get(reference, level, Player.class);
    }

    public static <StoredEntityType extends UniquelyIdentifyable> EntityReference<StoredEntityType> read(final ValueInput input, final String key) {
        return (EntityReference) input.read(key, codec()).orElse(null);
    }

    public static <StoredEntityType extends UniquelyIdentifyable> EntityReference<StoredEntityType> readWithOldOwnerConversion(final ValueInput input, final String key, final Level level) {
        Optional<UUID> uuid = input.read(key, UUIDUtil.CODEC);
        if (uuid.isPresent()) {
            return of(uuid.get());
        }
        return (EntityReference) input.getString(key).map(oldName -> {
            return OldUsersConverter.convertMobOwnerIfNecessary(level.getServer(), oldName);
        }).map(EntityReference::new).orElse(null);
    }

    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof EntityReference) {
            EntityReference<?> reference = (EntityReference) obj;
            if (getUUID().equals(reference.getUUID())) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return getUUID().hashCode();
    }
}
