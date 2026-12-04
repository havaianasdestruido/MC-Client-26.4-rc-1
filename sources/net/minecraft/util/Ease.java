package net.minecraft.util;

/* loaded from: client (1).jar:net/minecraft/util/Ease.class */
public class Ease {
    public static float inBack(final float x) {
        return Mth.square(x) * ((2.70158f * x) - 1.70158f);
    }

    public static float inBounce(final float x) {
        return 1.0f - outBounce(1.0f - x);
    }

    public static float inCubic(final float x) {
        return Mth.cube(x);
    }

    public static float inElastic(final float x) {
        if (x == 0.0f) {
            return 0.0f;
        }
        if (x == 1.0f) {
            return 1.0f;
        }
        return (float) ((-Math.pow(2.0d, (10.0d * x) - 10.0d)) * Math.sin(((x * 10.0d) - 10.75d) * 2.094395160675049d));
    }

    public static float inExpo(final float x) {
        if (x == 0.0f) {
            return 0.0f;
        }
        return (float) Math.pow(2.0d, (10.0d * x) - 10.0d);
    }

    public static float inQuart(final float x) {
        return Mth.square(Mth.square(x));
    }

    public static float inQuint(final float x) {
        return Mth.square(Mth.square(x)) * x;
    }

    public static float inSine(final float x) {
        return 1.0f - Mth.cos(x * 1.5707964f);
    }

    public static float inOutBounce(final float x) {
        if (x < 0.5f) {
            return (1.0f - outBounce(1.0f - (2.0f * x))) / 2.0f;
        }
        return (1.0f + outBounce((2.0f * x) - 1.0f)) / 2.0f;
    }

    public static float inOutCirc(final float x) {
        if (x < 0.5f) {
            return (float) ((1.0d - Math.sqrt(1.0d - Math.pow(2.0d * x, 2.0d))) / 2.0d);
        }
        return (float) ((Math.sqrt(1.0d - Math.pow(((-2.0d) * x) + 2.0d, 2.0d)) + 1.0d) / 2.0d);
    }

    public static float inOutCubic(final float x) {
        if (x < 0.5f) {
            return 4.0f * Mth.cube(x);
        }
        return (float) (1.0d - (Math.pow(((-2.0d) * x) + 2.0d, 3.0d) / 2.0d));
    }

    public static float inOutQuad(final float x) {
        if (x < 0.5f) {
            return 2.0f * Mth.square(x);
        }
        return (float) (1.0d - (Math.pow(((-2.0d) * x) + 2.0d, 2.0d) / 2.0d));
    }

    public static float inOutQuart(final float x) {
        if (x < 0.5f) {
            return 8.0f * Mth.square(Mth.square(x));
        }
        return (float) (1.0d - (Math.pow(((-2.0d) * x) + 2.0d, 4.0d) / 2.0d));
    }

    public static float inOutQuint(final float x) {
        if (x < 0.5d) {
            return 16.0f * x * x * x * x * x;
        }
        return (float) (1.0d - (Math.pow(((-2.0d) * x) + 2.0d, 5.0d) / 2.0d));
    }

    public static float outBounce(final float x) {
        if (x < 0.36363637f) {
            return 7.5625f * Mth.square(x);
        }
        if (x < 0.72727275f) {
            return (7.5625f * Mth.square(x - 0.54545456f)) + 0.75f;
        }
        if (x < 0.9090909090909091d) {
            return (7.5625f * Mth.square(x - 0.8181818f)) + 0.9375f;
        }
        return (7.5625f * Mth.square(x - 0.95454544f)) + 0.984375f;
    }

    public static float outElastic(final float x) {
        if (x == 0.0f) {
            return 0.0f;
        }
        if (x == 1.0f) {
            return 1.0f;
        }
        return (float) ((Math.pow(2.0d, (-10.0d) * x) * Math.sin(((x * 10.0d) - 0.75d) * 2.094395160675049d)) + 1.0d);
    }

    public static float outExpo(final float x) {
        if (x == 1.0f) {
            return 1.0f;
        }
        return 1.0f - ((float) Math.pow(2.0d, (-10.0d) * x));
    }

    public static float outQuad(final float x) {
        return 1.0f - Mth.square(1.0f - x);
    }

    public static float outQuint(final float x) {
        return 1.0f - ((float) Math.pow(1.0d - x, 5.0d));
    }

    public static float outSine(final float x) {
        return Mth.sin(x * 1.5707964f);
    }

    public static float inOutSine(final float x) {
        return (-(Mth.cos(3.1415927f * x) - 1.0f)) / 2.0f;
    }

    public static float outBack(final float x) {
        return 1.0f + (2.70158f * Mth.cube(x - 1.0f)) + (1.70158f * Mth.square(x - 1.0f));
    }

    public static float outQuart(final float x) {
        return 1.0f - Mth.square(Mth.square(1.0f - x));
    }

    public static float outCubic(final float x) {
        return 1.0f - Mth.cube(1.0f - x);
    }

    public static float inOutExpo(final float x) {
        if (x < 0.5f) {
            if (x == 0.0f) {
                return 0.0f;
            }
            return (float) (Math.pow(2.0d, (20.0d * x) - 10.0d) / 2.0d);
        } else if (x == 1.0f) {
            return 1.0f;
        } else {
            return (float) ((2.0d - Math.pow(2.0d, ((-20.0d) * x) + 10.0d)) / 2.0d);
        }
    }

    public static float inQuad(final float x) {
        return x * x;
    }

    public static float outCirc(final float x) {
        return (float) Math.sqrt(1.0f - Mth.square(x - 1.0f));
    }

    public static float inOutElastic(final float x) {
        if (x == 0.0f) {
            return 0.0f;
        }
        if (x == 1.0f) {
            return 1.0f;
        }
        double sin = Math.sin(((20.0d * x) - 11.125d) * 1.3962634801864624d);
        if (x < 0.5f) {
            return (float) ((-(Math.pow(2.0d, (20.0d * x) - 10.0d) * sin)) / 2.0d);
        }
        return (float) (((Math.pow(2.0d, ((-20.0d) * x) + 10.0d) * sin) / 2.0d) + 1.0d);
    }

    public static float inCirc(final float x) {
        return ((float) (-Math.sqrt(1.0f - (x * x)))) + 1.0f;
    }

    public static float inOutBack(final float x) {
        if (x < 0.5f) {
            return (((4.0f * x) * x) * ((7.189819f * x) - 2.5949094f)) / 2.0f;
        }
        float dt = (2.0f * x) - 2.0f;
        return (((dt * dt) * ((3.5949094f * dt) + 2.5949094f)) + 2.0f) / 2.0f;
    }
}
