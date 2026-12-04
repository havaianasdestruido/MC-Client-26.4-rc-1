package com.mojang.renderpearl.backend.vulkan;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuSurface;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendOp;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.PolygonMode;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.StencilTest;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanConst.class */
public final class VulkanConst {
    public static int textureUsageToVk(final int usage, final GpuFormat format) {
        int vkUsage = 0;
        if ((usage & 8) != 0) {
            if (format.hasColorAspect()) {
                vkUsage = 0 | 16;
            }
            if (format.hasDepthAspect()) {
                vkUsage |= 32;
            }
        }
        if ((usage & 4) != 0) {
            vkUsage |= 4;
        }
        if (VulkanUtils.hasAllBits(usage, 12)) {
            vkUsage |= 128;
        }
        if ((usage & 1) != 0) {
            vkUsage |= 2;
        }
        if ((usage & 2) != 0) {
            vkUsage |= 1;
        }
        return vkUsage;
    }

    public static int bufferUsageToVk(final int usage) {
        int result = 0;
        if ((usage & 8) != 0) {
            result = 0 | 2;
        }
        if ((usage & 16) != 0) {
            result |= 1;
        }
        if ((usage & 32) != 0) {
            result |= 128;
        }
        if ((usage & 64) != 0) {
            result |= 64;
        }
        if ((usage & 128) != 0) {
            result |= 16;
        }
        if ((usage & 256) != 0) {
            result |= 4;
        }
        if ((usage & 512) != 0) {
            result |= 256;
        }
        return result;
    }

    public static int formatAspectMask(final GpuFormat format) {
        int aspectMask = 0;
        if (format.hasColorAspect()) {
            aspectMask = 0 | 1;
        }
        if (format.hasDepthAspect()) {
            aspectMask |= 2;
        }
        if (format.hasStencilAspect()) {
            aspectMask |= 4;
        }
        return aspectMask;
    }

    public static int toVk(final AddressMode addressMode) {
        switch (addressMode) {
            case REPEAT:
                return 0;
            case CLAMP_TO_EDGE:
                return 2;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toVk(final FilterMode filter) {
        switch (filter) {
            case NEAREST:
                return 0;
            case LINEAR:
                return 1;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toVk(final GpuFormat format) {
        switch (AnonymousClass1.$SwitchMap$com$mojang$renderpearl$api$GpuFormat[format.ordinal()]) {
            case 1:
                return 9;
            case 2:
                return 10;
            case 3:
                return 16;
            case 4:
                return 17;
            case 5:
                return 23;
            case 6:
                return 24;
            case 7:
                return 37;
            case 8:
                return 38;
            case 9:
                return 70;
            case 10:
                return 71;
            case 11:
                return 77;
            case 12:
                return 78;
            case 13:
                return 84;
            case 14:
                return 85;
            case 15:
                return 91;
            case 16:
                return 92;
            case 17:
                return 13;
            case 18:
                return 14;
            case 19:
                return 20;
            case 20:
                return 21;
            case 21:
                return 27;
            case 22:
                return 28;
            case 23:
                return 41;
            case 24:
                return 42;
            case 25:
                return 74;
            case 26:
                return 75;
            case 27:
                return 81;
            case 28:
                return 82;
            case 29:
                return 88;
            case 30:
                return 89;
            case 31:
                return 95;
            case 32:
                return 96;
            case 33:
                return 98;
            case 34:
                return 99;
            case 35:
                return 101;
            case 36:
                return 102;
            case InputConstants.KEY_8 /* 37 */:
                return 104;
            case 38:
                return 105;
            case 39:
                return InputConstants.KEY_F16;
            case 40:
                return 108;
            case 41:
                return 76;
            case 42:
                return 83;
            case 43:
                return 90;
            case 44:
                return 97;
            case 45:
                return 100;
            case 46:
                return 103;
            case 47:
                return 106;
            case 48:
                return 109;
            case 49:
                return 64;
            case 50:
                return 68;
            case 51:
                return InputConstants.KEYCODE_Z;
            case 52:
                return BookEditScreen.TEXT_HEIGHT;
            case 53:
                return 130;
            case 54:
                return SharedConstants.DATA_PACK_FORMAT_MAJOR;
            case 55:
                return 124;
            case 56:
                return 127;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toVk(final BlendFactor factor) {
        switch (factor) {
            case CONSTANT_ALPHA:
                return 12;
            case CONSTANT_COLOR:
                return 10;
            case ONE_MINUS_CONSTANT_ALPHA:
                return 13;
            case ONE_MINUS_CONSTANT_COLOR:
                return 11;
            case DST_ALPHA:
                return 8;
            case DST_COLOR:
                return 4;
            case ONE:
                return 1;
            case ONE_MINUS_DST_ALPHA:
                return 9;
            case ONE_MINUS_DST_COLOR:
                return 5;
            case ONE_MINUS_SRC_ALPHA:
                return 7;
            case ONE_MINUS_SRC_COLOR:
                return 3;
            case SRC_ALPHA:
                return 6;
            case SRC_ALPHA_SATURATE:
                return 14;
            case SRC_COLOR:
                return 2;
            case ZERO:
                return 0;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toVk(final BlendOp blendOp) {
        switch (blendOp) {
            case ADD:
                return 0;
            case SUBTRACT:
                return 1;
            case REVERSE_SUBTRACT:
                return 2;
            case MIN:
                return 3;
            case MAX:
                return 4;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toVk(final CompareOp op) {
        switch (op) {
            case ALWAYS_PASS:
                return 7;
            case LESS_THAN:
                return 1;
            case LESS_THAN_OR_EQUAL:
                return 3;
            case EQUAL:
                return 2;
            case NOT_EQUAL:
                return 5;
            case GREATER_THAN_OR_EQUAL:
                return 6;
            case GREATER_THAN:
                return 4;
            case NEVER_PASS:
                return 0;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toVk(final PolygonMode polygonMode) {
        switch (polygonMode) {
            case FILL:
                return 0;
            case WIREFRAME:
                return 1;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toVk(final PrimitiveTopology primitiveTopology) {
        switch (primitiveTopology) {
            case LINES:
                return 3;
            case DEBUG_LINES:
                return 1;
            case DEBUG_LINE_STRIP:
                return 2;
            case POINTS:
                return 0;
            case TRIANGLES:
                return 3;
            case TRIANGLE_STRIP:
                return 4;
            case TRIANGLE_FAN:
                return 5;
            case QUADS:
                return 3;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toVk(final ColorTargetState colorTargetState) {
        int result = 0;
        if (colorTargetState.writeAlpha()) {
            result = 0 | 8;
        }
        if (colorTargetState.writeRed()) {
            result |= 1;
        }
        if (colorTargetState.writeGreen()) {
            result |= 2;
        }
        if (colorTargetState.writeBlue()) {
            result |= 4;
        }
        return result;
    }

    public static int toVk(final GpuSurface.PresentMode mode) {
        switch (mode) {
            case IMMEDIATE:
                return 0;
            case MAILBOX:
                return 1;
            case FIFO:
                return 2;
            case FIFO_RELAXED:
                return 3;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static int toVk(final ShaderType shaderType) {
        switch (shaderType) {
            case VERTEX:
                return 1;
            case FRAGMENT:
                return 16;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    /* renamed from: com.mojang.renderpearl.backend.vulkan.VulkanConst$1  reason: invalid class name */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanConst$1.class */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$mojang$renderpearl$api$GpuFormat;

        static {
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$StencilTest$Op[StencilTest.Op.KEEP.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$StencilTest$Op[StencilTest.Op.ZERO.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$StencilTest$Op[StencilTest.Op.REPLACE.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$StencilTest$Op[StencilTest.Op.INCREMENT_CLAMP.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$StencilTest$Op[StencilTest.Op.DECREEMENT_CLAMP.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$StencilTest$Op[StencilTest.Op.INVERT.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$StencilTest$Op[StencilTest.Op.INCREMENT_WRAP.ordinal()] = 7;
            } catch (NoSuchFieldError e7) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$StencilTest$Op[StencilTest.Op.DECREMENT_WRAP.ordinal()] = 8;
            } catch (NoSuchFieldError e8) {
            }
            $SwitchMap$com$mojang$renderpearl$api$pipeline$ShaderType = new int[ShaderType.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$ShaderType[ShaderType.VERTEX.ordinal()] = 1;
            } catch (NoSuchFieldError e9) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$ShaderType[ShaderType.FRAGMENT.ordinal()] = 2;
            } catch (NoSuchFieldError e10) {
            }
            $SwitchMap$com$mojang$renderpearl$api$device$GpuSurface$PresentMode = new int[GpuSurface.PresentMode.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$device$GpuSurface$PresentMode[GpuSurface.PresentMode.IMMEDIATE.ordinal()] = 1;
            } catch (NoSuchFieldError e11) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$device$GpuSurface$PresentMode[GpuSurface.PresentMode.MAILBOX.ordinal()] = 2;
            } catch (NoSuchFieldError e12) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$device$GpuSurface$PresentMode[GpuSurface.PresentMode.FIFO.ordinal()] = 3;
            } catch (NoSuchFieldError e13) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$device$GpuSurface$PresentMode[GpuSurface.PresentMode.FIFO_RELAXED.ordinal()] = 4;
            } catch (NoSuchFieldError e14) {
            }
            $SwitchMap$com$mojang$renderpearl$api$pipeline$PrimitiveTopology = new int[PrimitiveTopology.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PrimitiveTopology[PrimitiveTopology.LINES.ordinal()] = 1;
            } catch (NoSuchFieldError e15) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PrimitiveTopology[PrimitiveTopology.DEBUG_LINES.ordinal()] = 2;
            } catch (NoSuchFieldError e16) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PrimitiveTopology[PrimitiveTopology.DEBUG_LINE_STRIP.ordinal()] = 3;
            } catch (NoSuchFieldError e17) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PrimitiveTopology[PrimitiveTopology.POINTS.ordinal()] = 4;
            } catch (NoSuchFieldError e18) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PrimitiveTopology[PrimitiveTopology.TRIANGLES.ordinal()] = 5;
            } catch (NoSuchFieldError e19) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PrimitiveTopology[PrimitiveTopology.TRIANGLE_STRIP.ordinal()] = 6;
            } catch (NoSuchFieldError e20) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PrimitiveTopology[PrimitiveTopology.TRIANGLE_FAN.ordinal()] = 7;
            } catch (NoSuchFieldError e21) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PrimitiveTopology[PrimitiveTopology.QUADS.ordinal()] = 8;
            } catch (NoSuchFieldError e22) {
            }
            $SwitchMap$com$mojang$renderpearl$api$pipeline$PolygonMode = new int[PolygonMode.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PolygonMode[PolygonMode.FILL.ordinal()] = 1;
            } catch (NoSuchFieldError e23) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$PolygonMode[PolygonMode.WIREFRAME.ordinal()] = 2;
            } catch (NoSuchFieldError e24) {
            }
            $SwitchMap$com$mojang$renderpearl$api$pipeline$CompareOp = new int[CompareOp.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$CompareOp[CompareOp.ALWAYS_PASS.ordinal()] = 1;
            } catch (NoSuchFieldError e25) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$CompareOp[CompareOp.LESS_THAN.ordinal()] = 2;
            } catch (NoSuchFieldError e26) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$CompareOp[CompareOp.LESS_THAN_OR_EQUAL.ordinal()] = 3;
            } catch (NoSuchFieldError e27) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$CompareOp[CompareOp.EQUAL.ordinal()] = 4;
            } catch (NoSuchFieldError e28) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$CompareOp[CompareOp.NOT_EQUAL.ordinal()] = 5;
            } catch (NoSuchFieldError e29) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$CompareOp[CompareOp.GREATER_THAN_OR_EQUAL.ordinal()] = 6;
            } catch (NoSuchFieldError e30) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$CompareOp[CompareOp.GREATER_THAN.ordinal()] = 7;
            } catch (NoSuchFieldError e31) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$CompareOp[CompareOp.NEVER_PASS.ordinal()] = 8;
            } catch (NoSuchFieldError e32) {
            }
            $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendOp = new int[BlendOp.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendOp[BlendOp.ADD.ordinal()] = 1;
            } catch (NoSuchFieldError e33) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendOp[BlendOp.SUBTRACT.ordinal()] = 2;
            } catch (NoSuchFieldError e34) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendOp[BlendOp.REVERSE_SUBTRACT.ordinal()] = 3;
            } catch (NoSuchFieldError e35) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendOp[BlendOp.MIN.ordinal()] = 4;
            } catch (NoSuchFieldError e36) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendOp[BlendOp.MAX.ordinal()] = 5;
            } catch (NoSuchFieldError e37) {
            }
            $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor = new int[BlendFactor.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.CONSTANT_ALPHA.ordinal()] = 1;
            } catch (NoSuchFieldError e38) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.CONSTANT_COLOR.ordinal()] = 2;
            } catch (NoSuchFieldError e39) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.ONE_MINUS_CONSTANT_ALPHA.ordinal()] = 3;
            } catch (NoSuchFieldError e40) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.ONE_MINUS_CONSTANT_COLOR.ordinal()] = 4;
            } catch (NoSuchFieldError e41) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.DST_ALPHA.ordinal()] = 5;
            } catch (NoSuchFieldError e42) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.DST_COLOR.ordinal()] = 6;
            } catch (NoSuchFieldError e43) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.ONE.ordinal()] = 7;
            } catch (NoSuchFieldError e44) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.ONE_MINUS_DST_ALPHA.ordinal()] = 8;
            } catch (NoSuchFieldError e45) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.ONE_MINUS_DST_COLOR.ordinal()] = 9;
            } catch (NoSuchFieldError e46) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.ONE_MINUS_SRC_ALPHA.ordinal()] = 10;
            } catch (NoSuchFieldError e47) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.ONE_MINUS_SRC_COLOR.ordinal()] = 11;
            } catch (NoSuchFieldError e48) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.SRC_ALPHA.ordinal()] = 12;
            } catch (NoSuchFieldError e49) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.SRC_ALPHA_SATURATE.ordinal()] = 13;
            } catch (NoSuchFieldError e50) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.SRC_COLOR.ordinal()] = 14;
            } catch (NoSuchFieldError e51) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$pipeline$BlendFactor[BlendFactor.ZERO.ordinal()] = 15;
            } catch (NoSuchFieldError e52) {
            }
            $SwitchMap$com$mojang$renderpearl$api$GpuFormat = new int[GpuFormat.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R8_UNORM.ordinal()] = 1;
            } catch (NoSuchFieldError e53) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R8_SNORM.ordinal()] = 2;
            } catch (NoSuchFieldError e54) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG8_UNORM.ordinal()] = 3;
            } catch (NoSuchFieldError e55) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG8_SNORM.ordinal()] = 4;
            } catch (NoSuchFieldError e56) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB8_UNORM.ordinal()] = 5;
            } catch (NoSuchFieldError e57) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB8_SNORM.ordinal()] = 6;
            } catch (NoSuchFieldError e58) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA8_UNORM.ordinal()] = 7;
            } catch (NoSuchFieldError e59) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA8_SNORM.ordinal()] = 8;
            } catch (NoSuchFieldError e60) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R16_UNORM.ordinal()] = 9;
            } catch (NoSuchFieldError e61) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R16_SNORM.ordinal()] = 10;
            } catch (NoSuchFieldError e62) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG16_UNORM.ordinal()] = 11;
            } catch (NoSuchFieldError e63) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG16_SNORM.ordinal()] = 12;
            } catch (NoSuchFieldError e64) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB16_UNORM.ordinal()] = 13;
            } catch (NoSuchFieldError e65) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB16_SNORM.ordinal()] = 14;
            } catch (NoSuchFieldError e66) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA16_UNORM.ordinal()] = 15;
            } catch (NoSuchFieldError e67) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA16_SNORM.ordinal()] = 16;
            } catch (NoSuchFieldError e68) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R8_UINT.ordinal()] = 17;
            } catch (NoSuchFieldError e69) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R8_SINT.ordinal()] = 18;
            } catch (NoSuchFieldError e70) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG8_UINT.ordinal()] = 19;
            } catch (NoSuchFieldError e71) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG8_SINT.ordinal()] = 20;
            } catch (NoSuchFieldError e72) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB8_UINT.ordinal()] = 21;
            } catch (NoSuchFieldError e73) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB8_SINT.ordinal()] = 22;
            } catch (NoSuchFieldError e74) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA8_UINT.ordinal()] = 23;
            } catch (NoSuchFieldError e75) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA8_SINT.ordinal()] = 24;
            } catch (NoSuchFieldError e76) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R16_UINT.ordinal()] = 25;
            } catch (NoSuchFieldError e77) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R16_SINT.ordinal()] = 26;
            } catch (NoSuchFieldError e78) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG16_UINT.ordinal()] = 27;
            } catch (NoSuchFieldError e79) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG16_SINT.ordinal()] = 28;
            } catch (NoSuchFieldError e80) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB16_UINT.ordinal()] = 29;
            } catch (NoSuchFieldError e81) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB16_SINT.ordinal()] = 30;
            } catch (NoSuchFieldError e82) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA16_UINT.ordinal()] = 31;
            } catch (NoSuchFieldError e83) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA16_SINT.ordinal()] = 32;
            } catch (NoSuchFieldError e84) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R32_UINT.ordinal()] = 33;
            } catch (NoSuchFieldError e85) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R32_SINT.ordinal()] = 34;
            } catch (NoSuchFieldError e86) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG32_UINT.ordinal()] = 35;
            } catch (NoSuchFieldError e87) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG32_SINT.ordinal()] = 36;
            } catch (NoSuchFieldError e88) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB32_UINT.ordinal()] = 37;
            } catch (NoSuchFieldError e89) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB32_SINT.ordinal()] = 38;
            } catch (NoSuchFieldError e90) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA32_UINT.ordinal()] = 39;
            } catch (NoSuchFieldError e91) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA32_SINT.ordinal()] = 40;
            } catch (NoSuchFieldError e92) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R16_FLOAT.ordinal()] = 41;
            } catch (NoSuchFieldError e93) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG16_FLOAT.ordinal()] = 42;
            } catch (NoSuchFieldError e94) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB16_FLOAT.ordinal()] = 43;
            } catch (NoSuchFieldError e95) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA16_FLOAT.ordinal()] = 44;
            } catch (NoSuchFieldError e96) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.R32_FLOAT.ordinal()] = 45;
            } catch (NoSuchFieldError e97) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG32_FLOAT.ordinal()] = 46;
            } catch (NoSuchFieldError e98) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB32_FLOAT.ordinal()] = 47;
            } catch (NoSuchFieldError e99) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGBA32_FLOAT.ordinal()] = 48;
            } catch (NoSuchFieldError e100) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB10A2_UNORM.ordinal()] = 49;
            } catch (NoSuchFieldError e101) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RGB10A2_UINT.ordinal()] = 50;
            } catch (NoSuchFieldError e102) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.RG11B10_FLOAT.ordinal()] = 51;
            } catch (NoSuchFieldError e103) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.D32_FLOAT.ordinal()] = 52;
            } catch (NoSuchFieldError e104) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.D32_FLOAT_S8_UINT.ordinal()] = 53;
            } catch (NoSuchFieldError e105) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.D24_UNORM_S8_UINT.ordinal()] = 54;
            } catch (NoSuchFieldError e106) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.D16_UNORM.ordinal()] = 55;
            } catch (NoSuchFieldError e107) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$GpuFormat[GpuFormat.S8_UINT.ordinal()] = 56;
            } catch (NoSuchFieldError e108) {
            }
            $SwitchMap$com$mojang$renderpearl$api$textures$FilterMode = new int[FilterMode.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$textures$FilterMode[FilterMode.NEAREST.ordinal()] = 1;
            } catch (NoSuchFieldError e109) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$textures$FilterMode[FilterMode.LINEAR.ordinal()] = 2;
            } catch (NoSuchFieldError e110) {
            }
            $SwitchMap$com$mojang$renderpearl$api$textures$AddressMode = new int[AddressMode.values().length];
            try {
                $SwitchMap$com$mojang$renderpearl$api$textures$AddressMode[AddressMode.REPEAT.ordinal()] = 1;
            } catch (NoSuchFieldError e111) {
            }
            try {
                $SwitchMap$com$mojang$renderpearl$api$textures$AddressMode[AddressMode.CLAMP_TO_EDGE.ordinal()] = 2;
            } catch (NoSuchFieldError e112) {
            }
        }
    }

    public static int toVk(final StencilTest.Op op) {
        switch (op) {
            case KEEP:
                return 0;
            case ZERO:
                return 1;
            case REPLACE:
                return 2;
            case INCREMENT_CLAMP:
                return 3;
            case DECREEMENT_CLAMP:
                return 4;
            case INVERT:
                return 5;
            case INCREMENT_WRAP:
                return 6;
            case DECREMENT_WRAP:
                return 7;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
