package com.mojang.renderpearl.util.dx.d3d12;

import com.mojang.renderpearl.util.dx.COMUnknown;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/d3d12/D3D12GraphicsCommandList.class */
public class D3D12GraphicsCommandList extends D3D12DeviceChild {
    private final MethodHandle close;
    private final MethodHandle reset;
    private final MethodHandle copyResource;

    public D3D12GraphicsCommandList(final MemorySegment address) {
        super(address);
        this.close = vtable(9L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR}));
        this.reset = vtable(10L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.POINTER.withName("allocator"), COMUnknown.Types.POINTER.withName("initialState")}));
        this.copyResource = vtable(17L, FunctionDescriptor.ofVoid(new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.POINTER.withName("dstResource"), COMUnknown.Types.POINTER.withName("srcResource")}));
    }

    public int end() {
        try {
            return (int) this.close.invokeExact(address());
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public int reset(final D3D12CommandAllocator allocator) {
        try {
            return (int) this.reset.invokeExact(address(), allocator.address(), MemorySegment.NULL);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public void copyResource(final D3D12Resource dst, final D3D12Resource src) {
        try {
            (void) this.copyResource.invokeExact(address(), dst.address(), src.address());
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
