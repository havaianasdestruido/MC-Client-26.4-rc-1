package com.mojang.renderpearl.frontend.shaders;

import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.util.ShaderCompileException;
import it.unimi.dsi.fastutil.ints.IntList;
import java.nio.IntBuffer;
import net.minecraft.ExitCodes;
import org.lwjgl.util.spvc.Spvc;
import org.lwjgl.util.spvc.SpvcReflectedResource;

/* loaded from: client (1).jar:com/mojang/renderpearl/frontend/shaders/SpvUtil.class */
public class SpvUtil {
    public static final IntList DESCRIPTOR_TYPES = IntList.of(new int[]{5, 1, 2, 6, 7, 10, 11});

    public static void crashIfError(final int result, final String message) {
        if (result == 0) {
            return;
        }
        throw new IllegalStateException(message + " (" + spvcErrorString(result) + ")");
    }

    public static void throwIfError(final int result, final String message) throws ShaderCompileException {
        if (result == 0) {
            return;
        }
        throw new ShaderCompileException(message + " (" + spvcErrorString(result) + ")");
    }

    public static String spvcErrorString(final int result) {
        switch (result) {
            case ExitCodes.EXIT_CODE_CRASH_EARLY_ARGUMENT_LIBRARY_LOAD /* -4 */:
                return "SPVC_ERROR_INVALID_ARGUMENT";
            case ExitCodes.EXIT_CODE_CRASH_EARLY_NO_MODULES /* -3 */:
                return "SPVC_ERROR_OUT_OF_MEMORY";
            case ExitCodes.EXIT_CODE_CRASH_WITHOUT_REPORT /* -2 */:
                return "SPVC_ERROR_UNSUPPORTED_SPIRV";
            case -1:
                return "SPVC_ERROR_INVALID_SPIRV";
            default:
                return Integer.toString(result);
        }
    }

    public static int getDecorationOffset(final long compiler, final SpvcReflectedResource resource, final int decoration, final IntBuffer returnBuffer) throws ShaderCompileException {
        if (!Spvc.spvc_compiler_get_binary_offset_for_decoration(compiler, resource.id(), decoration, returnBuffer)) {
            throw new ShaderCompileException("Couldn't find byte offset for location decoration of " + resource.nameString());
        }
        return returnBuffer.get(0);
    }

    public static int resourceType(final UniformType uniformType) {
        switch (uniformType) {
            case COMBINED_IMAGE_SAMPLER:
                return 7;
            case UNIFORM_BUFFER:
                return 1;
            case TEXEL_BUFFER:
                return 7;
            case INPUT_ATTACHMENT:
                return 5;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static String baseTypeString(final int baseType) {
        switch (baseType) {
            case 0:
                return "unknown";
            case 1:
                return "void";
            case 2:
                return "bool";
            case 3:
                return "int8";
            case 4:
                return "uint8";
            case 5:
                return "int16";
            case 6:
                return "uint16";
            case 7:
                return "int32";
            case 8:
                return "uint32";
            case 9:
                return "int64";
            case 10:
                return "uint64";
            case 11:
                return "atomic_counter";
            case 12:
                return "fp16";
            case 13:
                return "fp32";
            case 14:
                return "fp64";
            case 15:
                return "struct";
            case 16:
                return "image";
            case 17:
                return "sampled_image";
            case 18:
                return "sampler";
            case 19:
                return "acceleration_structure";
            default:
                return "UNKNOWN_TYPE";
        }
    }

    public static int executionModel(final ShaderType type) {
        switch (type) {
            case VERTEX:
                return 0;
            case FRAGMENT:
                return 4;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static String validationErrorString(final int result) {
        switch (result) {
            case -17:
                return "SPV_ERROR_FNVAR";
            case -16:
                return "SPV_ERROR_WRONG_VERSION";
            case -15:
                return "SPV_ERROR_MISSING_EXTENSION";
            case -14:
                return "SPV_ERROR_INVALID_DATA";
            case -13:
                return "SPV_ERROR_INVALID_CAPABILITY";
            case -12:
                return "SPV_ERROR_INVALID_LAYOUT";
            case -11:
                return "SPV_ERROR_INVALID_CFG";
            case -10:
                return "SPV_ERROR_INVALID_ID";
            case -9:
                return "SPV_ERROR_INVALID_LOOKUP";
            case ExitCodes.EXIT_CODE_CLIENT_WATCHDOG /* -8 */:
                return "SPV_ERROR_INVALID_DIAGNOSTIC";
            case ExitCodes.EXIT_CODE_VERSION_PARSING_FAIL /* -7 */:
                return "SPV_ERROR_INVALID_VALUE";
            case ExitCodes.EXIT_CODE_CRASH_SHUTDOWN /* -6 */:
                return "SPV_ERROR_INVALID_TABLE";
            case ExitCodes.EXIT_CODE_CRASH_EARLY_ARGUMENT_PARSE /* -5 */:
                return "SPV_ERROR_INVALID_TEXT";
            case ExitCodes.EXIT_CODE_CRASH_EARLY_ARGUMENT_LIBRARY_LOAD /* -4 */:
                return "SPV_ERROR_INVALID_BINARY";
            case ExitCodes.EXIT_CODE_CRASH_EARLY_NO_MODULES /* -3 */:
                return "SPV_ERROR_INVALID_POINTER";
            case ExitCodes.EXIT_CODE_CRASH_WITHOUT_REPORT /* -2 */:
                return "SPV_ERROR_OUT_OF_MEMORY";
            case -1:
                return "SPV_ERROR_INTERNAL";
            case 0:
                return "SPV_SUCCESS";
            case 1:
                return "SPV_UNSUPPORTED";
            case 2:
                return "SPV_END_OF_STREAM";
            case 3:
                return "SPV_WARNING";
            case 4:
                return "SPV_FAILED_MATCH";
            case 5:
                return "SPV_REQUESTED_TERMINATION";
            default:
                return "Unknown(" + result + ")";
        }
    }
}
