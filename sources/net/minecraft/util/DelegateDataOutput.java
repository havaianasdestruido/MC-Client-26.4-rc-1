package net.minecraft.util;

import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.SuppressForbidden;

/* loaded from: client (1).jar:net/minecraft/util/DelegateDataOutput.class */
public class DelegateDataOutput implements DataOutput {
    private final DataOutput parent;

    public DelegateDataOutput(final DataOutput parent) {
        this.parent = parent;
    }

    @Override // java.io.DataOutput
    public void write(final int b) throws IOException {
        this.parent.write(b);
    }

    @Override // java.io.DataOutput
    public void write(final byte[] b) throws IOException {
        this.parent.write(b);
    }

    @Override // java.io.DataOutput
    public void write(final byte[] b, final int off, final int len) throws IOException {
        this.parent.write(b, off, len);
    }

    @Override // java.io.DataOutput
    public void writeBoolean(final boolean v) throws IOException {
        this.parent.writeBoolean(v);
    }

    @Override // java.io.DataOutput
    public void writeByte(final int v) throws IOException {
        this.parent.writeByte(v);
    }

    @Override // java.io.DataOutput
    public void writeShort(final int v) throws IOException {
        this.parent.writeShort(v);
    }

    @Override // java.io.DataOutput
    public void writeChar(final int v) throws IOException {
        this.parent.writeChar(v);
    }

    @Override // java.io.DataOutput
    public void writeInt(final int v) throws IOException {
        this.parent.writeInt(v);
    }

    @Override // java.io.DataOutput
    public void writeLong(final long v) throws IOException {
        this.parent.writeLong(v);
    }

    @Override // java.io.DataOutput
    public void writeFloat(final float v) throws IOException {
        this.parent.writeFloat(v);
    }

    @Override // java.io.DataOutput
    public void writeDouble(final double v) throws IOException {
        this.parent.writeDouble(v);
    }

    @Override // java.io.DataOutput
    @SuppressForbidden(reason = "Delegation is not use")
    public void writeBytes(final String s) throws IOException {
        this.parent.writeBytes(s);
    }

    @Override // java.io.DataOutput
    public void writeChars(final String s) throws IOException {
        this.parent.writeChars(s);
    }

    @Override // java.io.DataOutput
    public void writeUTF(final String s) throws IOException {
        this.parent.writeUTF(s);
    }
}
