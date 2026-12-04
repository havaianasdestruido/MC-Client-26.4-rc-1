package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeDebugger;
import net.minecraft.world.attribute.EnvironmentAttributeLayerValues;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryEnvironmentAttribute.class */
public class DebugEntryEnvironmentAttribute implements DebugScreenEntry {
    private static final DebugGroup GROUP = DebugGroup.Builder.titled("Environment Attribute").build();
    private static final int MAX_LENGTH = 100;
    private static EnvironmentAttribute<?> attribute;

    /*  JADX ERROR: Dependency scan failed at insn: 0x001F: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x001F: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.debug.DebugEntryEnvironmentAttribute.addToGroup(net.minecraft.client.gui.components.debug.DebugScreenDisplayer, net.minecraft.client.gui.Font, java.lang.String, java.lang.Object, int):void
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
    private static void addToGroup(net.minecraft.client.gui.components.debug.DebugScreenDisplayer r8, net.minecraft.client.gui.Font r9, java.lang.String r10, java.lang.Object r11, int r12) {
        /*
            r0 = r11
            java.lang.String r0 = net.minecraft.world.attribute.EnvironmentAttributeDebugFormat.describeValue(r0)
            r13 = r0
            r0 = r10
            r1 = r13
            r2 = r12
            net.minecraft.client.gui.components.debug.DebugFact r0 = formatLine(r0, r1, r2)
            r14 = r0
            r0 = r11
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r16 = r0
            r0 = 0
            r17 = r0
            r0 = r16
            r1 = r17
            // decode failed: Can't encode constant CLASS as encoded value
            r9 = r1
            r1 = -1
            r2 = r10
            r3 = 0
            r2 = r2[r3]
            r3 = r16
            org.joml.Vector3fc r3 = (org.joml.Vector3fc) r3
            r18 = r3
            r3 = r18
            int r3 = net.minecraft.util.ARGB.colorFromVector3f(r3)
            java.lang.Integer r3 = java.lang.Integer.valueOf(r3)
            goto L61
            r4 = r16
            org.joml.Vector4fc r4 = (org.joml.Vector4fc) r4
            r19 = r4
            r4 = r19
            int r4 = net.minecraft.util.ARGB.colorFromVector4f(r4)
            java.lang.Integer r4 = java.lang.Integer.valueOf(r4)
            goto L61
            r5 = 0
            r15 = r3
            r3 = r8
            net.minecraft.client.gui.components.debug.DebugGroup r4 = net.minecraft.client.gui.components.debug.DebugEntryEnvironmentAttribute.GROUP
            net.minecraft.client.gui.components.debug.DebugLineWithColorSwatchRenderer r5 = new net.minecraft.client.gui.components.debug.DebugLineWithColorSwatchRenderer
            r6 = r5
            r7 = r9
            r8 = r14
            net.minecraft.network.chat.Component r8 = r8.result()
            r9 = r15
            r6.<init>(r7, r8, r9)
            r3.addToGroup(r4, r5)
            return
            r3 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.debug.DebugEntryEnvironmentAttribute.addToGroup(net.minecraft.client.gui.components.debug.DebugScreenDisplayer, net.minecraft.client.gui.Font, java.lang.String, java.lang.Object, int):void");
    }

    public static EnvironmentAttribute<?> getAttribute() {
        return attribute;
    }

    public static void setAttribute(final EnvironmentAttribute<?> attribute2) {
        attribute = attribute2;
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return !reducedDebugInfo && Minecraft.getInstance().canUseRestrictedDebugFeatures();
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        EnvironmentAttribute<?> attribute2 = attribute;
        Minecraft minecraft = Minecraft.getInstance();
        if (attribute2 == null || minecraft.level == null) {
            return;
        }
        displayer.addFactToGroup(GROUP, "Attribute", fact -> {
            fact.value(attribute2.toString()).text(" (").value(attribute2.type().toString()).text(ComponentUtils.DEFAULT_SEPARATOR_TEXT).value(attribute2.isPositional() ? "positional" : "global").text(")");
        });
        Vec3 pos = minecraft.gameRenderer.mainCamera().position();
        EnvironmentAttributeLayerValues layerValues = EnvironmentAttributeDebugger.getValuePerLayer(minecraft.level, attribute2, pos);
        for (EnvironmentAttributeLayerValues.LayerValue layer : layerValues.layers()) {
            if (layer.layerIndex() < 0) {
                addToGroup(displayer, minecraft.font, "Default", layer.value(), 100);
            } else {
                addTextToGroup(displayer, minecraft.font, "Layer " + layer.layerIndex(), layer.kind() + (layer.disabled() ? " [disabled]" : LocalTime.ROOT_LOCALE));
                if (layer.modifier() != null) {
                    addTextToGroup(displayer, minecraft.font, "  Modifier", layer.modifier());
                }
                addToGroup(displayer, minecraft.font, "  After layer", layer.value(), 100);
            }
        }
        addToGroup(displayer, minecraft.font, "Result", layerValues.finalValue(), 100);
        if (!attribute2.isSyncable() && minecraft.getSingleplayerServer() == null) {
            addTextToGroup(displayer, minecraft.font, "Non-syncable", "Use /environmentattribute for accurate server sample");
        }
    }

    private static void addTextToGroup(final DebugScreenDisplayer displayer, final Font font, final String name, final String value) {
        displayer.addToGroup(GROUP, new DebugLineWithColorSwatchRenderer(font, formatLine(name, value, 100).result(), null));
    }

    static DebugFact formatLine(final String name, final String value, final int maxCharacters) {
        String label = name.replace('\n', ' ').replace('\r', ' ') + ": ";
        String singleLineValue = value.replace('\n', ' ').replace('\r', ' ');
        int labelLength = label.codePointCount(0, label.length());
        int valueLength = singleLineValue.codePointCount(0, singleLineValue.length());
        if (labelLength + valueLength <= maxCharacters) {
            return new DebugFact().text(label).value(singleLineValue);
        }
        int available = maxCharacters - 3;
        if (labelLength > available) {
            return new DebugFact().text(label.substring(0, label.offsetByCodePoints(0, available))).text("...");
        }
        return new DebugFact().text(label).value(singleLineValue.substring(0, singleLineValue.offsetByCodePoints(0, available - labelLength))).text("...");
    }
}
