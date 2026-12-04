package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.device.GpuBackend;
import com.mojang.renderpearl.backend.opengl.GlConst;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.main.SilentInitException;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.Util;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLHints;
import org.lwjgl.sdl.SDLPlatform;
import org.lwjgl.sdl.SDLSurface;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_DisplayMode;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.sdl.SDL_Rect;
import org.lwjgl.sdl.SDL_Surface;
import org.lwjgl.system.MemoryStack;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/Window.class */
public final class Window implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int MIN_WINDOW_WIDTH = 320;
    public static final int MIN_WINDOW_HEIGHT = 240;
    public static final int BASE_WIDTH = 320;
    public static final int BASE_HEIGHT = 240;
    private static final int BORDERLESS_FULLSCREEN_PADDING = 1;
    private final WindowEventHandler eventHandler;
    private final MonitorManager monitorManager;
    private final long handle;
    private final boolean wayland;
    private int windowedX;
    private int windowedY;
    private int windowedWidth;
    private int windowedHeight;
    private Optional<VideoMode> preferredFullscreenVideoMode;
    private boolean fullscreenRequested;
    private boolean fullscreen;
    private int x;
    private int y;
    private int width;
    private int height;
    private int framebufferWidth;
    private int framebufferHeight;
    private int guiScaledWidth;
    private int guiScaledHeight;
    private int guiScale;
    private boolean dirty;
    private boolean iconified;
    private boolean shouldClose;
    private Runnable closeCallback;
    private boolean needsBorderlessFullscreenPadding;
    private boolean allowCursorChanges;
    private boolean quitShortcuts;
    private boolean exclusiveFullscreen;
    private boolean borderlessFullscreen;
    private String errorSection = "Startup";
    private boolean focused = true;
    private CursorType currentCursor = CursorType.DEFAULT;

    /* loaded from: client (1).jar:com/mojang/blaze3d/platform/Window$FramebufferSize.class */
    public static final class FramebufferSize extends Record {
        private final int width;
        private final int height;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.platform.Window.FramebufferSize.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.platform.Window.FramebufferSize.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.platform.Window.FramebufferSize.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.platform.Window.FramebufferSize.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.blaze3d.platform.Window.FramebufferSize.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.platform.Window.FramebufferSize.equals(java.lang.Object):boolean");
        }

        public FramebufferSize(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public int width() {
            return this.width;
        }

        public int height() {
            return this.height;
        }
    }

    public Window(final WindowEventHandler eventHandler, final DisplayData displayData, final String fullscreenVideoModeString, final boolean exclusiveFullscreen, final String title, final MonitorManager monitorManager, final GpuBackend backend, final int maximumSize) {
        this.monitorManager = monitorManager;
        this.exclusiveFullscreen = exclusiveFullscreen;
        this.eventHandler = eventHandler;
        Optional<VideoMode> optionsMode = VideoMode.read(fullscreenVideoModeString);
        if (optionsMode.isPresent()) {
            this.preferredFullscreenVideoMode = optionsMode;
        } else if (displayData.fullscreenWidth().isPresent() && displayData.fullscreenHeight().isPresent()) {
            this.preferredFullscreenVideoMode = Optional.of(new VideoMode(displayData.fullscreenWidth().getAsInt(), displayData.fullscreenHeight().getAsInt(), 8, 8, 8, 60));
        } else {
            this.preferredFullscreenVideoMode = Optional.empty();
        }
        this.fullscreenRequested = displayData.isFullscreen();
        Monitor initialMonitor = monitorManager.getMonitor(SDLVideo.SDL_GetPrimaryDisplay());
        this.width = Math.max(displayData.width(), 320);
        this.height = Math.max(displayData.height(), 240);
        setWindowedSize(this.width, this.height);
        this.handle = createWindow(backend, this.width, this.height, title);
        setWindowMaxSize(maximumSize, maximumSize);
        String videoDriver = SDLVideo.SDL_GetCurrentVideoDriver();
        this.wayland = "wayland".equals(videoDriver);
        LOGGER.info("Created window using SDL video driver: {}", videoDriver);
        MacosUtil.disableCloseWindowMenuItem();
        if (initialMonitor != null) {
            int x = initialMonitor.x() + ((initialMonitor.w() - this.width) / 2);
            this.x = x;
            this.windowedX = x;
            int y = initialMonitor.y() + ((initialMonitor.h() - this.height) / 2);
            this.y = y;
            this.windowedY = y;
        } else {
            MemoryStack stack = MemoryStack.stackPush();
            try {
                IntBuffer actualX = stack.mallocInt(1);
                IntBuffer actualY = stack.mallocInt(1);
                if (!SDLVideo.SDL_GetWindowPosition(this.handle, actualX, actualY)) {
                    throw new IllegalStateException("Failed to query initial window position: " + SDLError.SDL_GetError());
                }
                int i = actualX.get(0);
                this.x = i;
                this.windowedX = i;
                int i2 = actualY.get(0);
                this.y = i2;
                this.windowedY = i2;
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
        setMode();
        refreshFramebufferSize();
    }

    public static String getPlatform() {
        return (String) Objects.requireNonNullElse(SDLPlatform.SDL_GetPlatform(), "unknown platform");
    }

    private static SDL_Surface createIconSurface(final NativeImage image) {
        int pitch = image.getWidth() * 4;
        return SDLSurface.SDL_CreateSurfaceFrom(image.getWidth(), image.getHeight(), 376840196, image.getPixelBytes(), pitch);
    }

    private long createWindow(final GpuBackend backend, final int width, final int height, final String title) {
        long windowHandle = backend.createWindow(title, width, height, 8232L);
        if (windowHandle == 0) {
            throw new IllegalStateException("Failed to create window: " + ((String) Objects.requireNonNullElse(SDLError.SDL_GetError(), "<no error>")));
        }
        SDLVideo.SDL_SetWindowMinimumSize(windowHandle, 320, 240);
        return windowHandle;
    }

    public VideoMode getActiveVideoMode() {
        RenderSystem.assertOnRenderThread();
        SDL_DisplayMode mode = getActiveDisplayMode();
        if (mode == null) {
            return null;
        }
        return new VideoMode(mode);
    }

    private SDL_DisplayMode getActiveDisplayMode() {
        SDL_DisplayMode windowMode = SDLVideo.SDL_GetWindowFullscreenMode(this.handle);
        if (windowMode != null) {
            return windowMode;
        }
        int displayId = SDLVideo.SDL_GetDisplayForWindow(this.handle);
        if (displayId == 0) {
            return null;
        }
        return SDLVideo.SDL_GetCurrentDisplayMode(displayId);
    }

    public void show() {
        RenderSystem.assertOnRenderThread();
        if (!SDLVideo.SDL_ShowWindow(this.handle)) {
            LOGGER.warn("Failed to show window: {}", SDLError.SDL_GetError());
        }
        if (!SDLVideo.SDL_SyncWindow(this.handle)) {
            LOGGER.warn("Failed to synchronize SDL window after showing it: {}", SDLError.SDL_GetError());
        }
        updateFullscreenState();
        refreshFramebufferSize();
    }

    public boolean shouldClose() {
        return this.shouldClose;
    }

    public void handleEvent(final SDL_Event event) {
        switch (event.type()) {
            case 256:
            case 528:
                onQuitRequested();
                return;
            case 257:
                requestClose();
                return;
            case 338:
                this.monitorManager.onDisplayConnected(event.display().displayID());
                return;
            case 339:
                this.monitorManager.onDisplayDisconnected(event.display().displayID());
                return;
            case 342:
                onDisplayModeChanged(event.display().displayID());
                return;
            case 517:
                onMove(event.window().data1(), event.window().data2());
                return;
            case GlConst.GL_GEQUAL /* 518 */:
                onResize(event.window().data1(), event.window().data2());
                return;
            case GlConst.GL_ALWAYS /* 519 */:
                onFramebufferResize(event.window().data1(), event.window().data2());
                return;
            case 521:
                onIconified(true);
                return;
            case 522:
            case 523:
                onIconified(false);
                return;
            case 524:
            case 525:
                this.eventHandler.cursorEntered();
                return;
            case 526:
                onFocus(true);
                return;
            case 527:
                onFocus(false);
                return;
            case 531:
                onWindowDisplayChanged();
                return;
            case 535:
            case 536:
                updateFullscreenState();
                return;
            default:
                return;
        }
    }

    private void onDisplayModeChanged(final int displayId) {
        this.monitorManager.onDisplayModeChanged(displayId);
        refreshFramebufferSize();
        this.eventHandler.framebufferSizeChanged();
    }

    private void onWindowDisplayChanged() {
        refreshMouseState();
        this.eventHandler.framebufferSizeChanged();
    }

    private void onQuitRequested() {
        if (this.quitShortcuts || !InputQuirks.isQuitShortcutDown()) {
            requestClose();
        }
    }

    private void updateFullscreenState() {
        boolean newFullscreen = isWindowFullscreen();
        if (this.fullscreen != newFullscreen) {
            this.fullscreen = newFullscreen;
            this.eventHandler.fullscreenStateChanged(newFullscreen);
        }
    }

    private void requestClose() {
        this.shouldClose = true;
        if (this.closeCallback != null) {
            this.closeCallback.run();
        }
    }

    public void setIcon(final PackMetadataResources resources, final IconSet iconSet) throws IOException {
        Util.OS platform = Util.getPlatform();
        switch (platform) {
            case WINDOWS:
            case LINUX:
            case SOLARIS:
            case OSX:
                setIcon(iconSet.getStandardIcons(resources));
                return;
            default:
                LOGGER.warn("Not setting icon for unrecognized platform: {}", platform);
                return;
        }
    }

    private void setIcon(final List<IoSupplier<InputStream>> iconStreams) throws IOException {
        if (iconStreams.isEmpty()) {
            return;
        }
        List<NativeImage> images = new ArrayList<>(iconStreams.size());
        try {
            SDL_Surface primarySurface = createIconSurface((IoSupplier) iconStreams.getFirst(), images);
            if (primarySurface == null) {
                return;
            }
            for (IoSupplier<InputStream> iconStream : iconStreams.subList(1, iconStreams.size())) {
                SDL_Surface surface = createIconSurface(iconStream, images);
                if (surface != null) {
                    if (!SDLSurface.SDL_AddSurfaceAlternateImage(primarySurface, surface)) {
                        LOGGER.warn("Failed to add {}x{} icon as alternate window icon image: {}", new Object[]{Integer.valueOf(surface.w()), Integer.valueOf(surface.h()), SDLError.SDL_GetError()});
                    }
                    SDLSurface.SDL_DestroySurface(surface);
                }
            }
            if (!SDLVideo.SDL_SetWindowIcon(this.handle, primarySurface)) {
                LOGGER.warn("Failed to set window icon: {}", SDLError.SDL_GetError());
            }
            SDLSurface.SDL_DestroySurface(primarySurface);
            images.forEach((v0) -> {
                v0.close();
            });
        } finally {
            images.forEach((v0) -> {
                v0.close();
            });
        }
    }

    private static SDL_Surface createIconSurface(final IoSupplier<InputStream> iconStream, final List<NativeImage> images) throws IOException {
        NativeImage image = NativeImage.read(iconStream.get());
        images.add(image);
        SDL_Surface surface = createIconSurface(image);
        if (surface == null) {
            LOGGER.warn("Failed to create SDL surface for {}x{} icon: {}", new Object[]{Integer.valueOf(image.getWidth()), Integer.valueOf(image.getHeight()), SDLError.SDL_GetError()});
        }
        return surface;
    }

    public String getErrorSection() {
        return this.errorSection;
    }

    public void setErrorSection(final String string) {
        this.errorSection = string;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        RenderSystem.assertOnRenderThread();
        SDLVideo.SDL_DestroyWindow(this.handle);
    }

    private void onMove(final int x, final int y) {
        this.x = x;
        this.y = y;
        if (!isWindowFullscreen()) {
            this.windowedX = x;
            this.windowedY = y;
        }
    }

    private void onResize(final int newWidth, final int newHeight) {
        this.width = newWidth;
        this.height = newHeight;
        if (!isWindowFullscreen()) {
            setWindowedSize(newWidth, newHeight);
        }
        refreshMouseState();
    }

    private void refreshMouseState() {
        updateWindowMouseGrab();
        Minecraft.getInstance().mouseHandler.refreshMouseState();
    }

    private void onFramebufferResize(final int newWidth, final int newHeight) {
        if (newWidth <= 0 || newHeight <= 0) {
            return;
        }
        int oldWidth = getWidth();
        int oldHeight = getHeight();
        this.framebufferWidth = newWidth - framebufferWidthPadding();
        this.framebufferHeight = newHeight;
        try {
            this.eventHandler.framebufferSizeChanged();
        } catch (Exception e) {
            CrashReport report = CrashReport.forThrowable(e, "Window resize");
            CrashReportCategory windowSizeDetails = report.addCategory("Window Dimensions");
            windowSizeDetails.setDetail("Old", oldWidth + "x" + oldHeight);
            windowSizeDetails.setDetail("New", newWidth + "x" + newHeight);
            throw new ReportedException(report);
        }
    }

    private void refreshFramebufferSize() {
        FramebufferSize size = queryFramebufferSize();
        this.framebufferWidth = size.width() - framebufferWidthPadding();
        this.framebufferHeight = size.height();
    }

    private int framebufferWidthPadding() {
        return (this.needsBorderlessFullscreenPadding && this.borderlessFullscreen) ? 1 : 0;
    }

    public FramebufferSize queryFramebufferSize() {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            IntBuffer outWidth = stack.mallocInt(1);
            IntBuffer outHeight = stack.mallocInt(1);
            if (!SDLVideo.SDL_GetWindowSizeInPixels(this.handle, outWidth, outHeight)) {
                throw new IllegalStateException("Failed to query window size in pixels: " + SDLError.SDL_GetError());
            }
            FramebufferSize framebufferSize = new FramebufferSize(Math.max(outWidth.get(0), 1), Math.max(outHeight.get(0), 1));
            if (stack != null) {
                stack.close();
            }
            return framebufferSize;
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

    private void onFocus(final boolean focused) {
        this.focused = focused;
    }

    private void onIconified(final boolean iconified) {
        this.iconified = iconified;
        Minecraft.getInstance().invalidateSurfaceConfiguration();
    }

    public void updateFullscreenIfChanged() {
        RenderSystem.assertOnRenderThread();
        if (this.fullscreenRequested != this.fullscreen) {
            setMode();
            this.eventHandler.framebufferSizeChanged();
        }
    }

    public Optional<VideoMode> getPreferredFullscreenVideoMode() {
        return this.preferredFullscreenVideoMode;
    }

    public void setPreferredFullscreenVideoMode(final Optional<VideoMode> preferredFullscreenVideoMode) {
        boolean changed = !preferredFullscreenVideoMode.equals(this.preferredFullscreenVideoMode);
        this.preferredFullscreenVideoMode = preferredFullscreenVideoMode;
        if (changed) {
            this.dirty = true;
        }
    }

    public void changeFullscreenVideoMode() {
        RenderSystem.assertOnRenderThread();
        if (this.fullscreenRequested && this.dirty) {
            this.dirty = false;
            setMode();
            this.eventHandler.framebufferSizeChanged();
        }
    }

    private void setMode() {
        RenderSystem.assertOnRenderThread();
        if (this.fullscreenRequested && !this.fullscreen) {
            this.windowedX = this.x;
            this.windowedY = this.y;
            setWindowedSize(this.width, this.height);
        }
        boolean success = this.fullscreenRequested ? applyFullscreen() : applyWindowed();
        if (!success) {
            LOGGER.error("Couldn't {} fullscreen: {}", this.fullscreenRequested ? "enter" : "leave", SDLError.SDL_GetError());
            this.fullscreenRequested = this.fullscreen;
            this.eventHandler.fullscreenStateChanged(this.fullscreen);
            return;
        }
        syncWindow();
        updateFullscreenState();
        refreshFramebufferSize();
        if (!isExclusiveFullscreen()) {
            updateWindowMouseGrab();
        }
        if (this.exclusiveFullscreen && this.fullscreen && !isExclusiveFullscreen()) {
            LOGGER.info("Exclusive fullscreen request resolved to borderless desktop");
        }
    }

    private void updateWindowMouseGrab() {
        boolean shouldGrabMouse = this.fullscreen && isExclusiveFullscreen();
        if (!SDLVideo.SDL_SetWindowMouseGrab(this.handle, shouldGrabMouse)) {
            LOGGER.warn("Failed to update window mouse grab state: {}", SDLError.SDL_GetError());
        }
    }

    private boolean isWindowFullscreen() {
        return this.borderlessFullscreen || (SDLVideo.SDL_GetWindowFlags(this.handle) & 1) != 0;
    }

    public boolean isExclusiveFullscreen() {
        return isWindowFullscreen() && SDLVideo.SDL_GetWindowFullscreenMode(this.handle) != null;
    }

    private boolean applyFullscreen() {
        if (useBorderlessFullscreenWindow()) {
            return applyBorderlessFullscreenWindow();
        }
        leaveBorderlessFullscreenWindow();
        return applyFullscreenMode() && SDLVideo.SDL_SetWindowFullscreen(this.handle, true);
    }

    private boolean useBorderlessFullscreenWindow() {
        return Util.getPlatform() == Util.OS.WINDOWS && !this.exclusiveFullscreen;
    }

    private boolean applySdlBorderlessFullscreen() {
        leaveBorderlessFullscreenWindow();
        return applyBorderlessFullscreen() && SDLVideo.SDL_SetWindowFullscreen(this.handle, true);
    }

    private void leaveBorderlessFullscreenWindow() {
        if (!this.borderlessFullscreen) {
            return;
        }
        this.borderlessFullscreen = false;
        if (!SDLVideo.SDL_SetWindowBordered(this.handle, true)) {
            LOGGER.warn("Failed to restore window decorations: {}", SDLError.SDL_GetError());
        }
    }

    private boolean applyFullscreenMode() {
        if (!this.exclusiveFullscreen) {
            return applyBorderlessFullscreen();
        }
        return applyExclusiveFullscreen();
    }

    private boolean applyExclusiveFullscreen() {
        Monitor monitor = this.monitorManager.findBestMonitor(this);
        if (monitor == null) {
            LOGGER.warn("Failed to find suitable monitor for exclusive fullscreen, falling back to borderless fullscreen");
            return applyBorderlessFullscreen();
        }
        VideoMode videoMode = monitor.getPreferredVideoMode(this.preferredFullscreenVideoMode);
        LOGGER.info("Exclusive target {} on monitor {}", videoMode, monitor);
        MemoryStack stack = MemoryStack.stackPush();
        try {
            SDL_DisplayMode mode = SDL_DisplayMode.malloc(stack);
            if (SDLVideo.SDL_GetClosestFullscreenDisplayMode(monitor.id(), videoMode.getWidth(), videoMode.getHeight(), videoMode.getRefreshRate(), true, mode)) {
                boolean SDL_SetWindowFullscreenMode = SDLVideo.SDL_SetWindowFullscreenMode(this.handle, mode);
                if (stack != null) {
                    stack.close();
                }
                return SDL_SetWindowFullscreenMode;
            }
            LOGGER.warn("No matching exclusive fullscreen mode found for {}, falling back to borderless fullscreen", videoMode);
            boolean applyBorderlessFullscreen = applyBorderlessFullscreen();
            if (stack != null) {
                stack.close();
            }
            return applyBorderlessFullscreen;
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

    private boolean applyWindowed() {
        leaveBorderlessFullscreenWindow();
        if (!SDLVideo.SDL_SetWindowFullscreen(this.handle, false)) {
            return false;
        }
        return setWindowSizeAndPosition(this.windowedX, this.windowedY, this.windowedWidth, this.windowedHeight);
    }

    private boolean applyBorderlessFullscreenWindow() {
        Monitor monitor = this.monitorManager.findBestMonitor(this);
        if (monitor == null) {
            LOGGER.warn("Failed to find suitable monitor for borderless fullscreen, falling back to SDL borderless fullscreen");
            return applySdlBorderlessFullscreen();
        }
        MemoryStack stack = MemoryStack.stackPush();
        try {
            SDL_Rect bounds = SDL_Rect.malloc(stack);
            if (!SDLVideo.SDL_GetDisplayBounds(monitor.id(), bounds)) {
                LOGGER.warn("Failed to query bounds of monitor {}, falling back to SDL borderless fullscreen: {}", monitor, SDLError.SDL_GetError());
                boolean applySdlBorderlessFullscreen = applySdlBorderlessFullscreen();
                if (stack != null) {
                    stack.close();
                }
                return applySdlBorderlessFullscreen;
            } else if (applyBorderlessFullscreen() && SDLVideo.SDL_SetWindowFullscreen(this.handle, false)) {
                restoreWindow();
                this.borderlessFullscreen = true;
                if (!SDLVideo.SDL_SetWindowBordered(this.handle, false)) {
                    LOGGER.warn("Failed to remove window decorations for borderless fullscreen: {}", SDLError.SDL_GetError());
                }
                boolean windowSizeAndPosition = setWindowSizeAndPosition(bounds.x(), bounds.y(), bounds.w() + framebufferWidthPadding(), bounds.h());
                if (stack != null) {
                    stack.close();
                }
                return windowSizeAndPosition;
            } else {
                if (stack != null) {
                    stack.close();
                }
                return false;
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

    private void restoreWindow() {
        if (!SDLVideo.SDL_RestoreWindow(this.handle)) {
            LOGGER.warn("Failed to restore window before entering fullscreen: {}", SDLError.SDL_GetError());
        } else {
            syncWindow();
        }
    }

    private void syncWindow() {
        if (!SDLVideo.SDL_SyncWindow(this.handle)) {
            LOGGER.warn("Failed to synchronize SDL window: {}", SDLError.SDL_GetError());
        }
    }

    private boolean setWindowSizeAndPosition(final int windowX, final int windowY, final int windowWidth, final int windowHeight) {
        this.x = windowX;
        this.y = windowY;
        this.width = windowWidth;
        this.height = windowHeight;
        if (!SDLVideo.SDL_SetWindowSize(this.handle, this.width, this.height)) {
            return false;
        }
        if (!SDLVideo.SDL_SetWindowPosition(this.handle, this.x, this.y)) {
            LOGGER.debug("Window manager declined window positioning: {}", SDLError.SDL_GetError());
            return true;
        }
        return true;
    }

    private boolean applyBorderlessFullscreen() {
        return SDLVideo.SDL_SetWindowFullscreenMode(this.handle, (SDL_DisplayMode) null);
    }

    public void setExclusiveFullscreen(final boolean exclusiveFullscreen) {
        if (this.exclusiveFullscreen != exclusiveFullscreen) {
            this.exclusiveFullscreen = exclusiveFullscreen;
            if (this.fullscreenRequested) {
                setMode();
                this.eventHandler.framebufferSizeChanged();
            }
        }
    }

    public void setWindowed(final int width, final int height) {
        setWindowedSize(width, height);
        this.fullscreenRequested = false;
        setMode();
    }

    private void setWindowedSize(final int width, final int height) {
        this.windowedWidth = Math.max(width, 320);
        this.windowedHeight = Math.max(height, 240);
    }

    public int calculateScale(final int maxScale, final boolean enforceUnicode) {
        int scale = 1;
        while (scale != maxScale && scale < this.framebufferWidth && scale < this.framebufferHeight && this.framebufferWidth / (scale + 1) >= 320 && this.framebufferHeight / (scale + 1) >= 240) {
            scale++;
        }
        if (enforceUnicode && scale % 2 != 0) {
            scale++;
        }
        return scale;
    }

    public void setTitle(final String title) {
        SDLVideo.SDL_SetWindowTitle(this.handle, title);
    }

    public void setWindowMaxSize(final int width, final int height) {
        SDLVideo.SDL_SetWindowMaximumSize(this.handle, width, height);
    }

    public long handle() {
        return this.handle;
    }

    public boolean isWayland() {
        return this.wayland;
    }

    public void setFullscreen(final boolean fullscreen) {
        this.fullscreenRequested = fullscreen;
    }

    public boolean isIconified() {
        return this.iconified;
    }

    public boolean isFocused() {
        return this.focused;
    }

    public int getWidth() {
        return this.framebufferWidth;
    }

    public void setWidth(final int width) {
        this.framebufferWidth = width;
    }

    public int getHeight() {
        return this.framebufferHeight;
    }

    public void setHeight(final int height) {
        this.framebufferHeight = height;
    }

    public int getScreenWidth() {
        return this.width;
    }

    public int getScreenHeight() {
        return this.height;
    }

    public int getGuiScaledWidth() {
        return this.guiScaledWidth;
    }

    public int getGuiScaledHeight() {
        return this.guiScaledHeight;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getGuiScale() {
        return this.guiScale;
    }

    public void setGuiScale(final int guiScale) {
        this.guiScale = guiScale;
        this.guiScaledWidth = (int) Math.ceil(this.framebufferWidth / guiScale);
        this.guiScaledHeight = (int) Math.ceil(this.framebufferHeight / guiScale);
    }

    public float getPixelDensity() {
        float density = SDLVideo.SDL_GetWindowPixelDensity(this.handle);
        if (density > 0.0f) {
            return density;
        }
        return 1.0f;
    }

    public Monitor findBestMonitor() {
        return this.monitorManager.findBestMonitor(this);
    }

    public void setWindowCloseCallback(final Runnable task) {
        this.closeCallback = task;
    }

    public void setNeedsBorderlessFullscreenPadding(final boolean needsPadding) {
        this.needsBorderlessFullscreenPadding = needsPadding;
        setMode();
    }

    public void setAllowCursorChanges(final boolean value) {
        this.allowCursorChanges = value;
    }

    public void setQuitShortcuts(final boolean value) {
        this.quitShortcuts = value;
        SDLHints.SDL_SetHint("SDL_WINDOWS_CLOSE_ON_ALT_F4", value ? "1" : "0");
    }

    public void selectCursor(final CursorType cursor) {
        CursorType effectiveCursor = this.allowCursorChanges ? cursor : CursorType.DEFAULT;
        if (this.currentCursor != effectiveCursor) {
            this.currentCursor = effectiveCursor;
            effectiveCursor.select();
        }
    }

    public float getAppropriateLineWidth() {
        return Math.max(2.5f, (getWidth() / 1920.0f) * 2.5f);
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/platform/Window$WindowInitFailed.class */
    public static class WindowInitFailed extends SilentInitException {
        public WindowInitFailed(final String message) {
            super(message);
        }
    }
}
