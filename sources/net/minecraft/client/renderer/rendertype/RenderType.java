package net.minecraft.client.renderer.rendertype;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import org.joml.Matrix4f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/rendertype/RenderType.class */
public class RenderType {
    private static final int MEGABYTE = 1048576;
    public static final int BIG_BUFFER_SIZE = 4194304;
    public static final int SMALL_BUFFER_SIZE = 786432;
    public static final int TRANSIENT_BUFFER_SIZE = 1536;
    private final RenderSetup state;
    private final RenderPipeline nonOitPipeline;
    private final boolean hasBlending;
    private final Optional<RenderType> outline;
    protected final String name;

    private RenderType(final String name, final RenderSetup state) {
        Optional<RenderType> empty;
        this.name = name;
        this.state = state;
        this.nonOitPipeline = state.pipelineProvider.apply(null);
        if (state.outlineProperty == RenderSetup.OutlineProperty.AFFECTS_OUTLINE) {
            empty = Optional.ofNullable(state.textures.get(Objects.requireNonNullElse(state.outlineTextureName, "Sampler0"))).map(texture -> {
                return RenderTypes.OUTLINE.apply(texture.location(), Boolean.valueOf(this.nonOitPipeline.isCull()));
            });
        } else {
            empty = Optional.empty();
        }
        this.outline = empty;
        this.hasBlending = calculateHasBlending();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static RenderType create(final String name, final RenderSetup state) {
        return new RenderType(name, state);
    }

    public String toString() {
        return "RenderType[" + this.name + ":" + String.valueOf(this.state) + "]";
    }

    public boolean hasBlending() {
        return this.hasBlending;
    }

    private boolean calculateHasBlending() {
        List<ColorTargetState> colorTargetStates = this.nonOitPipeline.getColorTargetStates();
        for (ColorTargetState colorTargetState : colorTargetStates) {
            if (colorTargetState != null && colorTargetState.blendFunction().isPresent()) {
                return true;
            }
        }
        return false;
    }

    public PreparedRenderType prepare() {
        Minecraft minecraft = Minecraft.getInstance();
        List<PreparedRenderType.Texture> textures = this.state.prepareTextures(minecraft.getTextureManager(), RenderSystem.getSamplerCache(), minecraft.gameRenderer.overlayTexture().getTextureView(), minecraft.gameRenderer.lightmap());
        return new PreparedRenderType(this.name, this.state.pipelineProvider, writeDynamicTransforms(RenderSystem.getModelViewMatrixCopy()), textures);
    }

    private GpuBufferSlice writeDynamicTransforms(final Matrix4f modelViewMatrix) {
        Consumer<Matrix4f> modelViewModifier = this.state.layeringTransform.getModifier();
        if (modelViewModifier != null) {
            modelViewModifier.accept(modelViewMatrix);
        }
        return RenderSystem.getDynamicUniforms().writeTransform(modelViewMatrix, this.state.textureTransform.createMatrix());
    }

    public VertexFormat format() {
        return this.nonOitPipeline.getVertexFormatBinding(0);
    }

    public PrimitiveTopology primitiveTopology() {
        return this.nonOitPipeline.getPrimitiveTopology();
    }

    public Optional<RenderType> outline() {
        return this.outline;
    }

    public boolean isOutline() {
        return this.state.outlineProperty == RenderSetup.OutlineProperty.IS_OUTLINE;
    }

    public boolean affectsCrumbling() {
        return this.state.affectsCrumbling;
    }

    public boolean canConsolidateConsecutiveGeometry() {
        return !primitiveTopology().connectedPrimitives;
    }

    public boolean sortOnUpload() {
        return this.state.sortOnUpload;
    }

    public boolean forceSolidModelPhase() {
        return this.state.forceSolidModelPhase;
    }
}
