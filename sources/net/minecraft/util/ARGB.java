package net.minecraft.util;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

/* loaded from: client (1).jar:net/minecraft/util/ARGB.class */
public class ARGB {
    private static final int LINEAR_CHANNEL_DEPTH = 1024;
    private static final short[] SRGB_TO_LINEAR = (short[]) Util.make(new short[256], lookup -> {
        for (int i = 0; i < lookup.length; i++) {
            float channel = i / 255.0f;
            lookup[i] = (short) Math.round(computeSrgbToLinear(channel) * 1023.0f);
        }
    });
    private static final byte[] LINEAR_TO_SRGB = (byte[]) Util.make(new byte[1024], lookup -> {
        for (int i = 0; i < lookup.length; i++) {
            float channel = i / 1023.0f;
            lookup[i] = (byte) Math.round(computeLinearToSrgb(channel) * 255.0f);
        }
    });

    private static float computeSrgbToLinear(final float x) {
        if (x >= 0.04045f) {
            return (float) Math.pow((x + 0.055d) / 1.055d, 2.4d);
        }
        return x / 12.92f;
    }

    private static float computeLinearToSrgb(final float x) {
        if (x >= 0.0031308f) {
            return (float) ((1.055d * Math.pow(x, 0.4166666666666667d)) - 0.055d);
        }
        return 12.92f * x;
    }

    public static float srgbToLinearChannel(final int srgb) {
        return SRGB_TO_LINEAR[srgb] / 1023.0f;
    }

    public static int linearToSrgbChannel(final float linear) {
        return LINEAR_TO_SRGB[Mth.floor(linear * 1023.0f)] & 255;
    }

    public static int meanLinear(final int srgb1, final int srgb2, final int srgb3, final int srgb4) {
        return color((((alpha(srgb1) + alpha(srgb2)) + alpha(srgb3)) + alpha(srgb4)) / 4, linearChannelMean(red(srgb1), red(srgb2), red(srgb3), red(srgb4)), linearChannelMean(green(srgb1), green(srgb2), green(srgb3), green(srgb4)), linearChannelMean(blue(srgb1), blue(srgb2), blue(srgb3), blue(srgb4)));
    }

    private static int linearChannelMean(final int c1, final int c2, final int c3, final int c4) {
        int linear = (((SRGB_TO_LINEAR[c1] + SRGB_TO_LINEAR[c2]) + SRGB_TO_LINEAR[c3]) + SRGB_TO_LINEAR[c4]) / 4;
        return LINEAR_TO_SRGB[linear] & 255;
    }

    public static int alpha(final int color) {
        return color >>> 24;
    }

    public static int red(final int color) {
        return (color >> 16) & 255;
    }

    public static int green(final int color) {
        return (color >> 8) & 255;
    }

    public static int blue(final int color) {
        return color & 255;
    }

    public static int color(final int alpha, final int red, final int green, final int blue) {
        return ((alpha & 255) << 24) | ((red & 255) << 16) | ((green & 255) << 8) | (blue & 255);
    }

    public static int color(final int red, final int green, final int blue) {
        return color(255, red, green, blue);
    }

    public static int color(final Vec3 vec) {
        return color(as8BitChannel((float) vec.x()), as8BitChannel((float) vec.y()), as8BitChannel((float) vec.z()));
    }

    public static int multiply(final int lhs, final int rhs) {
        if (lhs == -1) {
            return rhs;
        }
        if (rhs == -1) {
            return lhs;
        }
        return color((alpha(lhs) * alpha(rhs)) / 255, (red(lhs) * red(rhs)) / 255, (green(lhs) * green(rhs)) / 255, (blue(lhs) * blue(rhs)) / 255);
    }

    public static Vector3fc multiply(final Vector3fc lhs, final Vector3fc rhs) {
        if (lhs.x() == 1.0f && lhs.y() == 1.0f && lhs.z() == 1.0f) {
            return rhs;
        }
        if (rhs.x() == 1.0f && rhs.y() == 1.0f && rhs.z() == 1.0f) {
            return lhs;
        }
        return lhs.mul(rhs, new Vector3f());
    }

    public static Vector4fc multiply(final Vector4fc lhs, final Vector4fc rhs) {
        if (lhs.x() == 1.0f && lhs.y() == 1.0f && lhs.z() == 1.0f && lhs.w() == 1.0f) {
            return rhs;
        }
        if (rhs.x() == 1.0f && rhs.y() == 1.0f && rhs.z() == 1.0f && rhs.w() == 1.0f) {
            return lhs;
        }
        return lhs.mul(rhs, new Vector4f());
    }

    public static int addRgb(final int lhs, final int rhs) {
        return color(alpha(lhs), Math.min(red(lhs) + red(rhs), 255), Math.min(green(lhs) + green(rhs), 255), Math.min(blue(lhs) + blue(rhs), 255));
    }

    public static Vector3fc addRgb(final Vector3fc lhs, final Vector3fc rhs) {
        return new Vector3f(Math.min(lhs.x() + rhs.x(), 1.0f), Math.min(lhs.y() + rhs.y(), 1.0f), Math.min(lhs.z() + rhs.z(), 1.0f));
    }

    public static Vector4fc addRgb(final Vector4fc lhs, final Vector3fc rhs) {
        return new Vector4f(Math.min(lhs.x() + rhs.x(), 1.0f), Math.min(lhs.y() + rhs.y(), 1.0f), Math.min(lhs.z() + rhs.z(), 1.0f), lhs.w());
    }

    public static Integer subtractRgb(final Integer lhs, final Integer rhs) {
        return Integer.valueOf(color(alpha(lhs.intValue()), Math.max(red(lhs.intValue()) - red(rhs.intValue()), 0), Math.max(green(lhs.intValue()) - green(rhs.intValue()), 0), Math.max(blue(lhs.intValue()) - blue(rhs.intValue()), 0)));
    }

    public static Vector3fc subtractRgb(final Vector3fc lhs, final Vector3fc rhs) {
        return new Vector3f(Math.max(lhs.x() - rhs.x(), 0.0f), Math.max(lhs.y() - rhs.y(), 0.0f), Math.max(lhs.z() - rhs.z(), 0.0f));
    }

    public static Vector4fc subtractRgb(final Vector4fc lhs, final Vector3fc rhs) {
        return new Vector4f(Math.max(lhs.x() - rhs.x(), 0.0f), Math.max(lhs.y() - rhs.y(), 0.0f), Math.max(lhs.z() - rhs.z(), 0.0f), lhs.w());
    }

    public static int multiplyAlpha(final int color, final float alphaMultiplier) {
        if (color == 0 || alphaMultiplier <= 0.0f) {
            return 0;
        }
        if (alphaMultiplier >= 1.0f) {
            return color;
        }
        return color(alphaFloat(color) * alphaMultiplier, color);
    }

    public static int scaleRGB(final int color, final float scale) {
        return scaleRGB(color, scale, scale, scale);
    }

    public static int scaleRGB(final int color, final float scaleR, final float scaleG, final float scaleB) {
        return color(alpha(color), Math.clamp((int) (red(color) * scaleR), 0, 255), Math.clamp((int) (green(color) * scaleG), 0, 255), Math.clamp((int) (blue(color) * scaleB), 0, 255));
    }

    public static Vector3fc scaleRGB(final Vector3fc color, final float scale) {
        return scaleRGB(color, scale, scale, scale);
    }

    public static Vector4fc scaleRGB(final Vector4fc color, final float scale) {
        return scaleRGB(color, scale, scale, scale);
    }

    public static Vector3fc scaleRGB(final Vector3fc color, final float scaleR, final float scaleG, final float scaleB) {
        return new Vector3f(Math.clamp(color.x() * scaleR, 0.0f, 1.0f), Math.clamp(color.y() * scaleG, 0.0f, 1.0f), Math.clamp(color.z() * scaleB, 0.0f, 1.0f));
    }

    public static Vector4fc scaleRGB(final Vector4fc color, final float scaleR, final float scaleG, final float scaleB) {
        return new Vector4f(Math.clamp(color.x() * scaleR, 0.0f, 1.0f), Math.clamp(color.y() * scaleG, 0.0f, 1.0f), Math.clamp(color.z() * scaleB, 0.0f, 1.0f), color.w());
    }

    public static int scaleRGB(final int color, final int scale) {
        return color(alpha(color), Math.clamp((red(color) * scale) / 255, 0, 255), Math.clamp((green(color) * scale) / 255, 0, 255), Math.clamp((blue(color) * scale) / 255, 0, 255));
    }

    public static int greyscale(final int color) {
        int greyscale = (int) ((red(color) * 0.3f) + (green(color) * 0.59f) + (blue(color) * 0.11f));
        return color(alpha(color), greyscale, greyscale, greyscale);
    }

    public static Vector3fc greyscale(final Vector3fc color) {
        float greyscale = (color.x() * 0.3f) + (color.y() * 0.59f) + (color.z() * 0.11f);
        return new Vector3f(greyscale, greyscale, greyscale);
    }

    public static Vector4fc greyscale(final Vector4fc color) {
        float greyscale = (color.x() * 0.3f) + (color.y() * 0.59f) + (color.z() * 0.11f);
        return new Vector4f(greyscale, greyscale, greyscale, color.w());
    }

    public static int alphaBlend(final int destination, final int source) {
        int destinationAlpha = alpha(destination);
        int sourceAlpha = alpha(source);
        if (sourceAlpha == 255) {
            return source;
        }
        if (sourceAlpha == 0) {
            return destination;
        }
        int alpha = sourceAlpha + ((destinationAlpha * (255 - sourceAlpha)) / 255);
        return color(alpha, alphaBlendChannel(alpha, sourceAlpha, red(destination), red(source)), alphaBlendChannel(alpha, sourceAlpha, green(destination), green(source)), alphaBlendChannel(alpha, sourceAlpha, blue(destination), blue(source)));
    }

    public static Vector3fc alphaBlend(final Vector3fc destination, final Vector4fc source) {
        float sourceAlpha = source.w();
        if (sourceAlpha == 0.0f) {
            return destination;
        }
        Vector3f sourceRgb = new Vector3f().set(source);
        return destination.lerp(sourceRgb, sourceAlpha, sourceRgb);
    }

    public static Vector4fc alphaBlend(final Vector4fc destination, final Vector4fc source) {
        float destinationAlpha = destination.w();
        float sourceAlpha = source.w();
        if (sourceAlpha == 1.0f) {
            return source;
        }
        if (sourceAlpha == 0.0f) {
            return destination;
        }
        float alpha = sourceAlpha + (destinationAlpha * (1.0f - sourceAlpha));
        return new Vector4f(alphaBlendChannel(alpha, sourceAlpha, destination.x(), source.x()), alphaBlendChannel(alpha, sourceAlpha, destination.y(), source.y()), alphaBlendChannel(alpha, sourceAlpha, destination.z(), source.z()), alpha);
    }

    private static int alphaBlendChannel(final int resultAlpha, final int sourceAlpha, final int destination, final int source) {
        return ((source * sourceAlpha) + (destination * (resultAlpha - sourceAlpha))) / resultAlpha;
    }

    private static float alphaBlendChannel(final float resultAlpha, final float sourceAlpha, final float destination, final float source) {
        return ((source * sourceAlpha) + (destination * (resultAlpha - sourceAlpha))) / resultAlpha;
    }

    public static int srgbLerp(final float alpha, final int p0, final int p1) {
        int a = Mth.lerpInt(alpha, alpha(p0), alpha(p1));
        int red = Mth.lerpInt(alpha, red(p0), red(p1));
        int green = Mth.lerpInt(alpha, green(p0), green(p1));
        int blue = Mth.lerpInt(alpha, blue(p0), blue(p1));
        return color(a, red, green, blue);
    }

    public static Vector3fc srgbLerp(final float alpha, final Vector3fc p0, final Vector3fc p1) {
        return p0.lerp(p1, alpha, new Vector3f());
    }

    public static Vector4fc srgbLerp(final float alpha, final Vector4fc p0, final Vector4fc p1) {
        return p0.lerp(p1, alpha, new Vector4f());
    }

    public static int linearLerp(final float alpha, final int p0, final int p1) {
        return color(Mth.lerpInt(alpha, alpha(p0), alpha(p1)), LINEAR_TO_SRGB[Mth.lerpInt(alpha, SRGB_TO_LINEAR[red(p0)], SRGB_TO_LINEAR[red(p1)])] & 255, LINEAR_TO_SRGB[Mth.lerpInt(alpha, SRGB_TO_LINEAR[green(p0)], SRGB_TO_LINEAR[green(p1)])] & 255, LINEAR_TO_SRGB[Mth.lerpInt(alpha, SRGB_TO_LINEAR[blue(p0)], SRGB_TO_LINEAR[blue(p1)])] & 255);
    }

    public static int opaque(final int color) {
        return color | (-16777216);
    }

    public static int transparent(final int color) {
        return color & 16777215;
    }

    public static int color(final int alpha, final int rgb) {
        return (alpha << 24) | (rgb & 16777215);
    }

    public static int color(final float alpha, final int rgb) {
        return (as8BitChannel(alpha) << 24) | (rgb & 16777215);
    }

    public static int white(final float alpha) {
        return (as8BitChannel(alpha) << 24) | 16777215;
    }

    public static int white(final int alpha) {
        return (alpha << 24) | 16777215;
    }

    public static int black(final float alpha) {
        return as8BitChannel(alpha) << 24;
    }

    public static int black(final int alpha) {
        return alpha << 24;
    }

    public static int gray(final float brightness) {
        int channel = as8BitChannel(brightness);
        return color(channel, channel, channel);
    }

    public static int colorFromFloat(final float alpha, final float red, final float green, final float blue) {
        return color(as8BitChannel(alpha), as8BitChannel(red), as8BitChannel(green), as8BitChannel(blue));
    }

    public static int colorFromVector3f(final Vector3fc color) {
        return color(255, as8BitChannel(color.x()), as8BitChannel(color.y()), as8BitChannel(color.z()));
    }

    public static int colorFromVector4f(final Vector4fc color) {
        return color(as8BitChannel(color.w()), as8BitChannel(color.x()), as8BitChannel(color.y()), as8BitChannel(color.z()));
    }

    public static Vector3f vector3fFromRGB24(final int color) {
        return new Vector3f(redFloat(color), greenFloat(color), blueFloat(color));
    }

    public static Vector4f vector4fFromARGB32(final int color) {
        return new Vector4f(redFloat(color), greenFloat(color), blueFloat(color), alphaFloat(color));
    }

    public static Vector4f setVector4fFromARGB32(final Vector4f dest, final int color) {
        return dest.set(redFloat(color), greenFloat(color), blueFloat(color), alphaFloat(color));
    }

    public static int average(final int lhs, final int rhs) {
        return color((alpha(lhs) + alpha(rhs)) / 2, (red(lhs) + red(rhs)) / 2, (green(lhs) + green(rhs)) / 2, (blue(lhs) + blue(rhs)) / 2);
    }

    public static int as8BitChannel(final float value) {
        return Mth.floor(value * 255.0f);
    }

    public static float alphaFloat(final int color) {
        return from8BitChannel(alpha(color));
    }

    public static float redFloat(final int color) {
        return from8BitChannel(red(color));
    }

    public static float greenFloat(final int color) {
        return from8BitChannel(green(color));
    }

    public static float blueFloat(final int color) {
        return from8BitChannel(blue(color));
    }

    private static float from8BitChannel(final int value) {
        return value / 255.0f;
    }

    public static int toABGR(final int color) {
        return (color & CommonColors.GREEN) | ((color & DustParticleOptions.REDSTONE_PARTICLE_COLOR) >> 16) | ((color & 255) << 16);
    }

    public static int fromABGR(final int color) {
        return toABGR(color);
    }

    public static int setBrightness(final int color, final float brightness) {
        float saturation;
        float hue;
        float hue2;
        int red = red(color);
        int green = green(color);
        int blue = blue(color);
        int alpha = alpha(color);
        int rgbMax = Math.max(Math.max(red, green), blue);
        int rgbMin = Math.min(Math.min(red, green), blue);
        float rgbConstantRange = rgbMax - rgbMin;
        if (rgbMax != 0) {
            saturation = rgbConstantRange / rgbMax;
        } else {
            saturation = 0.0f;
        }
        if (saturation == 0.0f) {
            hue2 = 0.0f;
        } else {
            float constantRed = (rgbMax - red) / rgbConstantRange;
            float constantGreen = (rgbMax - green) / rgbConstantRange;
            float constantBlue = (rgbMax - blue) / rgbConstantRange;
            if (red == rgbMax) {
                hue = constantBlue - constantGreen;
            } else if (green == rgbMax) {
                hue = (2.0f + constantRed) - constantBlue;
            } else {
                hue = (4.0f + constantGreen) - constantRed;
            }
            hue2 = hue / 6.0f;
            if (hue2 < 0.0f) {
                hue2 += 1.0f;
            }
        }
        if (saturation == 0.0f) {
            int red2 = Math.round(brightness * 255.0f);
            return color(alpha, red2, red2, red2);
        }
        float colorWheelSegment = (hue2 - ((float) Math.floor(hue2))) * 6.0f;
        float colorWheelOffset = colorWheelSegment - ((float) Math.floor(colorWheelSegment));
        float primaryColor = brightness * (1.0f - saturation);
        float secondaryColor = brightness * (1.0f - (saturation * colorWheelOffset));
        float tertiaryColor = brightness * (1.0f - (saturation * (1.0f - colorWheelOffset)));
        switch ((int) colorWheelSegment) {
            case 0:
                red = Math.round(brightness * 255.0f);
                green = Math.round(tertiaryColor * 255.0f);
                blue = Math.round(primaryColor * 255.0f);
                break;
            case 1:
                red = Math.round(secondaryColor * 255.0f);
                green = Math.round(brightness * 255.0f);
                blue = Math.round(primaryColor * 255.0f);
                break;
            case 2:
                red = Math.round(primaryColor * 255.0f);
                green = Math.round(brightness * 255.0f);
                blue = Math.round(tertiaryColor * 255.0f);
                break;
            case 3:
                red = Math.round(primaryColor * 255.0f);
                green = Math.round(secondaryColor * 255.0f);
                blue = Math.round(brightness * 255.0f);
                break;
            case 4:
                red = Math.round(tertiaryColor * 255.0f);
                green = Math.round(primaryColor * 255.0f);
                blue = Math.round(brightness * 255.0f);
                break;
            case 5:
                red = Math.round(brightness * 255.0f);
                green = Math.round(primaryColor * 255.0f);
                blue = Math.round(secondaryColor * 255.0f);
                break;
        }
        return color(alpha, red, green, blue);
    }
}
