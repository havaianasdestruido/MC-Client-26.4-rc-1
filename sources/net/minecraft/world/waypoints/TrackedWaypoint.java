package net.minecraft.world.waypoints;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.Vec3i;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.Waypoint;
import org.apache.commons.lang3.function.TriFunction;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/waypoints/TrackedWaypoint.class */
public abstract class TrackedWaypoint implements Waypoint {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final StreamCodec<ByteBuf, TrackedWaypoint> STREAM_CODEC = StreamCodec.ofMember((v0, v1) -> {
        v0.write(v1);
    }, TrackedWaypoint::read);
    protected final Either<UUID, String> identifier;
    private final Waypoint.Icon icon;
    private final Type type;

    /* loaded from: client (1).jar:net/minecraft/world/waypoints/TrackedWaypoint$Camera.class */
    public interface Camera {
        float yaw();

        Vec3 position();
    }

    /* loaded from: client (1).jar:net/minecraft/world/waypoints/TrackedWaypoint$PitchDirection.class */
    public enum PitchDirection {
        NONE,
        UP,
        DOWN
    }

    /* loaded from: client (1).jar:net/minecraft/world/waypoints/TrackedWaypoint$Projector.class */
    public interface Projector {
        Vec3 projectPointToScreen(final Vec3 point);

        double projectHorizonToScreen();
    }

    public abstract void update(final TrackedWaypoint other);

    public abstract void writeContents(final ByteBuf buf);

    public abstract double yawAngleToCamera(final Level level, final Camera camera, final PartialTickSupplier partialTickSupplier);

    public abstract PitchDirection pitchDirectionToCamera(Level level, Projector projector, final PartialTickSupplier partialTickSupplier);

    public abstract double distanceSquared(final Entity fromEntity);

    private TrackedWaypoint(final Either<UUID, String> identifier, final Waypoint.Icon icon, final Type type) {
        this.identifier = identifier;
        this.icon = icon;
        this.type = type;
    }

    public Either<UUID, String> id() {
        return this.identifier;
    }

    public void write(final ByteBuf buf) {
        FriendlyByteBuf byteBuf = new FriendlyByteBuf(buf);
        byteBuf.writeEither(this.identifier, UUIDUtil.STREAM_CODEC, (v0, v1) -> {
            v0.writeUtf(v1);
        });
        Waypoint.Icon.STREAM_CODEC.encode(byteBuf, this.icon);
        byteBuf.writeEnum(this.type);
        writeContents(buf);
    }

    private static TrackedWaypoint read(final ByteBuf buf) {
        FriendlyByteBuf byteBuf = new FriendlyByteBuf(buf);
        Either<UUID, String> identifier = byteBuf.readEither(UUIDUtil.STREAM_CODEC, (v0) -> {
            return v0.readUtf();
        });
        Waypoint.Icon icon = Waypoint.Icon.STREAM_CODEC.decode(byteBuf);
        Type type = (Type) byteBuf.readEnum(Type.class);
        return (TrackedWaypoint) type.constructor.apply(identifier, icon, byteBuf);
    }

    public static TrackedWaypoint setPosition(final UUID identifier, final Waypoint.Icon icon, final Vec3i position) {
        return new Vec3iWaypoint(identifier, icon, position);
    }

    public static TrackedWaypoint setChunk(final UUID identifier, final Waypoint.Icon icon, final ChunkPos chunk) {
        return new ChunkWaypoint(identifier, icon, chunk);
    }

    public static TrackedWaypoint setAzimuth(final UUID identifier, final Waypoint.Icon icon, final float angle) {
        return new AzimuthWaypoint(identifier, icon, angle);
    }

    public static TrackedWaypoint empty(final UUID identifier) {
        return new EmptyWaypoint(identifier);
    }

    public Waypoint.Icon icon() {
        return this.icon;
    }

    /* loaded from: client (1).jar:net/minecraft/world/waypoints/TrackedWaypoint$Type.class */
    private enum Type {
        EMPTY(EmptyWaypoint::new),
        VEC3I(Vec3iWaypoint::new),
        CHUNK(ChunkWaypoint::new),
        AZIMUTH(AzimuthWaypoint::new);
        
        private final TriFunction<Either<UUID, String>, Waypoint.Icon, FriendlyByteBuf, TrackedWaypoint> constructor;

        Type(final TriFunction constructor) {
            this.constructor = constructor;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/waypoints/TrackedWaypoint$EmptyWaypoint.class */
    private static class EmptyWaypoint extends TrackedWaypoint {
        private EmptyWaypoint(final Either<UUID, String> identifier, final Waypoint.Icon icon, final FriendlyByteBuf byteBuf) {
            super(identifier, icon, Type.EMPTY);
        }

        private EmptyWaypoint(final UUID identifier) {
            super(Either.left(identifier), Waypoint.Icon.NULL, Type.EMPTY);
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public void update(final TrackedWaypoint other) {
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public void writeContents(final ByteBuf buf) {
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public double yawAngleToCamera(final Level level, final Camera camera, final PartialTickSupplier partialTickSupplier) {
            return Double.NaN;
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public PitchDirection pitchDirectionToCamera(final Level level, final Projector projector, final PartialTickSupplier partialTickSupplier) {
            return PitchDirection.NONE;
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public double distanceSquared(final Entity fromEntity) {
            return Double.POSITIVE_INFINITY;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/waypoints/TrackedWaypoint$Vec3iWaypoint.class */
    private static class Vec3iWaypoint extends TrackedWaypoint {
        private Vec3i vector;

        public Vec3iWaypoint(final UUID identifier, final Waypoint.Icon icon, final Vec3i vector) {
            super(Either.left(identifier), icon, Type.VEC3I);
            this.vector = vector;
        }

        public Vec3iWaypoint(final Either<UUID, String> identifier, final Waypoint.Icon icon, final FriendlyByteBuf byteBuf) {
            super(identifier, icon, Type.VEC3I);
            this.vector = new Vec3i(byteBuf.readVarInt(), byteBuf.readVarInt(), byteBuf.readVarInt());
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public void update(final TrackedWaypoint other) {
            if (other instanceof Vec3iWaypoint) {
                Vec3iWaypoint vec3iWaypoint = (Vec3iWaypoint) other;
                this.vector = vec3iWaypoint.vector;
                return;
            }
            TrackedWaypoint.LOGGER.warn("Unsupported Waypoint update operation: {}", other.getClass());
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public void writeContents(final ByteBuf buf) {
            VarInt.write(buf, this.vector.getX());
            VarInt.write(buf, this.vector.getY());
            VarInt.write(buf, this.vector.getZ());
        }

        private Vec3 position(final Level level, final PartialTickSupplier partialTick) {
            Optional left = this.identifier.left();
            Objects.requireNonNull(level);
            return (Vec3) left.map(this::getEntity).map(e -> {
                if (e.blockPosition().distManhattan(this.vector) > 3) {
                    return null;
                }
                return e.getEyePosition(partialTick.apply(e));
            }).orElseGet(() -> {
                return Vec3.atCenterOf(this.vector);
            });
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public double yawAngleToCamera(final Level level, final Camera camera, final PartialTickSupplier partialTickSupplier) {
            Vec3 direction = camera.position().subtract(position(level, partialTickSupplier)).rotateClockwise90();
            float waypointAngle = ((float) Mth.atan2(direction.z(), direction.x())) * 57.295776f;
            return Mth.degreesDifference(camera.yaw(), waypointAngle);
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public PitchDirection pitchDirectionToCamera(final Level level, final Projector projector, final PartialTickSupplier partialTickSupplier) {
            Vec3 pointOnScreen = projector.projectPointToScreen(position(level, partialTickSupplier));
            boolean isBehindCamera = pointOnScreen.z > 1.0d;
            double yInFrontOfCamera = isBehindCamera ? -pointOnScreen.y : pointOnScreen.y;
            if (yInFrontOfCamera < -1.0d) {
                return PitchDirection.DOWN;
            }
            if (yInFrontOfCamera > 1.0d) {
                return PitchDirection.UP;
            }
            if (isBehindCamera) {
                if (pointOnScreen.y > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    return PitchDirection.UP;
                }
                if (pointOnScreen.y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    return PitchDirection.DOWN;
                }
            }
            return PitchDirection.NONE;
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public double distanceSquared(final Entity fromEntity) {
            return fromEntity.distanceToSqr(Vec3.atCenterOf(this.vector));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/waypoints/TrackedWaypoint$ChunkWaypoint.class */
    private static class ChunkWaypoint extends TrackedWaypoint {
        private ChunkPos chunkPos;

        public ChunkWaypoint(final UUID identifier, final Waypoint.Icon icon, final ChunkPos chunkPos) {
            super(Either.left(identifier), icon, Type.CHUNK);
            this.chunkPos = chunkPos;
        }

        public ChunkWaypoint(final Either<UUID, String> identifier, final Waypoint.Icon icon, final FriendlyByteBuf byteBuf) {
            super(identifier, icon, Type.CHUNK);
            this.chunkPos = new ChunkPos(byteBuf.readVarInt(), byteBuf.readVarInt());
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public void update(final TrackedWaypoint other) {
            if (other instanceof ChunkWaypoint) {
                ChunkWaypoint chunkWaypoint = (ChunkWaypoint) other;
                this.chunkPos = chunkWaypoint.chunkPos;
                return;
            }
            TrackedWaypoint.LOGGER.warn("Unsupported Waypoint update operation: {}", other.getClass());
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public void writeContents(final ByteBuf buf) {
            VarInt.write(buf, this.chunkPos.x());
            VarInt.write(buf, this.chunkPos.z());
        }

        private Vec3 position(final double positionY) {
            return Vec3.atCenterOf(this.chunkPos.getMiddleBlockPosition((int) positionY));
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public double yawAngleToCamera(final Level level, final Camera camera, final PartialTickSupplier partialTickSupplier) {
            Vec3 cameraPosition = camera.position();
            Vec3 direction = cameraPosition.subtract(position(cameraPosition.y())).rotateClockwise90();
            float waypointAngle = ((float) Mth.atan2(direction.z(), direction.x())) * 57.295776f;
            return Mth.degreesDifference(camera.yaw(), waypointAngle);
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public PitchDirection pitchDirectionToCamera(final Level level, final Projector projector, final PartialTickSupplier partialTickSupplier) {
            double onScreenHorizon = projector.projectHorizonToScreen();
            if (onScreenHorizon < -1.0d) {
                return PitchDirection.DOWN;
            }
            if (onScreenHorizon > 1.0d) {
                return PitchDirection.UP;
            }
            return PitchDirection.NONE;
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public double distanceSquared(final Entity fromEntity) {
            return fromEntity.distanceToSqr(Vec3.atCenterOf(this.chunkPos.getMiddleBlockPosition(fromEntity.getBlockY())));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/waypoints/TrackedWaypoint$AzimuthWaypoint.class */
    private static class AzimuthWaypoint extends TrackedWaypoint {
        private float angle;

        public AzimuthWaypoint(final UUID identifier, final Waypoint.Icon icon, final float angle) {
            super(Either.left(identifier), icon, Type.AZIMUTH);
            this.angle = angle;
        }

        public AzimuthWaypoint(final Either<UUID, String> identifier, final Waypoint.Icon icon, final FriendlyByteBuf byteBuf) {
            super(identifier, icon, Type.AZIMUTH);
            this.angle = byteBuf.readFloat();
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public void update(final TrackedWaypoint other) {
            if (other instanceof AzimuthWaypoint) {
                AzimuthWaypoint azimuthWaypoint = (AzimuthWaypoint) other;
                this.angle = azimuthWaypoint.angle;
                return;
            }
            TrackedWaypoint.LOGGER.warn("Unsupported Waypoint update operation: {}", other.getClass());
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public void writeContents(final ByteBuf buf) {
            buf.writeFloat(this.angle);
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public double yawAngleToCamera(final Level level, final Camera camera, final PartialTickSupplier partialTickSupplier) {
            return Mth.degreesDifference(camera.yaw(), this.angle * 57.295776f);
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public PitchDirection pitchDirectionToCamera(final Level level, final Projector projector, final PartialTickSupplier partialTickSupplier) {
            double horizon = projector.projectHorizonToScreen();
            if (horizon < -1.0d) {
                return PitchDirection.DOWN;
            }
            if (horizon > 1.0d) {
                return PitchDirection.UP;
            }
            return PitchDirection.NONE;
        }

        @Override // net.minecraft.world.waypoints.TrackedWaypoint
        public double distanceSquared(final Entity fromEntity) {
            return Double.POSITIVE_INFINITY;
        }
    }
}
