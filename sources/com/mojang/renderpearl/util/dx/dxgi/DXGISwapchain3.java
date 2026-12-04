package com.mojang.renderpearl.util.dx.dxgi;

import com.mojang.renderpearl.util.dx.COMUnknown;
import com.mojang.renderpearl.util.dx.DXUtils;
import com.mojang.renderpearl.util.dx.IID;
import com.mojang.renderpearl.util.dx.OutPtrHelper;
import com.mojang.renderpearl.util.dx.Win32Handle;
import com.mojang.renderpearl.util.dx.d3d12.D3D12Resource;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/dxgi/DXGISwapchain3.class */
public class DXGISwapchain3 extends DXGIDeviceSubObject {
    private final MethodHandle present;
    private final MethodHandle getBuffer;
    private final MethodHandle setMaximumFrameLatency;
    private final MethodHandle getFrameLatencyWaitableObject;
    private final MethodHandle getCurrentBackBufferIndex;

    /* JADX INFO: Access modifiers changed from: package-private */
    public DXGISwapchain3(final MemorySegment address) {
        super(address);
        this.present = vtable(8L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.UINT32.withName("swapInterval"), COMUnknown.Types.UINT32.withName("Flags")}));
        this.getBuffer = vtable(9L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.UINT32.withName("bufferIndex"), COMUnknown.Types.IID_PTR, COMUnknown.Types.COM_OUTPTR.withName("surface")}));
        this.setMaximumFrameLatency = vtable(31L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.UINT32.withName("maxLatency")}));
        this.getFrameLatencyWaitableObject = vtable(33L, FunctionDescriptor.of(COMUnknown.Types.HANDLE, new MemoryLayout[]{COMUnknown.Types.SELF_PTR}));
        this.getCurrentBackBufferIndex = vtable(36L, FunctionDescriptor.of(COMUnknown.Types.UINT32, new MemoryLayout[]{COMUnknown.Types.SELF_PTR}));
    }

    public int present(final int syncInterval, final int flags) {
        try {
            return (int) this.present.invokeExact(address(), syncInterval, flags);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public D3D12Resource getBuffer(final int index) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) this.getBuffer.invokeExact(address(), index, outPtr.allocate(IID.ID3D12Resource), outPtr.target()));
            D3D12Resource d3D12Resource = new D3D12Resource(outPtr.result());
            outPtr.close();
            return d3D12Resource;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public int setMaximumLatency(final int latency) {
        try {
            return (int) this.setMaximumFrameLatency.invokeExact(address(), latency);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public Win32Handle waitHandle() {
        try {
            return new Win32Handle((long) this.getFrameLatencyWaitableObject.invokeExact(address()));
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public int currentBackBufferIndex() {
        try {
            return (int) this.getCurrentBackBufferIndex.invokeExact(address());
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
