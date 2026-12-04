package net.minecraft.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.ActiveArea;
import net.minecraft.client.gui.font.EmptyArea;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;

/* loaded from: client (1).jar:net/minecraft/client/gui/ActiveTextCollector.class */
public interface ActiveTextCollector {
    public static final double PERIOD_PER_SCROLLED_PIXEL = 0.5d;
    public static final double MIN_SCROLL_PERIOD = 3.0d;

    Parameters defaultParameters();

    void defaultParameters(Parameters newParameters);

    void accept(TextAlignment alignment, int anchorX, int y, Parameters parameters, FormattedCharSequence text);

    void acceptScrolling(Component message, int centerX, int left, int right, int top, int bottom, Parameters parameters);

    default void accept(final int x, final int y, final FormattedCharSequence text) {
        accept(TextAlignment.LEFT, x, y, defaultParameters(), text);
    }

    default void accept(final int x, final int y, final Component text) {
        accept(TextAlignment.LEFT, x, y, defaultParameters(), text.getVisualOrderText());
    }

    default void accept(final TextAlignment alignment, final int anchorX, final int y, final Parameters parameters, final Component text) {
        accept(alignment, anchorX, y, parameters, text.getVisualOrderText());
    }

    default void accept(final TextAlignment alignment, final int anchorX, final int y, final Component text) {
        accept(alignment, anchorX, y, text.getVisualOrderText());
    }

    default void accept(final TextAlignment alignment, final int anchorX, final int y, final FormattedCharSequence text) {
        accept(alignment, anchorX, y, defaultParameters(), text);
    }

    default void acceptScrolling(final Component message, final int centerX, final int left, final int right, final int top, final int bottom) {
        acceptScrolling(message, centerX, left, right, top, bottom, defaultParameters());
    }

    default void acceptScrollingWithDefaultCenter(final Component message, final int left, final int right, final int top, final int bottom) {
        acceptScrolling(message, (left + right) / 2, left, right, top, bottom);
    }

    default void defaultScrollingHelper(final Component message, final int centerX, final int left, final int right, final int top, final int bottom, final int lineWidth, final int lineHeight, final Parameters parameters) {
        int textTop = (((top + bottom) - lineHeight) / 2) + 1;
        int availableMessageWidth = right - left;
        if (lineWidth > availableMessageWidth) {
            int maxPosition = lineWidth - availableMessageWidth;
            double time = Util.getMillis() / 1000.0d;
            double period = Math.max(maxPosition * 0.5d, 3.0d);
            double alpha = (Math.sin(1.5707963267948966d * Math.cos((6.283185307179586d * time) / period)) / 2.0d) + 0.5d;
            double pos = Mth.lerp(alpha, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, maxPosition);
            Parameters localParameters = parameters.withScissor(left, right, top, bottom);
            accept(TextAlignment.LEFT, left - ((int) pos), textTop, localParameters, message.getVisualOrderText());
            return;
        }
        int textX = Math.clamp(centerX, left + (lineWidth / 2), right - (lineWidth / 2));
        accept(TextAlignment.CENTER, textX, textTop, message);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/ActiveTextCollector$Parameters.class */
    public static final class Parameters extends Record {
        private final Matrix3x2fc pose;
        private final float opacity;
        private final ScreenRectangle scissor;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.ActiveTextCollector.Parameters.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.ActiveTextCollector.Parameters.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.ActiveTextCollector.Parameters.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.ActiveTextCollector.Parameters.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.ActiveTextCollector.Parameters.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.ActiveTextCollector.Parameters.equals(java.lang.Object):boolean");
        }

        public Parameters(Matrix3x2fc pose, float opacity, ScreenRectangle scissor) {
            this.pose = pose;
            this.opacity = opacity;
            this.scissor = scissor;
        }

        public Matrix3x2fc pose() {
            return this.pose;
        }

        public float opacity() {
            return this.opacity;
        }

        public ScreenRectangle scissor() {
            return this.scissor;
        }

        public Parameters(final Matrix3x2fc pose) {
            this(pose, 1.0f, null);
        }

        public Parameters withPose(final Matrix3x2fc pose) {
            return new Parameters(pose, this.opacity, this.scissor);
        }

        public Parameters withScale(final float scale) {
            return withPose(this.pose.scale(scale, scale, new Matrix3x2f()));
        }

        public Parameters withOpacity(final float opacity) {
            if (this.opacity == opacity) {
                return this;
            }
            return new Parameters(this.pose, opacity, this.scissor);
        }

        public Parameters withScissor(final ScreenRectangle scissor) {
            if (scissor.equals(this.scissor)) {
                return this;
            }
            return new Parameters(this.pose, this.opacity, scissor);
        }

        public Parameters withScissor(final int left, final int right, final int top, final int bottom) {
            ScreenRectangle newScissor = new ScreenRectangle(left, top, right - left, bottom - top).transformAxisAligned(this.pose);
            if (this.scissor != null) {
                newScissor = (ScreenRectangle) Objects.requireNonNullElse(this.scissor.intersection(newScissor), ScreenRectangle.empty());
            }
            return withScissor(newScissor);
        }
    }

    static void findElementUnderCursor(final GuiTextRenderState text, final float testX, final float testY, final Consumer<Style> output) {
        ScreenRectangle bounds = text.bounds();
        if (bounds == null || !bounds.containsPoint((int) testX, (int) testY)) {
            return;
        }
        Vector2f transformPosition = text.pose.invert(new Matrix3x2f()).transformPosition(new Vector2f(testX, testY));
        final float localMouseX = transformPosition.x();
        final float localMouseY = transformPosition.y();
        text.ensurePrepared().visit(new Font.GlyphVisitor() { // from class: net.minecraft.client.gui.ActiveTextCollector.1
            @Override // net.minecraft.client.gui.Font.GlyphVisitor
            public void acceptGlyph(final TextRenderable.Styled glyph) {
                acceptActiveArea(glyph);
            }

            @Override // net.minecraft.client.gui.Font.GlyphVisitor
            public void acceptEmptyArea(final EmptyArea empty) {
                acceptActiveArea(empty);
            }

            private void acceptActiveArea(final ActiveArea glyph) {
                if (ActiveTextCollector.isPointInRectangle(localMouseX, localMouseY, glyph.activeLeft(), glyph.activeTop(), glyph.activeRight(), glyph.activeBottom())) {
                    output.accept(glyph.style());
                }
            }
        });
    }

    static boolean isPointInRectangle(final float x, final float y, final float left, final float top, final float right, final float bottom) {
        return x >= left && x < right && y >= top && y < bottom;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/ActiveTextCollector$ClickableStyleFinder.class */
    public static class ClickableStyleFinder implements ActiveTextCollector {
        private static final Parameters INITIAL = new Parameters(new Matrix3x2f());
        private final Font font;
        private final int testX;
        private final int testY;
        private boolean includeInsertions;
        private Style result;
        private Parameters defaultParameters = INITIAL;
        private final Consumer<Style> styleScanner = style -> {
            if (style.getClickEvent() != null || (this.includeInsertions && style.getInsertion() != null)) {
                this.result = style;
            }
        };

        public ClickableStyleFinder(final Font font, final int testX, final int testY) {
            this.font = font;
            this.testX = testX;
            this.testY = testY;
        }

        @Override // net.minecraft.client.gui.ActiveTextCollector
        public Parameters defaultParameters() {
            return this.defaultParameters;
        }

        @Override // net.minecraft.client.gui.ActiveTextCollector
        public void defaultParameters(final Parameters newParameters) {
            this.defaultParameters = newParameters;
        }

        @Override // net.minecraft.client.gui.ActiveTextCollector
        public void accept(final TextAlignment alignment, final int anchorX, final int y, final Parameters parameters, final FormattedCharSequence text) {
            int leftX = alignment.calculateLeft(anchorX, this.font, text);
            GuiTextRenderState renderState = new GuiTextRenderState(this.font, text, parameters.pose(), leftX, y, ARGB.white(parameters.opacity()), 0, true, true, parameters.scissor());
            ActiveTextCollector.findElementUnderCursor(renderState, this.testX, this.testY, this.styleScanner);
        }

        @Override // net.minecraft.client.gui.ActiveTextCollector
        public void acceptScrolling(final Component message, final int centerX, final int left, final int right, final int top, final int bottom, final Parameters parameters) {
            int lineWidth = this.font.width(message);
            Objects.requireNonNull(this.font);
            defaultScrollingHelper(message, centerX, left, right, top, bottom, lineWidth, 9, parameters);
        }

        public ClickableStyleFinder includeInsertions(final boolean flag) {
            this.includeInsertions = flag;
            return this;
        }

        public Style result() {
            return this.result;
        }
    }
}
