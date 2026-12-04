package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.textures.GpuTexture;
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.Screenshot;
import net.minecraft.util.ARGB;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/TextureUtil.class */
public class TextureUtil {
    public static final int MIN_MIPMAP_LEVEL = 0;
    private static final int DEFAULT_IMAGE_BUFFER_SIZE = 8192;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int[][] DIRECTIONS = {new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1}};

    public static ByteBuffer readResource(final InputStream inputStream) throws IOException {
        ReadableByteChannel channel = Channels.newChannel(inputStream);
        if (channel instanceof SeekableByteChannel) {
            SeekableByteChannel seekableChannel = (SeekableByteChannel) channel;
            return readResource(channel, ((int) seekableChannel.size()) + 1);
        }
        return readResource(channel, 8192);
    }

    private static ByteBuffer readResource(final ReadableByteChannel channel, final int expectedSize) throws IOException {
        ByteBuffer buffer = MemoryUtil.memAlloc(expectedSize);
        while (channel.read(buffer) != -1) {
            try {
                if (!buffer.hasRemaining()) {
                    buffer = MemoryUtil.memRealloc(buffer, buffer.capacity() * 2);
                }
            } catch (IOException e) {
                MemoryUtil.memFree(buffer);
                throw e;
            }
        }
        buffer.flip();
        return buffer;
    }

    public static void writeAsPNG(final Path dir, final String prefix, final GpuTexture texture, final int maxMipLevel, final IntUnaryOperator pixelModifier) {
        RenderSystem.assertOnRenderThread();
        long bufferLength = 0;
        for (int i = 0; i <= maxMipLevel; i++) {
            bufferLength += texture.getFormat().blockSize() * texture.getWidth(i) * texture.getHeight(i);
        }
        if (bufferLength > 2147483647L) {
            throw new IllegalArgumentException("Exporting textures larger than 2GB is not supported");
        }
        if (texture.getFormat() != GpuFormat.RGBA8_UNORM) {
            throw new IllegalArgumentException("Exporting textures other than RGBA8_UNORM is not supported");
        }
        GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> {
            return "Texture output buffer";
        }, 9, bufferLength);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        Runnable onCopyComplete = () -> {
            GpuBufferSlice.MappedView read = buffer.map(true, false);
            try {
                ByteBuffer data = read.data();
                Objects.requireNonNull(data);
                IntUnaryOperator decodeTexel = this::getInt;
                int offset = 0;
                for (int i2 = 0; i2 <= maxMipLevel; i2++) {
                    int mipWidth = texture.getWidth(i2);
                    int mipHeight = texture.getHeight(i2);
                    try {
                        NativeImage image = new NativeImage(mipWidth, mipHeight, false);
                        for (int y = 0; y < mipHeight; y++) {
                            for (int x = 0; x < mipWidth; x++) {
                                try {
                                    int argb = decodeTexel.applyAsInt(offset + ((x + (y * mipWidth)) * texture.getFormat().blockSize()));
                                    image.setPixelABGR(x, y, pixelModifier.applyAsInt(argb));
                                } catch (Throwable t$) {
                                    try {
                                        image.close();
                                    } catch (Throwable x2) {
                                        t$.addSuppressed(x2);
                                    }
                                    throw t$;
                                    break;
                                }
                            }
                        }
                        Path target = dir.resolve(prefix + "_" + i2 + ".png");
                        image.writeToFile(target);
                        LOGGER.debug("Exported png to: {}", target.toAbsolutePath());
                        image.close();
                    } catch (IOException e) {
                        LOGGER.debug("Unable to write: ", e);
                    }
                    offset += texture.getFormat().blockSize() * mipWidth * mipHeight;
                }
                if (read != null) {
                    read.close();
                }
                buffer.close();
            } catch (Throwable t$2) {
                if (read != null) {
                    try {
                        read.close();
                    } catch (Throwable x22) {
                        t$2.addSuppressed(x22);
                    }
                }
                throw t$2;
            }
        };
        AtomicInteger completedCopies = new AtomicInteger();
        int offset = 0;
        for (int i2 = 0; i2 <= maxMipLevel; i2++) {
            commandEncoder.copyTextureToBuffer(texture, buffer, offset, i2);
            RenderSystem.queueFencedTask(() -> {
                if (completedCopies.getAndIncrement() == maxMipLevel) {
                    onCopyComplete.run();
                }
            });
            offset += texture.getFormat().blockSize() * texture.getWidth(i2) * texture.getHeight(i2);
        }
    }

    public static Path getDebugTexturePath(final Path root) {
        return root.resolve(Screenshot.SCREENSHOT_DIR).resolve("debug");
    }

    public static Path getDebugTexturePath() {
        return getDebugTexturePath(Path.of(".", new String[0]));
    }

    public static void solidify(final NativeImage image) {
        int[][] iArr;
        int width = image.getWidth();
        int height = image.getHeight();
        int[] nearestColor = new int[width * height];
        int[] distances = new int[width * height];
        Arrays.fill(distances, Integer.MAX_VALUE);
        IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int color = image.getPixel(x, y);
                if (ARGB.alpha(color) != 0) {
                    int packedCoordinates = pack(x, y, width);
                    distances[packedCoordinates] = 0;
                    nearestColor[packedCoordinates] = color;
                    queue.enqueue(packedCoordinates);
                }
            }
        }
        while (!queue.isEmpty()) {
            int packedCoordinates2 = queue.dequeueInt();
            int x2 = x(packedCoordinates2, width);
            int y2 = y(packedCoordinates2, width);
            for (int[] direction : DIRECTIONS) {
                int neighborX = x2 + direction[0];
                int neighborY = y2 + direction[1];
                int packedNeighborCoordinates = pack(neighborX, neighborY, width);
                if (neighborX >= 0 && neighborY >= 0 && neighborX < width && neighborY < height && distances[packedNeighborCoordinates] > distances[packedCoordinates2] + 1) {
                    distances[packedNeighborCoordinates] = distances[packedCoordinates2] + 1;
                    nearestColor[packedNeighborCoordinates] = nearestColor[packedCoordinates2];
                    queue.enqueue(packedNeighborCoordinates);
                }
            }
        }
        for (int x3 = 0; x3 < width; x3++) {
            for (int y3 = 0; y3 < height; y3++) {
                int color2 = image.getPixel(x3, y3);
                if (ARGB.alpha(color2) == 0) {
                    image.setPixel(x3, y3, ARGB.color(0, nearestColor[pack(x3, y3, width)]));
                } else {
                    image.setPixel(x3, y3, color2);
                }
            }
        }
    }

    public static void fillEmptyAreasWithDarkColor(final NativeImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int darkestColor = -1;
        int minBrightness = Integer.MAX_VALUE;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int color = image.getPixel(x, y);
                int alpha = ARGB.alpha(color);
                if (alpha != 0) {
                    int red = ARGB.red(color);
                    int green = ARGB.green(color);
                    int blue = ARGB.blue(color);
                    int brightness = red + green + blue;
                    if (brightness < minBrightness) {
                        minBrightness = brightness;
                        darkestColor = color;
                    }
                }
            }
        }
        int darkRed = (3 * ARGB.red(darkestColor)) / 4;
        int darkGreen = (3 * ARGB.green(darkestColor)) / 4;
        int darkBlue = (3 * ARGB.blue(darkestColor)) / 4;
        int darkenedColor = ARGB.color(0, darkRed, darkGreen, darkBlue);
        for (int x2 = 0; x2 < width; x2++) {
            for (int y2 = 0; y2 < height; y2++) {
                if (ARGB.alpha(image.getPixel(x2, y2)) == 0) {
                    image.setPixel(x2, y2, darkenedColor);
                }
            }
        }
    }

    private static int pack(final int x, final int y, final int width) {
        return x + (y * width);
    }

    private static int x(final int packed, final int width) {
        return packed % width;
    }

    private static int y(final int packed, final int width) {
        return packed / width;
    }
}
