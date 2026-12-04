package com.mojang.renderpearl.util.dx;

import com.mojang.renderpearl.util.dx.COMUnknown;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/OutPtrHelper.class */
public class OutPtrHelper implements AutoCloseable {
    private final Arena arena = Arena.ofConfined();
    private final MemorySegment targetPtr = this.arena.allocate(COMUnknown.Types.COM_OUTPTR);

    public MemorySegment target() {
        return this.targetPtr;
    }

    public MemorySegment result() {
        return this.targetPtr.get(ValueLayout.ADDRESS, 0L);
    }

    public Arena arena() {
        return this.arena;
    }

    public MemorySegment allocate(final IID iid) {
        return iid.allocate(this.arena);
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.arena.close();
    }
}
