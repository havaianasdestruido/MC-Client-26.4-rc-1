package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Transparency;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/SpriteContents.class */
public class SpriteContents implements AutoCloseable, Stitcher.Entry {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int UBO_SIZE = new Std140SizeCalculator().putMat4f().putMat4f().putFloat().putFloat().putInt().get();
    private final Identifier name;
    private final int width;
    private final int height;
    private final NativeImage originalImage;
    private NativeImage[] byMipLevel;
    private final AnimatedTexture animatedTexture;
    private final List<MetadataSectionType.WithValue<?>> additionalMetadata;
    private final MipmapStrategy mipmapStrategy;
    private final float alphaCutoffBias;
    private final Transparency transparency;

    public SpriteContents(final Identifier name, final FrameSize frameSize, final NativeImage image) {
        this(name, frameSize, image, Optional.empty(), List.of(), Optional.empty());
    }

    public SpriteContents(final Identifier name, final FrameSize frameSize, final NativeImage image, final Optional<AnimationMetadataSection> animationInfo, final List<MetadataSectionType.WithValue<?>> additionalMetadata, final Optional<TextureMetadataSection> textureInfo) {
        this.name = name;
        this.width = frameSize.width();
        this.height = frameSize.height();
        this.additionalMetadata = additionalMetadata;
        this.animatedTexture = (AnimatedTexture) animationInfo.map(animation -> {
            return createAnimatedTexture(frameSize, image.getWidth(), image.getHeight(), animation);
        }).orElse(null);
        this.originalImage = image;
        this.byMipLevel = new NativeImage[]{this.originalImage};
        this.mipmapStrategy = (MipmapStrategy) textureInfo.map((v0) -> {
            return v0.mipmapStrategy();
        }).orElse(MipmapStrategy.AUTO);
        this.alphaCutoffBias = ((Float) textureInfo.map((v0) -> {
            return v0.alphaCutoffBias();
        }).orElse(Float.valueOf(0.0f))).floatValue();
        this.transparency = image.computeTransparency();
    }

    public void increaseMipLevel(final int mipLevel) {
        try {
            this.byMipLevel = MipmapGenerator.generateMipLevels(this.name, this.byMipLevel, mipLevel, this.mipmapStrategy, this.alphaCutoffBias, this.transparency);
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Generating mipmaps for frame");
            CrashReportCategory frameCategory = report.addCategory("Frame being iterated");
            frameCategory.setDetail("Sprite name", this.name);
            frameCategory.setDetail("Sprite size", () -> {
                return this.width + " x " + this.height;
            });
            frameCategory.setDetail("Sprite frames", () -> {
                return getFrameCount() + " frames";
            });
            frameCategory.setDetail("Mipmap levels", Integer.valueOf(mipLevel));
            frameCategory.setDetail("Original image size", () -> {
                return this.originalImage.getWidth() + "x" + this.originalImage.getHeight();
            });
            throw new ReportedException(report);
        }
    }

    private int getFrameCount() {
        if (this.animatedTexture != null) {
            return this.animatedTexture.frames.size();
        }
        return 1;
    }

    public boolean isAnimated() {
        return getFrameCount() > 1;
    }

    public Transparency transparency() {
        return this.transparency;
    }

    private AnimatedTexture createAnimatedTexture(final FrameSize frameSize, final int fullWidth, final int fullHeight, final AnimationMetadataSection metadata) {
        List<FrameInfo> frames;
        int frameRowSize = fullWidth / frameSize.width();
        int frameColumnSize = fullHeight / frameSize.height();
        int totalFrameCount = frameRowSize * frameColumnSize;
        int defaultFrameTime = metadata.defaultFrameTime();
        if (metadata.frames().isEmpty()) {
            frames = new ArrayList<>(totalFrameCount);
            for (int i = 0; i < totalFrameCount; i++) {
                frames.add(new FrameInfo(i, defaultFrameTime));
            }
        } else {
            List<AnimationFrame> metadataFrames = metadata.frames().get();
            frames = new ArrayList<>(metadataFrames.size());
            for (AnimationFrame frame : metadataFrames) {
                frames.add(new FrameInfo(frame.index(), frame.timeOr(defaultFrameTime)));
            }
            int index = 0;
            IntOpenHashSet intOpenHashSet = new IntOpenHashSet();
            Iterator<FrameInfo> iterator = frames.iterator();
            while (iterator.hasNext()) {
                FrameInfo frame2 = iterator.next();
                boolean isValid = true;
                if (frame2.time <= 0) {
                    LOGGER.warn("Invalid frame duration on sprite {} frame {}: {}", new Object[]{this.name, Integer.valueOf(index), Integer.valueOf(frame2.time)});
                    isValid = false;
                }
                if (frame2.index < 0 || frame2.index >= totalFrameCount) {
                    LOGGER.warn("Invalid frame index on sprite {} frame {}: {}", new Object[]{this.name, Integer.valueOf(index), Integer.valueOf(frame2.index)});
                    isValid = false;
                }
                if (isValid) {
                    intOpenHashSet.add(frame2.index);
                } else {
                    iterator.remove();
                }
                index++;
            }
            int[] unusedFrameIndices = IntStream.range(0, totalFrameCount).filter(i2 -> {
                return !intOpenHashSet.contains(i2);
            }).toArray();
            if (unusedFrameIndices.length > 0) {
                LOGGER.warn("Unused frames in sprite {}: {}", this.name, Arrays.toString(unusedFrameIndices));
            }
        }
        if (frames.size() <= 1) {
            return null;
        }
        return new AnimatedTexture(this, List.copyOf(frames), frameRowSize, metadata.interpolatedFrames());
    }

    @Override // net.minecraft.client.renderer.texture.Stitcher.Entry
    public int width() {
        return this.width;
    }

    @Override // net.minecraft.client.renderer.texture.Stitcher.Entry
    public int height() {
        return this.height;
    }

    @Override // net.minecraft.client.renderer.texture.Stitcher.Entry
    public Identifier name() {
        return this.name;
    }

    public IntList getUniqueFrames() {
        return this.animatedTexture != null ? this.animatedTexture.getUniqueFrames() : IntList.of(1);
    }

    public AnimationState createAnimationState(final GpuBufferSlice uboSlice, final int spriteUboSize) {
        if (this.animatedTexture != null) {
            return this.animatedTexture.createAnimationState(uboSlice, spriteUboSize);
        }
        return null;
    }

    public <T> Optional<T> getAdditionalMetadata(final MetadataSectionType<T> type) {
        for (MetadataSectionType.WithValue<?> metadata : this.additionalMetadata) {
            Optional<T> result = (Optional<T>) metadata.unwrapToType(type);
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        NativeImage[] nativeImageArr;
        for (NativeImage image : this.byMipLevel) {
            image.close();
        }
    }

    public String toString() {
        return "SpriteContents{name=" + String.valueOf(this.name) + ", frameCount=" + getFrameCount() + ", height=" + this.height + ", width=" + this.width + "}";
    }

    public boolean isTransparent(final int frame, final int x, final int y) {
        int actualX = x;
        int actualY = y;
        if (this.animatedTexture != null) {
            actualX += this.animatedTexture.getFrameX(frame) * this.width;
            actualY += this.animatedTexture.getFrameY(frame) * this.height;
        }
        return ARGB.alpha(this.originalImage.getPixel(actualX, actualY)) == 0;
    }

    public Transparency computeTransparency(final float u0, final float v0, final float u1, final float v1) {
        if (this.transparency.isOpaque()) {
            return this.transparency;
        }
        if (u0 == 0.0f && v0 == 0.0f && u1 == 1.0f && v1 == 1.0f) {
            return this.transparency;
        }
        int x0 = Mth.floor(u0 * this.width);
        int y0 = Mth.floor(v0 * this.height);
        int x1 = Mth.ceil(u1 * this.width);
        int y1 = Mth.ceil(v1 * this.height);
        if (this.animatedTexture != null) {
            IntList uniqueFrames = this.animatedTexture.uniqueFrames;
            Transparency transparency = Transparency.NONE;
            for (int i = 0; i < uniqueFrames.size(); i++) {
                int frame = uniqueFrames.getInt(i);
                int frameX = this.animatedTexture.getFrameX(frame) * this.width;
                int frameY = this.animatedTexture.getFrameY(frame) * this.height;
                transparency = transparency.or(this.originalImage.computeTransparency(frameX + x0, frameY + y0, frameX + x1, frameY + y1));
            }
            return transparency;
        }
        return this.originalImage.computeTransparency(x0, y0, x1, y1);
    }

    public void uploadFirstFrame(final GpuTexture destination, final int level) {
        this.byMipLevel[level].writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), destination, level, 0, 0, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/texture/SpriteContents$FrameInfo.class */
    public static final class FrameInfo extends Record {
        private final int index;
        private final int time;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.texture.SpriteContents.FrameInfo.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.texture.SpriteContents.FrameInfo.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.texture.SpriteContents.FrameInfo.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.texture.SpriteContents.FrameInfo.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.texture.SpriteContents.FrameInfo.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.texture.SpriteContents.FrameInfo.equals(java.lang.Object):boolean");
        }

        private FrameInfo(int index, int time) {
            this.index = index;
            this.time = time;
        }

        public int index() {
            return this.index;
        }

        public int time() {
            return this.time;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/texture/SpriteContents$AnimatedTexture.class */
    public class AnimatedTexture {
        private final List<FrameInfo> frames;
        private final IntList uniqueFrames;
        private final int frameRowSize;
        private final boolean interpolateFrames;
        final /* synthetic */ SpriteContents this$0;

        private AnimatedTexture(final SpriteContents this$0, final List<FrameInfo> frames, final int frameRowSize, final boolean interpolateFrames) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.frames = frames;
            this.frameRowSize = frameRowSize;
            this.interpolateFrames = interpolateFrames;
            this.uniqueFrames = IntArrayList.toList(frames.stream().mapToInt((v0) -> {
                return v0.index();
            }).distinct());
        }

        private int getFrameX(final int index) {
            return index % this.frameRowSize;
        }

        private int getFrameY(final int index) {
            return index / this.frameRowSize;
        }

        public AnimationState createAnimationState(final GpuBufferSlice uboSlice, final int spriteUboSize) {
            GpuDevice device = RenderSystem.getDevice();
            Int2ObjectOpenHashMap int2ObjectOpenHashMap = new Int2ObjectOpenHashMap();
            GpuBufferSlice[] spriteUbosByMip = new GpuBufferSlice[this.this$0.byMipLevel.length];
            CommandEncoder encoder = device.createCommandEncoder();
            List<GpuBufferSlice> stagingBuffers = encoder.transientMemory().multiUploadStaging(Arrays.stream(this.this$0.byMipLevel).map((v0) -> {
                return v0.getPixelBytes();
            }).toList(), 1L, 16);
            for (int i = 0; i < this.uniqueFrames.size(); i++) {
                int frame = this.uniqueFrames.getInt(i);
                GpuTexture texture = device.createTexture(() -> {
                    return String.valueOf(this.this$0.name) + " animation frame " + frame;
                }, 5, GpuFormat.RGBA8_UNORM, this.this$0.width, this.this$0.height, 1, this.this$0.byMipLevel.length);
                int offsetX = getFrameX(frame) * this.this$0.width;
                int offsetY = getFrameY(frame) * this.this$0.height;
                for (int level = 0; level < this.this$0.byMipLevel.length; level++) {
                    encoder.copyBufferToTexture(stagingBuffers.get(level), offsetX >> level, offsetY >> level, this.this$0.byMipLevel[level].getWidth(), this.this$0.byMipLevel[level].getHeight(), texture, 0, 0, this.this$0.width >> level, this.this$0.height >> level, level, 0);
                }
                int2ObjectOpenHashMap.put(frame, RenderSystem.getDevice().createTextureView(texture));
            }
            for (int level2 = 0; level2 < this.this$0.byMipLevel.length; level2++) {
                spriteUbosByMip[level2] = uboSlice.slice(level2 * spriteUboSize, spriteUboSize);
            }
            return new AnimationState(this.this$0, this, int2ObjectOpenHashMap, spriteUbosByMip);
        }

        public IntList getUniqueFrames() {
            return this.uniqueFrames;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/texture/SpriteContents$AnimationState.class */
    public class AnimationState implements AutoCloseable {
        private int frame;
        private int subFrame;
        private final AnimatedTexture animationInfo;
        private final Int2ObjectMap<GpuTextureView> frameTexturesByIndex;
        private final GpuBufferSlice[] spriteUbosByMip;
        private boolean isDirty;

        private AnimationState(final SpriteContents this$0, final AnimatedTexture animationInfo, final Int2ObjectMap<GpuTextureView> frameTexturesByIndex, final GpuBufferSlice[] spriteUbosByMip) {
            Objects.requireNonNull(this$0);
            this.isDirty = true;
            this.animationInfo = animationInfo;
            this.frameTexturesByIndex = frameTexturesByIndex;
            this.spriteUbosByMip = spriteUbosByMip;
        }

        public void tick() {
            this.subFrame++;
            this.isDirty = false;
            FrameInfo currentFrame = this.animationInfo.frames.get(this.frame);
            if (this.subFrame >= currentFrame.time) {
                int oldFrame = currentFrame.index;
                this.frame = (this.frame + 1) % this.animationInfo.frames.size();
                this.subFrame = 0;
                int newFrame = this.animationInfo.frames.get(this.frame).index;
                if (oldFrame != newFrame) {
                    this.isDirty = true;
                }
            }
        }

        public GpuBufferSlice getDrawUbo(final int level) {
            return this.spriteUbosByMip[level];
        }

        public boolean needsToDraw() {
            return this.animationInfo.interpolateFrames || this.isDirty;
        }

        public void drawToAtlas(final RenderPass renderPass, final GpuBufferSlice ubo) {
            GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, true);
            List<FrameInfo> frames = this.animationInfo.frames;
            int oldFrame = frames.get(this.frame).index;
            float frameProgress = this.subFrame / this.animationInfo.frames.get(this.frame).time;
            int frameProgressAsInt = (int) (frameProgress * 1000.0f);
            if (this.animationInfo.interpolateFrames) {
                int newFrame = frames.get((this.frame + 1) % frames.size()).index;
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.ANIMATE_SPRITE_INTERPOLATE, renderPass.activeSubpass()));
                renderPass.setUniform("CurrentSprite", (GpuTextureView) this.frameTexturesByIndex.get(oldFrame), sampler);
                renderPass.setUniform("NextSprite", (GpuTextureView) this.frameTexturesByIndex.get(newFrame), sampler);
            } else if (this.isDirty) {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.ANIMATE_SPRITE_BLIT, renderPass.activeSubpass()));
                renderPass.setUniform("Sprite", (GpuTextureView) this.frameTexturesByIndex.get(oldFrame), sampler);
            }
            renderPass.setUniform("SpriteAnimationInfo", ubo);
            renderPass.draw(6, 1, frameProgressAsInt << 3, 0);
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            ObjectIterator it = this.frameTexturesByIndex.values().iterator();
            while (it.hasNext()) {
                GpuTextureView view = (GpuTextureView) it.next();
                view.texture().close();
                view.close();
            }
        }
    }
}
