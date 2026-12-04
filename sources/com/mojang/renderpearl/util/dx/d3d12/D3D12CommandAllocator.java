package com.mojang.renderpearl.util.dx.d3d12;

import com.mojang.renderpearl.util.dx.COMUnknown;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/d3d12/D3D12CommandAllocator.class */
public class D3D12CommandAllocator extends D3D12Pageable {
    private final MethodHandle reset;

    public D3D12CommandAllocator(final MemorySegment address) {
        super(address);
        this.reset = vtable(8L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR}));
    }

    public int reset() {
        try {
            return (int) this.reset.invokeExact(address());
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
