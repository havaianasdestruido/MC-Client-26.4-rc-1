package com.mojang.renderpearl.frontend.shaders;

import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.util.ShaderCompileException;
import it.unimi.dsi.fastutil.ints.Int2ReferenceArrayMap;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceLists;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Objects;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.spvc.Spvc;
import org.lwjgl.util.spvc.SpvcReflectedResource;

/* loaded from: client (1).jar:com/mojang/renderpearl/frontend/shaders/SPIRVModule.class */
public class SPIRVModule implements SpvModule {
    private final String name;
    private final ByteBuffer spv;
    private final ShaderType type;
    private final String entryPoint;
    private SpvModule.Reflection reflection;
    private long spvcContext;

    public SPIRVModule(final String name, final ByteBuffer spv, final ShaderType type, final String entryPoint) {
        this.name = name;
        this.spv = spv;
        this.type = type;
        this.entryPoint = entryPoint;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        MemoryUtil.memFree(this.spv);
        if (this.spvcContext != 0) {
            Spvc.spvc_context_destroy(this.spvcContext);
        }
    }

    @Override // com.mojang.renderpearl.api.pipeline.SpvModule
    public String name() {
        return this.name;
    }

    @Override // com.mojang.renderpearl.api.pipeline.SpvModule
    public ByteBuffer spv() {
        return this.spv;
    }

    @Override // com.mojang.renderpearl.api.pipeline.SpvModule
    public ShaderType type() {
        return this.type;
    }

    @Override // com.mojang.renderpearl.api.pipeline.SpvModule
    public String entryPoint() {
        return this.entryPoint;
    }

    @Override // com.mojang.renderpearl.api.pipeline.SpvModule
    public SpvModule.Reflection reflect() throws ShaderCompileException {
        if (this.reflection == null) {
            doReflection();
        }
        return this.reflection;
    }

    @Override // com.mojang.renderpearl.api.pipeline.SpvModule
    public SpvModule.Reflection getReflectionInfoIfAvailable() {
        return this.reflection;
    }

    private void doReflection() throws ShaderCompileException {
        IntBuffer spirvBuffer = this.spv.asIntBuffer();
        MemoryStack stack = MemoryStack.stackPush();
        try {
            PointerBuffer pointer = stack.callocPointer(1);
            SpvUtil.throwIfError(Spvc.spvc_context_create(pointer), "Couldn't create spvc context");
            this.spvcContext = pointer.get(0);
            if (stack != null) {
                stack.close();
            }
            stack = MemoryStack.stackPush();
            try {
                PointerBuffer pointerReturnBuffer = stack.callocPointer(1);
                SpvUtil.throwIfError(Spvc.spvc_context_parse_spirv(this.spvcContext, spirvBuffer, spirvBuffer.remaining(), pointerReturnBuffer), "Couldn't parse spirv");
                long ir = pointerReturnBuffer.get(0);
                SpvUtil.throwIfError(Spvc.spvc_context_create_compiler(this.spvcContext, 0, ir, 0, pointerReturnBuffer), "Couldn't create compiler");
                long compiler = pointerReturnBuffer.get(0);
                SpvUtil.throwIfError(Spvc.spvc_compiler_set_entry_point(compiler, this.entryPoint, SpvUtil.executionModel(this.type)), "Failed to set entry point");
                SpvUtil.throwIfError(Spvc.spvc_compiler_create_shader_resources(compiler, pointerReturnBuffer), "Couldn't create resource list");
                long spvcResources = pointerReturnBuffer.get(0);
                final List<SpvModule.Reflection.InterfaceVariable> inputs = generateInterfaceVariableList(compiler, spvcResources, spirvBuffer, 3);
                final List<SpvModule.Reflection.InterfaceVariable> outputs = generateInterfaceVariableList(compiler, spvcResources, spirvBuffer, 4);
                final Int2ReferenceArrayMap int2ReferenceArrayMap = new Int2ReferenceArrayMap();
                for (int i = 0; i < SpvUtil.DESCRIPTOR_TYPES.size(); i++) {
                    int descriptorType = SpvUtil.DESCRIPTOR_TYPES.getInt(i);
                    int2ReferenceArrayMap.put(descriptorType, generateDescriptorList(compiler, spvcResources, spirvBuffer, descriptorType));
                }
                final List<SpvModule.Reflection.Descriptor> allDescriptors = int2ReferenceArrayMap.values().stream().flatMap((v0) -> {
                    return v0.stream();
                }).toList();
                final List<SpvModule.Reflection.PushConstant> pushConstants = generatePushConstantList(compiler, spvcResources);
                this.reflection = new SpvModule.Reflection(this) { // from class: com.mojang.renderpearl.frontend.shaders.SPIRVModule.1
                    {
                        Objects.requireNonNull(this);
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection
                    public List<SpvModule.Reflection.InterfaceVariable> inputs() {
                        return inputs;
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection
                    public List<SpvModule.Reflection.InterfaceVariable> outputs() {
                        return outputs;
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection
                    public List<SpvModule.Reflection.Descriptor> descriptors(final int descriptorType2) {
                        return (List) int2ReferenceArrayMap.getOrDefault(descriptorType2, List.of());
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection
                    public List<SpvModule.Reflection.Descriptor> descriptors() {
                        return allDescriptors;
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection
                    public List<SpvModule.Reflection.PushConstant> pushConstants() {
                        return pushConstants;
                    }
                };
                if (stack != null) {
                    stack.close();
                }
            } finally {
            }
        } finally {
        }
    }

    private static List<SpvModule.Reflection.InterfaceVariable> generateInterfaceVariableList(final long compiler, final long spvcResources, final IntBuffer spirv, final int resourceType) throws ShaderCompileException {
        ReferenceArrayList<SpvModule.Reflection.InterfaceVariable> list = new ReferenceArrayList<>();
        MemoryStack stack = MemoryStack.stackPush();
        try {
            PointerBuffer pointerReturnBuffer = stack.callocPointer(1);
            IntBuffer intReturnBuffer = stack.callocInt(1);
            PointerBuffer countPointer = stack.callocPointer(1);
            SpvUtil.throwIfError(Spvc.spvc_resources_get_resource_list_for_type(spvcResources, resourceType, pointerReturnBuffer, countPointer), "Couldn't list input variables");
            long spvcList = pointerReturnBuffer.get(0);
            long spvcCount = countPointer.get(0);
            SpvcReflectedResource.Buffer resources = SpvcReflectedResource.create(spvcList, (int) spvcCount);
            for (int i = 0; i < spvcCount; i++) {
                final SpvcReflectedResource resource = resources.get(i);
                final String name = resource.nameString();
                if (!Spvc.spvc_compiler_get_binary_offset_for_decoration(compiler, resource.id(), 30, intReturnBuffer)) {
                    throw new ShaderCompileException("Couldn't find byte offset for location decoration of " + name);
                }
                final int locationOffset = intReturnBuffer.get(0);
                final TypeHandle typeHandle = new TypeHandle(Spvc.spvc_compiler_get_type_handle(compiler, resource.type_id()));
                list.add(new SpvModule.Reflection.InterfaceVariable() { // from class: com.mojang.renderpearl.frontend.shaders.SPIRVModule.2
                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.InterfaceVariable
                    public String name() {
                        return name;
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.InterfaceVariable
                    public SpvModule.Reflection.Type type() {
                        return typeHandle;
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.InterfaceVariable
                    public int location() {
                        return spirv.get(locationOffset);
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.InterfaceVariable
                    public void location(final int location) {
                        spirv.put(locationOffset, location);
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.InterfaceVariable
                    public int decoration(final int decoration) {
                        return Spvc.spvc_compiler_get_decoration(compiler, resource.id(), decoration);
                    }
                });
            }
            if (stack != null) {
                stack.close();
            }
            return ReferenceLists.unmodifiable(list);
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private static List<SpvModule.Reflection.Descriptor> generateDescriptorList(final long compiler, final long spvcResources, final IntBuffer spirv, final int resourceType) throws ShaderCompileException {
        ReferenceArrayList<SpvModule.Reflection.Descriptor> list = new ReferenceArrayList<>();
        MemoryStack stack = MemoryStack.stackPush();
        try {
            PointerBuffer pointerReturnBuffer = stack.callocPointer(1);
            IntBuffer intReturnBuffer = stack.callocInt(1);
            PointerBuffer countPointer = stack.callocPointer(1);
            SpvUtil.throwIfError(Spvc.spvc_resources_get_resource_list_for_type(spvcResources, resourceType, pointerReturnBuffer, countPointer), "Couldn't list input variables");
            long spvcList = pointerReturnBuffer.get(0);
            long spvcCount = countPointer.get(0);
            SpvcReflectedResource.Buffer resources = SpvcReflectedResource.create(spvcList, (int) spvcCount);
            for (int i = 0; i < spvcCount; i++) {
                final SpvcReflectedResource resource = resources.get(i);
                final String name = resource.nameString();
                if (!Spvc.spvc_compiler_get_binary_offset_for_decoration(compiler, resource.id(), 34, intReturnBuffer)) {
                    throw new ShaderCompileException("Couldn't find byte offset for set decoration of " + name);
                }
                final int setOffset = intReturnBuffer.get(0);
                if (!Spvc.spvc_compiler_get_binary_offset_for_decoration(compiler, resource.id(), 33, intReturnBuffer)) {
                    throw new ShaderCompileException("Couldn't find byte offset for binding decoration of " + name);
                }
                final TypeHandle typeHandle = new TypeHandle(Spvc.spvc_compiler_get_type_handle(compiler, resource.type_id()));
                final int bindingOffset = intReturnBuffer.get(0);
                list.add(new SpvModule.Reflection.Descriptor() { // from class: com.mojang.renderpearl.frontend.shaders.SPIRVModule.3
                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Descriptor
                    public String name() {
                        return name;
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Descriptor
                    public SpvModule.Reflection.Type type() {
                        return typeHandle;
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Descriptor
                    public int resourceType() {
                        return resourceType;
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Descriptor
                    public int descriptorSetIndex() {
                        return spirv.get(setOffset);
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Descriptor
                    public void descriptorSetIndex(final int index) {
                        spirv.put(setOffset, index);
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Descriptor
                    public int binding() {
                        return spirv.get(bindingOffset);
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Descriptor
                    public void binding(final int binding) {
                        spirv.put(bindingOffset, binding);
                    }

                    @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Descriptor
                    public int inputAttachmentIndex() {
                        return Spvc.spvc_compiler_get_decoration(compiler, resource.id(), 43);
                    }
                });
            }
            if (stack != null) {
                stack.close();
            }
            return ReferenceLists.unmodifiable(list);
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private static List<SpvModule.Reflection.PushConstant> generatePushConstantList(final long compiler, final long spvcResources) throws ShaderCompileException {
        ReferenceArrayList<SpvModule.Reflection.PushConstant> list = new ReferenceArrayList<>();
        MemoryStack stack = MemoryStack.stackPush();
        try {
            PointerBuffer pointerReturnBuffer = stack.callocPointer(1);
            PointerBuffer countPointer = stack.callocPointer(1);
            SpvUtil.throwIfError(Spvc.spvc_resources_get_resource_list_for_type(spvcResources, 9, pointerReturnBuffer, countPointer), "Couldn't list input variables");
            long spvcList = pointerReturnBuffer.get(0);
            long spvcCount = countPointer.get(0);
            SpvcReflectedResource.Buffer resources = SpvcReflectedResource.create(spvcList, (int) spvcCount);
            for (int i = 0; i < spvcCount; i++) {
                SpvcReflectedResource resource = resources.get(i);
                TypeHandle typeHandle = new TypeHandle(Spvc.spvc_compiler_get_type_handle(compiler, resource.type_id()));
                Spvc.spvc_compiler_get_declared_struct_size(compiler, typeHandle.typeHandle, pointerReturnBuffer);
                int structSize = Math.toIntExact(pointerReturnBuffer.get(0));
                list.add(() -> {
                    return structSize;
                });
            }
            if (stack != null) {
                stack.close();
            }
            return ReferenceLists.unmodifiable(list);
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/frontend/shaders/SPIRVModule$TypeHandle.class */
    public static final class TypeHandle extends Record implements SpvModule.Reflection.Type {
        private final long typeHandle;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.frontend.shaders.SPIRVModule.TypeHandle.toString():java.lang.String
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.frontend.shaders.SPIRVModule.TypeHandle.toString():java.lang.String");
        }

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.frontend.shaders.SPIRVModule.TypeHandle.hashCode():int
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.frontend.shaders.SPIRVModule.TypeHandle.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.frontend.shaders.SPIRVModule.TypeHandle.equals(java.lang.Object):boolean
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.frontend.shaders.SPIRVModule.TypeHandle.equals(java.lang.Object):boolean");
        }

        private TypeHandle(long typeHandle) {
            this.typeHandle = typeHandle;
        }

        public long typeHandle() {
            return this.typeHandle;
        }

        @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Type
        public int baseType() {
            return Spvc.spvc_type_get_basetype(this.typeHandle);
        }

        @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Type
        public int dimensions() {
            int baseType = baseType();
            if (baseType != 16 && baseType != 17) {
                return Integer.MAX_VALUE;
            }
            return Spvc.spvc_type_get_image_dimension(this.typeHandle);
        }

        @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Type
        public int vectorSize() {
            return Spvc.spvc_type_get_vector_size(this.typeHandle);
        }

        @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Type
        public int arrayDimensions() {
            return Spvc.spvc_type_get_num_array_dimensions(this.typeHandle);
        }

        @Override // com.mojang.renderpearl.api.pipeline.SpvModule.Reflection.Type
        public int arrayLength(final int dimensionIndex) {
            return Spvc.spvc_type_get_array_dimension(this.typeHandle, dimensionIndex);
        }
    }
}
