package net.minecraft.world.level.gameevent;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/gameevent/EntityPositionSource.class */
public class EntityPositionSource implements PositionSource {
    public static final MapCodec<EntityPositionSource> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(UUIDUtil.CODEC.fieldOf("source_entity").forGetter((v0) -> {
            return v0.getUuid();
        }), Codec.FLOAT.optionalFieldOf("y_offset", Float.valueOf(0.0f)).forGetter(o -> {
            return Float.valueOf(o.yOffset);
        })).apply(i, uuid, offset -> {
            return new EntityPositionSource(Either.right(Either.left(uuid)), offset.floatValue());
        });
    });
    public static final StreamCodec<ByteBuf, EntityPositionSource> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, (v0) -> {
        return v0.getId();
    }, ByteBufCodecs.FLOAT, o -> {
        return Float.valueOf(o.yOffset);
    }, id, offset -> {
        return new EntityPositionSource(Either.right(Either.right(id)), offset.floatValue());
    });
    private Either<Entity, Either<UUID, Integer>> entityOrUuidOrId;
    private final float yOffset;

    public EntityPositionSource(final Entity entity, final float yOffset) {
        this(Either.left(entity), yOffset);
    }

    private EntityPositionSource(final Either<Entity, Either<UUID, Integer>> entityOrUuidOrId, final float yOffset) {
        this.entityOrUuidOrId = entityOrUuidOrId;
        this.yOffset = yOffset;
    }

    @Override // net.minecraft.world.level.gameevent.PositionSource
    public Optional<Vec3> getPosition(final Level level) {
        if (this.entityOrUuidOrId.left().isEmpty()) {
            resolveEntity(level);
        }
        return this.entityOrUuidOrId.left().map(entity -> {
            return entity.position().add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.yOffset, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        });
    }

    private void resolveEntity(final Level level) {
        ((Optional) this.entityOrUuidOrId.map((v0) -> {
            return Optional.of(v0);
        }, uuidOrId -> {
            Function function = uuid -> {
                if (level instanceof ServerLevel) {
                    ServerLevel serverLevel = (ServerLevel) level;
                    return serverLevel.getEntity(uuid);
                }
                return null;
            };
            Objects.requireNonNull(level);
            return Optional.ofNullable((Entity) uuidOrId.map(function, (v1) -> {
                return r2.getEntity(v1);
            }));
        })).ifPresent(entity -> {
            this.entityOrUuidOrId = Either.left(entity);
        });
    }

    public UUID getUuid() {
        return (UUID) this.entityOrUuidOrId.map((v0) -> {
            return v0.getUUID();
        }, uuidOrId -> {
            return (UUID) uuidOrId.map(Function.identity(), id -> {
                throw new RuntimeException("Unable to get entityId from uuid");
            });
        });
    }

    private int getId() {
        return ((Integer) this.entityOrUuidOrId.map((v0) -> {
            return v0.getId();
        }, uuidOrId -> {
            return (Integer) uuidOrId.map(uuid -> {
                throw new IllegalStateException("Unable to get entityId from uuid");
            }, Function.identity());
        })).intValue();
    }

    @Override // net.minecraft.world.level.gameevent.PositionSource
    public PositionSourceType<EntityPositionSource> getType() {
        return PositionSourceType.ENTITY;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/gameevent/EntityPositionSource$Type.class */
    public static class Type implements PositionSourceType<EntityPositionSource> {
        @Override // net.minecraft.world.level.gameevent.PositionSourceType
        public MapCodec<EntityPositionSource> codec() {
            return EntityPositionSource.CODEC;
        }

        @Override // net.minecraft.world.level.gameevent.PositionSourceType
        public StreamCodec<? super RegistryFriendlyByteBuf, EntityPositionSource> streamCodec() {
            return EntityPositionSource.STREAM_CODEC;
        }
    }
}
