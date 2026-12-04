package net.minecraft.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/Screenshot.class */
public class Screenshot {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String SCREENSHOT_DIR = "screenshots";

    public static void grab(final File workDir, final RenderTarget target, final Consumer<Component> callback) {
        grab(workDir, null, target, 1, callback);
    }

    public static void grab(final Minecraft minecraft, final boolean debugPanoramaRequested) {
        if (debugPanoramaRequested && SharedConstants.DEBUG_PANORAMA_SCREENSHOT) {
            minecraft.showDebugChat(minecraft.grabPanoramixScreenshot(minecraft.gameDirectory));
        } else {
            grab(minecraft.gameDirectory, minecraft.gameRenderer.mainRenderTarget(), message -> {
                minecraft.execute(() -> {
                    minecraft.showDebugChat(message);
                });
            });
        }
    }

    public static void grab(final File workDir, final String forceName, final RenderTarget target, final int downscaleFactor, final Consumer<Component> callback) {
        takeScreenshot(target, downscaleFactor, image -> {
            File file;
            File picDir = new File(workDir, SCREENSHOT_DIR);
            picDir.mkdir();
            if (forceName == null) {
                file = getFile(picDir);
            } else {
                file = new File(picDir, forceName);
            }
            File file2 = file;
            Util.ioPool().execute(() -> {
                try {
                    image.writeToFile(file2);
                    Component component = Component.literal(file2.getName()).withStyle(ChatFormatting.UNDERLINE).withStyle(s -> {
                        return s.withClickEvent(new ClickEvent.OpenFile(file2.getAbsoluteFile()));
                    });
                    callback.accept(Component.translatable("screenshot.success", component));
                    if (image != null) {
                        image.close();
                    }
                } catch (Exception e) {
                    LOGGER.warn("Couldn't save screenshot", e);
                    callback.accept(Component.translatable("screenshot.failure", e.getMessage()));
                }
            });
        });
    }

    public static void takeScreenshot(final RenderTarget target, final Consumer<NativeImage> callback) {
        takeScreenshot(target, 1, callback);
    }

    public static void takeScreenshot(final RenderTarget target, final int downscaleFactor, final Consumer<NativeImage> callback) {
        int width = target.width;
        int height = target.height;
        GpuTexture sourceTexture = target.getColorTexture();
        if (sourceTexture == null) {
            throw new IllegalStateException("Tried to capture screenshot of an incomplete framebuffer");
        }
        if (width % downscaleFactor != 0 || height % downscaleFactor != 0) {
            throw new IllegalArgumentException("Image size is not divisible by downscale factor");
        }
        GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> {
            return "Screenshot buffer";
        }, 9, width * height * sourceTexture.getFormat().blockSize());
        RenderSystem.getDevice().createCommandEncoder().copyTextureToBuffer(sourceTexture, buffer, 0L, 0);
        RenderSystem.queueFencedTask(() -> {
            GpuBufferSlice.MappedView read = buffer.map(true, false);
            try {
                int outputHeight = height / downscaleFactor;
                int outputWidth = width / downscaleFactor;
                NativeImage image = new NativeImage(outputWidth, outputHeight, false);
                for (int y = 0; y < outputHeight; y++) {
                    for (int x = 0; x < outputWidth; x++) {
                        if (downscaleFactor == 1) {
                            image.setPixelABGR(x, (height - y) - 1, read.data().getInt((x + (y * width)) * sourceTexture.getFormat().blockSize()) | (-16777216));
                        } else {
                            int red = 0;
                            int green = 0;
                            int blue = 0;
                            for (int i = 0; i < downscaleFactor; i++) {
                                for (int j = 0; j < downscaleFactor; j++) {
                                    int argb = read.data().getInt(((x * downscaleFactor) + i + (((y * downscaleFactor) + j) * width)) * sourceTexture.getFormat().blockSize());
                                    red += ARGB.red(argb);
                                    green += ARGB.green(argb);
                                    blue += ARGB.blue(argb);
                                }
                            }
                            int sampleCount = downscaleFactor * downscaleFactor;
                            image.setPixelABGR(x, (outputHeight - y) - 1, ARGB.color(255, red / sampleCount, green / sampleCount, blue / sampleCount));
                        }
                    }
                }
                callback.accept(image);
                if (read != null) {
                    read.close();
                }
                buffer.close();
            } catch (Throwable t$) {
                if (read != null) {
                    try {
                        read.close();
                    } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                    }
                }
                throw t$;
            }
        });
    }

    private static File getFile(final File picDir) {
        String name = Util.getFilenameFormattedDateTime();
        int count = 1;
        while (true) {
            File file = new File(picDir, name + (count == 1 ? LocalTime.ROOT_LOCALE : "_" + count) + ".png");
            if (file.exists()) {
                count++;
            } else {
                return file;
            }
        }
    }
}
