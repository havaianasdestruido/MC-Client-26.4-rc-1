package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.commands.GpuFence;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlFence.class */
public class GlFence implements GpuFence {
    private final GlCommandEncoder encoder;
    private final long submitIndex;
    private boolean closedOrCompleted;

    /* JADX INFO: Access modifiers changed from: package-private */
    public GlFence(final GlCommandEncoder encoder) {
        this.encoder = encoder;
        this.submitIndex = encoder.currentSubmitIndex();
    }

    @Override // com.mojang.renderpearl.api.commands.GpuFence, com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        this.closedOrCompleted = true;
    }

    @Override // com.mojang.renderpearl.api.commands.GpuFence
    public boolean awaitCompletion(final long timeoutNS) {
        if (this.closedOrCompleted) {
            return true;
        }
        this.closedOrCompleted = this.encoder.awaitSubmit(this.submitIndex, timeoutNS);
        return this.closedOrCompleted;
    }
}
