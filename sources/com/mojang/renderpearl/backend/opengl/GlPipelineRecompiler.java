package com.mojang.renderpearl.backend.opengl;

import com.mojang.jtracy.TracyClient;
import com.mojang.jtracy.Zone;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.frontend.shaders.SpvUtil;
import com.mojang.renderpearl.util.PlatformUtil;
import com.mojang.renderpearl.util.ShaderCompileException;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceArrayMap;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.nio.IntBuffer;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.spvc.Spvc;
import org.lwjgl.util.spvc.SpvcReflectedResource;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlPipelineRecompiler.class */
public class GlPipelineRecompiler {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int MAX_LOG_LENGTH = 32768;
    public static final String UNIFORM_FORMAT_STRING = "_uniform_%02d_%02d";
    public static final String PUSH_CONSTANT_BLOCK_NAME = "_push_constants";
    private final GlStateManager stateManager;
    private final GlDebugLabel debugLabels;
    private final boolean drawParametersSupported;
    private final boolean debugMode;

    public GlPipelineRecompiler(final GlStateManager stateManager, final GlDebugLabel debugLabels, final boolean drawParametersSupported, final boolean debugMode) {
        this.stateManager = stateManager;
        this.debugLabels = debugLabels;
        this.drawParametersSupported = drawParametersSupported;
        this.debugMode = debugMode;
    }

    private String decompileShader(final SpvModule spvModule) throws ShaderCompileException {
        int i;
        IntBuffer spirv = spvModule.spv().asIntBuffer();
        long spvcContext = 0;
        try {
            MemoryStack stack = MemoryStack.stackPush();
            PointerBuffer pointerReturnBuffer = stack.callocPointer(1);
            SpvUtil.throwIfError(Spvc.spvc_context_create(pointerReturnBuffer), "Couldn't create spvc context");
            spvcContext = pointerReturnBuffer.get(0);
            SpvUtil.throwIfError(Spvc.spvc_context_parse_spirv(spvcContext, spirv, spirv.remaining(), pointerReturnBuffer), "Couldn't parse spirv");
            long ir = pointerReturnBuffer.get(0);
            SpvUtil.throwIfError(Spvc.spvc_context_create_compiler(spvcContext, 1, ir, 0, pointerReturnBuffer), "Couldn't create compiler");
            long compiler = pointerReturnBuffer.get(0);
            Spvc.spvc_compiler_create_compiler_options(compiler, pointerReturnBuffer);
            long options = pointerReturnBuffer.get(0);
            Spvc.spvc_compiler_options_set_uint(options, 33554440, 330);
            Spvc.spvc_compiler_options_set_bool(options, 33554439, false);
            Spvc.spvc_compiler_options_set_bool(options, 33554465, true);
            Spvc.spvc_compiler_options_set_bool(options, 33554437, this.drawParametersSupported);
            if (!this.debugMode) {
                Spvc.spvc_compiler_options_set_bool(options, 16777270, true);
                Spvc.spvc_compiler_options_set_bool(options, 16777218, true);
            }
            SpvUtil.throwIfError(Spvc.spvc_compiler_create_shader_resources(compiler, pointerReturnBuffer), "Couldn't create resource list");
            long spvcResources = pointerReturnBuffer.get(0);
            if (!this.debugMode) {
                if (spvModule.type() == ShaderType.VERTEX) {
                    renameInterfaceVariables(compiler, spvcResources, 3, "_vert_input_%02d");
                }
                if (spvModule.type() == ShaderType.FRAGMENT) {
                    renameInterfaceVariables(compiler, spvcResources, 4, "_frag_output_%02d");
                }
            }
            if (!this.debugMode || PlatformUtil.IS_MACOS) {
                if (spvModule.type() == ShaderType.VERTEX || spvModule.type() == ShaderType.FRAGMENT) {
                    renameInterfaceVariables(compiler, spvcResources, spvModule.type() == ShaderType.FRAGMENT ? 3 : 4, "_interface_variable_%02d");
                }
            } else {
                Spvc.spvc_compiler_options_set_bool(options, 33554438, true);
            }
            for (int i2 = 0; i2 < SpvUtil.DESCRIPTOR_TYPES.size(); i2++) {
                int descriptorType = SpvUtil.DESCRIPTOR_TYPES.getInt(i2);
                renameDescriptors(compiler, spvcResources, descriptorType);
            }
            renameDescriptors(compiler, spvcResources, 9);
            String entryPoint = spvModule.entryPoint();
            switch (spvModule.type()) {
                case VERTEX:
                    i = 0;
                    break;
                case FRAGMENT:
                    i = 4;
                    break;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
            Spvc.spvc_compiler_set_entry_point(compiler, entryPoint, i);
            Spvc.spvc_compiler_install_compiler_options(compiler, options);
            Spvc.spvc_compiler_compile(compiler, pointerReturnBuffer);
            String memASCII = MemoryUtil.memASCII(pointerReturnBuffer.get(0));
            if (stack != null) {
                stack.close();
            }
            return memASCII;
        } finally {
            if (spvcContext != 0) {
                Spvc.spvc_context_destroy(spvcContext);
            }
        }
    }

    private void renameInterfaceVariables(final long compiler, final long spvcResources, final int resourceType, final String formatString) throws ShaderCompileException {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            PointerBuffer countPointer = stack.callocPointer(1);
            stack.callocInt(1);
            PointerBuffer pointerReturnBuffer = stack.callocPointer(1);
            SpvUtil.throwIfError(Spvc.spvc_resources_get_resource_list_for_type(spvcResources, resourceType, pointerReturnBuffer, countPointer), "Couldn't get resource list");
            long interfaceVariableCount = countPointer.get(0);
            SpvcReflectedResource.Buffer interfaceVariables = SpvcReflectedResource.create(pointerReturnBuffer.get(0), (int) interfaceVariableCount);
            for (int i = 0; i < interfaceVariableCount; i++) {
                SpvcReflectedResource interfaceVariable = interfaceVariables.get(i);
                int location = Spvc.spvc_compiler_get_decoration(compiler, interfaceVariable.id(), 30);
                Spvc.spvc_compiler_set_name(compiler, interfaceVariable.id(), String.format(Locale.ROOT, formatString, Integer.valueOf(location)));
            }
            if (stack != null) {
                stack.close();
            }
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

    private void renameDescriptors(final long compiler, final long spvcResources, final int resourceType) throws ShaderCompileException {
        String existingBlockName;
        String existingBlockName2;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            PointerBuffer pointerReturnBuffer = stack.callocPointer(1);
            stack.callocInt(1);
            PointerBuffer countPointer = stack.callocPointer(1);
            SpvUtil.throwIfError(Spvc.spvc_resources_get_resource_list_for_type(spvcResources, resourceType, pointerReturnBuffer, countPointer), "Couldn't list input variables");
            long resourceCount = countPointer.get(0);
            SpvcReflectedResource.Buffer resources = SpvcReflectedResource.create(pointerReturnBuffer.get(0), (int) resourceCount);
            for (int i = 0; i < resourceCount; i++) {
                SpvcReflectedResource resource = resources.get(i);
                int descriptorSet = Spvc.spvc_compiler_get_decoration(compiler, resource.id(), 34);
                int binding = Spvc.spvc_compiler_get_decoration(compiler, resource.id(), 33);
                switch (resourceType) {
                    case 1:
                    case 2:
                        String blockName = String.format(Locale.ROOT, "_uniform_instance_%02d_%02d", Integer.valueOf(descriptorSet), Integer.valueOf(binding));
                        if (this.debugMode && (existingBlockName = Spvc.spvc_compiler_get_name(compiler, resource.base_type_id())) != null) {
                            blockName = existingBlockName;
                        }
                        Spvc.spvc_compiler_set_name(compiler, resource.id(), blockName);
                        Spvc.spvc_compiler_set_name(compiler, resource.base_type_id(), String.format(Locale.ROOT, UNIFORM_FORMAT_STRING, Integer.valueOf(descriptorSet), Integer.valueOf(binding)));
                        break;
                    case 3:
                    case 4:
                    case 8:
                    default:
                        throw new IllegalArgumentException("Attempt to rename unhandled descriptor type");
                    case 5:
                    case 6:
                    case 7:
                    case 10:
                    case 11:
                        Spvc.spvc_compiler_set_name(compiler, resource.id(), String.format(Locale.ROOT, UNIFORM_FORMAT_STRING, Integer.valueOf(descriptorSet), Integer.valueOf(binding)));
                        break;
                    case 9:
                        String blockName2 = "_push_constants_instance";
                        if (this.debugMode && (existingBlockName2 = Spvc.spvc_compiler_get_name(compiler, resource.base_type_id())) != null) {
                            blockName2 = existingBlockName2;
                        }
                        Spvc.spvc_compiler_set_name(compiler, resource.id(), blockName2);
                        Spvc.spvc_compiler_set_name(compiler, resource.base_type_id(), PUSH_CONSTANT_BLOCK_NAME);
                        break;
                }
            }
            if (stack != null) {
                stack.close();
            }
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

    private GlShaderModule compileShader(final String name, final ShaderType type, final String source) {
        int shaderId = GL33C.glCreateShader(GlConst.toGl(type));
        this.stateManager.glShaderSource(shaderId, source);
        GL33C.glCompileShader(shaderId);
        if (GL33C.glGetShaderi(shaderId, (int) GlConst.GL_COMPILE_STATUS) == 0) {
            String logInfo = StringUtils.trim(GL33C.glGetShaderInfoLog(shaderId, 32768));
            LOGGER.error("Couldn't compile {} shader for pipeline ({}): {}", new Object[]{type.getName(), name, logInfo});
            return GlShaderModule.INVALID_SHADER;
        }
        GlShaderModule module = new GlShaderModule(shaderId, name, type);
        this.debugLabels.applyLabel(module);
        return module;
    }

    public Map<SpvModule, String> decompileShaders(final CompiledRenderPipeline.CreateInfo createInfo) {
        try {
            Zone tracyZone = TracyClient.beginZone("Decompile shaders", false);
            tracyZone.addText(createInfo.name());
            Reference2ReferenceArrayMap reference2ReferenceArrayMap = new Reference2ReferenceArrayMap();
            for (SpvModule shader : createInfo.shaders()) {
                reference2ReferenceArrayMap.put(shader, decompileShader(shader));
            }
            if (tracyZone != null) {
                tracyZone.close();
            }
            return reference2ReferenceArrayMap;
        } catch (ShaderCompileException e) {
            LOGGER.error("Couldn't compile program for pipeline {}", createInfo.name(), e);
            return null;
        }
    }

    public GlProgram compileProgram(final CompiledRenderPipeline.CreateInfo createInfo, final Map<SpvModule, String> decompiledShaders) {
        ReferenceArrayList referenceArrayList = new ReferenceArrayList();
        try {
            try {
                Zone tracyZone = TracyClient.beginZone("Build GlProgram", false);
                try {
                    tracyZone.addText(createInfo.name());
                    for (SpvModule shader : createInfo.shaders()) {
                        String decompiledSource = decompiledShaders.get(shader);
                        GlShaderModule compiledShader = compileShader(shader.name(), shader.type(), decompiledSource);
                        if (compiledShader == GlShaderModule.INVALID_SHADER) {
                            if (tracyZone != null) {
                                tracyZone.close();
                            }
                            referenceArrayList.forEach((v0) -> {
                                v0.close();
                            });
                            return null;
                        }
                        referenceArrayList.add(compiledShader);
                    }
                    GlProgram compiled = GlProgram.link(referenceArrayList, createInfo.name());
                    compiled.setupBindGroupLayouts(this.stateManager, createInfo.uniforms());
                    this.debugLabels.applyLabel(compiled);
                    if (tracyZone != null) {
                        tracyZone.close();
                    }
                    referenceArrayList.forEach((v0) -> {
                        v0.close();
                    });
                    return compiled;
                } catch (Throwable th) {
                    if (tracyZone != null) {
                        try {
                            tracyZone.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (ShaderCompileException | IllegalArgumentException e) {
                LOGGER.error("Couldn't compile program for pipeline {}", createInfo.name(), e);
                referenceArrayList.forEach((v0) -> {
                    v0.close();
                });
                return null;
            }
        } catch (Throwable th3) {
            referenceArrayList.forEach((v0) -> {
                v0.close();
            });
            throw th3;
        }
    }
}
