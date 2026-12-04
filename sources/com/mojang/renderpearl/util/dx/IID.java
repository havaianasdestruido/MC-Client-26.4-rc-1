package com.mojang.renderpearl.util.dx;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.server.network.LegacyProtocolUtils;
import net.minecraft.world.entity.TamableAnimal;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/IID.class */
public final class IID extends Record {
    private final long first8Bytes;
    private final long second8Bytes;
    public static final IID IDXGIObject;
    public static final IID IDXGIDeviceSubObject;
    public static final IID IDXGIResource;
    public static final IID IDXGIKeyedMutex;
    public static final IID IDXGISurface;
    public static final IID IDXGISurface1;
    public static final IID IDXGIAdapter;
    public static final IID IDXGIOutput;
    public static final IID IDXGISwapChain;
    public static final IID IDXGIFactory;
    public static final IID IDXGIDevice;
    public static final IID IDXGIFactory1;
    public static final IID IDXGIAdapter1;
    public static final IID IDXGIDevice1;
    public static final IID IDXGIDisplayControl;
    public static final IID IDXGIOutputDuplication;
    public static final IID IDXGISurface2;
    public static final IID IDXGIResource1;
    public static final IID IDXGIDevice2;
    public static final IID IDXGISwapChain1;
    public static final IID IDXGIFactory2;
    public static final IID IDXGIAdapter2;
    public static final IID IDXGIOutput1;
    public static final IID IDXGIDevice3;
    public static final IID IDXGISwapChain2;
    public static final IID IDXGIOutput2;
    public static final IID IDXGIFactory3;
    public static final IID IDXGIDecodeSwapChain;
    public static final IID IDXGIFactoryMedia;
    public static final IID IDXGISwapChainMedia;
    public static final IID IDXGIOutput3;
    public static final IID IDXGISwapChain3;
    public static final IID IDXGIOutput4;
    public static final IID IDXGIFactory4;
    public static final IID IDXGIAdapter3;
    public static final IID IDXGIOutput5;
    public static final IID IDXGISwapChain4;
    public static final IID IDXGIDevice4;
    public static final IID IDXGIFactory5;
    public static final IID IDXGIAdapter4;
    public static final IID IDXGIOutput6;
    public static final IID IDXGIFactory6;
    public static final IID IDXGIFactory7;
    public static final IID ID3D12Object;
    public static final IID ID3D12DeviceChild;
    public static final IID ID3D12RootSignature;
    public static final IID ID3D12RootSignature1;
    public static final IID ID3D12RootSignatureDeserializer;
    public static final IID ID3D12VersionedRootSignatureDeserializer;
    public static final IID ID3D12Pageable;
    public static final IID ID3D12Heap;
    public static final IID ID3D12Resource;
    public static final IID ID3D12CommandAllocator;
    public static final IID ID3D12Fence;
    public static final IID ID3D12Fence1;
    public static final IID ID3D12PipelineState;
    public static final IID ID3D12PipelineState1;
    public static final IID ID3D12DescriptorHeap;
    public static final IID ID3D12QueryHeap;
    public static final IID ID3D12CommandSignature;
    public static final IID ID3D12CommandList;
    public static final IID ID3D12GraphicsCommandList;
    public static final IID ID3D12GraphicsCommandList1;
    public static final IID ID3D12GraphicsCommandList2;
    public static final IID ID3D12CommandQueue;
    public static final IID ID3D12CommandQueue1;
    public static final IID ID3D12Device;
    public static final IID ID3D12PipelineLibrary;
    public static final IID ID3D12PipelineLibrary1;
    public static final IID ID3D12Device1;
    public static final IID ID3D12Device2;
    public static final IID ID3D12Device3;
    public static final IID ID3D12ProtectedSession;
    public static final IID ID3D12ProtectedResourceSession;
    public static final IID ID3D12Device4;
    public static final IID ID3D12LifetimeOwner;
    public static final IID ID3D12SwapChainAssistant;
    public static final IID ID3D12LifetimeTracker;
    public static final IID ID3D12StateObject;
    public static final IID ID3D12StateObjectProperties;
    public static final IID ID3D12StateObjectProperties1;
    public static final IID ID3D12StateObjectProperties2;
    public static final IID ID3D12WorkGraphProperties;
    public static final IID ID3D12Device5;
    public static final IID ID3D12DeviceRemovedExtendedDataSettings;
    public static final IID ID3D12DeviceRemovedExtendedDataSettings1;
    public static final IID ID3D12DeviceRemovedExtendedDataSettings2;
    public static final IID ID3D12DeviceRemovedExtendedData;
    public static final IID ID3D12DeviceRemovedExtendedData1;
    public static final IID ID3D12DeviceRemovedExtendedData2;
    public static final IID ID3D12Device6;
    public static final IID ID3D12ProtectedResourceSession1;
    public static final IID ID3D12Device7;
    public static final IID ID3D12Device8;
    public static final IID ID3D12Resource1;
    public static final IID ID3D12Resource2;
    public static final IID ID3D12Heap1;
    public static final IID ID3D12GraphicsCommandList3;
    public static final IID ID3D12MetaCommand;
    public static final IID ID3D12GraphicsCommandList4;
    public static final IID ID3D12ShaderCacheSession;
    public static final IID ID3D12Device9;
    public static final IID ID3D12Device10;
    public static final IID ID3D12Device11;
    public static final IID ID3D12Device12;
    public static final IID ID3D12Device13;
    public static final IID ID3D12Device14;
    public static final IID ID3D12Device15;
    public static final IID ID3D12StateObjectDatabase;
    public static final IID ID3D12VirtualizationGuestDevice;
    public static final IID ID3D12Tools;
    public static final IID ID3D12Tools1;
    public static final IID ID3D12Tools2;
    public static final IID ID3D12RuntimeValidationControl;
    public static final IID ID3D12PageableTools;
    public static final IID ID3D12DeviceTools;
    public static final IID ID3D12DeviceTools1;
    public static final IID ID3D12SDKConfiguration;
    public static final IID ID3D12SDKConfiguration1;
    public static final IID ID3D12DeviceFactory;
    public static final IID ID3D12DeviceConfiguration;
    public static final IID ID3D12DeviceConfiguration1;
    public static final IID ID3D12StateObjectDatabaseFactory;
    public static final IID ID3D12ApplicationIdentity;
    public static final IID ID3D12GraphicsCommandList5;
    public static final IID ID3D12GraphicsCommandList6;
    public static final IID ID3D12GraphicsCommandList7;
    public static final IID ID3D12GraphicsCommandList8;
    public static final IID ID3D12GraphicsCommandList9;
    public static final IID ID3D12GraphicsCommandList10;
    public static final IID ID3D12DSRDeviceFactory;
    public static final IID ID3D12GBVDiagnostics;
    public static final IID ID3D12DeviceStatistics;
    public static final IID ID3D12Debug;
    public static final IID ID3D12Debug1;
    public static final IID ID3D12Debug2;
    public static final IID ID3D12Debug3;
    public static final IID ID3D12Debug4;
    public static final IID ID3D12Debug5;
    public static final IID ID3D12Debug6;
    public static final IID ID3D12DebugDevice1;
    public static final IID ID3D12DebugDevice;
    public static final IID ID3D12DebugDevice2;
    public static final IID ID3D12DebugCommandQueue;
    public static final IID ID3D12DebugCommandQueue1;
    public static final IID ID3D12DebugCommandList1;
    public static final IID ID3D12DebugCommandList;
    public static final IID ID3D12DebugCommandList2;
    public static final IID ID3D12DebugCommandList3;
    public static final IID ID3D12SharingContract;
    public static final IID ID3D12ManualWriteTrackingResource;
    public static final IID ID3D12InfoQueue;
    public static final IID ID3D12InfoQueue1;
    static final /* synthetic */ boolean $assertionsDisabled;

    /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.util.dx.IID.hashCode():int
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final int hashCode() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.util.dx.IID.hashCode():int");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.util.dx.IID.equals(java.lang.Object):boolean
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final boolean equals(java.lang.Object r4) {
        /*
            r3 = this;
            r0 = r3
            r1 = r4
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.util.dx.IID.equals(java.lang.Object):boolean");
    }

    public IID(long first8Bytes, long second8Bytes) {
        this.first8Bytes = first8Bytes;
        this.second8Bytes = second8Bytes;
    }

    public long first8Bytes() {
        return this.first8Bytes;
    }

    public long second8Bytes() {
        return this.second8Bytes;
    }

    static {
        $assertionsDisabled = !IID.class.desiredAssertionStatus();
        IDXGIObject = new IID(-1363005512, 30451, 17977, 155, InputConstants.KEY_LCONTROL, 40, 235, 67, RecipeBookComponent.IMAGE_HEIGHT, InputConstants.KEYCODE_Z, 46);
        IDXGIDeviceSubObject = new IID(1027474297, 63966, 19800, 187, 108, 24, 214, 41, 146, 241, RecipeBookComponent.IMAGE_HEIGHT);
        IDXGIResource = new IID(56572596, 18478, 20048, 180, 31, 138, 127, 139, 216, 150, 11);
        IDXGIKeyedMutex = new IID(-1651633527, 55219, 18015, SharedConstants.DATA_PACK_FORMAT_MAJOR, 38, 37, 14, 52, TutorialToast.PROGRESS_BAR_WIDTH, 248, 93);
        IDXGISurface = new IID(-889408148, 27331, 18569, 191, 71, 158, 35, 187, 210, 96, 236);
        IDXGISurface1 = new IID(1256599698, 25383, 19483, 128, 174, 191, InputConstants.KEY_LSHIFT, 46, 163, 43, 134);
        IDXGIAdapter = new IID(605153249, 4780, 19663, 189, 20, 151, 152, 232, 83, 77, 192);
        IDXGIOutput = new IID(-1375539493, 50997, 18064, 141, 82, 90, 141, 194, 2, 19, 170);
        IDXGISwapChain = new IID(822949536, 53991, 19466, 170, 4, 106, 157, 35, 184, 136, 106);
        IDXGIFactory = new IID(2071029484, 8647, 17582, 178, 26, 201, 174, 50, 26, InputConstants.KEY_LGUI, 105);
        IDXGIDevice = new IID(1424783354, 4983, 17638, 140, 50, 136, 253, 95, 68, 200, 76);
        IDXGIFactory1 = new IID(1997188728, 62063, 19898, 168, 41, 37, 60, 131, 209, 179, 135);
        IDXGIAdapter1 = new IID(688099169, 14393, 17958, 145, 253, 8, 104, InputConstants.KEYCODE_Y, 1, 26, 5);
        IDXGIDevice1 = new IID(2010879759, 25206, 18618, 186, 40, 7, 1, 67, 180, 57, 44);
        IDXGIDisplayControl = new IID(-358760678, 51342, 17542, 133, 74, 152, 170, 1, 56, 243, 12);
        IDXGIOutputDuplication = new IID(421329603, 41793, 18189, 178, 110, 168, 100, 244, 40, 49, 156);
        IDXGISurface2 = new IID(-1415276835, 46615, 19640, 168, 102, 188, 68, 215, 235, 31, 162);
        IDXGIResource1 = new IID(815141753, 17929, 19009, 153, 142, 84, LegacyProtocolUtils.GET_INFO_PACKET_ID, 86, BookEditScreen.TEXT_HEIGHT, InputConstants.KEY_LCONTROL, 193);
        IDXGIDevice2 = new IID(83920407, 64509, 16465, ChatFormatting.PREFIX_CODE, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ, 20, 72, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES, 180, 246, 169);
        IDXGISwapChain1 = new IID(2030716407, 3394, 18550, 152, 58, 10, 85, 207, InputConstants.KEY_RALT, 244, 170);
        IDXGIFactory2 = new IID(1355299356, 57458, 19528, 135, 176, 54, 48, 250, 54, RecipeBookComponent.IMAGE_HEIGHT, 208);
        IDXGIAdapter2 = new IID(178368010, 64014, 19332, 134, 68, InputConstants.KEY_LCONTROL, 95, 248, InputConstants.KEY_RSHIFT, 172, 181);
        IDXGIOutput1 = new IID(13491880, 37787, 19331, 163, 64, RecipeBookComponent.IMAGE_HEIGHT, 133, 34, 102, 102, 204);
        IDXGIDevice3 = new IID(1611106668, 12868, 19197, 191, 24, RecipeBookComponent.IMAGE_HEIGHT, 211, 190, 218, 80, 35);
        IDXGISwapChain2 = new IID(-1463932220, 6559, 18758, 179, 49, InputConstants.KEYCODE_Y, 89, 159, 185, 141, InputConstants.KEY_RGUI);
        IDXGIOutput2 = new IID(1499347409, 10020, 18019, 153, 177, 218, 150, 157, InputConstants.KEY_LALT, 131, 100);
        IDXGIFactory3 = new IID(625489955, 52550, 19581, 134, 202, 71, 170, 149, 184, 55, 189);
        IDXGIDecodeSwapChain = new IID(640878187, 17684, 19578, 143, 216, 18, AdvancementsScreen.WINDOW_INSIDE_WIDTH, 152, 5, 157, 24);
        IDXGIFactoryMedia = new IID(1105711602, 42385, 20347, 162, InputConstants.KEY_RSHIFT, 250, 156, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES, 62, 28, 18);
        IDXGISwapChainMedia = new IID(-577390325, 61535, 20330, 189, 101, 37, 191, 178, 100, 189, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES);
        IDXGIOutput3 = new IID(-1972653311, 32382, 16884, 168, InputConstants.KEY_LCONTROL, 91, 50, 247, 249, 155, 24);
        IDXGISwapChain3 = new IID(-1797678117, 61944, 19120, 178, 54, 125, 160, 23, 14, 218, 177);
        IDXGIOutput4 = new IID(-595736011, 8598, 16717, 159, 83, 97, 120, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES, 3, 42, 96);
        IDXGIFactory4 = new IID(466020866, 61238, 17999, 191, 12, 33, 202, 57, InputConstants.KEY_RSHIFT, 22, 138);
        IDXGIAdapter3 = new IID(1683580836, 5010, 17168, ChatFormatting.PREFIX_CODE, 152, 128, 83, 206, 62, RecipeBookComponent.IMAGE_WIDTH, 253);
        IDXGIOutput5 = new IID(-2136968156, 43858, 17131, 131, 60, 12, 66, 253, 40, 45, 152);
        IDXGISwapChain4 = new IID(1029201242, 48458, 18590, 177, 244, 61, 188, ContextualBar.WIDTH, 69, 47, 251);
        IDXGIDevice4 = new IID(-1783301793, 55514, 19620, 158, InputConstants.KEY_RALT, 59, InputConstants.KEYCODE_V, 213, 150, 138, 16);
        IDXGIFactory5 = new IID(1983046133, 61029, 19914, 135, 253, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES, 205, InputConstants.KEYCODE_U, 248, 131, 141);
        IDXGIAdapter4 = new IID(1015912913, 20415, 16769, 168, 44, 175, 102, 191, 123, 210, 78);
        IDXGIOutput6 = new IID(109266664, 43756, 19332, 173, 215, 19, 127, 81, 63, InputConstants.KEYCODE_W, 161);
        IDXGIFactory6 = new IID(-1045010097, 65289, 17577, 176, 60, InputConstants.KEYCODE_W, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ, 10, 10, 29, 23);
        IDXGIFactory7 = new IID(-1533645075, 30427, 17626, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES, 193, 238, TutorialToast.PROGRESS_BAR_WIDTH, InputConstants.KEYCODE_Z, 251, 32, 168);
        ID3D12Object = new IID(-989937009, 31078, 20117, 159, 148, 244, 49, 203, 86, 195, 184);
        ID3D12DeviceChild = new IID(-1872905909, 40972, 16704, 157, 245, 43, 100, 202, 158, 163, 87);
        ID3D12RootSignature = new IID(-984978586, 29407, 20200, 139, InputConstants.KEY_RSHIFT, 169, 70, 161, 66, 146, 20);
        ID3D12RootSignature1 = new IID(-1013924483, 37186, 19093, 176, 114, 109, 52, 57, 173, InputConstants.KEY_RSHIFT, 196);
        ID3D12RootSignatureDeserializer = new IID(883647611, 15560, 18092, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES, 27, 192, 150, 86, 69, 192, 70);
        ID3D12VersionedRootSignatureDeserializer = new IID(2140261991, 2316, 19383, 183, 142, 237, 143, 242, InputConstants.KEY_LGUI, 29, 160);
        ID3D12Pageable = new IID(1676564731, 4712, 18485, 134, 218, 240, 8, 206, 98, 240, 214);
        ID3D12Heap = new IID(1799038210, 28241, 17843, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ, 238, 152, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES, 38, 94, 141, 243);
        ID3D12Resource = new IID(1768178366, 42798, 16473, 188, InputConstants.KEYCODE_Y, 91, 92, 152, 4, 15, 173);
        ID3D12CommandAllocator = new IID(1627578084, 44889, 19209, 185, 153, 180, 77, InputConstants.KEY_F24, 240, 155, 36);
        ID3D12Fence = new IID(175455695, 50392, 19345, 173, 246, 190, 90, 96, 217, 90, InputConstants.KEYCODE_V);
        ID3D12Fence1 = new IID(1127646718, 57899, 19616, 168, 219, 181, 180, 244, 221, 14, 74);
        ID3D12PipelineState = new IID(1985622259, 63012, 19567, 168, 40, 172, 233, 72, 98, 36, 69);
        ID3D12PipelineState1 = new IID(1447460940, 38456, 18679, 145, 130, 179, 238, 90, InputConstants.KEY_F16, 96, 251);
        ID3D12DescriptorHeap = new IID(-1896134883, 24940, 20297, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ, 247, 18, 123, 183, 99, 250, 81);
        ID3D12QueryHeap = new IID(227956910, 60741, 18078, RecipeBookComponent.IMAGE_HEIGHT, 29, 151, 14, 197, 131, 202, 180);
        ID3D12CommandSignature = new IID(-1016432260, 60544, 20234, 137, 133, ChatFormatting.PREFIX_CODE, 178, 71, 80, 130, 209);
        ID3D12CommandList = new IID(1897322780, 59364, 18382, 184, 198, 236, SharedConstants.DATA_PACK_FORMAT_MAJOR, 104, 244, 55, InputConstants.KEY_RSHIFT);
        ID3D12GraphicsCommandList = new IID(1528171791, 44059, 16773, 139, 168, 179, 174, 66, 165, 164, 85);
        ID3D12GraphicsCommandList1 = new IID(1429275643, 8167, 17751, 187, 56, 148, 109, 125, 14, 124, ChatFormatting.PREFIX_CODE);
        ID3D12GraphicsCommandList2 = new IID(952362373, 65303, 16684, 145, 80, 79, 198, 249, 215, 42, 40);
        ID3D12CommandQueue = new IID(248017062, 23934, 19490, 140, AdvancementsScreen.WINDOW_WIDTH, 91, 170, InputConstants.KEY_LCONTROL, InputConstants.KEYCODE_V, 22, 237);
        ID3D12CommandQueue1 = new IID(977023333, 3815, 19342, 160, 175, 99, 86, 180, 195, 187, 185);
        ID3D12Device = new IID(412621297, 7606, 19287, 190, 84, 24, 33, 51, 155, 133, 247);
        ID3D12PipelineLibrary = new IID(-968743256, 37377, 18095, 180, 204, 83, 251, 159, 247, 65, 79);
        ID3D12PipelineLibrary1 = new IID(-2132099262, 9576, 20062, 189, 130, 195, 127, 134, 150, 29, 195);
        ID3D12Device1 = new IID(2007813760, 25486, 20069, 136, 149, 193, 242, 51, 134, 134, 62);
        ID3D12Device2 = new IID(817538078, 45403, 18268, 160, 187, 26, 245, 197, ContextualBar.WIDTH, 67, 40);
        ID3D12Device3 = new IID(-2116363243, 11181, 17298, RecipeBookComponent.IMAGE_WIDTH, 197, 16, 19, 69, 196, 170, 152);
        ID3D12ProtectedSession = new IID(-1588380392, 2753, 16516, 133, 185, 137, 169, 97, 22, 128, InputConstants.KEY_F16);
        ID3D12ProtectedResourceSession = new IID(1826002676, 62089, 16588, 128, 145, 90, 108, 10, 9, 156, 61);
        ID3D12Device4 = new IID(-395976937, 43502, 18169, 164, 99, 48, 152, 49, 90, 162, InputConstants.KEY_RSHIFT);
        ID3D12LifetimeOwner = new IID(-429412449, 52566, 20294, 131, 206, 3, 46, 89, 93, InputConstants.KEY_F21, 168);
        ID3D12SwapChainAssistant = new IID(-237017930, 22525, 18893, 136, 7, 192, 235, 136, 180, 92, 143);
        ID3D12LifetimeTracker = new IID(1070611766, 20145, 16970, 165, 130, 73, 78, 203, 139, 168, 19);
        ID3D12StateObject = new IID(1191274819, 64680, 17812, RecipeBookComponent.IMAGE_WIDTH, AdvancementsScreen.WINDOW_INSIDE_WIDTH, 175, 37, 139, 85, 52, 109);
        ID3D12StateObjectProperties = new IID(-564156377, 39929, 20262, 137, 255, 215, 245, 111, 222, 56, 96);
        ID3D12StateObjectProperties1 = new IID(1175235271, 7460, 17514, 161, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES, 202, 103, 219, 73, 65, 56);
        ID3D12StateObjectProperties2 = new IID(-706205417, 61681, 17615, 174, 94, 206, 34, 45, 208, 184, DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES);
        ID3D12WorkGraphProperties = new IID(106614641, 63587, 19337, 130, 244, 2, InputConstants.KEY_RCONTROL, 213, 136, 103, 87);
        ID3D12Device5 = new IID(-1957750981, 12266, 19328, 143, 88, 67, 7, 25, 26, 185, 93);
        ID3D12DeviceRemovedExtendedDataSettings = new IID(-2101589988, 27547, 16432, 174, 219, BookEditScreen.TEXT_HEIGHT, InputConstants.KEY_LGUI, 209, 223, 30, 99);
        ID3D12DeviceRemovedExtendedDataSettings1 = new IID(-606753199, 13079, 20234, 173, 249, 29, 124, 237, 202, 174, 11);
        ID3D12DeviceRemovedExtendedDataSettings2 = new IID(1632969608, 427, 16392, 164, 54, 131, 219, 24, 149, 102, AdvancementsScreen.WINDOW_INSIDE_WIDTH);
        ID3D12DeviceRemovedExtendedData = new IID(-1735189197, 23272, 18321, 170, 60, 26, InputConstants.KEY_F24, 162, RecipeBookComponent.IMAGE_WIDTH, 78, 113);
        ID3D12DeviceRemovedExtendedData1 = new IID(-1759010782, 53021, 19930, 158, 186, 239, 250, 101, 63, 197, 6);
        ID3D12DeviceRemovedExtendedData2 = new IID(1744590870, 58570, 18709, 191, 24, 66, 84, 18, 114, 218, 84);
        ID3D12Device6 = new IID(-955571685, 16612, 18967, 137, 175, 2, 90, 7, 39, RecipeBookComponent.IMAGE_HEIGHT, InputConstants.KEY_NUMPADCOMMA);
        ID3D12ProtectedResourceSession1 = new IID(-688837162, 30459, 16494, 137, 97, 66, 150, 238, AdvancementsScreen.WINDOW_WIDTH, 4, 9);
        ID3D12Device7 = new IID(1543588691, 26785, 19355, 139, 209, 221, 96, 70, 185, 53, 139);
        ID3D12Device8 = new IID(-1843861829, 63812, 20350, ChatFormatting.PREFIX_CODE, 92, 177, 178, 199, 183, 1, 243);
        ID3D12Resource1 = new IID(-1654775174, 17456, 16737, 136, 179, 62, 202, InputConstants.KEY_F16, 177, 110, 25);
        ID3D12Resource2 = new IID(-1103696837, 60037, 19179, 164, 90, 233, 215, 100, 4, 164, 149);
        ID3D12Heap1 = new IID(1462727561, 8552, 18915, 150, RecipeBookComponent.IMAGE_WIDTH, 214, 223, 88, 113, 191, 109);
        ID3D12GraphicsCommandList3 = new IID(1876591527, 47180, 20024, TutorialToast.PROGRESS_BAR_WIDTH, 200, 199, 189, 34, 1, InputConstants.KEY_F16, 61);
        ID3D12MetaCommand = new IID(-608678873, 14030, 20425, 184, 1, 240, 72, 196, 106, 197, InputConstants.KEY_F21);
        ID3D12GraphicsCommandList4 = new IID(-2024525426, 54185, 17729, 152, 207, 100, 91, 80, InputConstants.KEY_NUMPADCOMMA, 72, 116);
        ID3D12ShaderCacheSession = new IID(685918557, 3940, 19172, RecipeBookComponent.IMAGE_HEIGHT, 236, 18, 146, 85, InputConstants.KEY_NUMPADCOMMA, 73, 168);
        ID3D12Device9 = new IID(1283516770, 61490, 20320, 188, 158, 235, 194, 207, 161, 216, 60);
        ID3D12Device10 = new IID(1367312152, 43622, 18937, 176, 43, ChatFormatting.PREFIX_CODE, 171, 137, 192, 96, 49);
        ID3D12Device11 = new IID(1409663812, 54359, 17486, 180, 221, 35, 102, InputConstants.KEY_RCONTROL, 90, 238, 57);
        ID3D12Device12 = new IID(1526056242, 19601, 19664, 181, 65, 21, 164, 5, 57, 95, 197);
        ID3D12Device13 = new IID(351195132, 19960, 16631, 161, 24, 92, SharedConstants.DATA_PACK_FORMAT_MAJOR, 111, 69, 105, 94);
        ID3D12Device14 = new IID(1601067309, 55445, 17602, 142, 74, 136, 173, 73, 38, 211, 35);
        ID3D12Device15 = new IID(1993340783, 7835, 17488, 140, InputConstants.KEY_NUMPADCOMMA, 52, 241, 175, 120, 142, 91);
        ID3D12StateObjectDatabase = new IID(-983539529, 46588, 16693, 152, InputConstants.KEY_LCONTROL, 161, 233, 153, BookEditScreen.TEXT_HEIGHT, 172, InputConstants.KEY_LCONTROL);
        ID3D12VirtualizationGuestDevice = new IID(-1134111896, 29555, 18755, 135, 87, AdvancementsScreen.WINDOW_WIDTH, 135, InputConstants.KEY_NUMPADCOMMA, InputConstants.KEYCODE_Y, InputConstants.KEY_RCONTROL, InputConstants.KEYCODE_V);
        ID3D12Tools = new IID(1886511600, 59467, 19251, 151, 79, 18, 250, 73, 222, 101, 197);
        ID3D12Tools1 = new IID(-453263335, 56636, 17377, 143, 50, 127, 100, 149, InputConstants.KEYCODE_U, 240, 160);
        ID3D12Tools2 = new IID(30643141, 51632, 17057, 149, 140, 194, InputConstants.KEY_F16, 2, 212, 208, 151);
        ID3D12RuntimeValidationControl = new IID(-955856879, 13923, 19441, 145, 185, 30, 138, 124, 17, 74, 185);
        ID3D12PageableTools = new IID(-1894557221, 55505, 17145, 181, 207, InputConstants.KEYCODE_Y, 244, 203, 173, 13, 61);
        ID3D12DeviceTools = new IID(782667420, 6595, 20039, 161, 9, 108, 218, 223, 240, 172, 169);
        ID3D12DeviceTools1 = new IID(-485580857, 58945, 19822, 138, SharedConstants.DATA_PACK_FORMAT_MAJOR, 157, 217, 32, 110, 196, InputConstants.KEYCODE_Z);
        ID3D12SDKConfiguration = new IID(-370453740, 13226, 17074, ChatFormatting.PREFIX_CODE, 24, 215, 127, 88, 177, 241, 199);
        ID3D12SDKConfiguration1 = new IID(-1968205053, 44325, 18617, TutorialToast.PROGRESS_BAR_WIDTH, 87, 217, 195, BookEditScreen.TEXT_HEIGHT, 0, 157, 159);
        ID3D12DeviceFactory = new IID(1643317203, 54094, 20092, 131, 116, 59, 164, 222, 35, 204, 203);
        ID3D12DeviceConfiguration = new IID(2027681915, 63334, 16939, RecipeBookComponent.IMAGE_HEIGHT, 28, 200, 196, 70, 189, 185, 173);
        ID3D12DeviceConfiguration1 = new IID(-315349950, 25411, 19990, 187, 130, 163, 165, InputConstants.KEYCODE_W, 135, 78, 86);
        ID3D12StateObjectDatabaseFactory = new IID(-172988688, 25738, 17937, 189, 65, 39, 253, 9, 72, 185, 235);
        ID3D12ApplicationIdentity = new IID(-2099483515, 29307, 19085, 145, 105, 219, 108, InputConstants.KEY_LGUI, 233, InputConstants.KEYCODE_U, 160);
        ID3D12GraphicsCommandList5 = new IID(1426393177, 16420, 18252, 135, 245, 100, 114, AdvancementsScreen.WINDOW_INSIDE_WIDTH, 238, 68, AdvancementsScreen.WINDOW_INSIDE_WIDTH);
        ID3D12GraphicsCommandList6 = new IID(-1014859632, 58696, 19706, 150, 207, 86, 137, 169, 55, 15, 128);
        ID3D12GraphicsCommandList7 = new IID(-585690589, 35681, 18281, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ, InputConstants.KEY_LGUI, 22, 12, 205, InputConstants.KEY_RCONTROL, InputConstants.KEY_LALT, 193);
        ID3D12GraphicsCommandList8 = new IID(-292327687, 22941, 19752, RecipeBookComponent.IMAGE_WIDTH, 142, 35, 196, 173, 5, 206, 81);
        ID3D12GraphicsCommandList9 = new IID(887957512, 65510, 19499, 177, 26, 202, 189, 43, 12, 89, InputConstants.KEY_LSHIFT);
        ID3D12GraphicsCommandList10 = new IID(1880342549, 53601, 19299, 160, 140, 35, 133, 82, 221, 138, 204);
        ID3D12DSRDeviceFactory = new IID(-213659232, 45027, 17311, 177, 61, 205, 135, 164, 59, InputConstants.KEY_F21, 202);
        ID3D12GBVDiagnostics = new IID(1501136299, 39797, 19899, 190, 35, 7, 97, 25, 91, 235, 238);
        ID3D12DeviceStatistics = new IID(1029480872, 41886, 17945, 149, InputConstants.KEY_LCONTROL, 249, 176, 164, 3, 64, 245);
        ID3D12Debug = new IID(876906679, 26694, 18251, 185, 137, 240, 39, 68, 130, 69, InputConstants.KEY_LCONTROL);
        ID3D12Debug1 = new IID(-1342528310, 25598, 19854, 184, 173, 21, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ, 0, 175, 67, 4);
        ID3D12Debug2 = new IID(-1817811516, 41906, 20061, ContextualBar.WIDTH, 146, 162, 106, InputConstants.KEY_LSHIFT, 78, 51, 116);
        ID3D12Debug3 = new IID(1559553423, 63089, 20465, 165, 66, 54, 134, InputConstants.KEY_LGUI, 209, 83, 209);
        ID3D12Debug4 = new IID(21725550, 40645, 18991, 168, 69, 255, 190, 68, 28, InputConstants.KEY_LSHIFT, 58);
        ID3D12Debug5 = new IID(1418554130, 2554, 16608, TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ, 105, 93, 205, 88, TutorialToast.PROGRESS_BAR_WIDTH, 82, 201);
        ID3D12Debug6 = new IID(-2102913322, 23809, 16727, 151, 208, 73, InputConstants.KEYCODE_U, 70, 63, 209, 237);
        ID3D12DebugDevice1 = new IID(-1447618704, 53401, 19045, RecipeBookComponent.IMAGE_HEIGHT, 152, 61, 238, 16, 2, 15, 136);
        ID3D12DebugDevice = new IID(1072420573, 18803, 18311, SharedConstants.DATA_PACK_FORMAT_MAJOR, 148, InputConstants.KEY_RCONTROL, 95, 158, 40, 146, 62);
        ID3D12DebugDevice2 = new IID(1626131393, 14221, 19953, 137, 76, 248, 172, 92, InputConstants.KEY_RCONTROL, 215, 221);
        ID3D12DebugCommandQueue = new IID(165723958, 21676, 18511, 136, 71, 75, 174, AdvancementsScreen.WINDOW_INSIDE_WIDTH, ContextualBar.WIDTH, 5, 58);
        ID3D12DebugCommandQueue1 = new IID(381564322, 49110, 18930, 188, 174, AdvancementsScreen.WINDOW_INSIDE_WIDTH, 174, 74, 255, 134, 45);
        ID3D12DebugCommandList1 = new IID(271362385, 12571, 19201, 177, 31, 236, 184, 62, 6, 27, 55);
        ID3D12DebugCommandList = new IID(165723958, 21676, 18511, 136, 71, 75, 174, AdvancementsScreen.WINDOW_INSIDE_WIDTH, ContextualBar.WIDTH, 5, 63);
        ID3D12DebugCommandList2 = new IID(-1363839537, 19974, 18622, 186, 59, 196, 80, AdvancementsScreen.WINDOW_WIDTH, 150, 101, 46);
        ID3D12DebugCommandList3 = new IID(427646485, 19767, 19764, 175, 120, 114, 76, 215, 15, 219, 31);
        ID3D12SharingContract = new IID(182418770, 37532, 20065, 173, 219, 255, 237, 48, 222, 102, 239);
        ID3D12ManualWriteTrackingResource = new IID(-2033566843, 18861, 19310, 174, 213, 237, 219, 24, 84, 15, 65);
        ID3D12InfoQueue = new IID(121809163, 50055, 18495, 185, 70, 48, ChatFormatting.PREFIX_CODE, InputConstants.KEY_RCONTROL, InputConstants.KEY_RALT, 20, 88);
        ID3D12InfoQueue1 = new IID(676519304, 46212, 19468, ContextualBar.WIDTH, 177, 103, 22, 133, 0, InputConstants.KEY_RALT, 0);
    }

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public IID(final int r7, final int r8, final int r9, final int r10, final int r11, final int r12, final int r13, final int r14, final int r15, final int r16, final int r17) {
        /*
            Method dump skipped, instructions count: 234
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.util.dx.IID.<init>(int, int, int, int, int, int, int, int, int, int, int):void");
    }

    private static void checkShort(final int value) {
        if (value < 0 || value > 65535) {
            throw new IllegalArgumentException("Argument out of range for short");
        }
    }

    private static void checkByte(final int value) {
        if (value < 0 || value > 255) {
            throw new IllegalArgumentException("Argument out of range for byte");
        }
    }

    public void write(final MemorySegment segment) {
        segment.set(ValueLayout.JAVA_LONG, 0L, this.first8Bytes);
        segment.set(ValueLayout.JAVA_LONG, 8L, this.second8Bytes);
    }

    public MemorySegment allocate(final Arena arena) {
        MemorySegment segment = arena.allocate(16L, 4L);
        write(segment);
        return segment;
    }

    public String toString() {
        StringBuilder value = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            value.append(Long.toHexString((this.first8Bytes >> (i * 8)) & 255));
        }
        for (int i2 = 0; i2 < 8; i2++) {
            value.append(Long.toHexString((this.second8Bytes >> (i2 * 8)) & 255));
        }
        return value.toString();
    }
}
