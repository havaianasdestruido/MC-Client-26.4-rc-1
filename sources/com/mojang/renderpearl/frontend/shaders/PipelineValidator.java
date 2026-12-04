package com.mojang.renderpearl.frontend.shaders;

import com.mojang.jtracy.TracyClient;
import com.mojang.jtracy.Zone;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.PolygonMode;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.util.ShaderCompileException;
import it.unimi.dsi.fastutil.bytes.ByteList;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.lwjgl.PointerBuffer;
import org.lwjgl.util.shaderc.SPV;

/* loaded from: client (1).jar:com/mojang/renderpearl/frontend/shaders/PipelineValidator.class */
public class PipelineValidator {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !PipelineValidator.class.desiredAssertionStatus();
    }

    public static void validateSPIRV(final String name, final ByteBuffer spv, final ShaderType type) throws ShaderCompileException {
        long context = SPV.spvContextCreate(23);
        try {
            Zone beginZone = TracyClient.beginZone("SPIR-V validation", false);
            int result = SPV.spvValidateBinary(context, spv.asIntBuffer(), (PointerBuffer) null);
            if (result != 0) {
                throw new ShaderCompileException(String.format(Locale.ROOT, "%s shader (%s) SPIR-V failed validation with error: %s", type, name, SpvUtil.validationErrorString(result)));
            }
            if (beginZone != null) {
                beginZone.close();
            }
        } finally {
            SPV.spvContextDestroy(context);
        }
    }

    public static void validatePipelineCreateInfo(final DeviceInfo deviceInfo, final CompiledRenderPipeline.CreateInfo createInfo) throws ShaderCompileException {
        int i;
        UniformType uniformType;
        if (createInfo.polygonMode() == PolygonMode.WIREFRAME && !deviceInfo.features().wireframeFillMode()) {
            throw new ShaderCompileException("Device does not support wireframe fill mode");
        }
        if (createInfo.vertexBuffers().size() > CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS) {
            throw new ShaderCompileException("Binding more than " + CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS + " vertex buffers is not supported");
        }
        if (createInfo.attribBindings().size() > CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS) {
            throw new ShaderCompileException("Binding more than " + CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS + " vertex attribs is not supported");
        }
        int[] usedBufferSlots = new int[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS];
        for (CompiledRenderPipeline.CreateInfo.VertexBuffer vertexBuffer : createInfo.vertexBuffers()) {
            if (usedBufferSlots[vertexBuffer.bufferSlot()] != 0) {
                throw new ShaderCompileException("Multiple vertex buffers using slot " + vertexBuffer.bufferSlot());
            }
            if (vertexBuffer.stride() % CompiledRenderPipeline.CreateInfo.MIN_VERTEX_STRIDE_ALIGNMENT != 0) {
                throw new ShaderCompileException("Vertex buffer at slot " + vertexBuffer.bufferSlot() + " stride not aligned to minimum of " + CompiledRenderPipeline.CreateInfo.MIN_VERTEX_STRIDE_ALIGNMENT);
            }
            usedBufferSlots[vertexBuffer.bufferSlot()] = vertexBuffer.stride();
        }
        boolean[] usedAttribLocations = new boolean[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS];
        for (CompiledRenderPipeline.CreateInfo.AttribBinding vertexAttrib : createInfo.attribBindings()) {
            if (vertexAttrib.bufferSlot() < 0 || vertexAttrib.bufferSlot() > CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS) {
                throw new ShaderCompileException("Vertex attrib buffer slot " + vertexAttrib.location() + " out of bounds");
            }
            if (usedBufferSlots[vertexAttrib.bufferSlot()] == 0) {
                throw new ShaderCompileException("Vertex attrib at location " + vertexAttrib.location() + " attempting to use buffer slot " + vertexAttrib.bufferSlot() + " that does not have a buffer");
            }
            if (vertexAttrib.location() < 0 || vertexAttrib.location() > CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS) {
                throw new ShaderCompileException("Vertex attrib location " + vertexAttrib.location() + " out of bounds");
            }
            if (usedAttribLocations[vertexAttrib.location()]) {
                throw new ShaderCompileException("Multiple vertex attribs using location " + vertexAttrib.location());
            }
            usedAttribLocations[vertexAttrib.location()] = true;
            if (vertexAttrib.offset() % vertexAttrib.format().byteAlignment() != 0) {
                throw new ShaderCompileException("Vertex attrib " + vertexAttrib.location() + " uses an offset not aligned to its format");
            }
            if (usedBufferSlots[vertexAttrib.bufferSlot()] % vertexAttrib.format().byteAlignment() != 0) {
                throw new ShaderCompileException("Vertex attrib " + vertexAttrib.location() + " will become unaligned due to buffer stride");
            }
            int attribEndOffset = vertexAttrib.offset() + vertexAttrib.format().blockSize();
            if (attribEndOffset > usedBufferSlots[vertexAttrib.bufferSlot()]) {
                throw new ShaderCompileException("Vertex attrib with location " + vertexAttrib.location() + " extends beyond buffer stride");
            }
        }
        Optional<BlendFunction> lastBlend = Optional.empty();
        for (ColorTargetState activeColorTargetState : createInfo.colorTargetStates()) {
            if (activeColorTargetState != null) {
                Optional<BlendFunction> currentBlend = activeColorTargetState.blendFunction();
                if (!currentBlend.isPresent()) {
                    continue;
                } else if (lastBlend.isEmpty()) {
                    lastBlend = currentBlend;
                } else if (!currentBlend.equals(lastBlend)) {
                    throw new ShaderCompileException("Blend functions must currently be the same for all color targets");
                }
            }
        }
        if (createInfo.pushConstantsSize() > 128) {
            throw new ShaderCompileException("Maximum push constant size is 128 bytes");
        }
        Map<ShaderType, SpvModule> shadersByType = new EnumMap<>(ShaderType.class);
        for (SpvModule shader : createInfo.shaders()) {
            shadersByType.put(shader.type(), shader);
            List<SpvModule.Reflection.PushConstant> pushConstants = shader.reflect().pushConstants();
            if (!pushConstants.isEmpty()) {
                if (pushConstants.size() > 1) {
                    throw new ShaderCompileException("Shader may define at most one push_constant block");
                }
                SpvModule.Reflection.PushConstant pushConstant = (SpvModule.Reflection.PushConstant) pushConstants.getFirst();
                if (pushConstant.size() > createInfo.pushConstantsSize()) {
                    throw new ShaderCompileException("Shader push constant size exceeds pipeline declared size");
                }
            }
        }
        Int2ReferenceOpenHashMap int2ReferenceOpenHashMap = new Int2ReferenceOpenHashMap();
        for (CompiledRenderPipeline.CreateInfo.Uniform pipelineUniform : createInfo.uniforms()) {
            if (pipelineUniform.inputAttachmentIndex() == -1) {
                throw new ShaderCompileException("Cannot define an input attachment uniform with an unused attachment");
            }
            int2ReferenceOpenHashMap.put(pipelineUniform.binding(), pipelineUniform);
        }
        for (SpvModule shader2 : createInfo.shaders()) {
            SpvModule.Reflection reflectionInfo = shader2.reflect();
            for (SpvModule.Reflection.Descriptor descriptor : reflectionInfo.descriptors()) {
                if (descriptor.descriptorSetIndex() != 0) {
                    throw new ShaderCompileException("Descriptor sets other than 0 not supported");
                }
                CompiledRenderPipeline.CreateInfo.Uniform pipelineUniform2 = (CompiledRenderPipeline.CreateInfo.Uniform) int2ReferenceOpenHashMap.get(descriptor.binding());
                if (pipelineUniform2 == null) {
                    throw new ShaderCompileException("Unable to find shader defined uniform at binding " + descriptor.binding() + " with shader name (" + descriptor.name() + ")");
                }
                int definedResourceType = descriptor.resourceType();
                int expectedResourceType = SpvUtil.resourceType(pipelineUniform2.type());
                int definedDimensions = descriptor.type().dimensions();
                if (expectedResourceType != definedResourceType) {
                    throw new ShaderCompileException("Uniform type in shader does not match expected type from CreateInfo for (" + pipelineUniform2.name() + ")");
                }
                if (definedDimensions != Integer.MAX_VALUE) {
                    switch (definedDimensions) {
                        case 0:
                            throw new ShaderCompileException("1D textures not supported (" + pipelineUniform2.name() + ")");
                        case 1:
                            uniformType = UniformType.COMBINED_IMAGE_SAMPLER;
                            break;
                        case 2:
                            throw new ShaderCompileException("3D textures not supported (" + pipelineUniform2.name() + ")");
                        case 3:
                            uniformType = UniformType.COMBINED_IMAGE_SAMPLER;
                            break;
                        case 4:
                            uniformType = UniformType.COMBINED_IMAGE_SAMPLER;
                            break;
                        case 5:
                            uniformType = UniformType.TEXEL_BUFFER;
                            break;
                        case 6:
                            uniformType = UniformType.INPUT_ATTACHMENT;
                            break;
                        default:
                            throw new ShaderCompileException("Unexpected SpvDim (" + definedDimensions + ") for uniform (" + pipelineUniform2.name() + ")");
                    }
                    UniformType expectedUniformType = uniformType;
                    if (pipelineUniform2.type() != expectedUniformType) {
                        throw new ShaderCompileException("Unexpected dimensions for uniform (" + pipelineUniform2.name() + "), does not match RenderPipeline definition");
                    }
                }
                if (expectedResourceType == 5) {
                    ByteList subpassInputs = createInfo.subpass().inputAttachments();
                    int index = descriptor.inputAttachmentIndex();
                    if (index >= subpassInputs.size()) {
                        throw new ShaderCompileException("Input attachment index " + index + " out of range for subpass");
                    }
                    if (subpassInputs.getByte(index) == -1) {
                        throw new ShaderCompileException("Input attachment " + index + " defined as unused for subpass");
                    }
                }
            }
        }
        if (shadersByType.containsKey(ShaderType.VERTEX)) {
            SpvModule vertexShader = shadersByType.get(ShaderType.VERTEX);
            List<SpvModule.Reflection.InterfaceVariable> vertexShaderInputs = vertexShader.reflect().inputs();
            Int2ObjectArrayMap int2ObjectArrayMap = new Int2ObjectArrayMap();
            for (CompiledRenderPipeline.CreateInfo.AttribBinding attribBinding : createInfo.attribBindings()) {
                int2ObjectArrayMap.put(attribBinding.location(), attribBinding.format());
            }
            for (SpvModule.Reflection.InterfaceVariable vertexShaderInput : vertexShaderInputs) {
                if (vertexShaderInput.decoration(31) != 0) {
                    throw new ShaderCompileException(String.format(Locale.ROOT, "vertex shader (%s) attrib (%s) has component decoration, this is not permitted", vertexShader.name(), vertexShaderInput.name()));
                }
                GpuFormat format = (GpuFormat) int2ObjectArrayMap.get(vertexShaderInput.location());
                if (format == null) {
                    throw new ShaderCompileException(String.format(Locale.ROOT, "vertex shader (%s) attrib (%s) does not have a matching vertex buffer element", vertexShader.name(), vertexShaderInput.name()));
                }
                switch (format.componentType()) {
                    case UNORM_8:
                    case SNORM_8:
                    case UNORM_16:
                    case SNORM_16:
                    case FLOAT_16:
                    case FLOAT_32:
                        i = 13;
                        break;
                    case UINT_8:
                    case UINT_16:
                    case UINT_32:
                        i = 8;
                        break;
                    case SINT_8:
                    case SINT_16:
                    case SINT_32:
                        i = 7;
                        break;
                    default:
                        throw new ShaderCompileException("Unexpected value: " + String.valueOf(format.componentType()));
                }
                int expectedBaseType = i;
                if (expectedBaseType != vertexShaderInput.type().baseType()) {
                    throw new ShaderCompileException(String.format(Locale.ROOT, "Unexpected base type for input attribute %s in vertex shader %s, expected %s got %s", vertexShaderInput.name(), vertexShader.name(), SpvUtil.baseTypeString(expectedBaseType), SpvUtil.baseTypeString(vertexShaderInput.type().baseType())));
                }
                if (vertexShaderInput.type().vectorSize() > format.componentCount()) {
                    throw new ShaderCompileException(String.format(Locale.ROOT, "Not enough components for input attribute %s in vertex shader %s, expected at least %s got %s", vertexShaderInput.name(), vertexShader.name(), Integer.valueOf(vertexShaderInput.type().vectorSize()), Integer.valueOf(format.componentCount())));
                }
            }
        }
        if (shadersByType.containsKey(ShaderType.VERTEX)) {
            String vertexStageName = shadersByType.get(ShaderType.VERTEX).name();
            Int2ObjectMap<InterfaceVariableInfo> outputSlotMap = generateSlotMap(shadersByType.get(ShaderType.VERTEX).reflect().outputs(), vertexStageName, ShaderType.VERTEX);
            String fragmentStageName = shadersByType.get(ShaderType.FRAGMENT).name();
            Int2ObjectMap<InterfaceVariableInfo> inputSlotMap = generateSlotMap(shadersByType.get(ShaderType.FRAGMENT).reflect().inputs(), vertexStageName, ShaderType.FRAGMENT);
            ObjectIterator it = inputSlotMap.int2ObjectEntrySet().iterator();
            while (it.hasNext()) {
                Int2ObjectMap.Entry<InterfaceVariableInfo> entry = (Int2ObjectMap.Entry) it.next();
                int location = entry.getIntKey();
                InterfaceVariableInfo input = (InterfaceVariableInfo) entry.getValue();
                if (!$assertionsDisabled && input == null) {
                    throw new AssertionError();
                }
                InterfaceVariableInfo output = (InterfaceVariableInfo) outputSlotMap.get(location);
                if (output == null) {
                    throw new ShaderCompileException(String.format(Locale.ROOT, "Vertex shader (%s) missing output at location %d consumed by Fragment shader (%s)", vertexStageName, Integer.valueOf(location), fragmentStageName));
                }
                if (!output.equals(input)) {
                    if (output.baseType() != input.baseType()) {
                        throw new ShaderCompileException(String.format(Locale.ROOT, "Vertex shader (%s) and Fragment shader (%s) have base type mismatch at location %d of %s and %s.", vertexStageName, fragmentStageName, Integer.valueOf(location), SpvUtil.baseTypeString(output.baseType()), SpvUtil.baseTypeString(input.baseType())));
                    }
                    if (output.vectorLength() != input.vectorLength()) {
                        throw new ShaderCompileException(String.format(Locale.ROOT, "Vertex shader (%s) and Fragment shader (%s) have vector length mismatch at location %d of %d and %d.", vertexStageName, fragmentStageName, Integer.valueOf(location), Integer.valueOf(output.vectorLength()), Integer.valueOf(input.vectorLength())));
                    }
                    if (output.flatInterpolated() != input.flatInterpolated()) {
                        Locale locale = Locale.ROOT;
                        Object[] objArr = new Object[4];
                        objArr[0] = vertexStageName;
                        objArr[1] = fragmentStageName;
                        objArr[2] = Integer.valueOf(location);
                        objArr[3] = output.flatInterpolated() ? "vertex" : "fragment";
                        throw new ShaderCompileException(String.format(locale, "Vertex shader (%s) and Fragment shader (%s) have mismatched interpolation at location %d, flat in %s", objArr));
                    }
                }
            }
            return;
        }
        throw new ShaderCompileException("Unable to determine Vertex stage");
    }

    private static Int2ObjectMap<InterfaceVariableInfo> generateSlotMap(final List<SpvModule.Reflection.InterfaceVariable> interfaceVariables, final String stageName, final ShaderType shaderType) throws ShaderCompileException {
        Int2ObjectArrayMap int2ObjectArrayMap = new Int2ObjectArrayMap();
        for (SpvModule.Reflection.InterfaceVariable interfaceVariable : interfaceVariables) {
            SpvModule.Reflection.Type interfaceVariableType = interfaceVariable.type();
            int baseLocation = interfaceVariable.location();
            if (interfaceVariable.decoration(31) != 0) {
                throw new ShaderCompileException(String.format(Locale.ROOT, "%s shader (%s) interface (%s) has component decoration, this is not permitted", shaderType.getName(), stageName, interfaceVariable.name()));
            }
            switch (interfaceVariableType.baseType()) {
                case 9:
                case 10:
                case 14:
                case 15:
                    throw new ShaderCompileException(String.format(Locale.ROOT, "Unsupported interface variable type %s in %s shader (%s) location %d", SpvUtil.baseTypeString(interfaceVariableType.baseType()), shaderType.getName(), stageName, Integer.valueOf(baseLocation)));
                case 11:
                case 12:
                case 13:
                default:
                    InterfaceVariableInfo info = new InterfaceVariableInfo(interfaceVariableType.baseType(), interfaceVariableType.vectorSize(), interfaceVariable.hasDecoration(14));
                    int totalArraySize = 1;
                    int arrayDimensions = interfaceVariableType.arrayDimensions();
                    if (arrayDimensions > 0) {
                        for (int i = 0; i < arrayDimensions; i++) {
                            totalArraySize *= interfaceVariableType.arrayLength(i);
                        }
                    }
                    for (int i2 = 0; i2 < totalArraySize; i2++) {
                        int2ObjectArrayMap.put(baseLocation + i2, info);
                    }
            }
        }
        return int2ObjectArrayMap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/frontend/shaders/PipelineValidator$InterfaceVariableInfo.class */
    public static final class InterfaceVariableInfo extends Record {
        private final int baseType;
        private final int vectorLength;
        private final boolean flatInterpolated;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.frontend.shaders.PipelineValidator.InterfaceVariableInfo.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.frontend.shaders.PipelineValidator.InterfaceVariableInfo.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.frontend.shaders.PipelineValidator.InterfaceVariableInfo.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.frontend.shaders.PipelineValidator.InterfaceVariableInfo.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.frontend.shaders.PipelineValidator.InterfaceVariableInfo.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.frontend.shaders.PipelineValidator.InterfaceVariableInfo.equals(java.lang.Object):boolean");
        }

        private InterfaceVariableInfo(int baseType, int vectorLength, boolean flatInterpolated) {
            this.baseType = baseType;
            this.vectorLength = vectorLength;
            this.flatInterpolated = flatInterpolated;
        }

        public int baseType() {
            return this.baseType;
        }

        public int vectorLength() {
            return this.vectorLength;
        }

        public boolean flatInterpolated() {
            return this.flatInterpolated;
        }
    }
}
