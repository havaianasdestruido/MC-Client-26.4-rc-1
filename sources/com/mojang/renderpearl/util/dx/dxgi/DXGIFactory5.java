package com.mojang.renderpearl.util.dx.dxgi;

import com.mojang.renderpearl.util.dx.COMUnknown;
import com.mojang.renderpearl.util.dx.DXUtils;
import com.mojang.renderpearl.util.dx.IID;
import com.mojang.renderpearl.util.dx.OutPtrHelper;
import com.mojang.renderpearl.util.dx.d3d12.D3D12CommandQueue;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/dxgi/DXGIFactory5.class */
public class DXGIFactory5 extends DXGIObject {
    private static final MethodHandle createDxgiFactory2 = loadStaticFunction("CreateDXGIFactory2", FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.UINT32.withName("Flags"), COMUnknown.Types.IID_PTR, COMUnknown.Types.COM_OUTPTR.withName("ppFactory")}));
    private final MethodHandle makeWindowAssociation;
    private final MethodHandle createSwapChainForHwnd;
    private final MethodHandle enumAdapterByLuid;
    private final MethodHandle checkFeatureSupport;

    public static DXGIFactory5 create() {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) createDxgiFactory2.invokeExact(0, outPtr.allocate(IID.IDXGIFactory5), outPtr.target()));
            DXGIFactory5 dXGIFactory5 = new DXGIFactory5(outPtr.result());
            outPtr.close();
            return dXGIFactory5;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    private DXGIFactory5(final MemorySegment address) {
        super(address);
        this.makeWindowAssociation = vtable(8L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.HWND.withName("hwnd"), COMUnknown.Types.UINT32.withName("Flags")}));
        this.createSwapChainForHwnd = vtable(15L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.POINTER.withName("pDevice"), COMUnknown.Types.HWND.withName("hwnd"), COMUnknown.Types.POINTER.withName("pDesc"), COMUnknown.Types.POINTER.withName("pFullscreenDesc"), COMUnknown.Types.POINTER.withName("pRestrictToOutput"), COMUnknown.Types.COM_OUTPTR.withName("IDXGISwapchain1** ppSwapChain")}));
        this.enumAdapterByLuid = vtable(26L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.POINTER.withName("AdapterLuid"), COMUnknown.Types.IID_PTR, COMUnknown.Types.COM_OUTPTR.withName("ppvAdapter")}));
        this.checkFeatureSupport = vtable(28L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.C_ENUM.withName("feature"), COMUnknown.Types.POINTER.withName("supportData"), COMUnknown.Types.UINT32.withName("supportDataSize")}));
    }

    public void makeWindowAssociation(final long hwnd, final int flags) {
        try {
            DXUtils.crashIfFailure((int) this.makeWindowAssociation.invokeExact(address(), hwnd, flags));
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public boolean adapterWithLuidExists(final MemorySegment luid) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            int result = (int) this.enumAdapterByLuid.invokeExact(address(), luid, outPtr.allocate(IID.IDXGIAdapter), outPtr.target());
            if (!DXUtils.failure(result)) {
                new DXGIAdapter(outPtr.result()).close();
                outPtr.close();
                return true;
            }
            outPtr.close();
            return false;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public DXGIAdapter enumAdapterByLuid(final MemorySegment luid) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) this.enumAdapterByLuid.invokeExact(address(), luid, outPtr.allocate(IID.IDXGIAdapter), outPtr.target()));
            DXGIAdapter dXGIAdapter = new DXGIAdapter(outPtr.result());
            outPtr.close();
            return dXGIAdapter;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public DXGISwapchain3 createSwapchain(final D3D12CommandQueue commandQueue, final long hwnd, final DXGISwapchainDesc1 description) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) this.createSwapChainForHwnd.invokeExact(address(), commandQueue.address(), hwnd, description.address(), MemorySegment.NULL, MemorySegment.NULL, outPtr.target()));
            DXGISwapchain3 dXGISwapchain3 = new DXGISwapchain3(outPtr.result());
            outPtr.close();
            return dXGISwapchain3;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public boolean checkTearingSupport() {
        try {
            Arena arena = Arena.ofConfined();
            MemorySegment boolPtr = arena.allocate(COMUnknown.Types.C_BOOL);
            int result = (int) this.checkFeatureSupport.invokeExact(address(), 0, boolPtr, (int) COMUnknown.Types.C_BOOL.byteSize());
            if (!DXUtils.failure(result)) {
                boolean z = boolPtr.get(COMUnknown.Types.C_BOOL, 0L) != 0;
                if (arena != null) {
                    arena.close();
                }
                return z;
            }
            if (arena != null) {
                arena.close();
            }
            return false;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
