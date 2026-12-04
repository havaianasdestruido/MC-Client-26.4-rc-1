package com.mojang.renderpearl.util.dx;

import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.lang.foreign.AddressLayout;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.util.Optional;
import java.util.function.Function;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/COMUnknown.class */
public class COMUnknown implements UncheckedAutoCloseable {
    private static final int MAX_VTABLE_INDEX = 128;
    private static final SymbolLookup SYMBOL_LOOKUP = SymbolLookup.loaderLookup();
    private final MemorySegment address;
    private final MemorySegment vtable;
    private final MethodHandle queryInterface = vtable(0, FunctionDescriptor.of(Types.HRESULT, new MemoryLayout[]{Types.SELF_PTR, Types.IID_PTR, Types.COM_OUTPTR}));
    private final MethodHandle release = vtable(2, FunctionDescriptor.of(Types.UINT32, new MemoryLayout[]{Types.SELF_PTR}));

    /* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/COMUnknown$Types.class */
    protected static class Types {
        public static final AddressLayout POINTER = ValueLayout.ADDRESS;
        public static final AddressLayout SELF_PTR = AddressLayout.ADDRESS.withName("This");
        public static final ValueLayout.OfInt HRESULT = ValueLayout.JAVA_INT.withName("HRESULT");
        public static final ValueLayout.OfLong HANDLE = ValueLayout.JAVA_LONG;
        public static final ValueLayout.OfLong HWND = HANDLE.withName("hwnd");
        public static final AddressLayout IID_PTR = ValueLayout.ADDRESS.withName("iidPtr");
        public static final ValueLayout.OfLong UINT64 = ValueLayout.JAVA_LONG;
        public static final ValueLayout.OfInt UINT32 = ValueLayout.JAVA_INT;
        public static final ValueLayout.OfInt C_ENUM = ValueLayout.JAVA_INT;
        public static final ValueLayout.OfInt C_BOOL = ValueLayout.JAVA_INT;
        public static final AddressLayout COM_OUTPTR = AddressLayout.ADDRESS.withTargetLayout(AddressLayout.ADDRESS);

        protected Types() {
        }
    }

    public COMUnknown(final MemorySegment address) {
        this.address = address;
        this.vtable = address.reinterpret(Types.POINTER.byteSize()).get(ValueLayout.ADDRESS, 0L).reinterpret(Types.POINTER.byteSize() * 128);
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public final void close() {
        try {
            (void) this.release.invoke(this.address);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public <T extends COMUnknown> T queryInterface(final IID iid, final Function<MemorySegment, T> objectConstructor) {
        try {
            OutPtrHelper outPtr = new OutPtrHelper();
            int result = (int) this.queryInterface.invokeExact(address(), outPtr.allocate(iid), outPtr.target());
            if (!DXUtils.failure(result)) {
                T apply = objectConstructor.apply(outPtr.result());
                outPtr.close();
                return apply;
            }
            outPtr.close();
            return null;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public final MemorySegment address() {
        return this.address;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public MethodHandle vtable(final long index, final FunctionDescriptor descriptor) {
        if (index < 0) {
            throw new IllegalArgumentException("Invalid vtable index");
        }
        if (index > 128) {
            throw new IllegalArgumentException("Index too high, increase MAX_VTABLE_INDEX to fix");
        }
        return Linker.nativeLinker().downcallHandle(this.vtable.getAtIndex(ValueLayout.ADDRESS, index), descriptor, new Linker.Option[0]);
    }

    public static MethodHandle loadStaticFunction(final String functionName, final FunctionDescriptor descriptor) {
        Optional<MemorySegment> functionAddress = SYMBOL_LOOKUP.find(functionName);
        if (functionAddress.isEmpty()) {
            throw new IllegalArgumentException("Could not find function " + functionName);
        }
        return Linker.nativeLinker().downcallHandle(functionAddress.get(), descriptor, new Linker.Option[0]);
    }
}
