package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/OptionsList.class */
public class OptionsList extends ContainerObjectSelectionList<AbstractEntry> {
    private static final int BIG_BUTTON_WIDTH = 310;
    private static final int DEFAULT_ITEM_HEIGHT = 25;
    private final OptionsSubScreen screen;

    public OptionsList(final Minecraft minecraft, final int width, final OptionsSubScreen screen) {
        super(minecraft, width, screen.layout.getContentHeight(), screen.layout.getHeaderHeight(), 25);
        this.centerListVertically = false;
        this.screen = screen;
    }

    public void addBig(final OptionInstance<?> option) {
        addEntry(Entry.big(this.minecraft.options, option, this.screen));
    }

    public void addBig(final AbstractWidget widget) {
        addEntry(Entry.big(widget, this.screen));
    }

    public void addSmall(final OptionInstance<?>... options) {
        int i = 0;
        while (i < options.length) {
            OptionInstance<?> secondOption = i < options.length - 1 ? options[i + 1] : null;
            addEntry(Entry.small(this.minecraft.options, options[i], secondOption, this.screen));
            i += 2;
        }
    }

    public void addSmall(final List<AbstractWidget> widgets) {
        int i = 0;
        while (i < widgets.size()) {
            addSmall(widgets.get(i), i < widgets.size() - 1 ? widgets.get(i + 1) : null);
            i += 2;
        }
    }

    public void addSmall(final AbstractWidget firstOption, final AbstractWidget secondOption) {
        addEntry(Entry.small(firstOption, secondOption, this.screen));
    }

    public void addSmall(final AbstractWidget firstOption, final OptionInstance<?> firstOptionInstance, final AbstractWidget secondOption) {
        addEntry(Entry.small(firstOption, firstOptionInstance, secondOption, this.screen));
    }

    public void addHeader(final Component text) {
        Objects.requireNonNull(this.minecraft.font);
        int paddingTop = children().isEmpty() ? 0 : 9 * 2;
        addEntry(new HeaderEntry(this.screen, text, paddingTop), paddingTop + (9 * 2));
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList
    public int getRowWidth() {
        return 310;
    }

    public AbstractWidget findOption(final OptionInstance<?> option) {
        for (E child : children()) {
            if (child instanceof Entry) {
                Entry entry = (Entry) child;
                AbstractWidget widgetForOption = entry.findOption(option);
                if (widgetForOption != null) {
                    return widgetForOption;
                }
            }
        }
        return null;
    }

    public void applyUnsavedChanges() {
        for (E child : children()) {
            if (child instanceof Entry) {
                Entry entry = (Entry) child;
                for (OptionInstanceWidget optionInstanceWidget : entry.children) {
                    if (optionInstanceWidget.optionInstance() != null) {
                        AbstractWidget widget = optionInstanceWidget.widget();
                        if (widget instanceof OptionInstance.OptionInstanceSliderButton) {
                            OptionInstance.OptionInstanceSliderButton<?> optionSlider = (OptionInstance.OptionInstanceSliderButton) widget;
                            optionSlider.applyUnsavedValue();
                        }
                    }
                }
            }
        }
    }

    public void resetOption(final OptionInstance<?> option) {
        for (E child : children()) {
            if (child instanceof Entry) {
                Entry entry = (Entry) child;
                for (OptionInstanceWidget optionInstanceWidget : entry.children) {
                    if (optionInstanceWidget.optionInstance() == option) {
                        AbstractWidget widget = optionInstanceWidget.widget();
                        if (widget instanceof ResettableOptionWidget) {
                            ResettableOptionWidget resettableOptionWidget = (ResettableOptionWidget) widget;
                            resettableOptionWidget.resetValue();
                            return;
                        }
                    }
                }
                continue;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/OptionsList$AbstractEntry.class */
    public static abstract class AbstractEntry extends ContainerObjectSelectionList.Entry<AbstractEntry> {
        protected AbstractEntry() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/OptionsList$HeaderEntry.class */
    protected static class HeaderEntry extends AbstractEntry {
        private final Screen screen;
        private final int paddingTop;
        private final FocusableTextWidget widget;

        protected HeaderEntry(final Screen screen, final Component text, final int paddingTop) {
            this.screen = screen;
            this.paddingTop = paddingTop;
            this.widget = FocusableTextWidget.builder(text, screen.getFont()).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS).build();
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return List.of(this.widget);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            this.widget.setPosition((this.screen.width / 2) - (this.widget.getWidth() / 2), getContentY() + this.paddingTop);
            this.widget.extractRenderState(graphics);
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return List.of(this.widget);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/OptionsList$Entry.class */
    public static class Entry extends AbstractEntry {
        private final List<OptionInstanceWidget> children;
        private final Screen screen;
        private static final int X_OFFSET = 160;

        private Entry(final List<OptionInstanceWidget> widgets, final Screen screen) {
            this.children = widgets;
            this.screen = screen;
        }

        public static Entry big(final Options options, final OptionInstance<?> optionInstance, final Screen screen) {
            return new Entry(List.of(new OptionInstanceWidget(optionInstance.createButton(options, 0, 0, 310), optionInstance)), screen);
        }

        public static Entry big(final AbstractWidget widget, final Screen screen) {
            widget.setWidth(310);
            return new Entry(List.of(new OptionInstanceWidget(widget, null)), screen);
        }

        public static Entry small(final AbstractWidget leftWidget, final AbstractWidget rightWidget, final Screen screen) {
            if (rightWidget == null) {
                return new Entry(List.of(new OptionInstanceWidget(leftWidget)), screen);
            }
            return new Entry(List.of(new OptionInstanceWidget(leftWidget), new OptionInstanceWidget(rightWidget)), screen);
        }

        public static Entry small(final AbstractWidget leftWidget, final OptionInstance<?> leftWidgetOptionInstance, final AbstractWidget rightWidget, final Screen screen) {
            if (rightWidget == null) {
                return new Entry(List.of(new OptionInstanceWidget(leftWidget, leftWidgetOptionInstance)), screen);
            }
            return new Entry(List.of(new OptionInstanceWidget(leftWidget, leftWidgetOptionInstance), new OptionInstanceWidget(rightWidget)), screen);
        }

        public static Entry small(final Options options, final OptionInstance<?> optionA, final OptionInstance<?> optionB, final OptionsSubScreen screen) {
            AbstractWidget buttonA = optionA.createButton(options);
            if (optionB == null) {
                return new Entry(List.of(new OptionInstanceWidget(buttonA, optionA)), screen);
            }
            return new Entry(List.of(new OptionInstanceWidget(buttonA, optionA), new OptionInstanceWidget(optionB.createButton(options), optionB)), screen);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            int xOffset = 0;
            int x = (this.screen.width / 2) - 155;
            for (OptionInstanceWidget optionInstanceWidget : this.children) {
                optionInstanceWidget.widget().setPosition(x + xOffset, getContentY());
                optionInstanceWidget.widget().extractRenderState(graphics);
                xOffset += 160;
            }
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return Lists.transform(this.children, (v0) -> {
                return v0.widget();
            });
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return Lists.transform(this.children, (v0) -> {
                return v0.widget();
            });
        }

        public AbstractWidget findOption(final OptionInstance<?> option) {
            for (OptionInstanceWidget child : this.children) {
                if (child.optionInstance == option) {
                    return child.widget();
                }
            }
            return null;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/OptionsList$OptionInstanceWidget.class */
    public static final class OptionInstanceWidget extends Record {
        private final AbstractWidget widget;
        private final OptionInstance<?> optionInstance;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.OptionsList.OptionInstanceWidget.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.OptionsList.OptionInstanceWidget.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.OptionsList.OptionInstanceWidget.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.OptionsList.OptionInstanceWidget.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.OptionsList.OptionInstanceWidget.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.OptionsList.OptionInstanceWidget.equals(java.lang.Object):boolean");
        }

        public OptionInstanceWidget(AbstractWidget widget, OptionInstance<?> optionInstance) {
            this.widget = widget;
            this.optionInstance = optionInstance;
        }

        public AbstractWidget widget() {
            return this.widget;
        }

        public OptionInstance<?> optionInstance() {
            return this.optionInstance;
        }

        public OptionInstanceWidget(final AbstractWidget widget) {
            this(widget, null);
        }
    }
}
