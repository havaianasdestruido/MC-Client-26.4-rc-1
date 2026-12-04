package net.minecraft.world.level.border;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/border/WorldBorder.class */
public class WorldBorder extends SavedData {
    public static final double MAX_SIZE = 5.9999968E7d;
    public static final double MAX_CENTER_COORDINATE = 2.9999984E7d;
    public static final Codec<WorldBorder> CODEC = Settings.CODEC.xmap(WorldBorder::new, Settings::new);
    public static final SavedDataType<WorldBorder> TYPE = new SavedDataType<>(Identifier.withDefaultNamespace("world_border"), WorldBorder::new, CODEC, DataFixTypes.SAVED_DATA_WORLD_BORDER);
    private final Settings settings;
    private boolean initialized;
    private final List<BorderChangeListener> listeners;
    private double damagePerBlock;
    private double safeZone;
    private int warningTime;
    private int warningBlocks;
    private double centerX;
    private double centerZ;
    private int absoluteMaxSize;
    private BorderExtent extent;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/border/WorldBorder$BorderExtent.class */
    public interface BorderExtent {
        double getMinX(final float deltaPartialTick);

        double getMaxX(final float deltaPartialTick);

        double getMinZ(final float deltaPartialTick);

        double getMaxZ(final float deltaPartialTick);

        double getSize();

        double getLerpSpeed();

        long getLerpTime();

        double getLerpTarget();

        BorderStatus getStatus();

        void onAbsoluteMaxSizeChange();

        void onCenterChange();

        BorderExtent update();

        VoxelShape getCollisionShape();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/border/WorldBorder$MovingBorderExtent.class */
    public class MovingBorderExtent implements BorderExtent {
        private final double from;
        private final double to;
        private final long lerpEnd;
        private final long lerpBegin;
        private final double lerpDuration;
        private long lerpProgress;
        private double size;
        private double previousSize;
        final /* synthetic */ WorldBorder this$0;

        private MovingBorderExtent(final WorldBorder this$0, final double from, final double to, final long duration, final long gameTime) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.from = from;
            this.to = to;
            this.lerpDuration = duration;
            this.lerpProgress = duration;
            this.lerpBegin = gameTime;
            this.lerpEnd = this.lerpBegin + duration;
            double size = calculateSize();
            this.size = size;
            this.previousSize = size;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getMinX(final float deltaPartialTick) {
            return Math.clamp(this.this$0.getCenterX() - (Mth.lerp(deltaPartialTick, getPreviousSize(), getSize()) / 2.0d), -this.this$0.absoluteMaxSize, this.this$0.absoluteMaxSize);
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getMinZ(final float deltaPartialTick) {
            return Math.clamp(this.this$0.getCenterZ() - (Mth.lerp(deltaPartialTick, getPreviousSize(), getSize()) / 2.0d), -this.this$0.absoluteMaxSize, this.this$0.absoluteMaxSize);
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getMaxX(final float deltaPartialTick) {
            return Math.clamp(this.this$0.getCenterX() + (Mth.lerp(deltaPartialTick, getPreviousSize(), getSize()) / 2.0d), -this.this$0.absoluteMaxSize, this.this$0.absoluteMaxSize);
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getMaxZ(final float deltaPartialTick) {
            return Math.clamp(this.this$0.getCenterZ() + (Mth.lerp(deltaPartialTick, getPreviousSize(), getSize()) / 2.0d), -this.this$0.absoluteMaxSize, this.this$0.absoluteMaxSize);
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getSize() {
            return this.size;
        }

        public double getPreviousSize() {
            return this.previousSize;
        }

        private double calculateSize() {
            double progress = (this.lerpDuration - this.lerpProgress) / this.lerpDuration;
            return progress < 1.0d ? Mth.lerp(progress, this.from, this.to) : this.to;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getLerpSpeed() {
            return Math.abs(this.from - this.to) / (this.lerpEnd - this.lerpBegin);
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public long getLerpTime() {
            return this.lerpProgress;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getLerpTarget() {
            return this.to;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public BorderStatus getStatus() {
            return this.to < this.from ? BorderStatus.SHRINKING : BorderStatus.GROWING;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public void onCenterChange() {
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public void onAbsoluteMaxSizeChange() {
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public BorderExtent update() {
            this.lerpProgress--;
            this.previousSize = this.size;
            this.size = calculateSize();
            this.this$0.setDirty();
            if (this.lerpProgress <= 0) {
                return new StaticBorderExtent(this.this$0, this.to);
            }
            return this;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public VoxelShape getCollisionShape() {
            return Shapes.join(Shapes.INFINITY, Shapes.box(Math.floor(getMinX(0.0f)), Double.NEGATIVE_INFINITY, Math.floor(getMinZ(0.0f)), Math.ceil(getMaxX(0.0f)), Double.POSITIVE_INFINITY, Math.ceil(getMaxZ(0.0f))), BooleanOp.ONLY_FIRST);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/border/WorldBorder$StaticBorderExtent.class */
    public class StaticBorderExtent implements BorderExtent {
        private final double size;
        private double minX;
        private double minZ;
        private double maxX;
        private double maxZ;
        private VoxelShape shape;
        final /* synthetic */ WorldBorder this$0;

        public StaticBorderExtent(final WorldBorder this$0, final double size) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.size = size;
            updateBox();
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getMinX(final float deltaPartialTick) {
            return this.minX;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getMaxX(final float deltaPartialTick) {
            return this.maxX;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getMinZ(final float deltaPartialTick) {
            return this.minZ;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getMaxZ(final float deltaPartialTick) {
            return this.maxZ;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getSize() {
            return this.size;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public BorderStatus getStatus() {
            return BorderStatus.STATIONARY;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getLerpSpeed() {
            return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public long getLerpTime() {
            return 0L;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public double getLerpTarget() {
            return this.size;
        }

        private void updateBox() {
            this.minX = Math.clamp(this.this$0.getCenterX() - (this.size / 2.0d), -this.this$0.absoluteMaxSize, this.this$0.absoluteMaxSize);
            this.minZ = Math.clamp(this.this$0.getCenterZ() - (this.size / 2.0d), -this.this$0.absoluteMaxSize, this.this$0.absoluteMaxSize);
            this.maxX = Math.clamp(this.this$0.getCenterX() + (this.size / 2.0d), -this.this$0.absoluteMaxSize, this.this$0.absoluteMaxSize);
            this.maxZ = Math.clamp(this.this$0.getCenterZ() + (this.size / 2.0d), -this.this$0.absoluteMaxSize, this.this$0.absoluteMaxSize);
            this.shape = Shapes.join(Shapes.INFINITY, Shapes.box(Math.floor(getMinX(0.0f)), Double.NEGATIVE_INFINITY, Math.floor(getMinZ(0.0f)), Math.ceil(getMaxX(0.0f)), Double.POSITIVE_INFINITY, Math.ceil(getMaxZ(0.0f))), BooleanOp.ONLY_FIRST);
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public void onAbsoluteMaxSizeChange() {
            updateBox();
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public void onCenterChange() {
            updateBox();
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public BorderExtent update() {
            return this;
        }

        @Override // net.minecraft.world.level.border.WorldBorder.BorderExtent
        public VoxelShape getCollisionShape() {
            return this.shape;
        }
    }

    public WorldBorder() {
        this(Settings.DEFAULT);
    }

    public WorldBorder(final Settings settings) {
        this.listeners = new ArrayList();
        this.damagePerBlock = 0.2d;
        this.safeZone = 5.0d;
        this.warningTime = 15;
        this.warningBlocks = 5;
        this.absoluteMaxSize = MinecraftServer.ABSOLUTE_MAX_WORLD_SIZE;
        this.extent = new StaticBorderExtent(this, 5.9999968E7d);
        this.settings = settings;
    }

    public boolean isWithinBounds(final BlockPos pos) {
        return isWithinBounds(pos.getX(), pos.getZ());
    }

    public boolean isWithinBounds(final Vec3 pos) {
        return isWithinBounds(pos.x, pos.z);
    }

    public boolean isWithinBounds(final ChunkPos pos) {
        return isWithinBounds((double) pos.getMinBlockX(), (double) pos.getMinBlockZ()) && isWithinBounds((double) pos.getMaxBlockX(), (double) pos.getMaxBlockZ());
    }

    public boolean isWithinBounds(final AABB aabb) {
        return isWithinBounds(aabb.minX, aabb.minZ, aabb.maxX - 9.999999747378752E-6d, aabb.maxZ - 9.999999747378752E-6d);
    }

    private boolean isWithinBounds(final double minX, final double minZ, final double maxX, final double maxZ) {
        return isWithinBounds(minX, minZ) && isWithinBounds(maxX, maxZ);
    }

    public boolean isWithinBounds(final double x, final double z) {
        return isWithinBounds(x, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    public boolean isWithinBounds(final double x, final double z, final double margin) {
        return x >= getMinX() - margin && x < getMaxX() + margin && z >= getMinZ() - margin && z < getMaxZ() + margin;
    }

    public BlockPos clampToBounds(final BlockPos position) {
        return clampToBounds(position.getX(), position.getY(), position.getZ());
    }

    public BlockPos clampToBounds(final Vec3 position) {
        return clampToBounds(position.x(), position.y(), position.z());
    }

    public BlockPos clampToBounds(final double x, final double y, final double z) {
        return BlockPos.containing(clampVec3ToBound(x, y, z));
    }

    public Vec3 clampVec3ToBound(final Vec3 position) {
        return clampVec3ToBound(position.x, position.y, position.z);
    }

    public Vec3 clampVec3ToBound(final double x, final double y, final double z) {
        return new Vec3(Math.clamp(x, getMinX(), getMaxX() - 9.999999747378752E-6d), y, Math.clamp(z, getMinZ(), getMaxZ() - 9.999999747378752E-6d));
    }

    public double getDistanceToBorder(final Entity entity) {
        return getDistanceToBorder(entity.getX(), entity.getZ());
    }

    public VoxelShape getCollisionShape() {
        return this.extent.getCollisionShape();
    }

    public double getDistanceToBorder(final double x, final double z) {
        double fromNorth = z - getMinZ();
        double fromSouth = getMaxZ() - z;
        double fromWest = x - getMinX();
        double fromEast = getMaxX() - x;
        double min = Math.min(fromWest, fromEast);
        return Math.min(Math.min(min, fromNorth), fromSouth);
    }

    public boolean isInsideCloseToBorder(final Entity source, final AABB boundingBox) {
        return isInsideCloseToBorder(source.getX(), source.getZ(), boundingBox);
    }

    public boolean isInsideCloseToBorder(final double x, final double z, final AABB boundingBox) {
        double bbMax = Math.max(Mth.absMax(boundingBox.getXsize(), boundingBox.getZsize()), 1.0d);
        return getDistanceToBorder(x, z) < bbMax * 2.0d && isWithinBounds(x, z, bbMax);
    }

    public BorderStatus getStatus() {
        return this.extent.getStatus();
    }

    public double getMinX() {
        return getMinX(0.0f);
    }

    public double getMinX(final float deltaPartialTick) {
        return this.extent.getMinX(deltaPartialTick);
    }

    public double getMinZ() {
        return getMinZ(0.0f);
    }

    public double getMinZ(final float deltaPartialTick) {
        return this.extent.getMinZ(deltaPartialTick);
    }

    public double getMaxX() {
        return getMaxX(0.0f);
    }

    public double getMaxX(final float deltaPartialTick) {
        return this.extent.getMaxX(deltaPartialTick);
    }

    public double getMaxZ() {
        return getMaxZ(0.0f);
    }

    public double getMaxZ(final float deltaPartialTick) {
        return this.extent.getMaxZ(deltaPartialTick);
    }

    public double getCenterX() {
        return this.centerX;
    }

    public double getCenterZ() {
        return this.centerZ;
    }

    public void setCenter(final double x, final double z) {
        this.centerX = x;
        this.centerZ = z;
        this.extent.onCenterChange();
        setDirty();
        for (BorderChangeListener listener : getListeners()) {
            listener.onSetCenter(this, x, z);
        }
    }

    public double getSize() {
        return this.extent.getSize();
    }

    public long getLerpTime() {
        return this.extent.getLerpTime();
    }

    public double getLerpTarget() {
        return this.extent.getLerpTarget();
    }

    public void setSize(final double size) {
        this.extent = new StaticBorderExtent(this, size);
        setDirty();
        for (BorderChangeListener listener : getListeners()) {
            listener.onSetSize(this, size);
        }
    }

    public void lerpSizeBetween(final double from, final double to, final long ticks, final long gameTime) {
        this.extent = from == to ? new StaticBorderExtent(this, to) : new MovingBorderExtent(this, from, to, ticks, gameTime);
        setDirty();
        for (BorderChangeListener listener : getListeners()) {
            listener.onLerpSize(this, from, to, ticks, gameTime);
        }
    }

    private List<BorderChangeListener> getListeners() {
        return List.copyOf(this.listeners);
    }

    public void addListener(final BorderChangeListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(final BorderChangeListener listener) {
        this.listeners.remove(listener);
    }

    public void setAbsoluteMaxSize(final int absoluteMaxSize) {
        this.absoluteMaxSize = absoluteMaxSize;
        this.extent.onAbsoluteMaxSizeChange();
    }

    public int getAbsoluteMaxSize() {
        return this.absoluteMaxSize;
    }

    public double getSafeZone() {
        return this.safeZone;
    }

    public void setSafeZone(final double safeZone) {
        this.safeZone = safeZone;
        setDirty();
        for (BorderChangeListener listener : getListeners()) {
            listener.onSetSafeZone(this, safeZone);
        }
    }

    public double getDamagePerBlock() {
        return this.damagePerBlock;
    }

    public void setDamagePerBlock(final double damagePerBlock) {
        this.damagePerBlock = damagePerBlock;
        setDirty();
        for (BorderChangeListener listener : getListeners()) {
            listener.onSetDamagePerBlock(this, damagePerBlock);
        }
    }

    public double getLerpSpeed() {
        return this.extent.getLerpSpeed();
    }

    public int getWarningTime() {
        return this.warningTime;
    }

    public void setWarningTime(final int warningTime) {
        this.warningTime = warningTime;
        setDirty();
        for (BorderChangeListener listener : getListeners()) {
            listener.onSetWarningTime(this, warningTime);
        }
    }

    public int getWarningBlocks() {
        return this.warningBlocks;
    }

    public void setWarningBlocks(final int warningBlocks) {
        this.warningBlocks = warningBlocks;
        setDirty();
        for (BorderChangeListener listener : getListeners()) {
            listener.onSetWarningBlocks(this, warningBlocks);
        }
    }

    public void tick() {
        this.extent = this.extent.update();
    }

    public void applyInitialSettings(final long gameTime) {
        if (!this.initialized) {
            setCenter(this.settings.centerX(), this.settings.centerZ());
            setDamagePerBlock(this.settings.damagePerBlock());
            setSafeZone(this.settings.safeZone());
            setWarningBlocks(this.settings.warningBlocks());
            setWarningTime(this.settings.warningTime());
            if (this.settings.lerpTime() > 0) {
                lerpSizeBetween(this.settings.size(), this.settings.lerpTarget(), this.settings.lerpTime(), gameTime);
            } else {
                setSize(this.settings.size());
            }
            this.initialized = true;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/border/WorldBorder$Settings.class */
    public static final class Settings extends Record {
        private final double centerX;
        private final double centerZ;
        private final double damagePerBlock;
        private final double safeZone;
        private final int warningBlocks;
        private final int warningTime;
        private final double size;
        private final long lerpTime;
        private final double lerpTarget;
        public static final Settings DEFAULT = new Settings(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d, 5.0d, 5, 300, 5.9999968E7d, 0, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.doubleRange(-2.9999984E7d, 2.9999984E7d).fieldOf("center_x").forGetter((v0) -> {
                return v0.centerX();
            }), Codec.doubleRange(-2.9999984E7d, 2.9999984E7d).fieldOf("center_z").forGetter((v0) -> {
                return v0.centerZ();
            }), Codec.DOUBLE.fieldOf("damage_per_block").forGetter((v0) -> {
                return v0.damagePerBlock();
            }), Codec.DOUBLE.fieldOf("safe_zone").forGetter((v0) -> {
                return v0.safeZone();
            }), Codec.INT.fieldOf("warning_blocks").forGetter((v0) -> {
                return v0.warningBlocks();
            }), Codec.INT.fieldOf("warning_time").forGetter((v0) -> {
                return v0.warningTime();
            }), Codec.DOUBLE.fieldOf(StructureTemplate.SIZE_TAG).forGetter((v0) -> {
                return v0.size();
            }), Codec.LONG.fieldOf("lerp_time").forGetter((v0) -> {
                return v0.lerpTime();
            }), Codec.DOUBLE.fieldOf("lerp_target").forGetter((v0) -> {
                return v0.lerpTarget();
            })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9) -> {
                return new Settings(v1, v2, v3, v4, v5, v6, v7, v8, v9);
            });
        });

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.border.WorldBorder.Settings.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.border.WorldBorder.Settings.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.border.WorldBorder.Settings.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.border.WorldBorder.Settings.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.border.WorldBorder.Settings.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.border.WorldBorder.Settings.equals(java.lang.Object):boolean");
        }

        public Settings(double centerX, double centerZ, double damagePerBlock, double safeZone, int warningBlocks, int warningTime, double size, long lerpTime, double lerpTarget) {
            this.centerX = centerX;
            this.centerZ = centerZ;
            this.damagePerBlock = damagePerBlock;
            this.safeZone = safeZone;
            this.warningBlocks = warningBlocks;
            this.warningTime = warningTime;
            this.size = size;
            this.lerpTime = lerpTime;
            this.lerpTarget = lerpTarget;
        }

        public double centerX() {
            return this.centerX;
        }

        public double centerZ() {
            return this.centerZ;
        }

        public double damagePerBlock() {
            return this.damagePerBlock;
        }

        public double safeZone() {
            return this.safeZone;
        }

        public int warningBlocks() {
            return this.warningBlocks;
        }

        public int warningTime() {
            return this.warningTime;
        }

        public double size() {
            return this.size;
        }

        public long lerpTime() {
            return this.lerpTime;
        }

        public double lerpTarget() {
            return this.lerpTarget;
        }

        public Settings(final WorldBorder worldBorder) {
            this(worldBorder.centerX, worldBorder.centerZ, worldBorder.damagePerBlock, worldBorder.safeZone, worldBorder.warningBlocks, worldBorder.warningTime, worldBorder.extent.getSize(), worldBorder.extent.getLerpTime(), worldBorder.extent.getLerpTarget());
        }
    }
}
