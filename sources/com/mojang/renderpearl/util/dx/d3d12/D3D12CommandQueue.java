package com.mojang.renderpearl.util.dx.d3d12;

import com.mojang.renderpearl.util.dx.COMUnknown;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/d3d12/D3D12CommandQueue.class */
public class D3D12CommandQueue extends D3D12Pageable {
    private final MethodHandle executeCommandLists;
    private final MethodHandle signal;
    private final MethodHandle wait;

    public D3D12CommandQueue(final MemorySegment address) {
        super(address);
        this.executeCommandLists = vtable(10L, FunctionDescriptor.ofVoid(new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.UINT32.withName("commandListCount"), COMUnknown.Types.POINTER.withName("ppCommandLists")}));
        this.signal = vtable(14L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.POINTER.withName("fence"), COMUnknown.Types.UINT64.withName("value")}));
        this.wait = vtable(15L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.POINTER.withName("fence"), COMUnknown.Types.UINT64.withName("value")}));
    }

    public void executeCommandList(final D3D12GraphicsCommandList commandList) {
        try {
            Arena arena = Arena.ofConfined();
            MemorySegment listList = arena.allocate(COMUnknown.Types.POINTER);
            listList.set(COMUnknown.Types.POINTER, 0L, commandList.address());
            (void) this.executeCommandLists.invokeExact(address(), 1, listList);
            if (arena != null) {
                arena.close();
            }
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public int signal(final D3D12Fence fence, final long value) {
        try {
            return (int) this.signal.invokeExact(address(), fence.address(), value);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public int wait(final D3D12Fence fence, final long value) {
        try {
            return (int) this.wait.invokeExact(address(), fence.address(), value);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
