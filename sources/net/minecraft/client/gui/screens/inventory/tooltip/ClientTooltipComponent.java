package net.minecraft.client.gui.screens.inventory.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent.class */
public interface ClientTooltipComponent {
    /*  JADX ERROR: Dependency scan failed at insn: 0x000B: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x000B: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.create(net.minecraft.world.inventory.tooltip.TooltipComponent):net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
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
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    static net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent create(net.minecraft.world.inventory.tooltip.TooltipComponent r4) {
        /*
            r0 = r4
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r5 = r0
            r0 = 0
            r6 = r0
            r0 = r5
            r1 = r6
            // decode failed: Can't encode constant CLASS as encoded value
            r6 = r1
            r1 = -1
            r2 = r6
            r3 = 0
            r2 = r2[r3]
            r3 = r5
            net.minecraft.world.inventory.tooltip.BundleTooltip r3 = (net.minecraft.world.inventory.tooltip.BundleTooltip) r3
            r7 = r3
            net.minecraft.client.gui.screens.inventory.tooltip.ClientBundleTooltip r3 = new net.minecraft.client.gui.screens.inventory.tooltip.ClientBundleTooltip
            r4 = r3
            r5 = r7
            net.minecraft.world.item.component.BundleContents r5 = r5.contents()
            r4.<init>(r5)
            goto L57
            r4 = r5
            net.minecraft.client.gui.screens.inventory.tooltip.ClientActivePlayersTooltip$ActivePlayersTooltip r4 = (net.minecraft.client.gui.screens.inventory.tooltip.ClientActivePlayersTooltip.ActivePlayersTooltip) r4
            r8 = r4
            net.minecraft.client.gui.screens.inventory.tooltip.ClientActivePlayersTooltip r4 = new net.minecraft.client.gui.screens.inventory.tooltip.ClientActivePlayersTooltip
            r5 = r4
            r6 = r8
            r5.<init>(r6)
            goto L57
            java.lang.IllegalArgumentException r5 = new java.lang.IllegalArgumentException
            r6 = r5
            java.lang.String r7 = "Unknown TooltipComponent"
            r6.<init>(r7)
            throw r5
            return r3
            r3 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.create(net.minecraft.world.inventory.tooltip.TooltipComponent):net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent");
    }

    int getHeight(final Font font);

    int getWidth(final Font font);

    static ClientTooltipComponent create(final FormattedCharSequence charSequence) {
        return new ClientTextTooltip(charSequence);
    }

    default boolean showTooltipWithItemInHand() {
        return false;
    }

    default void extractText(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y) {
    }

    default void extractImage(final Font font, final int x, final int y, final int w, final int h, final GuiGraphicsExtractor graphics) {
    }
}
