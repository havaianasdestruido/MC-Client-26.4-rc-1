package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.renderpearl.api.commands.RenderPass;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;

/* loaded from: client (1).jar:net/minecraft/client/renderer/feature/RenderTypeFeatureRenderer.class */
public abstract class RenderTypeFeatureRenderer<Submit extends SubmitNode> implements FeatureRenderer<Submit> {
    private Group currentGroup;
    private final List<Group> groups = new ArrayList();

    protected abstract void buildGroup(FeatureFrameContext context, List<Submit> submits);

    /* JADX INFO: Access modifiers changed from: protected */
    public final VertexConsumer getVertexBuilder(final RenderType renderType) {
        return currentGroup().getVertexBuilder(renderType);
    }

    private Group currentGroup() {
        return (Group) Objects.requireNonNull(this.currentGroup, "Not preparing group");
    }

    @Override // net.minecraft.client.renderer.feature.FeatureRenderer
    public final void prepareGroup(final FeatureFrameContext context, final List<Submit> submits, final boolean strictlyOrdered) {
        this.currentGroup = new Group(context.stagedVertexBuffer(), !strictlyOrdered);
        buildGroup(context, submits);
        this.groups.add(this.currentGroup);
        for (Group group : this.groups) {
            for (StagedVertexBuffer.Draw draw : group.draws) {
                context.stagedVertexBuffer().requestIndexCount(draw);
            }
        }
        this.currentGroup = null;
    }

    @Override // net.minecraft.client.renderer.feature.FeatureRenderer
    public void executeGroup(final FeatureFrameContext context, final OitStage stage, final RenderPass renderPass, final int groupIndex, final List<Submit> submits, final boolean strictlyOrdered) {
        Group group = this.groups.get(groupIndex);
        for (int i = 0; i < group.draws.size(); i++) {
            PreparedRenderType renderType = group.drawRenderTypes.get(i);
            StagedVertexBuffer.ExecuteInfo info = context.stagedVertexBuffer().getExecuteInfo(group.draws.get(i));
            if (info != null) {
                if (stage != null) {
                    renderType.drawFromBufferOit(info, stage, renderPass);
                } else {
                    renderType.drawFromBuffer(info, renderPass);
                }
            }
        }
    }

    @Override // net.minecraft.client.renderer.feature.FeatureRenderer
    public void finishExecute(final FeatureFrameContext context) {
        this.groups.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/feature/RenderTypeFeatureRenderer$Group.class */
    public static class Group {
        private final StagedVertexBuffer stagedBuffer;
        private final boolean canReorder;
        private final List<StagedVertexBuffer.Draw> draws = new ArrayList();
        private final List<PreparedRenderType> drawRenderTypes = new ArrayList();
        private RenderType lastRenderType;
        private StagedVertexBuffer.Draw lastDraw;

        private Group(final StagedVertexBuffer stagedBuffer, final boolean canReorder) {
            this.stagedBuffer = stagedBuffer;
            this.canReorder = canReorder;
        }

        public VertexConsumer getVertexBuilder(final RenderType renderType) {
            if (this.lastDraw == null || this.lastRenderType != renderType || !renderType.canConsolidateConsecutiveGeometry()) {
                this.lastDraw = getOrAddDraw(renderType);
                this.lastRenderType = renderType;
            }
            return this.stagedBuffer.getVertexBuilder(this.lastDraw);
        }

        private StagedVertexBuffer.Draw getOrAddDraw(final RenderType renderType) {
            PreparedRenderType preparedRenderType = renderType.prepare();
            int existingIndex = (this.canReorder && renderType.canConsolidateConsecutiveGeometry()) ? this.drawRenderTypes.indexOf(preparedRenderType) : -1;
            if (existingIndex != -1) {
                return this.draws.get(existingIndex);
            }
            boolean useImprovedTransparency = Minecraft.getInstance().gameRenderer.useImprovedTransparency();
            VertexSorting quadSorting = (!renderType.sortOnUpload() || useImprovedTransparency) ? null : RenderSystem.getProjectionType().vertexSorting();
            StagedVertexBuffer.Draw draw = this.stagedBuffer.appendDraw(renderType.format(), renderType.primitiveTopology(), quadSorting);
            this.draws.add(draw);
            this.drawRenderTypes.add(preparedRenderType);
            return draw;
        }
    }
}
