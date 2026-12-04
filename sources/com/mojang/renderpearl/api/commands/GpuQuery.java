package com.mojang.renderpearl.api.commands;

import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.util.OptionalLong;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/commands/GpuQuery.class */
public interface GpuQuery extends UncheckedAutoCloseable {
    OptionalLong getValue();

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    void close();
}
