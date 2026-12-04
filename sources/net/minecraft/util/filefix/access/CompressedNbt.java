package net.minecraft.util.filefix.access;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.FileUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/filefix/access/CompressedNbt.class */
public abstract class CompressedNbt implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Path path;
    private final MissingSeverity missingSeverity;

    public abstract Optional<Dynamic<Tag>> read() throws IOException;

    public abstract <T> void write(final Dynamic<T> data);

    /* JADX WARN: Enum visitor error
    jadx.core.utils.exceptions.JadxRuntimeException: Init of enum IMPORTANT uses external variables
    	at jadx.core.dex.visitors.EnumVisitor.createEnumFieldByConstructor(EnumVisitor.java:444)
    	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByField(EnumVisitor.java:368)
    	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByWrappedInsn(EnumVisitor.java:333)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromFilledArray(EnumVisitor.java:318)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:258)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInvoke(EnumVisitor.java:289)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:262)
    	at jadx.core.dex.visitors.EnumVisitor.convertToEnum(EnumVisitor.java:151)
    	at jadx.core.dex.visitors.EnumVisitor.visit(EnumVisitor.java:100)
     */
    /* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
    /* loaded from: client (1).jar:net/minecraft/util/filefix/access/CompressedNbt$MissingSeverity.class */
    public static final class MissingSeverity {
        public static final MissingSeverity IMPORTANT;
        public static final MissingSeverity NEUTRAL;
        public static final MissingSeverity MINOR;
        private final BiConsumer<String, Object> logFunction;
        private static final /* synthetic */ MissingSeverity[] $VALUES;

        public static MissingSeverity[] values() {
            return (MissingSeverity[]) $VALUES.clone();
        }

        public static MissingSeverity valueOf(String name) {
            return (MissingSeverity) Enum.valueOf(MissingSeverity.class, name);
        }

        private static /* synthetic */ MissingSeverity[] $values() {
            return new MissingSeverity[]{IMPORTANT, NEUTRAL, MINOR};
        }

        static {
            Logger logger = CompressedNbt.LOGGER;
            Objects.requireNonNull(logger);
            IMPORTANT = new MissingSeverity("IMPORTANT", 0, this::error);
            Logger logger2 = CompressedNbt.LOGGER;
            Objects.requireNonNull(logger2);
            NEUTRAL = new MissingSeverity("NEUTRAL", 1, this::info);
            Logger logger3 = CompressedNbt.LOGGER;
            Objects.requireNonNull(logger3);
            MINOR = new MissingSeverity("MINOR", 2, this::debug);
            $VALUES = $values();
        }

        private MissingSeverity(String $enum$name, int $enum$ordinal, final BiConsumer logFunction) {
            this.logFunction = logFunction;
        }

        public void log(final String message, final Path path) {
            this.logFunction.accept(message, path);
        }
    }

    public CompressedNbt(final Path path, final MissingSeverity missingSeverity) {
        this.path = path;
        this.missingSeverity = missingSeverity;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final Optional<Dynamic<Tag>> readFile() throws IOException {
        try {
            return Optional.of(new Dynamic(NbtOps.INSTANCE, NbtIo.readCompressed(this.path, NbtAccounter.unlimitedHeap())));
        } catch (NoSuchFileException e) {
            this.missingSeverity.log("Missing file: {}", this.path);
            return Optional.empty();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final <T> void writeFile(final Dynamic<T> data) {
        CompoundTag cast = (CompoundTag) data.cast(NbtOps.INSTANCE);
        try {
            FileUtil.createDirectoriesSafe(this.path.getParent());
            NbtIo.writeCompressed(cast, this.path);
        } catch (IOException e) {
            LOGGER.error("Failed to write to {}", this.path, e);
        }
    }

    public Path path() {
        return this.path;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
    }
}
