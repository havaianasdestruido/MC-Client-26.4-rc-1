package com.mojang.blaze3d.platform;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.world.entity.Display;
import org.lwjgl.sdl.SDLPixels;
import org.lwjgl.sdl.SDL_DisplayMode;
import org.lwjgl.sdl.SDL_PixelFormatDetails;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/VideoMode.class */
public final class VideoMode {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<VideoMode> CODEC = RecordCodecBuilder.create(instance -> {
        return instance.group(Codec.INT.fieldOf(Display.TAG_WIDTH).forGetter((v0) -> {
            return v0.getWidth();
        }), Codec.INT.fieldOf(Display.TAG_HEIGHT).forGetter((v0) -> {
            return v0.getHeight();
        }), Codec.INT.fieldOf("red_bits").forGetter((v0) -> {
            return v0.getRedBits();
        }), Codec.INT.fieldOf("green_bits").forGetter((v0) -> {
            return v0.getGreenBits();
        }), Codec.INT.fieldOf("blue_bits").forGetter((v0) -> {
            return v0.getBlueBits();
        }), Codec.FLOAT.fieldOf("refresh_rate").forGetter((v0) -> {
            return v0.getRefreshRate();
        })).apply(instance, (v1, v2, v3, v4, v5, v6) -> {
            return new VideoMode(v1, v2, v3, v4, v5, v6);
        });
    });
    private static final Gson GSON = new Gson();
    private final int width;
    private final int height;
    private final int redBits;
    private final int greenBits;
    private final int blueBits;
    private final float refreshRate;

    public VideoMode(final int width, final int height, final int redBits, final int greenBits, final int blueBits, final int refreshRate) {
        this(width, height, redBits, greenBits, blueBits, refreshRate);
    }

    private VideoMode(final int width, final int height, final int redBits, final int greenBits, final int blueBits, final float refreshRate) {
        this.width = width;
        this.height = height;
        this.redBits = redBits;
        this.greenBits = greenBits;
        this.blueBits = blueBits;
        this.refreshRate = refreshRate;
    }

    public VideoMode(final SDL_DisplayMode mode) {
        this.width = mode.w();
        this.height = mode.h();
        this.refreshRate = mode.refresh_rate();
        SDL_PixelFormatDetails details = SDLPixels.SDL_GetPixelFormatDetails(mode.format());
        this.redBits = details != null ? details.Rbits() : (byte) 8;
        this.greenBits = details != null ? details.Gbits() : (byte) 8;
        this.blueBits = details != null ? details.Bbits() : (byte) 8;
    }

    public static Optional<VideoMode> read(final String s) {
        if (s == null) {
            return Optional.empty();
        }
        try {
            JsonElement json = JsonParser.parseString(s);
            return CODEC.parse(JsonOps.INSTANCE, json).resultOrPartial(error -> {
                LOGGER.warn("Failed to parse video mode '{}': {}", s, error);
            });
        } catch (RuntimeException error2) {
            LOGGER.warn("Failed to parse video mode '{}'", s, error2);
            return Optional.empty();
        }
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getRedBits() {
        return this.redBits;
    }

    public int getGreenBits() {
        return this.greenBits;
    }

    public int getBlueBits() {
        return this.blueBits;
    }

    public float getRefreshRate() {
        return this.refreshRate;
    }

    public String refreshRateLabel() {
        float rate = getRefreshRate();
        return ((double) rate) == Math.rint((double) rate) ? Integer.toString((int) rate) : String.format(Locale.ROOT, "%.2f", Float.valueOf(rate));
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        VideoMode videoMode = (VideoMode) o;
        return this.width == videoMode.width && this.height == videoMode.height && this.redBits == videoMode.redBits && this.greenBits == videoMode.greenBits && this.blueBits == videoMode.blueBits && Float.compare(this.refreshRate, videoMode.refreshRate) == 0;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.width), Integer.valueOf(this.height), Integer.valueOf(this.redBits), Integer.valueOf(this.greenBits), Integer.valueOf(this.blueBits), Float.valueOf(this.refreshRate));
    }

    public String toString() {
        return String.format(Locale.ROOT, "%sx%s@%s (%sbit)", Integer.valueOf(this.width), Integer.valueOf(this.height), refreshRateLabel(), Integer.valueOf(this.redBits + this.greenBits + this.blueBits));
    }

    public String write() {
        Optional result = CODEC.encodeStart(JsonOps.INSTANCE, this).result();
        Gson gson = GSON;
        Objects.requireNonNull(gson);
        return (String) result.map(this::toJson).orElseThrow();
    }
}
