package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import java.io.BufferedOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UTFDataFormatException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.util.DelegateDataOutput;
import net.minecraft.util.DevUtil;
import net.minecraft.util.FastBufferedInputStream;

/* loaded from: client (1).jar:net/minecraft/nbt/NbtIo.class */
public class NbtIo {
    private static final OpenOption[] SYNC_OUTPUT_OPTIONS = {StandardOpenOption.SYNC, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING};

    public static CompoundTag readCompressed(final Path file, final NbtAccounter accounter) throws IOException {
        InputStream rawInput = Files.newInputStream(file, new OpenOption[0]);
        try {
            InputStream input = new FastBufferedInputStream(rawInput);
            CompoundTag readCompressed = readCompressed(input, accounter);
            input.close();
            if (rawInput != null) {
                rawInput.close();
            }
            return readCompressed;
        } catch (Throwable th) {
            if (rawInput != null) {
                try {
                    rawInput.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private static DataInputStream createDecompressorStream(final InputStream in) throws IOException {
        return new DataInputStream(new FastBufferedInputStream(new GZIPInputStream(in)));
    }

    private static DataOutputStream createCompressorStream(final OutputStream out) throws IOException {
        return new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(out)));
    }

    public static CompoundTag readCompressed(final InputStream in, final NbtAccounter accounter) throws IOException {
        DataInputStream dis = createDecompressorStream(in);
        try {
            CompoundTag read = read(dis, accounter);
            if (dis != null) {
                dis.close();
            }
            return read;
        } catch (Throwable th) {
            if (dis != null) {
                try {
                    dis.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static void parseCompressed(final Path file, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
        InputStream rawInput = Files.newInputStream(file, new OpenOption[0]);
        try {
            InputStream input = new FastBufferedInputStream(rawInput);
            parseCompressed(input, output, accounter);
            input.close();
            if (rawInput != null) {
                rawInput.close();
            }
        } catch (Throwable th) {
            if (rawInput != null) {
                try {
                    rawInput.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static void parseCompressed(final InputStream in, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
        DataInputStream dis = createDecompressorStream(in);
        try {
            parse(dis, output, accounter);
            if (dis != null) {
                dis.close();
            }
        } catch (Throwable th) {
            if (dis != null) {
                try {
                    dis.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static void writeCompressed(final CompoundTag tag, final Path file) throws IOException {
        OutputStream out = Files.newOutputStream(file, SYNC_OUTPUT_OPTIONS);
        try {
            OutputStream bufferedOut = new BufferedOutputStream(out);
            writeCompressed(tag, bufferedOut);
            bufferedOut.close();
            if (out != null) {
                out.close();
            }
        } catch (Throwable th) {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static void writeCompressed(final CompoundTag tag, final OutputStream out) throws IOException {
        DataOutputStream dos = createCompressorStream(out);
        try {
            write(tag, dos);
            if (dos != null) {
                dos.close();
            }
        } catch (Throwable th) {
            if (dos != null) {
                try {
                    dos.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static void write(final CompoundTag tag, final Path file) throws IOException {
        OutputStream out = Files.newOutputStream(file, SYNC_OUTPUT_OPTIONS);
        try {
            OutputStream bufferedOut = new BufferedOutputStream(out);
            DataOutputStream dos = new DataOutputStream(bufferedOut);
            try {
                write(tag, dos);
                dos.close();
                bufferedOut.close();
                if (out != null) {
                    out.close();
                }
            } catch (Throwable th) {
                try {
                    dos.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable th3) {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
            }
            throw th3;
        }
    }

    public static CompoundTag read(final Path file) throws IOException {
        if (!Files.exists(file, new LinkOption[0])) {
            return null;
        }
        InputStream in = Files.newInputStream(file, new OpenOption[0]);
        try {
            DataInputStream dis = new DataInputStream(in);
            CompoundTag read = read(dis, NbtAccounter.unlimitedHeap());
            dis.close();
            if (in != null) {
                in.close();
            }
            return read;
        } catch (Throwable th) {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static CompoundTag read(final DataInput input) throws IOException {
        return read(input, NbtAccounter.unlimitedHeap());
    }

    public static CompoundTag read(final DataInput input, final NbtAccounter accounter) throws IOException {
        Tag tag = readUnnamedTag(input, accounter);
        if (tag instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag) tag;
            return compoundTag;
        }
        throw new IOException("Root tag must be a named compound tag");
    }

    public static void write(final CompoundTag tag, final DataOutput output) throws IOException {
        writeUnnamedTagWithFallback(tag, output);
    }

    public static void parse(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
        TagType<?> type = TagTypes.getType(input.readByte());
        if (type == EndTag.TYPE) {
            if (output.visitRootEntry(EndTag.TYPE) == StreamTagVisitor.ValueResult.CONTINUE) {
                output.visitEnd();
                return;
            }
            return;
        }
        switch (output.visitRootEntry(type)) {
            case HALT:
            default:
                return;
            case BREAK:
                StringTag.skipString(input);
                type.skip(input, accounter);
                return;
            case CONTINUE:
                StringTag.skipString(input);
                type.parse(input, output, accounter);
                return;
        }
    }

    public static Tag readAnyTag(final DataInput input, final NbtAccounter accounter) throws IOException {
        byte type = input.readByte();
        if (type == 0) {
            return EndTag.INSTANCE;
        }
        return readTagSafe(input, accounter, type);
    }

    public static void writeAnyTag(final Tag tag, final DataOutput output) throws IOException {
        output.writeByte(tag.getId());
        if (tag.getId() == 0) {
            return;
        }
        tag.write(output);
    }

    public static void writeUnnamedTag(final Tag tag, final DataOutput output) throws IOException {
        output.writeByte(tag.getId());
        if (tag.getId() == 0) {
            return;
        }
        output.writeUTF(LocalTime.ROOT_LOCALE);
        tag.write(output);
    }

    public static void writeUnnamedTagWithFallback(final Tag tag, final DataOutput output) throws IOException {
        writeUnnamedTag(tag, new StringFallbackDataOutput(output));
    }

    @VisibleForTesting
    public static Tag readUnnamedTag(final DataInput input, final NbtAccounter accounter) throws IOException {
        byte type = input.readByte();
        if (type == 0) {
            return EndTag.INSTANCE;
        }
        StringTag.skipString(input);
        return readTagSafe(input, accounter, type);
    }

    /* JADX WARN: Type inference failed for: r0v9, types: [net.minecraft.nbt.Tag] */
    private static Tag readTagSafe(final DataInput input, final NbtAccounter accounter, final byte type) {
        try {
            return TagTypes.getType(type).load(input, accounter);
        } catch (IOException e) {
            CrashReport report = CrashReport.forThrowable(e, "Loading NBT data");
            CrashReportCategory category = report.addCategory("NBT Tag");
            category.setDetail("Tag type", Byte.valueOf(type));
            throw new ReportedNbtException(report);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/NbtIo$StringFallbackDataOutput.class */
    public static class StringFallbackDataOutput extends DelegateDataOutput {
        public StringFallbackDataOutput(final DataOutput parent) {
            super(parent);
        }

        @Override // net.minecraft.util.DelegateDataOutput, java.io.DataOutput
        public void writeUTF(final String s) throws IOException {
            try {
                super.writeUTF(s);
            } catch (UTFDataFormatException exception) {
                DevUtil.logAndPauseIfInIde("Failed to write NBT String", exception);
                super.writeUTF(LocalTime.ROOT_LOCALE);
            }
        }
    }
}
