package com.mojang.renderpearl.api.commands;

import com.mojang.renderpearl.util.UncheckedAutoCloseable;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/commands/GpuFence.class */
public interface GpuFence extends UncheckedAutoCloseable {
    public static final long NO_TIMEOUT = -1;

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    void close();

    boolean awaitCompletion(final long timeoutNS);
}
