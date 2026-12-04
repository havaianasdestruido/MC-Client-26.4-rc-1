package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.pipeline.ShaderSource;
import com.mojang.jtracy.TracyClient;
import com.mojang.jtracy.Zone;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.util.ShaderCompileException;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.nio.ByteBuffer;
import java.util.Map;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.shaderc.Shaderc;
import org.lwjgl.util.shaderc.ShadercIncludeResolve;
import org.lwjgl.util.shaderc.ShadercIncludeResultRelease;

/* loaded from: client (1).jar:com/mojang/blaze3d/pipeline/GlslCompiler.class */
public class GlslCompiler implements UncheckedAutoCloseable {
    private final LongArrayList compilers = new LongArrayList();
    private final ShadercIncludeResultRelease includeResultRelease = ShadercIncludeResultRelease.create(GlslCompiler::releaseIncludeResult);
    private final ShaderSource.CachedIncludeSource missingIncludeResult = ShaderSource.CachedIncludeSource.createError("not found");
    private final ShaderSource.CachedIncludeSource malformedIdResult = ShaderSource.CachedIncludeSource.createError("malformed id");

    private ShaderSource.CachedIncludeSource processInclude(final ShaderSource shaderSource, final String requestedShader) {
        Identifier id = Identifier.tryParse(requestedShader);
        if (id == null) {
            return this.malformedIdResult;
        }
        ShaderSource.CachedIncludeSource shaderContents = shaderSource.getInclude(id);
        if (shaderContents == null) {
            return this.missingIncludeResult;
        }
        return shaderContents;
    }

    private ShadercIncludeResolve createIncludeResolver(final ShaderSource shaderSource) {
        return ShadercIncludeResolve.create(j, requested_source, i, j2, j3 -> {
            String requestedShader = MemoryUtil.memASCII(requested_source);
            return processInclude(shaderSource, requestedShader).includeResultPtr();
        });
    }

    private static void releaseIncludeResult(final long user_data, final long include_result) {
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        this.includeResultRelease.close();
        this.malformedIdResult.close();
        this.missingIncludeResult.close();
        this.compilers.forEach(Shaderc::shaderc_compiler_release);
        this.compilers.clear();
    }

    private synchronized long acquireCompiler() {
        if (this.compilers.isEmpty()) {
            return Shaderc.shaderc_compiler_initialize();
        }
        return this.compilers.popLong();
    }

    private synchronized void releaseCompiler(final long compiler) {
        this.compilers.add(compiler);
    }

    private long createBaseShaderOptions(final DeviceInfo deviceInfo) {
        long shaderOptions = Shaderc.shaderc_compile_options_initialize();
        Shaderc.shaderc_compile_options_set_target_env(shaderOptions, 0, 4202496);
        Shaderc.shaderc_compile_options_set_auto_bind_uniforms(shaderOptions, true);
        Shaderc.shaderc_compile_options_set_preserve_bindings(shaderOptions, false);
        Shaderc.shaderc_compile_options_set_generate_debug_info(shaderOptions);
        Shaderc.shaderc_compile_options_set_optimization_level(shaderOptions, 0);
        if (deviceInfo.isZZeroToOne()) {
            Shaderc.shaderc_compile_options_add_macro_definition(shaderOptions, "RENDERPEARL_DEPTH_IS_ZERO_TO_ONE", LocalTime.ROOT_LOCALE);
        }
        if (deviceInfo.hintsAndWorkarounds().isExplicitDepthRequired()) {
            Shaderc.shaderc_compile_options_add_macro_definition(shaderOptions, "RENDERPEARL_EXPLICIT_DEPTH_INVARIANCE", LocalTime.ROOT_LOCALE);
        }
        if (deviceInfo.features().shaderDrawParameters()) {
            Shaderc.shaderc_compile_options_add_macro_definition(shaderOptions, "RENDERPEARL_INSTANCE_INDEX_INCLUDES_BASE_INSTANCE", LocalTime.ROOT_LOCALE);
        }
        return shaderOptions;
    }

    public ByteBuffer compileToSpv(final String name, final String source, final ShaderType type, final ShaderDefines shaderDefines, final ShaderSource shaderSource, final DeviceInfo deviceInfo) throws ShaderCompileException {
        int shaderType = type == ShaderType.FRAGMENT ? 1 : 0;
        ByteBuffer sourceBuffer = MemoryUtil.memUTF8(source, false);
        ByteBuffer filenameBuffer = MemoryUtil.memUTF8(name);
        ByteBuffer entrypointBuffer = MemoryUtil.memUTF8("main");
        long shaderOptions = createBaseShaderOptions(deviceInfo);
        for (Map.Entry<String, String> macro : shaderDefines.values().entrySet()) {
            Shaderc.shaderc_compile_options_add_macro_definition(shaderOptions, macro.getKey(), macro.getValue());
        }
        for (String flag : shaderDefines.flags()) {
            Shaderc.shaderc_compile_options_add_macro_definition(shaderOptions, flag, LocalTime.ROOT_LOCALE);
        }
        ShadercIncludeResolve includeResolver = createIncludeResolver(shaderSource);
        try {
            Shaderc.shaderc_compile_options_set_include_callbacks(shaderOptions, includeResolver, this.includeResultRelease, 0L);
            long compiler = acquireCompiler();
            Zone tracyZone = TracyClient.beginZone("Compile to SPV", false);
            try {
                tracyZone.addText(name);
                long result = Shaderc.shaderc_compile_into_spv(compiler, sourceBuffer, shaderType, filenameBuffer, entrypointBuffer, shaderOptions);
                if (tracyZone != null) {
                    tracyZone.close();
                }
                releaseCompiler(compiler);
                int status = Shaderc.shaderc_result_get_compilation_status(result);
                if (status != 0) {
                    throw new ShaderCompileException("Couldn't parse GLSL: " + Shaderc.shaderc_result_get_error_message(result));
                }
                ByteBuffer spirv = Shaderc.shaderc_result_get_bytes(result);
                ByteBuffer copy = MemoryUtil.memCalloc(spirv.remaining());
                MemoryUtil.memCopy(spirv, copy);
                Shaderc.shaderc_result_release(result);
                Shaderc.shaderc_compile_options_release(shaderOptions);
                MemoryUtil.memFree(entrypointBuffer);
                MemoryUtil.memFree(filenameBuffer);
                MemoryUtil.memFree(sourceBuffer);
                if (includeResolver != null) {
                    includeResolver.close();
                }
                return copy;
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
        } catch (Throwable th3) {
            if (includeResolver != null) {
                try {
                    includeResolver.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
            }
            throw th3;
        }
    }
}
