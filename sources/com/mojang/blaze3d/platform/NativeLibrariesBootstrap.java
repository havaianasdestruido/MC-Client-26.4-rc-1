package com.mojang.blaze3d.platform;

import com.google.common.base.Stopwatch;
import com.google.common.primitives.Ints;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.backend.vulkan.VulkanFeatureSets;
import com.sun.jna.Native;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.SuppressForbidden;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.RandomSource;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.lwjgl.Version;
import org.lwjgl.openal.ALC;
import org.lwjgl.opengl.GL;
import org.lwjgl.sdl.SDL;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.Configuration;
import org.lwjgl.system.Library;
import org.lwjgl.system.Platform;
import org.lwjgl.util.freetype.FreeType;
import org.lwjgl.util.shaderc.Shaderc;
import org.lwjgl.util.spvc.Spvc;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.vulkan.VK;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/NativeLibrariesBootstrap.class */
public class NativeLibrariesBootstrap {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final HexFormat HEX_FORMAT = HexFormat.of().withUpperCase();

    public static void loadLibraries() throws IOException {
        Stopwatch stopwatch = Stopwatch.createStarted();
        createAndCheckDirectory(System.getProperty("jna.tmpdir", LocalTime.ROOT_LOCALE));
        loadJNA();
        configureLWJGLLibraryPath();
        createAndCheckDirectory((String) Configuration.SHARED_LIBRARY_EXTRACT_PATH.get(LocalTime.ROOT_LOCALE));
        createAndCheckDirectory(System.getProperty("io.netty.native.workdir", LocalTime.ROOT_LOCALE));
        Boolean originalDebugLoader = (Boolean) Configuration.DEBUG_LOADER.get();
        Configuration.DEBUG_LOADER.set(true);
        Supplier<String> stopCapturing = setupLWJGLCapture();
        List<LibraryLoadEntry> entries = new ArrayList<>();
        try {
            if (SharedConstants.DEBUG_SIMULATE_LIBRARY_LOAD_FAILURE) {
                throw new UnsatisfiedLinkError("Simulated debug crash");
            }
            loadLWJGLLibrary(stopCapturing, "LWJGL system", NativeLibrariesBootstrap::loadLWJGLSystem);
            boolean vulkanLoaderAvailable = tryLoadingVulkan();
            entries.add(new LibraryLoadEntry("SDL", NativeLibrariesBootstrap::loadSdl));
            entries.add(new LibraryLoadEntry("OpenGL", NativeLibrariesBootstrap::loadOpenGL));
            entries.add(new LibraryLoadEntry("OpenAL", NativeLibrariesBootstrap::loadOpenAL));
            entries.add(new LibraryLoadEntry("STB", NativeLibrariesBootstrap::loadSTB));
            entries.add(new LibraryLoadEntry("freetype", NativeLibrariesBootstrap::loadFreeType));
            entries.add(new LibraryLoadEntry("shaderc", NativeLibrariesBootstrap::loadShaderc));
            entries.add(new LibraryLoadEntry("spvc", NativeLibrariesBootstrap::loadSpvc));
            if (vulkanLoaderAvailable) {
                VulkanFeatureSets.bootstrap();
                entries.add(new LibraryLoadEntry("vma", NativeLibrariesBootstrap::loadVma));
            }
            Collections.shuffle(entries);
            for (int libraryIndex = 0; libraryIndex < entries.size(); libraryIndex++) {
                LibraryLoadEntry e = entries.get(libraryIndex);
                loadLWJGLLibrary(stopCapturing, e.name(), e.loader());
            }
            long elapsed = stopwatch.stop().elapsed(TimeUnit.MILLISECONDS);
            LOGGER.debug("Library load time: {} ms", Long.valueOf(elapsed));
        } finally {
        }
    }

    private static void loadJNA() {
        try {
            Native.getLastError();
        } catch (Throwable t) {
            CrashReport crashReport = CrashReport.forThrowable(t, "Loading JNA");
            String jnaDir = System.getProperty("jna.tmpdir", LocalTime.ROOT_LOCALE);
            if (!jnaDir.isEmpty()) {
                CrashReportCategory libraryInfoCategory = crashReport.addCategory("Library directory contents");
                libraryInfoCategory.setDetail("Contents of JNA library directory", () -> {
                    return listLibrariesDirectory(jnaDir);
                });
            }
            throw new ReportedException(crashReport);
        }
    }

    private static void createAndCheckDirectory(final String libraryDir) throws IOException {
        if (libraryDir.isEmpty()) {
            return;
        }
        Path libraryDirPath = Path.of(libraryDir, new String[0]);
        Files.createDirectories(libraryDirPath, new FileAttribute[0]);
        RandomSource randomSource = RandomSource.createThreadLocalInstance();
        String trollFileName = System.mapLibraryName("VeryImportant" + randomSource.nextInt(9999));
        Path probeFile = libraryDirPath.resolve(trollFileName);
        byte[] expectedBytes = Ints.toByteArray(randomSource.nextInt());
        Files.write(probeFile, expectedBytes, new OpenOption[0]);
        try {
            FileChannel fc = FileChannel.open(probeFile, new OpenOption[0]);
            FileLock lock = tryLock(fc);
            try {
                if (lock == null) {
                    throw new IOException("Failed to lock " + String.valueOf(probeFile));
                }
                byte[] readBytes = Channels.newInputStream(fc).readAllBytes();
                if (!Arrays.equals(expectedBytes, readBytes)) {
                    throw new IOException("Unexpected probe file contents, expected '" + HEX_FORMAT.formatHex(expectedBytes) + "', but got '" + HEX_FORMAT.formatHex(readBytes) + "'");
                }
                if (lock != null) {
                    lock.close();
                }
                if (fc != null) {
                    fc.close();
                }
            } catch (Throwable th) {
                if (lock != null) {
                    try {
                        lock.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } finally {
            Files.delete(probeFile);
        }
    }

    private static FileLock tryLock(final FileChannel fc) throws IOException {
        for (int i = 0; i < 5; i++) {
            FileLock lock = fc.tryLock(0L, DynamicGraphMinFixedPoint.SOURCE, true);
            if (lock != null) {
                return lock;
            }
            try {
                Thread.sleep(10L);
            } catch (InterruptedException e) {
                return null;
            }
        }
        return null;
    }

    private static void configureLWJGLLibraryPath() {
        String libraryPathString = (String) Configuration.SHARED_LIBRARY_EXTRACT_PATH.get();
        if (libraryPathString != null) {
            String version = Version.getVersion().replace(' ', '-');
            String arch = Platform.getArchitecture().name().toLowerCase(Locale.ROOT);
            Path newLibraryDir = Path.of(libraryPathString, new String[0]).resolve(version, new String[]{arch});
            Configuration.SHARED_LIBRARY_EXTRACT_PATH.set(newLibraryDir.toString());
        }
    }

    @SuppressForbidden(reason = "System.out needed before bootstrap")
    private static Supplier<String> setupLWJGLCapture() {
        if (Configuration.DEBUG_STREAM.get() != null || ((Boolean) Configuration.DEBUG.get(false)).booleanValue()) {
            return () -> {
                return "<LWJGL debug enabled, not capturing>";
            };
        }
        CapturingPrintStream capturingPrintStream = new CapturingPrintStream(System.out);
        Configuration.DEBUG_STREAM.set(capturingPrintStream);
        capturingPrintStream.startCapturing();
        Objects.requireNonNull(capturingPrintStream);
        return this::stopCapturing;
    }

    private static void loadLWJGLLibrary(final Supplier<String> debugCapture, final String name, final Runnable loader) {
        try {
            LOGGER.debug("Loading {}", name);
            loader.run();
        } catch (Throwable t) {
            CrashReport crashReport = CrashReport.forThrowable(t, "Loading library " + name);
            CrashReportCategory libraryInfoCategory = crashReport.addCategory("Library directory contents");
            String systemPropertyDir = System.getProperty("java.library.path", LocalTime.ROOT_LOCALE);
            String lwjglPropertyDir = (String) Configuration.LIBRARY_PATH.get(LocalTime.ROOT_LOCALE);
            if (systemPropertyDir.equals(lwjglPropertyDir)) {
                libraryInfoCategory.setDetail("Contents of shared library directory", () -> {
                    return listLibrariesDirectory(systemPropertyDir);
                });
            } else {
                libraryInfoCategory.setDetail("Contents of java.library.path ", () -> {
                    return listLibrariesDirectory(systemPropertyDir);
                });
                libraryInfoCategory.setDetail("Contents of org.lwjgl.librarypath", () -> {
                    return listLibrariesDirectory(lwjglPropertyDir);
                });
            }
            libraryInfoCategory.setDetail("LWJGL platform", () -> {
                return Platform.get().toString();
            });
            libraryInfoCategory.setDetail("LWJGL architecture", () -> {
                return Platform.getArchitecture().toString();
            });
            CrashReportCategory lwjglDebugLog = crashReport.addCategory("LWJGL debug log");
            try {
                lwjglDebugLog.setDetail("Log", debugCapture.get());
            } catch (Throwable e) {
                lwjglDebugLog.setDetail("Log", e);
            }
            throw new ReportedException(crashReport);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String listLibrariesDirectory(final String libraryDirProperty) throws IOException {
        if (libraryDirProperty == null || libraryDirProperty.isEmpty()) {
            return "<not set>";
        }
        if (libraryDirProperty.contains(";")) {
            return "<multiple directories>";
        }
        Path libraryDirPath = Path.of(libraryDirProperty, new String[0]);
        if (!Files.isDirectory(libraryDirPath, new LinkOption[0])) {
            return "<not a directory>";
        }
        List<Pair<Path, String>> contents = new ArrayList<>();
        DirectoryStream<Path> libraryDir = Files.newDirectoryStream(libraryDirPath);
        try {
            for (Path dirEntry : libraryDir) {
                contents.add(Pair.of(dirEntry, identifyFileContents(dirEntry)));
            }
            if (libraryDir != null) {
                libraryDir.close();
            }
            if (contents.isEmpty()) {
                return "<empty>";
            }
            return "\n" + ((String) contents.stream().map(s -> {
                return "\t\t" + String.valueOf(((Path) s.getFirst()).getFileName()) + ": " + ((String) s.getSecond());
            }).collect(Collectors.joining(SigningCryptoUtils.MIME_LINE_SEPARATOR)));
        } catch (Throwable th) {
            if (libraryDir != null) {
                try {
                    libraryDir.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private static String identifyFileContents(final Path path) {
        try {
            if (Files.isRegularFile(path, new LinkOption[0])) {
                if (path.getFileName().toString().endsWith(".dll")) {
                    Optional<U> map = NativeModuleLister.tryGetModuleVersion(path.toString()).map((v0) -> {
                        return v0.toString();
                    });
                    if (map.isPresent()) {
                        return "module: " + ((String) map.get());
                    }
                }
                return (String) Objects.requireNonNullElse(Files.probeContentType(path), "unknown type");
            }
            return "not a file";
        } catch (Throwable e) {
            LOGGER.warn("Failed to get details of file {}", path, e);
            return "error: " + e.getMessage();
        }
    }

    private static void loadLWJGLSystem() {
        Library.initialize();
    }

    private static void loadSdl() {
        Objects.requireNonNull(SDL.getLibrary());
    }

    private static void loadOpenGL() {
        Objects.requireNonNull(GL.getFunctionProvider());
    }

    private static void loadOpenAL() {
        Objects.requireNonNull(ALC.getFunctionProvider());
    }

    private static void loadSTB() {
        String lastStbError = STBImage.stbi_failure_reason();
        if (lastStbError != null) {
            throw new IllegalStateException("No error expected, but got " + lastStbError);
        }
    }

    private static boolean tryLoadingVulkan() {
        if (Configuration.VULKAN_EXPLICIT_INIT.get() == null) {
            Configuration.VULKAN_EXPLICIT_INIT.set(true);
        }
        try {
            VK.create();
            return true;
        } catch (Throwable t) {
            LOGGER.warn("Failed to load Vulkan loader", t);
            return false;
        }
    }

    private static void loadShaderc() {
        Objects.requireNonNull(Shaderc.getLibrary());
    }

    private static void loadSpvc() {
        Objects.requireNonNull(Spvc.getLibrary());
    }

    private static void loadVma() {
        try {
            Vma.vmaDestroyAllocator(0L);
        } catch (NullPointerException e) {
        }
    }

    private static void loadFreeType() {
        Objects.requireNonNull(FreeType.getLibrary());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/platform/NativeLibrariesBootstrap$CapturingStream.class */
    public static class CapturingStream extends OutputStream {
        private ByteArrayOutputStream buffer;

        private CapturingStream() {
        }

        @Override // java.io.OutputStream
        public void write(final byte[] b, final int off, final int len) {
            if (this.buffer != null) {
                this.buffer.write(b, off, len);
            }
        }

        @Override // java.io.OutputStream
        public void write(final int b) {
            if (this.buffer != null) {
                this.buffer.write(b);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/platform/NativeLibrariesBootstrap$CapturingPrintStream.class */
    public static class CapturingPrintStream extends PrintStream {
        private final CapturingStream collector;

        /* JADX WARN: Illegal instructions before constructor call */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public CapturingPrintStream(final java.io.OutputStream r7) {
            /*
                r6 = this;
                com.mojang.blaze3d.platform.NativeLibrariesBootstrap$CapturingStream r0 = new com.mojang.blaze3d.platform.NativeLibrariesBootstrap$CapturingStream
                r1 = r0
                r1.<init>()
                r8 = r0
                r0 = r6
                org.apache.commons.io.output.TeeOutputStream r1 = new org.apache.commons.io.output.TeeOutputStream
                r2 = r1
                r3 = r7
                r4 = r8
                r2.<init>(r3, r4)
                r2 = 0
                java.nio.charset.Charset r3 = java.nio.charset.StandardCharsets.UTF_8
                r0.<init>(r1, r2, r3)
                r0 = r6
                r1 = r8
                r0.collector = r1
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.platform.NativeLibrariesBootstrap.CapturingPrintStream.<init>(java.io.OutputStream):void");
        }

        public synchronized void startCapturing() {
            this.collector.buffer = new ByteArrayOutputStream();
        }

        public synchronized String stopCapturing() {
            ByteArrayOutputStream buffer = this.collector.buffer;
            this.collector.buffer = null;
            if (buffer != null) {
                return buffer.toString(StandardCharsets.UTF_8);
            }
            return LocalTime.ROOT_LOCALE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/platform/NativeLibrariesBootstrap$LibraryLoadEntry.class */
    public static final class LibraryLoadEntry extends Record {
        private final String name;
        private final Runnable loader;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.platform.NativeLibrariesBootstrap.LibraryLoadEntry.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.platform.NativeLibrariesBootstrap.LibraryLoadEntry.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.platform.NativeLibrariesBootstrap.LibraryLoadEntry.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.platform.NativeLibrariesBootstrap.LibraryLoadEntry.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.blaze3d.platform.NativeLibrariesBootstrap.LibraryLoadEntry.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.platform.NativeLibrariesBootstrap.LibraryLoadEntry.equals(java.lang.Object):boolean");
        }

        private LibraryLoadEntry(String name, Runnable loader) {
            this.name = name;
            this.loader = loader;
        }

        public String name() {
            return this.name;
        }

        public Runnable loader() {
            return this.loader;
        }
    }
}
