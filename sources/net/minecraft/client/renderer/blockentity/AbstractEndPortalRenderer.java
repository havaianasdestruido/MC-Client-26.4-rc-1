package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.EndPortalRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/AbstractEndPortalRenderer.class */
public abstract class AbstractEndPortalRenderer<T extends TheEndPortalBlockEntity, S extends EndPortalRenderState> implements BlockEntityRenderer<T, S> {
    private static final Vector3fc FROM = new Vector3f(0.0f, 0.0f, 0.0f);
    private static final Vector3fc TO = new Vector3f(1.0f, 1.0f, 1.0f);
    private static final Map<Direction, List<Vector3fc>> FACES = Util.makeEnumMap(Direction.class, direction -> {
        FaceInfo faceInfo = FaceInfo.fromFacing(direction);
        return List.of(faceInfo.getVertexInfo(0).select(FROM, TO), faceInfo.getVertexInfo(1).select(FROM, TO), faceInfo.getVertexInfo(2).select(FROM, TO), faceInfo.getVertexInfo(3).select(FROM, TO));
    });
    public static final Identifier END_SKY_LOCATION = Identifier.withDefaultNamespace("textures/environment/end_sky.png");
    public static final Identifier END_PORTAL_LOCATION = Identifier.withDefaultNamespace("textures/entity/end_portal/end_portal.png");
    private static final List<Direction> ALL_FACES = List.of((Object[]) Direction.values());

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final BlockEntity blockEntity, final BlockEntityRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        extractRenderState((AbstractEndPortalRenderer<T, S>) ((TheEndPortalBlockEntity) blockEntity), (TheEndPortalBlockEntity) ((EndPortalRenderState) state), partialTicks, cameraPosition, breakProgress);
    }

    public void extractRenderState(final T blockEntity, final S state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        Direction[] values;
        super.extractRenderState((AbstractEndPortalRenderer<T, S>) blockEntity, (T) state, partialTicks, cameraPosition, breakProgress);
        state.facesToShow.clear();
        for (Direction direction : Direction.values()) {
            if (blockEntity.shouldRenderFace(direction)) {
                state.facesToShow.add(direction);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void submitCube(final Collection<Direction> facesToShow, final RenderType renderType, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector) {
        submitCube(facesToShow, renderType, poseStack, submitNodeCollector, vertex -> {
        });
    }

    private static void submitCube(final Collection<Direction> facesToShow, final RenderType renderType, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final Consumer<VertexConsumer> vertexDecorator) {
        if (facesToShow.isEmpty()) {
            return;
        }
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, pose, buffer -> {
            Iterator i$ = facesToShow.iterator();
            while (i$.hasNext()) {
                Direction direction = (Direction) i$.next();
                List<Vector3fc> faceVertices = FACES.get(direction);
                for (Vector3fc faceVertex : faceVertices) {
                    vertexDecorator.accept(buffer.addVertex(pose, faceVertex));
                }
            }
        });
    }

    public static void submitSpecial(final RenderType renderType, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int outlineColor) {
        submitCube(ALL_FACES, renderType, poseStack, submitNodeCollector);
        if (outlineColor != 0) {
            submitCube(ALL_FACES, (RenderType) renderType.outline().orElseThrow(), poseStack, submitNodeCollector, vertex -> {
                vertex.setUv(0.0f, 0.0f).setColor(outlineColor);
            });
        }
    }

    public static void getExtents(final Consumer<Vector3fc> output) {
        FACES.values().forEach(vertices -> {
            vertices.forEach(output);
        });
    }
}
