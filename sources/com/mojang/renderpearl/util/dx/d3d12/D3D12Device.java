package com.mojang.renderpearl.util.dx.d3d12;

import com.mojang.renderpearl.util.dx.COMUnknown;
import com.mojang.renderpearl.util.dx.DXUtils;
import com.mojang.renderpearl.util.dx.IID;
import com.mojang.renderpearl.util.dx.OutPtrHelper;
import com.mojang.renderpearl.util.dx.Win32Handle;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/d3d12/D3D12Device.class */
public class D3D12Device extends D3D12Object {
    private final MethodHandle createCommandQueue;
    private final MethodHandle createCommandAllocator;
    private final MethodHandle createCommandList;
    private final MethodHandle createCommittedResource;
    private final MethodHandle createSharedHandle;
    private final MethodHandle openSharedHandle;
    private final MethodHandle createFence;

    public D3D12Device(final MemorySegment address) {
        super(address);
        this.createCommandQueue = vtable(8L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.POINTER.withName("desc"), COMUnknown.Types.IID_PTR, COMUnknown.Types.COM_OUTPTR.withName("ppCommandQueue")}));
        this.createCommandAllocator = vtable(9L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.C_ENUM.withName(ChunkRegionIoEvent.Fields.TYPE), COMUnknown.Types.IID_PTR, COMUnknown.Types.COM_OUTPTR.withName("ppCommandQueue")}));
        this.createCommandList = vtable(12L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.UINT32.withName("nodeMask"), COMUnknown.Types.C_ENUM.withName(ChunkRegionIoEvent.Fields.TYPE), COMUnknown.Types.POINTER.withName("commandAllocator"), COMUnknown.Types.POINTER.withName("initialPipelineState"), COMUnknown.Types.IID_PTR, COMUnknown.Types.COM_OUTPTR.withName("ppCommandQueue")}));
        this.createCommittedResource = vtable(27L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.POINTER.withName("HeapProperties"), COMUnknown.Types.C_ENUM.withName("HeapFlags"), COMUnknown.Types.POINTER.withName("Desc"), COMUnknown.Types.C_ENUM.withName("InitialResourceState"), COMUnknown.Types.POINTER.withName("OptimizedClearValue"), COMUnknown.Types.IID_PTR, COMUnknown.Types.COM_OUTPTR.withName("Resource")}));
        this.createSharedHandle = vtable(31L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.POINTER.withName("object"), COMUnknown.Types.POINTER.withName(LivingEntity.TAG_ATTRIBUTES), COMUnknown.Types.UINT32.withName("access"), COMUnknown.Types.POINTER.withName(JigsawBlockEntity.NAME), COMUnknown.Types.POINTER.withName("handle").withTargetLayout(COMUnknown.Types.HANDLE)}));
        this.openSharedHandle = vtable(32L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.HANDLE.withName("handle"), COMUnknown.Types.IID_PTR, COMUnknown.Types.COM_OUTPTR.withName("object")}));
        this.createFence = vtable(36L, FunctionDescriptor.of(COMUnknown.Types.HRESULT, new MemoryLayout[]{COMUnknown.Types.SELF_PTR, COMUnknown.Types.UINT64.withName("initialValue"), COMUnknown.Types.C_ENUM.withName("flags"), COMUnknown.Types.IID_PTR, COMUnknown.Types.COM_OUTPTR.withName("fence")}));
    }

    public D3D12CommandQueue createCommandQueue(final D3D12CommandQueueDesc desc) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) this.createCommandQueue.invokeExact(address(), desc.address(), outPtr.allocate(IID.ID3D12CommandQueue), outPtr.target()));
            D3D12CommandQueue d3D12CommandQueue = new D3D12CommandQueue(outPtr.result());
            outPtr.close();
            return d3D12CommandQueue;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public D3D12CommandAllocator createCommandAllocator(final int type) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) this.createCommandAllocator.invokeExact(address(), type, outPtr.allocate(IID.ID3D12CommandAllocator), outPtr.target()));
            D3D12CommandAllocator d3D12CommandAllocator = new D3D12CommandAllocator(outPtr.result());
            outPtr.close();
            return d3D12CommandAllocator;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public D3D12GraphicsCommandList createCommandList(final int nodeMask, final int type, final D3D12CommandAllocator commandAllocator) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) this.createCommandList.invokeExact(address(), nodeMask, type, commandAllocator.address(), MemorySegment.NULL, outPtr.allocate(IID.ID3D12CommandList), outPtr.target()));
            D3D12GraphicsCommandList d3D12GraphicsCommandList = new D3D12GraphicsCommandList(outPtr.result());
            outPtr.close();
            return d3D12GraphicsCommandList;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public D3D12Resource createCommittedResource(final D3D12HeapProperties heapProperties, final int heapFlags, final D3D12ResourceDesc desc, final int initialResourceState) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) this.createCommittedResource.invokeExact(address(), heapProperties.address(), heapFlags, desc.address(), initialResourceState, MemorySegment.NULL, outPtr.allocate(IID.ID3D12Resource), outPtr.target()));
            D3D12Resource d3D12Resource = new D3D12Resource(outPtr.result());
            outPtr.close();
            return d3D12Resource;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public Win32Handle createSharedHandle(final D3D12DeviceChild object) {
        try {
            Arena arena = Arena.ofConfined();
            MemorySegment handlePtr = arena.allocate(COMUnknown.Types.HANDLE);
            DXUtils.crashIfFailure((int) this.createSharedHandle.invokeExact(address(), object.address(), MemorySegment.NULL, 268435456, MemorySegment.NULL, handlePtr));
            Win32Handle win32Handle = new Win32Handle(handlePtr.get(COMUnknown.Types.HANDLE, 0L));
            if (arena != null) {
                arena.close();
            }
            return win32Handle;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public D3D12Resource openSharedHandle(final Win32Handle handle) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) this.openSharedHandle.invokeExact(address(), handle.handle(), outPtr.allocate(IID.ID3D12Resource), outPtr.target()));
            D3D12Resource d3D12Resource = new D3D12Resource(outPtr.result());
            outPtr.close();
            return d3D12Resource;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public D3D12Fence createFence(final long initialValue, final int flags) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            DXUtils.crashIfFailure((int) this.createFence.invokeExact(address(), initialValue, flags, outPtr.allocate(IID.ID3D12Fence), outPtr.target()));
            D3D12Fence d3D12Fence = new D3D12Fence(outPtr.result());
            outPtr.close();
            return d3D12Fence;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
