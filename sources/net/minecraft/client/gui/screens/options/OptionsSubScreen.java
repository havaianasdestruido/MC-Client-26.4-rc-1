package net.minecraft.client.gui.screens.options;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/OptionsSubScreen.class */
public abstract class OptionsSubScreen extends Screen {
    protected final Screen lastScreen;
    protected final Options options;
    protected OptionsList list;
    public final HeaderAndFooterLayout layout;

    protected abstract void addOptions();

    public OptionsSubScreen(final Screen lastScreen, final Options options, final Component title) {
        super(title);
        this.layout = new HeaderAndFooterLayout(this);
        this.lastScreen = lastScreen;
        this.options = options;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        addTitle();
        addContents();
        addFooter();
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    protected void addTitle() {
        this.layout.addTitleHeader(this.title, this.font);
    }

    protected void addContents() {
        this.list = (OptionsList) this.layout.addToContents(new OptionsList(this.minecraft, this.width, this));
        addOptions();
        AbstractWidget findOption = this.list.findOption(this.options.narrator());
        if (findOption instanceof CycleButton) {
            this.narratorButton = (CycleButton) findOption;
            this.narratorButton.active = this.minecraft.getNarrator().isActive();
        }
    }

    /* JADX WARN: Type inference failed for: r1v2, types: [net.minecraft.client.gui.components.Button$Builder] */
    protected void addFooter() {
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> {
            onClose();
        }).width(200).build());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void repositionElements() {
        this.layout.arrangeElements();
        if (this.list != null) {
            this.list.updateSize(this.width, this.layout);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        this.minecraft.options.save();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        if (this.list != null) {
            this.list.applyUnsavedChanges();
        }
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    public void resetOption(final OptionInstance<?> option) {
        if (this.list != null) {
            this.list.resetOption(option);
        }
    }
}
