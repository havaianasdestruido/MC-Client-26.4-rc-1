package net.minecraft.client.gui.screens.friends;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerFaceWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.ResolvableProfile;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/AbstractFriendsEntryContainerWidget.class */
public abstract class AbstractFriendsEntryContainerWidget extends AbstractContainerWidget {
    public static final int BUTTON_SIZE = 20;
    public static final int VERTICAL_PADDING = 3;
    protected final Minecraft minecraft;
    protected final PlayerFaceWidget playerFaceWidget;
    protected final StringWidget nameWidget;
    protected final String playerName;
    protected final UUID playerId;
    private final List<AbstractWidget> children;

    public abstract void disable();

    protected abstract Component getEntryNarration();

    public AbstractFriendsEntryContainerWidget(final Minecraft minecraft, final int width, final UUID playerId, final String playerName) {
        super(0, 0, width, 29, CommonComponents.EMPTY);
        this.children = new ArrayList();
        this.minecraft = minecraft;
        this.playerName = playerName;
        this.playerId = playerId;
        this.playerFaceWidget = new PlayerFaceWidget(24, 1, ResolvableProfile.createUnresolved(playerId));
        this.nameWidget = new StringWidget(Component.literal(playerName), minecraft.font);
        addChild(this.playerFaceWidget);
        addChild(this.nameWidget);
    }

    public UUID playerId() {
        return this.playerId;
    }

    public String playerName() {
        return this.playerName;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Component getTitleNarration() {
        return this.nameWidget.getMessage();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Button.CreateNarration getSpriteIconNarration(final Component actionDescription) {
        return supplier -> {
            return Component.translatable("narrator.select", actionDescription);
        };
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getTitleNarration());
        GuiEventListener focusedChild = getFocused();
        if (focusedChild instanceof AbstractWidget) {
            AbstractWidget focusedWidget = (AbstractWidget) focusedChild;
            focusedWidget.updateNarration(output.nest());
            return;
        }
        output.add(NarratedElementType.USAGE, getEntryNarration());
    }

    @Override // net.minecraft.client.gui.narration.NarratableEntry
    public Collection<? extends NarratableEntry> getNarratables() {
        List<NarratableEntry> narratables = new ArrayList<>(this.children.size() + 1);
        narratables.addAll(this.children);
        narratables.add(this);
        return narratables;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void addChild(final AbstractWidget child) {
        this.children.add(child);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public List<? extends GuiEventListener> children() {
        return this.children;
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int contentHeight() {
        return this.height;
    }

    protected int getProfileInfoHeight() {
        Objects.requireNonNull(this.minecraft.font);
        return 9;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        extractPlayerFace(graphics);
        int nameX = this.playerFaceWidget.getRight() + 5;
        this.nameWidget.setPosition(nameX, getY() + ((getHeight() - getProfileInfoHeight()) / 2) + 1);
        this.nameWidget.extractRenderState(graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractPlayerFace(final GuiGraphicsExtractor graphics) {
        this.playerFaceWidget.setPosition(getX(), getY() + ((getHeight() - this.playerFaceWidget.getHeight()) / 2));
        this.playerFaceWidget.extractRenderState(graphics);
    }
}
