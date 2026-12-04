package com.mojang.renderpearl.backend.opengl;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendOp;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PolygonMode;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.StencilTest;
import com.mojang.renderpearl.api.textures.AddressMode;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlConst.class */
public class GlConst {
    public static final int GL_READ_FRAMEBUFFER = 36008;
    public static final int GL_DRAW_FRAMEBUFFER = 36009;
    public static final int GL_TRUE = 1;
    public static final int GL_FALSE = 0;
    public static final int GL_NONE = 0;
    public static final int GL_LINES = 1;
    public static final int GL_LINE_STRIP = 3;
    public static final int GL_TRIANGLE_STRIP = 5;
    public static final int GL_TRIANGLE_FAN = 6;
    public static final int GL_TRIANGLES = 4;
    public static final int GL_POINTS = 0;
    public static final int GL_WRITE_ONLY = 35001;
    public static final int GL_READ_ONLY = 35000;
    public static final int GL_READ_WRITE = 35002;
    public static final int GL_MAP_READ_BIT = 1;
    public static final int GL_MAP_WRITE_BIT = 2;
    public static final int GL_EQUAL = 514;
    public static final int GL_LEQUAL = 515;
    public static final int GL_LESS = 513;
    public static final int GL_GREATER = 516;
    public static final int GL_GEQUAL = 518;
    public static final int GL_ALWAYS = 519;
    public static final int GL_TEXTURE_MAG_FILTER = 10240;
    public static final int GL_TEXTURE_MIN_FILTER = 10241;
    public static final int GL_TEXTURE_WRAP_S = 10242;
    public static final int GL_TEXTURE_WRAP_T = 10243;
    public static final int GL_NEAREST = 9728;
    public static final int GL_LINEAR = 9729;
    public static final int GL_NEAREST_MIPMAP_LINEAR = 9986;
    public static final int GL_LINEAR_MIPMAP_LINEAR = 9987;
    public static final int GL_CLAMP_TO_EDGE = 33071;
    public static final int GL_REPEAT = 10497;
    public static final int GL_FRONT = 1028;
    public static final int GL_FRONT_AND_BACK = 1032;
    public static final int GL_LINE = 6913;
    public static final int GL_FILL = 6914;
    public static final int GL_BYTE = 5120;
    public static final int GL_UNSIGNED_BYTE = 5121;
    public static final int GL_SHORT = 5122;
    public static final int GL_UNSIGNED_SHORT = 5123;
    public static final int GL_INT = 5124;
    public static final int GL_UNSIGNED_INT = 5125;
    public static final int GL_FLOAT = 5126;
    public static final int GL_ZERO = 0;
    public static final int GL_ONE = 1;
    public static final int GL_SRC_COLOR = 768;
    public static final int GL_ONE_MINUS_SRC_COLOR = 769;
    public static final int GL_SRC_ALPHA = 770;
    public static final int GL_ONE_MINUS_SRC_ALPHA = 771;
    public static final int GL_DST_ALPHA = 772;
    public static final int GL_ONE_MINUS_DST_ALPHA = 773;
    public static final int GL_DST_COLOR = 774;
    public static final int GL_ONE_MINUS_DST_COLOR = 775;
    public static final int GL_REPLACE = 7681;
    public static final int GL_DEPTH_BUFFER_BIT = 256;
    public static final int GL_COLOR_BUFFER_BIT = 16384;
    public static final int GL_RGBA8 = 32856;
    public static final int GL_PROXY_TEXTURE_2D = 32868;
    public static final int GL_RGBA = 6408;
    public static final int GL_TEXTURE_WIDTH = 4096;
    public static final int GL_BGR = 32992;
    public static final int GL_FUNC_ADD = 32774;
    public static final int GL_MIN = 32775;
    public static final int GL_MAX = 32776;
    public static final int GL_FUNC_SUBTRACT = 32778;
    public static final int GL_FUNC_REVERSE_SUBTRACT = 32779;
    public static final int GL_DEPTH_COMPONENT24 = 33190;
    public static final int GL_STATIC_DRAW = 35044;
    public static final int GL_DYNAMIC_DRAW = 35048;
    public static final int GL_STREAM_DRAW = 35040;
    public static final int GL_STATIC_READ = 35045;
    public static final int GL_DYNAMIC_READ = 35049;
    public static final int GL_STREAM_READ = 35041;
    public static final int GL_STATIC_COPY = 35046;
    public static final int GL_DYNAMIC_COPY = 35050;
    public static final int GL_STREAM_COPY = 35042;
    public static final int GL_SYNC_GPU_COMMANDS_COMPLETE = 37143;
    public static final int GL_TIMEOUT_EXPIRED = 37147;
    public static final int GL_WAIT_FAILED = 37149;
    public static final int GL_UNPACK_SWAP_BYTES = 3312;
    public static final int GL_UNPACK_LSB_FIRST = 3313;
    public static final int GL_UNPACK_ROW_LENGTH = 3314;
    public static final int GL_UNPACK_SKIP_ROWS = 3315;
    public static final int GL_UNPACK_SKIP_PIXELS = 3316;
    public static final int GL_UNPACK_ALIGNMENT = 3317;
    public static final int GL_PACK_ALIGNMENT = 3333;
    public static final int GL_PACK_ROW_LENGTH = 3330;
    public static final int GL_MAX_TEXTURE_SIZE = 3379;
    public static final int GL_TEXTURE_2D = 3553;
    public static final int[] CUBEMAP_TARGETS = {34069, 34070, 34071, 34072, 34073, 34074};
    public static final int GL_DEPTH_COMPONENT = 6402;
    public static final int GL_DEPTH_COMPONENT32 = 33191;
    public static final int GL_FRAMEBUFFER = 36160;
    public static final int GL_RENDERBUFFER = 36161;
    public static final int GL_COLOR_ATTACHMENT0 = 36064;
    public static final int GL_DEPTH_ATTACHMENT = 36096;
    public static final int GL_FRAMEBUFFER_COMPLETE = 36053;
    public static final int GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
    public static final int GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT = 36055;
    public static final int GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
    public static final int GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
    public static final int GL_FRAMEBUFFER_UNSUPPORTED = 36061;
    public static final int GL_LINK_STATUS = 35714;
    public static final int GL_COMPILE_STATUS = 35713;
    public static final int GL_VERTEX_SHADER = 35633;
    public static final int GL_FRAGMENT_SHADER = 35632;
    public static final int GL_TEXTURE0 = 33984;
    public static final int GL_TEXTURE1 = 33985;
    public static final int GL_TEXTURE2 = 33986;
    public static final int GL_TEXTURE_COMPARE_MODE = 34892;
    public static final int GL_ARRAY_BUFFER = 34962;
    public static final int GL_ELEMENT_ARRAY_BUFFER = 34963;
    public static final int GL_PIXEL_PACK_BUFFER = 35051;
    public static final int GL_COPY_READ_BUFFER = 36662;
    public static final int GL_COPY_WRITE_BUFFER = 36663;
    public static final int GL_PIXEL_UNPACK_BUFFER = 35052;
    public static final int GL_UNIFORM_BUFFER = 35345;
    public static final int GL_RGB = 6407;
    public static final int GL_RG = 33319;
    public static final int GL_R8 = 33321;
    public static final int GL_RED = 6403;
    public static final int GL_OUT_OF_MEMORY = 1285;

    public static int toGl(final CompareOp compareOp) {
        switch (compareOp) {
            case ALWAYS_PASS:
                return GL_ALWAYS;
            case LESS_THAN:
                return GL_LESS;
            case LESS_THAN_OR_EQUAL:
                return GL_LEQUAL;
            case EQUAL:
                return GL_EQUAL;
            case NOT_EQUAL:
                return 517;
            case GREATER_THAN_OR_EQUAL:
                return GL_GEQUAL;
            case GREATER_THAN:
                return GL_GREATER;
            case NEVER_PASS:
                return 512;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toGl(final PolygonMode polygonMode) {
        switch (polygonMode) {
            case WIREFRAME:
                return GL_LINE;
            default:
                return GL_FILL;
        }
    }

    public static int toGl(final BlendFactor blendFactor) {
        switch (blendFactor) {
            case CONSTANT_ALPHA:
                return 32771;
            case CONSTANT_COLOR:
                return 32769;
            case DST_ALPHA:
                return GL_DST_ALPHA;
            case DST_COLOR:
                return GL_DST_COLOR;
            case ONE:
                return 1;
            case ONE_MINUS_CONSTANT_ALPHA:
                return 32772;
            case ONE_MINUS_CONSTANT_COLOR:
                return 32770;
            case ONE_MINUS_DST_ALPHA:
                return GL_ONE_MINUS_DST_ALPHA;
            case ONE_MINUS_DST_COLOR:
                return GL_ONE_MINUS_DST_COLOR;
            case ONE_MINUS_SRC_ALPHA:
                return GL_ONE_MINUS_SRC_ALPHA;
            case ONE_MINUS_SRC_COLOR:
                return GL_ONE_MINUS_SRC_COLOR;
            case SRC_ALPHA:
                return GL_SRC_ALPHA;
            case SRC_ALPHA_SATURATE:
                return 776;
            case SRC_COLOR:
                return 768;
            case ZERO:
                return 0;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toGl(final BlendOp blendOp) {
        switch (blendOp) {
            case ADD:
                return GL_FUNC_ADD;
            case SUBTRACT:
                return GL_FUNC_SUBTRACT;
            case REVERSE_SUBTRACT:
                return GL_FUNC_REVERSE_SUBTRACT;
            case MIN:
                return GL_MIN;
            case MAX:
                return GL_MAX;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toGl(final PrimitiveTopology primitiveTopology) {
        switch (primitiveTopology) {
            case LINES:
                return 4;
            case DEBUG_LINES:
                return 1;
            case DEBUG_LINE_STRIP:
                return 3;
            case POINTS:
                return 0;
            case TRIANGLES:
                return 4;
            case TRIANGLE_STRIP:
                return 5;
            case TRIANGLE_FAN:
                return 6;
            case QUADS:
                return 4;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toGl(final IndexType indexType) {
        switch (indexType) {
            case SHORT:
                return GL_UNSIGNED_SHORT;
            case INT:
                return GL_UNSIGNED_INT;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toGl(final AddressMode addressMode) {
        switch (addressMode) {
            case REPEAT:
                return GL_REPEAT;
            case CLAMP_TO_EDGE:
                return GL_CLAMP_TO_EDGE;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int glFormatChannelCount(final int glExternalID) {
        if (glExternalID == 36249 || glExternalID == 6408) {
            return 4;
        }
        if (glExternalID == 36248 || glExternalID == 6407) {
            return 3;
        }
        if (glExternalID == 33320 || glExternalID == 33319) {
            return 2;
        }
        if (glExternalID == 36244 || glExternalID == 6403) {
            return 1;
        }
        return 0;
    }

    public static boolean isGlFormatInteger(final int glExternalID) {
        return glExternalID == 36249 || glExternalID == 36248 || glExternalID == 33320 || glExternalID == 36244;
    }

    public static boolean isFormatNormalized(final GpuFormat gpuFormat) {
        switch (gpuFormat) {
            case R8_UNORM:
            case R8_SNORM:
            case R16_UNORM:
            case R16_SNORM:
            case RG8_UNORM:
            case RG8_SNORM:
            case RG16_UNORM:
            case RG16_SNORM:
            case RGB8_UNORM:
            case RGB8_SNORM:
            case RGB16_UNORM:
            case RGB16_SNORM:
            case RGBA8_UNORM:
            case RGBA8_SNORM:
            case RGBA16_UNORM:
            case RGB10A2_UNORM:
            case D16_UNORM:
                return true;
            default:
                return false;
        }
    }

    public static int toGlInternalId(final GpuFormat gpuFormat) {
        switch (AnonymousClass1.$SwitchMap$com$mojang$renderpearl$api$GpuFormat[gpuFormat.ordinal()]) {
            case 1:
                return GL_R8;
            case 2:
                return 36756;
            case 3:
                return 33322;
            case 4:
                return 36760;
            case 5:
                return 33323;
            case 6:
                return 36757;
            case 7:
                return 33324;
            case 8:
                return 36761;
            case 9:
            case 10:
            case 11:
            case 12:
            default:
                return 0;
            case 13:
                return GL_RGBA8;
            case 14:
                return 36759;
            case 15:
                return 32859;
            case 16:
                return 32857;
            case 17:
                return 33189;
            case 18:
                return 36763;
            case 19:
                return 33330;
            case 20:
                return 33329;
            case 21:
                return 33336;
            case 22:
                return 33335;
            case 23:
                return 36220;
            case 24:
                return 36238;
            case 25:
                return 33332;
            case 26:
                return 33331;
            case 27:
                return 33338;
            case 28:
                return 33337;
            case 29:
                return 36214;
            case 30:
                return 36232;
            case 31:
                return 33334;
            case 32:
                return 33333;
            case 33:
                return 33340;
            case 34:
                return 33339;
            case 35:
                return 36209;
            case 36:
                return 36227;
            case InputConstants.KEY_8 /* 37 */:
                return 36208;
            case 38:
                return 36226;
            case 39:
                return 33325;
            case 40:
                return 33327;
            case 41:
                return 34842;
            case 42:
                return 33326;
            case 43:
                return 33328;
            case 44:
                return 34836;
            case 45:
                return 36975;
            case 46:
                return 35898;
            case 47:
                return 36012;
            case 48:
                return 36013;
            case 49:
                return 35056;
            case 50:
                return 36168;
        }
    }

    public static int toGlExternalId(final GpuFormat gpuFormat) {
        switch (AnonymousClass1.$SwitchMap$com$mojang$renderpearl$api$GpuFormat[gpuFormat.ordinal()]) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 39:
            case 42:
                return GL_RED;
            case 5:
            case 6:
            case 7:
            case 8:
            case 40:
            case 43:
                return GL_RG;
            case 9:
            case 10:
            case 11:
            case 12:
            case 46:
            case 51:
            case 52:
                return GL_RGB;
            case 13:
            case 14:
            case 15:
            case 16:
            case 18:
            case 41:
            case 44:
                return GL_RGBA;
            case 17:
            case 47:
                return GL_DEPTH_COMPONENT;
            case 19:
            case 20:
            case 25:
            case 26:
            case 31:
            case 32:
                return 36244;
            case 21:
            case 22:
            case 27:
            case 28:
            case 33:
            case 34:
                return 33320;
            case 23:
            case 24:
            case 29:
            case 30:
            case InputConstants.KEY_8 /* 37 */:
            case 38:
            case 45:
                return 36249;
            case 35:
            case 36:
            case 53:
            case 54:
            case 55:
            case 56:
                return 36248;
            case 48:
            case 49:
                return 34041;
            case 50:
                return 6401;
            default:
                return 0;
        }
    }

    public static int toGlType(final GpuFormat gpuFormat) {
        switch (AnonymousClass1.$SwitchMap$com$mojang$renderpearl$api$GpuFormat[gpuFormat.ordinal()]) {
            case 1:
            case 5:
            case 9:
            case 13:
            case 19:
            case 21:
            case 23:
            case 50:
            case 53:
                return GL_UNSIGNED_BYTE;
            case 2:
            case 6:
            case 10:
            case 14:
            case 20:
            case 22:
            case 24:
            case 54:
                return GL_BYTE;
            case 3:
            case 7:
            case 11:
            case 15:
            case 17:
            case 25:
            case 27:
            case 29:
            case 55:
                return GL_UNSIGNED_SHORT;
            case 4:
            case 8:
            case 12:
            case 18:
            case 26:
            case 28:
            case 30:
            case 56:
                return 5122;
            case 16:
            case 45:
                return 33640;
            case 31:
            case 33:
            case 35:
            case InputConstants.KEY_8 /* 37 */:
                return GL_UNSIGNED_INT;
            case 32:
            case 34:
            case 36:
            case 38:
                return GL_INT;
            case 39:
            case 40:
            case 41:
            case 51:
                return 5131;
            case 42:
            case 43:
            case 44:
            case 47:
            case 52:
                return GL_FLOAT;
            case 46:
                return 35899;
            case 48:
                return 36269;
            case 49:
                return 34042;
            default:
                return 0;
        }
    }

    public static int toGl(final ShaderType type) {
        switch (type) {
            case VERTEX:
                return GL_VERTEX_SHADER;
            case FRAGMENT:
                return GL_FRAGMENT_SHADER;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toGl(final StencilTest.Op op) {
        switch (op) {
            case KEEP:
                return 7680;
            case ZERO:
                return 0;
            case REPLACE:
                return GL_REPLACE;
            case INCREMENT_CLAMP:
                return 7682;
            case DECREEMENT_CLAMP:
                return 7683;
            case INVERT:
                return 5386;
            case INCREMENT_WRAP:
                return 34055;
            case DECREMENT_WRAP:
                return 34056;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int bufferUsageToGlFlag(final int usage) {
        int result = 0;
        if ((usage & 1) != 0) {
            result = 0 | 193;
        }
        if ((usage & 2) != 0) {
            result |= 194;
        }
        if ((usage & 8) != 0) {
            result |= 256;
        }
        if ((usage & 4) != 0) {
            result |= 512;
        }
        return result;
    }

    public static int bufferUsageToGlEnum(final int usage) {
        boolean clientStorage = (usage & 4) != 0;
        if ((usage & 2) != 0) {
            if (clientStorage) {
                return GL_STREAM_DRAW;
            }
            return GL_STATIC_DRAW;
        } else if ((usage & 1) != 0) {
            if (clientStorage) {
                return GL_STREAM_READ;
            }
            return GL_STATIC_READ;
        } else {
            return GL_STATIC_DRAW;
        }
    }
}
