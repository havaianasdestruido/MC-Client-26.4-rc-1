package net.minecraft.world.level.saveddata.maps;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.renderpearl.backend.opengl.GlConst;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/* loaded from: client (1).jar:net/minecraft/world/level/saveddata/maps/MapItemSavedData.class */
public class MapItemSavedData extends SavedData {
    private static final int MAP_SIZE = 128;
    private static final int HALF_MAP_SIZE = 64;
    public static final int MAX_SCALE = 4;
    public static final int TRACKED_DECORATION_LIMIT = 256;
    private static final String FRAME_PREFIX = "frame-";
    public static final Codec<MapItemSavedData> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(Level.RESOURCE_KEY_CODEC.fieldOf(ChunkRegionIoEvent.Fields.DIMENSION).forGetter(m -> {
            return m.dimension;
        }), Codec.INT.fieldOf("xCenter").forGetter(m2 -> {
            return Integer.valueOf(m2.centerX);
        }), Codec.INT.fieldOf("zCenter").forGetter(m3 -> {
            return Integer.valueOf(m3.centerZ);
        }), Codec.BYTE.optionalFieldOf("scale", (byte) 0).forGetter(m4 -> {
            return Byte.valueOf(m4.scale);
        }), Codec.BYTE_BUFFER.fieldOf("colors").forGetter(m5 -> {
            return ByteBuffer.wrap(m5.colors);
        }), Codec.BOOL.optionalFieldOf("trackingPosition", true).forGetter(m6 -> {
            return Boolean.valueOf(m6.trackingPosition);
        }), Codec.BOOL.optionalFieldOf("unlimitedTracking", false).forGetter(m7 -> {
            return Boolean.valueOf(m7.unlimitedTracking);
        }), Codec.BOOL.optionalFieldOf("locked", false).forGetter(m8 -> {
            return Boolean.valueOf(m8.locked);
        }), MapBanner.CODEC.listOf().optionalFieldOf("banners", List.of()).forGetter(m9 -> {
            return List.copyOf(m9.bannerMarkers.values());
        }), MapFrame.CODEC.listOf().optionalFieldOf("frames", List.of()).forGetter(m10 -> {
            return List.copyOf(m10.frameMarkers.values());
        })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9, v10) -> {
            return new MapItemSavedData(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10);
        });
    });
    public final int centerX;
    public final int centerZ;
    public final ResourceKey<Level> dimension;
    private final boolean trackingPosition;
    private final boolean unlimitedTracking;
    public final byte scale;
    public byte[] colors;
    public final boolean locked;
    private final List<HoldingPlayer> carriedBy;
    private final Map<Player, HoldingPlayer> carriedByPlayers;
    private final Map<String, MapBanner> bannerMarkers;
    private final Map<String, MapDecoration> decorations;
    private final Map<String, MapFrame> frameMarkers;
    private int trackedDecorationCount;

    /* loaded from: client (1).jar:net/minecraft/world/level/saveddata/maps/MapItemSavedData$MapPatch.class */
    public static final class MapPatch extends Record {
        private final int startX;
        private final int startY;
        private final int width;
        private final int height;
        private final byte[] mapColors;
        public static final StreamCodec<ByteBuf, Optional<MapPatch>> STREAM_CODEC = StreamCodec.of(MapPatch::write, MapPatch::read);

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapPatch.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapPatch.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapPatch.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapPatch.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapPatch.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapPatch.equals(java.lang.Object):boolean");
        }

        public MapPatch(int startX, int startY, int width, int height, byte[] mapColors) {
            this.startX = startX;
            this.startY = startY;
            this.width = width;
            this.height = height;
            this.mapColors = mapColors;
        }

        public int startX() {
            return this.startX;
        }

        public int startY() {
            return this.startY;
        }

        public int width() {
            return this.width;
        }

        public int height() {
            return this.height;
        }

        public byte[] mapColors() {
            return this.mapColors;
        }

        private static void write(final ByteBuf output, final Optional<MapPatch> optional) {
            if (optional.isPresent()) {
                MapPatch patch = optional.get();
                output.writeByte(patch.width);
                output.writeByte(patch.height);
                output.writeByte(patch.startX);
                output.writeByte(patch.startY);
                FriendlyByteBuf.writeByteArray(output, patch.mapColors);
                return;
            }
            output.writeByte(0);
        }

        private static Optional<MapPatch> read(final ByteBuf input) {
            int width = input.readUnsignedByte();
            if (width > 0) {
                int height = input.readUnsignedByte();
                int startX = input.readUnsignedByte();
                int startY = input.readUnsignedByte();
                byte[] mapColors = FriendlyByteBuf.readByteArray(input);
                return Optional.of(new MapPatch(startX, startY, width, height, mapColors));
            }
            return Optional.empty();
        }

        public void applyToMap(final MapItemSavedData map) {
            for (int x = 0; x < this.width; x++) {
                for (int y = 0; y < this.height; y++) {
                    map.setColor(this.startX + x, this.startY + y, this.mapColors[x + (y * this.width)]);
                }
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/saveddata/maps/MapItemSavedData$HoldingPlayer.class */
    public class HoldingPlayer {
        public final Player player;
        private boolean dirtyData;
        private int minDirtyX;
        private int minDirtyY;
        private int maxDirtyX;
        private int maxDirtyY;
        private boolean dirtyDecorations;
        private int tick;
        public int step;
        final /* synthetic */ MapItemSavedData this$0;

        private HoldingPlayer(final MapItemSavedData this$0, final Player player) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.dirtyData = true;
            this.maxDirtyX = 127;
            this.maxDirtyY = 127;
            this.dirtyDecorations = true;
            this.player = player;
        }

        private MapPatch createPatch() {
            int startX = this.minDirtyX;
            int startY = this.minDirtyY;
            int width = (this.maxDirtyX + 1) - this.minDirtyX;
            int height = (this.maxDirtyY + 1) - this.minDirtyY;
            byte[] patch = new byte[width * height];
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    patch[x + (y * width)] = this.this$0.colors[startX + x + ((startY + y) * 128)];
                }
            }
            return new MapPatch(startX, startY, width, height, patch);
        }

        private Packet<?> nextUpdatePacket(final MapId id) {
            MapPatch patch;
            Collection<MapDecoration> decorations;
            if (this.dirtyData) {
                this.dirtyData = false;
                patch = createPatch();
            } else {
                patch = null;
            }
            if (this.dirtyDecorations) {
                int i = this.tick;
                this.tick = i + 1;
                if (i % 5 == 0) {
                    this.dirtyDecorations = false;
                    decorations = this.this$0.decorations.values();
                    if (decorations == null || patch != null) {
                        return new ClientboundMapItemDataPacket(id, this.this$0.scale, this.this$0.locked, decorations, patch);
                    }
                    return null;
                }
            }
            decorations = null;
            if (decorations == null) {
            }
            return new ClientboundMapItemDataPacket(id, this.this$0.scale, this.this$0.locked, decorations, patch);
        }

        private void markColorsDirty(final int x, final int y) {
            if (this.dirtyData) {
                this.minDirtyX = Math.min(this.minDirtyX, x);
                this.minDirtyY = Math.min(this.minDirtyY, y);
                this.maxDirtyX = Math.max(this.maxDirtyX, x);
                this.maxDirtyY = Math.max(this.maxDirtyY, y);
                return;
            }
            this.dirtyData = true;
            this.minDirtyX = x;
            this.minDirtyY = y;
            this.maxDirtyX = x;
            this.maxDirtyY = y;
        }

        private void markDecorationsDirty() {
            this.dirtyDecorations = true;
        }
    }

    public static SavedDataType<MapItemSavedData> type(final MapId id) {
        return new SavedDataType<>(Identifier.withDefaultNamespace(id.key()), () -> {
            throw new IllegalStateException("Should never create an empty map saved data");
        }, CODEC, DataFixTypes.SAVED_DATA_MAP_DATA);
    }

    private MapItemSavedData(final int centerX, final int centerZ, final byte scale, final boolean trackingPosition, final boolean unlimitedTracking, final boolean locked, final ResourceKey<Level> dimension) {
        this.colors = new byte[GlConst.GL_COLOR_BUFFER_BIT];
        this.carriedBy = new ArrayList();
        this.carriedByPlayers = new HashMap();
        this.bannerMarkers = new HashMap();
        this.decorations = new LinkedHashMap();
        this.frameMarkers = new HashMap();
        this.scale = scale;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.dimension = dimension;
        this.trackingPosition = trackingPosition;
        this.unlimitedTracking = unlimitedTracking;
        this.locked = locked;
    }

    private MapItemSavedData(final ResourceKey<Level> dimension, final int centerX, final int centerZ, final byte scale, final ByteBuffer colors, final boolean trackingPosition, final boolean unlimitedTracking, final boolean locked, final List<MapBanner> banners, final List<MapFrame> frames) {
        this(centerX, centerZ, (byte) Math.clamp(scale, 0, 4), trackingPosition, unlimitedTracking, locked, dimension);
        if (colors.array().length == 16384) {
            this.colors = colors.array();
        }
        for (MapBanner banner : banners) {
            this.bannerMarkers.put(banner.getId(), banner);
            addDecoration(banner.getDecoration(), null, banner.getId(), banner.pos().getX(), banner.pos().getZ(), 180.0d, banner.name().orElse(null));
        }
        for (MapFrame frame : frames) {
            this.frameMarkers.put(frame.getId(), frame);
            addDecoration(MapDecorationTypes.FRAME, null, getFrameKey(frame.entityId()), frame.pos().getX(), frame.pos().getZ(), frame.rotation(), null);
        }
    }

    public static MapItemSavedData createFresh(final double originX, final double originY, final byte scale, final boolean trackingPosition, final boolean unlimitedTracking, final ResourceKey<Level> dimension) {
        int size = 128 * (1 << scale);
        int areaX = Mth.floor((originX + 64.0d) / size);
        int areaZ = Mth.floor((originY + 64.0d) / size);
        int x = ((areaX * size) + (size / 2)) - 64;
        int z = ((areaZ * size) + (size / 2)) - 64;
        return new MapItemSavedData(x, z, scale, trackingPosition, unlimitedTracking, false, dimension);
    }

    public static MapItemSavedData createForClient(final byte scale, final boolean isLocked, final ResourceKey<Level> dimension) {
        return new MapItemSavedData(0, 0, scale, false, false, isLocked, dimension);
    }

    public MapItemSavedData locked() {
        MapItemSavedData result = new MapItemSavedData(this.centerX, this.centerZ, this.scale, this.trackingPosition, this.unlimitedTracking, true, this.dimension);
        result.bannerMarkers.putAll(this.bannerMarkers);
        result.decorations.putAll(this.decorations);
        result.trackedDecorationCount = this.trackedDecorationCount;
        System.arraycopy(this.colors, 0, result.colors, 0, this.colors.length);
        return result;
    }

    public MapItemSavedData scaled() {
        return createFresh(this.centerX, this.centerZ, (byte) Math.clamp(this.scale + 1, 0, 4), this.trackingPosition, this.unlimitedTracking, this.dimension);
    }

    private static Predicate<ItemStack> mapMatcher(final ItemStack mapStack) {
        MapId mapId = (MapId) mapStack.get(DataComponents.MAP_ID);
        return stack -> {
            if (stack == mapStack) {
                return true;
            }
            return stack.is((ItemStack) mapStack.getItem()) && Objects.equals(mapId, stack.get(DataComponents.MAP_ID));
        };
    }

    public void tickCarriedBy(final Player tickingPlayer, final ItemStack itemStack, final ItemFrame placedInFrame) {
        if (!this.carriedByPlayers.containsKey(tickingPlayer)) {
            HoldingPlayer holdingPlayer = new HoldingPlayer(this, tickingPlayer);
            this.carriedByPlayers.put(tickingPlayer, holdingPlayer);
            this.carriedBy.add(holdingPlayer);
        }
        Predicate<ItemStack> mapMatcher = mapMatcher(itemStack);
        if (!tickingPlayer.getInventory().contains(mapMatcher)) {
            removeDecoration(tickingPlayer.getPlainTextName());
        }
        for (int i = 0; i < this.carriedBy.size(); i++) {
            HoldingPlayer otherHoldingPlayer = this.carriedBy.get(i);
            Player otherPlayer = otherHoldingPlayer.player;
            String otherPlayerName = otherPlayer.getPlainTextName();
            if (otherPlayer.isRemoved() || (placedInFrame == null && !otherPlayer.getInventory().contains(mapMatcher))) {
                this.carriedByPlayers.remove(otherPlayer);
                this.carriedBy.remove(otherHoldingPlayer);
                removeDecoration(otherPlayerName);
            } else if (placedInFrame == null && otherPlayer.level().dimension() == this.dimension && this.trackingPosition) {
                addDecoration(MapDecorationTypes.PLAYER, otherPlayer.level(), otherPlayerName, otherPlayer.getX(), otherPlayer.getZ(), otherPlayer.getYRot(), null);
            }
            if (!otherPlayer.equals(tickingPlayer) && hasMapInvisibilityItemEquipped(otherPlayer)) {
                removeDecoration(otherPlayerName);
            }
        }
        if (placedInFrame != null && this.trackingPosition) {
            BlockPos pos = placedInFrame.getPos();
            MapFrame existingFrame = this.frameMarkers.get(MapFrame.frameId(pos));
            if (existingFrame != null && placedInFrame.getId() != existingFrame.entityId() && this.frameMarkers.containsKey(existingFrame.getId())) {
                removeDecoration(getFrameKey(existingFrame.entityId()));
            }
            MapFrame mapFrame = new MapFrame(pos, placedInFrame.getDirection().get2DDataValue() * 90, placedInFrame.getId());
            addDecoration(MapDecorationTypes.FRAME, tickingPlayer.level(), getFrameKey(placedInFrame.getId()), pos.getX(), pos.getZ(), placedInFrame.getDirection().get2DDataValue() * 90, null);
            MapFrame oldFrame = this.frameMarkers.put(mapFrame.getId(), mapFrame);
            if (!mapFrame.equals(oldFrame)) {
                setDirty();
            }
        }
        MapDecorations staticDecorations = (MapDecorations) itemStack.getOrDefault(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY);
        if (!this.decorations.keySet().containsAll(staticDecorations.decorations().keySet())) {
            staticDecorations.decorations().forEach(id, entry -> {
                if (!this.decorations.containsKey(id)) {
                    addDecoration(entry.type(), tickingPlayer.level(), id, entry.x(), entry.z(), entry.rotation(), null);
                }
            });
        }
    }

    private static boolean hasMapInvisibilityItemEquipped(final Player player) {
        EquipmentSlot[] values;
        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            if (equipmentSlot != EquipmentSlot.MAINHAND && equipmentSlot != EquipmentSlot.OFFHAND && player.getItemBySlot(equipmentSlot).is((TagKey) ItemTags.MAP_INVISIBILITY_EQUIPMENT)) {
                return true;
            }
        }
        return false;
    }

    private void removeDecoration(final String string) {
        MapDecoration decoration = this.decorations.remove(string);
        if (decoration != null && decoration.type().value().trackCount()) {
            this.trackedDecorationCount--;
        }
        setDecorationsDirty();
    }

    public static void addTargetDecoration(final ItemStack itemStack, final BlockPos position, final String key, final Holder<MapDecorationType> decorationType) {
        MapDecorations.Entry newDecoration = new MapDecorations.Entry(decorationType, position.getX(), position.getZ(), 180.0f);
        itemStack.update(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY, decorations -> {
            return decorations.withDecoration(key, newDecoration);
        });
    }

    private void addDecoration(final Holder<MapDecorationType> type, final LevelAccessor level, final String key, final double xPos, final double zPos, final double yRot, final Component name) {
        int scaling = 1 << this.scale;
        float xDeltaFromCenter = ((float) (xPos - this.centerX)) / scaling;
        float yDeltaFromCenter = ((float) (zPos - this.centerZ)) / scaling;
        MapDecorationLocation locationAndType = calculateDecorationLocationAndType(type, level, yRot, xDeltaFromCenter, yDeltaFromCenter);
        if (locationAndType == null) {
            removeDecoration(key);
            return;
        }
        MapDecoration newDecoration = new MapDecoration(locationAndType.type(), locationAndType.x(), locationAndType.y(), locationAndType.rot(), Optional.ofNullable(name));
        MapDecoration previousDecoration = this.decorations.put(key, newDecoration);
        if (!newDecoration.equals(previousDecoration)) {
            if (previousDecoration != null && previousDecoration.type().value().trackCount()) {
                this.trackedDecorationCount--;
            }
            if (locationAndType.type().value().trackCount()) {
                this.trackedDecorationCount++;
            }
            setDecorationsDirty();
        }
    }

    private MapDecorationLocation calculateDecorationLocationAndType(final Holder<MapDecorationType> type, final LevelAccessor level, final double yRot, final float xDeltaFromCenter, final float yDeltaFromCenter) {
        byte clampedXDeltaFromCenter = clampMapCoordinate(xDeltaFromCenter);
        byte clampedYDeltaFromCenter = clampMapCoordinate(yDeltaFromCenter);
        if (type.is(MapDecorationTypes.PLAYER)) {
            Pair<Holder<MapDecorationType>, Byte> typeAndRotation = playerDecorationTypeAndRotation(type, level, yRot, xDeltaFromCenter, yDeltaFromCenter);
            if (typeAndRotation == null) {
                return null;
            }
            return new MapDecorationLocation((Holder) typeAndRotation.getFirst(), clampedXDeltaFromCenter, clampedYDeltaFromCenter, ((Byte) typeAndRotation.getSecond()).byteValue());
        } else if (isInsideMap(xDeltaFromCenter, yDeltaFromCenter) || this.unlimitedTracking) {
            return new MapDecorationLocation(type, clampedXDeltaFromCenter, clampedYDeltaFromCenter, calculateRotation(level, yRot));
        } else {
            return null;
        }
    }

    private Pair<Holder<MapDecorationType>, Byte> playerDecorationTypeAndRotation(final Holder<MapDecorationType> type, final LevelAccessor level, final double yRot, final float xDeltaFromCenter, final float yDeltaFromCenter) {
        if (isInsideMap(xDeltaFromCenter, yDeltaFromCenter)) {
            return Pair.of(type, Byte.valueOf(calculateRotation(level, yRot)));
        }
        Holder<MapDecorationType> outsideMapDecorationType = decorationTypeForPlayerOutsideMap(xDeltaFromCenter, yDeltaFromCenter);
        if (outsideMapDecorationType == null) {
            return null;
        }
        return Pair.of(outsideMapDecorationType, Byte.valueOf(calculateRotation(level, yRot)));
    }

    private byte calculateRotation(final LevelAccessor level, final double yRot) {
        if (this.dimension == Level.NETHER && level != null) {
            int s = (int) (level.getGameTime() / 10);
            return (byte) (((((s * s) * 34187121) + (s * InputConstants.KEYCODE_Y)) >> 15) & 15);
        }
        double adjustedYRot = yRot < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? yRot - 8.0d : yRot + 8.0d;
        return (byte) ((adjustedYRot * 16.0d) / 360.0d);
    }

    private static boolean isInsideMap(final float xd, final float yd) {
        return xd >= -63.0f && yd >= -63.0f && xd <= 63.0f && yd <= 63.0f;
    }

    private Holder<MapDecorationType> decorationTypeForPlayerOutsideMap(final float xDeltaFromCenter, final float yDeltaFromCenter) {
        boolean isWithinLimits = Math.abs(xDeltaFromCenter) < 320.0f && Math.abs(yDeltaFromCenter) < 320.0f;
        if (isWithinLimits) {
            return MapDecorationTypes.PLAYER_OFF_MAP;
        }
        if (this.unlimitedTracking) {
            return MapDecorationTypes.PLAYER_OFF_LIMITS;
        }
        return null;
    }

    private static byte clampMapCoordinate(final float deltaFromCenter) {
        if (deltaFromCenter <= -63.0f) {
            return Byte.MIN_VALUE;
        }
        if (deltaFromCenter >= 63.0f) {
            return Byte.MAX_VALUE;
        }
        return (byte) ((deltaFromCenter * 2.0f) + 0.5d);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/saveddata/maps/MapItemSavedData$MapDecorationLocation.class */
    public static final class MapDecorationLocation extends Record {
        private final Holder<MapDecorationType> type;
        private final byte x;
        private final byte y;
        private final byte rot;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapDecorationLocation.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapDecorationLocation.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapDecorationLocation.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapDecorationLocation.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapDecorationLocation.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.saveddata.maps.MapItemSavedData.MapDecorationLocation.equals(java.lang.Object):boolean");
        }

        private MapDecorationLocation(Holder<MapDecorationType> type, byte x, byte y, byte rot) {
            this.type = type;
            this.x = x;
            this.y = y;
            this.rot = rot;
        }

        public Holder<MapDecorationType> type() {
            return this.type;
        }

        public byte x() {
            return this.x;
        }

        public byte y() {
            return this.y;
        }

        public byte rot() {
            return this.rot;
        }
    }

    public Packet<?> getUpdatePacket(final MapId id, final Player player) {
        HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
        if (holdingPlayer == null) {
            return null;
        }
        return holdingPlayer.nextUpdatePacket(id);
    }

    private void setColorsDirty(final int x, final int y) {
        setDirty();
        for (HoldingPlayer holdingPlayer : this.carriedBy) {
            holdingPlayer.markColorsDirty(x, y);
        }
    }

    private void setDecorationsDirty() {
        this.carriedBy.forEach((v0) -> {
            v0.markDecorationsDirty();
        });
    }

    public HoldingPlayer getHoldingPlayer(final Player player) {
        HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
        if (holdingPlayer == null) {
            holdingPlayer = new HoldingPlayer(this, player);
            this.carriedByPlayers.put(player, holdingPlayer);
            this.carriedBy.add(holdingPlayer);
        }
        return holdingPlayer;
    }

    public boolean toggleBanner(final LevelAccessor level, final BlockPos pos) {
        MapBanner banner;
        double xPos = pos.getX() + 0.5d;
        double zPos = pos.getZ() + 0.5d;
        int scale = 1 << this.scale;
        double xd = (xPos - this.centerX) / scale;
        double yd = (zPos - this.centerZ) / scale;
        if (xd < -63.0d || yd < -63.0d || xd > 63.0d || yd > 63.0d || (banner = MapBanner.fromWorld(level, pos)) == null) {
            return false;
        }
        if (this.bannerMarkers.remove(banner.getId(), banner)) {
            removeDecoration(banner.getId());
            setDirty();
            return true;
        } else if (!isTrackedCountOverLimit(256)) {
            this.bannerMarkers.put(banner.getId(), banner);
            addDecoration(banner.getDecoration(), level, banner.getId(), xPos, zPos, 180.0d, banner.name().orElse(null));
            setDirty();
            return true;
        } else {
            return false;
        }
    }

    public void checkBanners(final BlockGetter level, final int x, final int z) {
        Iterator<MapBanner> iterator = this.bannerMarkers.values().iterator();
        while (iterator.hasNext()) {
            MapBanner expected = iterator.next();
            if (expected.pos().getX() == x && expected.pos().getZ() == z) {
                MapBanner current = MapBanner.fromWorld(level, expected.pos());
                if (!expected.equals(current)) {
                    iterator.remove();
                    removeDecoration(expected.getId());
                    setDirty();
                }
            }
        }
    }

    public Collection<MapBanner> getBanners() {
        return this.bannerMarkers.values();
    }

    public void removedFromFrame(final BlockPos pos, final int entityID) {
        removeDecoration(getFrameKey(entityID));
        this.frameMarkers.remove(MapFrame.frameId(pos));
        setDirty();
    }

    public boolean updateColor(final int x, final int y, final byte newColor) {
        byte oldColor = this.colors[x + (y * 128)];
        if (oldColor != newColor) {
            setColor(x, y, newColor);
            return true;
        }
        return false;
    }

    public void setColor(final int x, final int y, final byte newColor) {
        this.colors[x + (y * 128)] = newColor;
        setColorsDirty(x, y);
    }

    public void addClientSideDecorations(final List<MapDecoration> decorations) {
        this.decorations.clear();
        this.trackedDecorationCount = 0;
        for (int i = 0; i < decorations.size(); i++) {
            MapDecoration decoration = decorations.get(i);
            this.decorations.put("icon-" + i, decoration);
            if (decoration.type().value().trackCount()) {
                this.trackedDecorationCount++;
            }
        }
    }

    public Iterable<MapDecoration> getDecorations() {
        return this.decorations.values();
    }

    public boolean isTrackedCountOverLimit(final int limit) {
        return this.trackedDecorationCount > limit;
    }

    private static String getFrameKey(final int id) {
        return "frame-" + id;
    }
}
