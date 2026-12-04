package com.mojang.renderpearl.util;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/UncheckedAutoCloseable.class */
public interface UncheckedAutoCloseable extends AutoCloseable {
    @Override // java.lang.AutoCloseable
    void close();

    static void safeClose(final UncheckedAutoCloseable closeable) {
        if (closeable == null) {
            return;
        }
        closeable.close();
    }
}
