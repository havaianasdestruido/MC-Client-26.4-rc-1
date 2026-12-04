package net.minecraft.world.level.chunk;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.LongStream;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.ThreadingDetector;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/PalettedContainer.class */
public class PalettedContainer<T> implements PaletteResize<T>, PalettedContainerRO<T> {
    private static final int MIN_PALETTE_BITS = 0;
    private volatile Data<T> data;
    private final Strategy<T> strategy;
    private final ThreadingDetector threadingDetector;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/PalettedContainer$CountConsumer.class */
    public interface CountConsumer<T> {
        void accept(final T entry, final int count);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/PalettedContainer$Initializer.class */
    public interface Initializer<T> {
        T get(int x, int y, int z);
    }

    public void acquire() {
        this.threadingDetector.checkAndLock();
    }

    public void release() {
        this.threadingDetector.checkAndUnlock();
    }

    public static <T> Codec<PalettedContainer<T>> codecRW(final Codec<T> elementCodec, final Strategy<T> strategy, final T defaultValue) {
        PalettedContainerRO.Unpacker<T, PalettedContainer<T>> unpacker = PalettedContainer::unpack;
        return codec(elementCodec, strategy, defaultValue, unpacker);
    }

    public static <T> Codec<PalettedContainerRO<T>> codecRO(final Codec<T> elementCodec, final Strategy<T> strategy, final T defaultValue) {
        PalettedContainerRO.Unpacker<T, PalettedContainerRO<T>> unpacker = s, data -> {
            return unpack(s, data).map(e -> {
                return e;
            });
        };
        return codec(elementCodec, strategy, defaultValue, unpacker);
    }

    private static <T, C extends PalettedContainerRO<T>> Codec<C> codec(final Codec<T> elementCodec, final Strategy<T> strategy, final T defaultValue, final PalettedContainerRO.Unpacker<T, C> unpacker) {
        return RecordCodecBuilder.create(i -> {
            return i.group(elementCodec.mapResult(ExtraCodecs.orElsePartial(defaultValue)).listOf().fieldOf(StructureTemplate.PALETTE_TAG).forGetter((v0) -> {
                return v0.paletteEntries();
            }), Codec.LONG_STREAM.lenientOptionalFieldOf("data").forGetter((v0) -> {
                return v0.storage();
            })).apply(i, PalettedContainerRO.PackedData::new);
        }).comapFlatMap(discData -> {
            return unpacker.read(strategy, discData);
        }, palettedContainer -> {
            return palettedContainer.pack(strategy);
        });
    }

    private PalettedContainer(final Strategy<T> strategy, final Configuration dataConfiguration, final BitStorage storage, final Palette<T> palette) {
        this.threadingDetector = new ThreadingDetector("PalettedContainer");
        this.strategy = strategy;
        this.data = new Data<>(dataConfiguration, storage, palette);
    }

    private PalettedContainer(final PalettedContainer<T> source) {
        this.threadingDetector = new ThreadingDetector("PalettedContainer");
        this.strategy = source.strategy;
        this.data = source.data.copy();
    }

    public PalettedContainer(final T initialValue, final Strategy<T> strategy) {
        this(initialValue, strategy, 0);
    }

    public PalettedContainer(final T initialValue, final Strategy<T> strategy, final int dataBits) {
        this.threadingDetector = new ThreadingDetector("PalettedContainer");
        this.strategy = strategy;
        this.data = createOrReuseData(null, dataBits);
        ((Data) this.data).palette.idFor(initialValue, this);
    }

    private PalettedContainer(final Strategy<T> strategy, final int dataBits) {
        this.threadingDetector = new ThreadingDetector("PalettedContainer");
        this.strategy = strategy;
        this.data = createOrReuseData(null, dataBits);
    }

    public static <T> PalettedContainer<T> fromInitializer(final Strategy<T> strategy, final Initializer<T> initializer) {
        PalettedContainer<T> result = new PalettedContainer<>(strategy, 0);
        int size = strategy.countPerAxis();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                for (int z = 0; z < size; z++) {
                    result.setUnchecked(x, y, z, initializer.get(x, y, z));
                }
            }
        }
        return result;
    }

    private Data<T> createOrReuseData(final Data<T> oldData, final int targetBits) {
        Configuration dataConfiguration = this.strategy.getConfigurationForBitCount(targetBits);
        if (oldData != null && dataConfiguration.equals(oldData.configuration())) {
            return oldData;
        }
        BitStorage storage = dataConfiguration.bitsInMemory() == 0 ? new ZeroBitStorage(this.strategy.entryCount()) : new SimpleBitStorage(dataConfiguration.bitsInMemory(), this.strategy.entryCount());
        Palette<T> palette = dataConfiguration.createPalette(this.strategy, List.of());
        return new Data<>(dataConfiguration, storage, palette);
    }

    @Override // net.minecraft.world.level.chunk.PaletteResize
    public int onResize(final int bits, final T lastAddedValue) {
        Data<T> oldData = this.data;
        Data<T> newData = createOrReuseData(oldData, bits);
        newData.copyFrom(((Data) oldData).palette, ((Data) oldData).storage);
        this.data = newData;
        return ((Data) newData).palette.idFor(lastAddedValue, PaletteResize.noResizeExpected());
    }

    public T getAndSet(final int x, final int y, final int z, final T value) {
        acquire();
        try {
            T andSet = getAndSet(this.strategy.getIndex(x, y, z), value);
            release();
            return andSet;
        } catch (Throwable th) {
            release();
            throw th;
        }
    }

    public T getAndSetUnchecked(final int x, final int y, final int z, final T value) {
        return getAndSet(this.strategy.getIndex(x, y, z), value);
    }

    private T getAndSet(final int index, final T value) {
        int id = ((Data) this.data).palette.idFor(value, this);
        int oldId = ((Data) this.data).storage.getAndSet(index, id);
        return ((Data) this.data).palette.valueFor(oldId);
    }

    public void set(final int x, final int y, final int z, final T value) {
        acquire();
        try {
            set(this.strategy.getIndex(x, y, z), value);
            release();
        } catch (Throwable th) {
            release();
            throw th;
        }
    }

    public void setUnchecked(final int x, final int y, final int z, final T value) {
        set(this.strategy.getIndex(x, y, z), value);
    }

    private void set(final int index, final T value) {
        int id = ((Data) this.data).palette.idFor(value, this);
        ((Data) this.data).storage.set(index, id);
    }

    public void fillUnchecked(final int fromX, final int fromY, final int fromZ, final int toX, final int toY, final int toZ, final T value) {
        int id = ((Data) this.data).palette.idFor(value, this);
        for (int z = fromZ; z <= toZ; z++) {
            for (int y = fromY; y <= toY; y++) {
                for (int x = fromX; x <= toX; x++) {
                    ((Data) this.data).storage.set(this.strategy.getIndex(x, y, z), id);
                }
            }
        }
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public T get(final int x, final int y, final int z) {
        return get(this.strategy.getIndex(x, y, z));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public T get(final int index) {
        Data<T> data = this.data;
        return ((Data) data).palette.valueFor(((Data) data).storage.get(index));
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public void getAll(final Consumer<T> consumer) {
        Palette<T> palette = this.data.palette();
        IntArraySet intArraySet = new IntArraySet();
        BitStorage bitStorage = ((Data) this.data).storage;
        Objects.requireNonNull(intArraySet);
        bitStorage.getAll(this::add);
        intArraySet.forEach(state -> {
            consumer.accept(palette.valueFor(state));
        });
    }

    public void read(final FriendlyByteBuf buffer) {
        acquire();
        try {
            int newBits = buffer.readByte();
            Data<T> newData = createOrReuseData(this.data, newBits);
            ((Data) newData).palette.read(buffer, this.strategy.globalMap());
            buffer.readFixedSizeLongArray(((Data) newData).storage.getRaw());
            this.data = newData;
            release();
        } catch (Throwable th) {
            release();
            throw th;
        }
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public void write(final FriendlyByteBuf buffer) {
        acquire();
        try {
            this.data.write(buffer, this.strategy.globalMap());
        } finally {
            release();
        }
    }

    @VisibleForTesting
    public static <T> DataResult<PalettedContainer<T>> unpack(final Strategy<T> strategy, final PalettedContainerRO.PackedData<T> discData) {
        Palette<T> palette;
        BitStorage storage;
        List<T> paletteEntries = discData.paletteEntries();
        int entryCount = strategy.entryCount();
        Configuration storedConfiguration = strategy.getConfigurationForPaletteSize(paletteEntries.size());
        int bitsOnDisc = storedConfiguration.bitsInStorage();
        if (discData.bitsPerEntry() != -1 && bitsOnDisc != discData.bitsPerEntry()) {
            return DataResult.error(() -> {
                return "Invalid bit count, calculated " + bitsOnDisc + ", but container declared " + discData.bitsPerEntry();
            });
        }
        if (storedConfiguration.bitsInMemory() == 0) {
            palette = storedConfiguration.createPalette(strategy, paletteEntries);
            storage = new ZeroBitStorage(entryCount);
        } else {
            Optional<LongStream> dataOpt = discData.storage();
            if (dataOpt.isEmpty()) {
                return DataResult.error(() -> {
                    return "Missing values for non-zero storage";
                });
            }
            long[] data = dataOpt.get().toArray();
            try {
                if (storedConfiguration.alwaysRepack() || storedConfiguration.bitsInMemory() != bitsOnDisc) {
                    Palette<T> oldPalette = new HashMapPalette<>(bitsOnDisc, paletteEntries);
                    SimpleBitStorage oldStorage = new SimpleBitStorage(bitsOnDisc, entryCount, data);
                    Palette<T> newPalette = storedConfiguration.createPalette(strategy, paletteEntries);
                    int[] newContents = reencodeContents(oldStorage, oldPalette, newPalette);
                    palette = newPalette;
                    storage = new SimpleBitStorage(storedConfiguration.bitsInMemory(), entryCount, newContents);
                } else {
                    palette = storedConfiguration.createPalette(strategy, paletteEntries);
                    storage = new SimpleBitStorage(storedConfiguration.bitsInMemory(), entryCount, data);
                }
            } catch (SimpleBitStorage.InitializationException exception) {
                return DataResult.error(() -> {
                    return "Failed to read PalettedContainer: " + exception.getMessage();
                });
            }
        }
        return DataResult.success(new PalettedContainer(strategy, storedConfiguration, storage, palette));
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public PalettedContainerRO.PackedData<T> pack(final Strategy<T> strategy) {
        Optional<LongStream> values;
        acquire();
        try {
            BitStorage currentStorage = ((Data) this.data).storage;
            Palette<T> currentPalette = ((Data) this.data).palette;
            HashMapPalette<T> newPalette = new HashMapPalette<>(currentStorage.getBits());
            int entryCount = strategy.entryCount();
            int[] newContents = reencodeContents(currentStorage, currentPalette, newPalette);
            Configuration storedConfiguration = strategy.getConfigurationForPaletteSize(newPalette.getSize());
            int bitsOnDisc = storedConfiguration.bitsInStorage();
            if (bitsOnDisc != 0) {
                SimpleBitStorage storage = new SimpleBitStorage(bitsOnDisc, entryCount, newContents);
                values = Optional.of(Arrays.stream(storage.getRaw()));
            } else {
                values = Optional.empty();
            }
            PalettedContainerRO.PackedData<T> packedData = new PalettedContainerRO.PackedData<>(newPalette.getEntries(), values, bitsOnDisc);
            release();
            return packedData;
        } catch (Throwable th) {
            release();
            throw th;
        }
    }

    private static <T> int[] reencodeContents(final BitStorage storage, final Palette<T> oldPalette, final Palette<T> newPalette) {
        int[] buffer = new int[storage.getSize()];
        storage.unpack(buffer);
        PaletteResize<T> dummyResizer = PaletteResize.noResizeExpected();
        int lastReadId = -1;
        int lastWrittenId = -1;
        for (int index = 0; index < buffer.length; index++) {
            int id = buffer[index];
            if (id != lastReadId) {
                lastReadId = id;
                lastWrittenId = newPalette.idFor(oldPalette.valueFor(id), dummyResizer);
            }
            buffer[index] = lastWrittenId;
        }
        return buffer;
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public int getSerializedSize() {
        return this.data.getSerializedSize(this.strategy.globalMap());
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public int bitsPerEntry() {
        return this.data.storage().getBits();
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public boolean maybeHas(final Predicate<T> predicate) {
        return ((Data) this.data).palette.maybeHas(predicate);
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public void forEachInPalette(final Consumer<T> consumer) {
        if (((Data) this.data).palette instanceof GlobalPalette) {
            count(entry, i -> {
                consumer.accept(entry);
            });
            return;
        }
        for (int i2 = 0; i2 < ((Data) this.data).palette.getSize(); i2++) {
            consumer.accept(((Data) this.data).palette.valueFor(i2));
        }
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public PalettedContainer<T> copy() {
        return new PalettedContainer<>(this);
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public PalettedContainer<T> recreate() {
        return new PalettedContainer<>(((Data) this.data).palette.valueFor(0), this.strategy);
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public PalettedContainer<T> recreate(final T initialValue, final int dataBits) {
        return new PalettedContainer<>(initialValue, this.strategy, dataBits);
    }

    @Override // net.minecraft.world.level.chunk.PalettedContainerRO
    public void count(final CountConsumer<T> output) {
        if (((Data) this.data).palette.getSize() == 1) {
            output.accept(((Data) this.data).palette.valueFor(0), ((Data) this.data).storage.getSize());
            return;
        }
        Int2IntOpenHashMap counts = new Int2IntOpenHashMap();
        ((Data) this.data).storage.getAll(state -> {
            counts.addTo(state, 1);
        });
        counts.int2IntEntrySet().forEach(entry -> {
            output.accept(((Data) this.data).palette.valueFor(entry.getIntKey()), entry.getIntValue());
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/chunk/PalettedContainer$Data.class */
    public static final class Data<T> extends Record {
        private final Configuration configuration;
        private final BitStorage storage;
        private final Palette<T> palette;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.PalettedContainer.Data.toString():java.lang.String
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.PalettedContainer.Data.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.PalettedContainer.Data.hashCode():int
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.PalettedContainer.Data.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.chunk.PalettedContainer.Data.equals(java.lang.Object):boolean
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
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.chunk.PalettedContainer.Data.equals(java.lang.Object):boolean");
        }

        private Data(Configuration configuration, BitStorage storage, Palette<T> palette) {
            this.configuration = configuration;
            this.storage = storage;
            this.palette = palette;
        }

        public Configuration configuration() {
            return this.configuration;
        }

        public BitStorage storage() {
            return this.storage;
        }

        public Palette<T> palette() {
            return this.palette;
        }

        public void copyFrom(final Palette<T> oldPalette, final BitStorage oldStorage) {
            PaletteResize<T> dummyResizer = PaletteResize.noResizeExpected();
            if (oldPalette.getSize() == 1) {
                T value = oldPalette.valueFor(0);
                this.storage.fill(this.palette.idFor(value, dummyResizer));
                return;
            }
            int lastOldId = -1;
            int newId = -1;
            for (int i = 0; i < oldStorage.getSize(); i++) {
                int oldId = oldStorage.get(i);
                if (oldId != lastOldId) {
                    T value2 = oldPalette.valueFor(oldId);
                    newId = this.palette.idFor(value2, dummyResizer);
                    lastOldId = oldId;
                }
                this.storage.set(i, newId);
            }
        }

        public int getSerializedSize(final IdMap<T> globalMap) {
            return 1 + this.palette.getSerializedSize(globalMap) + (this.storage.getRaw().length * 8);
        }

        public void write(final FriendlyByteBuf buffer, final IdMap<T> globalMap) {
            buffer.m1853writeByte(this.storage.getBits());
            this.palette.write(buffer, globalMap);
            buffer.writeFixedSizeLongArray(this.storage.getRaw());
        }

        public Data<T> copy() {
            return new Data<>(this.configuration, this.storage.copy(), this.palette.copy());
        }
    }
}
