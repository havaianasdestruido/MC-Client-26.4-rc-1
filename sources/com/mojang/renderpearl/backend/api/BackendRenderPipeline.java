package com.mojang.renderpearl.backend.api;

import com.mojang.renderpearl.util.UncheckedAutoCloseable;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/api/BackendRenderPipeline.class */
public interface BackendRenderPipeline extends UncheckedAutoCloseable {

    @FunctionalInterface
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/api/BackendRenderPipeline$Pending.class */
    public interface Pending {
        public static final Pending NULL = () -> {
            return null;
        };

        BackendRenderPipeline finishCompile();
    }

    boolean isClosed();
}
