package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/feature/GizmoFeatureRenderer.class */
public class GizmoFeatureRenderer extends RenderTypeFeatureRenderer<Submit> {
    public static final FeatureRendererType<Submit> TYPE = FeatureRendererType.create("Gizmo");
    private final PoseStack poseStack = new PoseStack();

    @Override // net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer
    protected void buildGroup(final FeatureFrameContext context, final List<Submit> submits) {
        Matrix4f modelViewMatrix = RenderSystem.getModelViewMatrixCopy();
        for (Submit submit : submits) {
            CameraRenderState camera = submit.camera;
            buildQuads(submit.group.quads(), camera);
            buildTriangleFans(submit.group.triangleFans(), camera);
            buildLines(submit.group.lines(), camera, modelViewMatrix, submit.group.opaque());
            buildTexts(submit.group.texts(), camera, context.font());
            buildPoints(submit.group.points(), camera);
        }
    }

    private void buildTexts(final List<DrawableGizmoPrimitives.Text> texts, final CameraRenderState camera, final Font font) {
        float f;
        float scale;
        if (texts.isEmpty() || !camera.initialized) {
            return;
        }
        double camX = camera.pos.x();
        double camY = camera.pos.y();
        double camZ = camera.pos.z();
        for (DrawableGizmoPrimitives.Text text : texts) {
            TextGizmo.Style style = text.style();
            this.poseStack.pushPose();
            this.poseStack.translate((float) (text.pos().x() - camX), (float) (text.pos().y() - camY), (float) (text.pos().z() - camZ));
            this.poseStack.rotate(camera.orientation);
            this.poseStack.scale(style.scale() / 16.0f, (-style.scale()) / 16.0f, style.scale() / 16.0f);
            if (style.adjustLeft().isEmpty()) {
                f = -font.width(text.text());
                scale = 2.0f;
            } else {
                f = (float) (-style.adjustLeft().getAsDouble());
                scale = style.scale();
            }
            float fontX = f / scale;
            final Matrix4f pose = this.poseStack.last().pose();
            Font.PreparedText preparedText = font.prepareText(text.text(), fontX, 0.0f, style.color(), false, 0);
            preparedText.visit(new Font.GlyphVisitor(this) { // from class: net.minecraft.client.renderer.feature.GizmoFeatureRenderer.1
                final /* synthetic */ GizmoFeatureRenderer this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.client.gui.Font.GlyphVisitor
                public void acceptRenderable(final TextRenderable renderable) {
                    VertexConsumer buffer = this.this$0.getVertexBuilder(renderable.renderType(Font.DisplayMode.NORMAL));
                    renderable.render(pose, buffer, LightCoordsUtil.FULL_BRIGHT, false);
                }
            });
            this.poseStack.popPose();
        }
    }

    private void buildLines(final List<DrawableGizmoPrimitives.Line> lines, final CameraRenderState camera, final Matrix4fc modelViewMatrix, final boolean opaque) {
        if (lines.isEmpty()) {
            return;
        }
        VertexConsumer builder = getVertexBuilder(opaque ? RenderTypes.lines() : RenderTypes.linesTranslucentNoDepthWrite());
        PoseStack.Pose pose = this.poseStack.last();
        Vector4f start = new Vector4f();
        Vector4f end = new Vector4f();
        Vector4f startViewSpace = new Vector4f();
        Vector4f endViewSpace = new Vector4f();
        Vector4f intersectionInWorld = new Vector4f();
        double camX = camera.pos.x();
        double camY = camera.pos.y();
        double camZ = camera.pos.z();
        for (DrawableGizmoPrimitives.Line line : lines) {
            start.set(line.start().x() - camX, line.start().y() - camY, line.start().z() - camZ, 1.0d);
            end.set(line.end().x() - camX, line.end().y() - camY, line.end().z() - camZ, 1.0d);
            start.mul(modelViewMatrix, startViewSpace);
            end.mul(modelViewMatrix, endViewSpace);
            boolean startIsBehindCamera = startViewSpace.z > -0.05f;
            boolean endIsBehindCamera = endViewSpace.z > -0.05f;
            if (!startIsBehindCamera || !endIsBehindCamera) {
                if (startIsBehindCamera || endIsBehindCamera) {
                    float denom = endViewSpace.z - startViewSpace.z;
                    if (Math.abs(denom) >= 1.0E-9f) {
                        float intersection = Math.clamp(((-0.05f) - startViewSpace.z) / denom, 0.0f, 1.0f);
                        start.lerp(end, intersection, intersectionInWorld);
                        if (startIsBehindCamera) {
                            start.set(intersectionInWorld);
                        } else {
                            end.set(intersectionInWorld);
                        }
                    }
                }
                builder.addVertex(pose, start.x, start.y, start.z).setNormal(pose, end.x - start.x, end.y - start.y, end.z - start.z).setColor(line.color()).setLineWidth(line.width());
                builder.addVertex(pose, end.x, end.y, end.z).setNormal(pose, end.x - start.x, end.y - start.y, end.z - start.z).setColor(line.color()).setLineWidth(line.width());
            }
        }
    }

    private void buildTriangleFans(final List<DrawableGizmoPrimitives.TriangleFan> triangleFans, final CameraRenderState camera) {
        Vec3[] points;
        if (triangleFans.isEmpty()) {
            return;
        }
        PoseStack.Pose pose = this.poseStack.last();
        double camX = camera.pos.x();
        double camY = camera.pos.y();
        double camZ = camera.pos.z();
        for (DrawableGizmoPrimitives.TriangleFan triangleFan : triangleFans) {
            VertexConsumer builder = getVertexBuilder(RenderTypes.debugTriangleFan());
            for (Vec3 point : triangleFan.points()) {
                builder.addVertex(pose, (float) (point.x() - camX), (float) (point.y() - camY), (float) (point.z() - camZ)).setColor(triangleFan.color());
            }
        }
    }

    private void buildQuads(final List<DrawableGizmoPrimitives.Quad> quads, final CameraRenderState camera) {
        if (quads.isEmpty()) {
            return;
        }
        VertexConsumer builder = getVertexBuilder(RenderTypes.debugFilledBox());
        PoseStack.Pose pose = this.poseStack.last();
        double camX = camera.pos.x();
        double camY = camera.pos.y();
        double camZ = camera.pos.z();
        for (DrawableGizmoPrimitives.Quad quad : quads) {
            builder.addVertex(pose, (float) (quad.a().x() - camX), (float) (quad.a().y() - camY), (float) (quad.a().z() - camZ)).setColor(quad.color());
            builder.addVertex(pose, (float) (quad.b().x() - camX), (float) (quad.b().y() - camY), (float) (quad.b().z() - camZ)).setColor(quad.color());
            builder.addVertex(pose, (float) (quad.c().x() - camX), (float) (quad.c().y() - camY), (float) (quad.c().z() - camZ)).setColor(quad.color());
            builder.addVertex(pose, (float) (quad.d().x() - camX), (float) (quad.d().y() - camY), (float) (quad.d().z() - camZ)).setColor(quad.color());
        }
    }

    private void buildPoints(final List<DrawableGizmoPrimitives.Point> points, final CameraRenderState camera) {
        if (points.isEmpty()) {
            return;
        }
        VertexConsumer builder = getVertexBuilder(RenderTypes.debugPoint());
        PoseStack.Pose pose = this.poseStack.last();
        double camX = camera.pos.x();
        double camY = camera.pos.y();
        double camZ = camera.pos.z();
        for (DrawableGizmoPrimitives.Point point : points) {
            Vec3 pos = point.pos();
            builder.addVertex(pose, (float) (pos.x() - camX), (float) (pos.y() - camY), (float) (pos.z() - camZ)).setColor(point.color()).setLineWidth(point.size());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/feature/GizmoFeatureRenderer$Submit.class */
    public static final class Submit extends Record implements SubmitNode {
        private final DrawableGizmoPrimitives.Group group;
        private final CameraRenderState camera;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.feature.GizmoFeatureRenderer.Submit.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.feature.GizmoFeatureRenderer.Submit.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.feature.GizmoFeatureRenderer.Submit.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.feature.GizmoFeatureRenderer.Submit.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.feature.GizmoFeatureRenderer.Submit.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.feature.GizmoFeatureRenderer.Submit.equals(java.lang.Object):boolean");
        }

        public Submit(DrawableGizmoPrimitives.Group group, CameraRenderState camera) {
            this.group = group;
            this.camera = camera;
        }

        public DrawableGizmoPrimitives.Group group() {
            return this.group;
        }

        public CameraRenderState camera() {
            return this.camera;
        }

        @Override // net.minecraft.client.renderer.feature.submit.SubmitNode
        public FeatureRendererType<Submit> featureType() {
            return GizmoFeatureRenderer.TYPE;
        }
    }
}
