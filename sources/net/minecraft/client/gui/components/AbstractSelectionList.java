package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractSelectionList.Entry;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractSelectionList.class */
public abstract class AbstractSelectionList<E extends Entry<E>> extends AbstractContainerWidget implements Updatable {
    private static final int SEPARATOR_HEIGHT = 2;
    protected final Minecraft minecraft;
    protected final int defaultEntryHeight;
    private final List<E> children;
    protected boolean centerListVertically;
    private E selected;
    private E hovered;

    public AbstractSelectionList(final Minecraft minecraft, final int width, final int height, final int y, final int defaultEntryHeight) {
        super(0, y, width, height, CommonComponents.EMPTY, AbstractScrollArea.defaultSettings(defaultEntryHeight / 2));
        this.children = new TrackedList(this);
        this.centerListVertically = true;
        this.minecraft = minecraft;
        this.defaultEntryHeight = defaultEntryHeight;
    }

    public E getSelected() {
        return this.selected;
    }

    public void setSelected(final E selected) {
        this.selected = selected;
        if (selected != null) {
            boolean topClipped = selected.getContentY() < getY();
            boolean bottomClipped = selected.getContentBottom() > getBottom();
            if (this.minecraft.getLastInputType().isKeyboard() || topClipped || bottomClipped) {
                scrollToEntry(selected);
            }
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.events.ContainerEventHandler
    public E getFocused() {
        return (E) super.getFocused();
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public final List<E> children() {
        return Collections.unmodifiableList(this.children);
    }

    protected void sort(final Comparator<E> comparator) {
        this.children.sort(comparator);
        repositionEntries();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void swap(final int firstIndex, final int secondIndex) {
        Collections.swap(this.children, firstIndex, secondIndex);
        repositionEntries();
        scrollToEntry(this.children.get(secondIndex));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void clearEntries() {
        this.children.clear();
        this.selected = null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void clearEntriesExcept(final E exception) {
        this.children.removeIf(entry -> {
            return entry != exception;
        });
        if (this.selected != exception) {
            setSelected(null);
        }
    }

    public void replaceEntries(final Collection<E> newChildren) {
        clearEntries();
        for (E newChild : newChildren) {
            addEntry(newChild);
        }
    }

    private int getFirstEntryY() {
        return getY() + 2;
    }

    public int getNextY() {
        int y = getFirstEntryY() - ((int) scrollAmount());
        for (E child : this.children) {
            y += child.getHeight();
        }
        return y;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int addEntry(final E entry) {
        return addEntry(entry, this.defaultEntryHeight);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int addEntry(final E entry, final int height) {
        entry.setX(getRowLeft());
        entry.setWidth(getRowWidth());
        entry.setY(getNextY());
        entry.setHeight(height);
        this.children.add(entry);
        return this.children.size() - 1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addEntryToTop(final E entry) {
        addEntryToTop(entry, this.defaultEntryHeight);
    }

    protected void addEntryToTop(final E entry, final int height) {
        double scrollFromBottom = maxScrollAmount() - scrollAmount();
        entry.setHeight(height);
        this.children.addFirst(entry);
        repositionEntries();
        setScrollAmount(maxScrollAmount() - scrollFromBottom);
    }

    private void repositionEntries() {
        int y = getFirstEntryY() - ((int) scrollAmount());
        for (E child : this.children) {
            child.setY(y);
            y += child.getHeight();
            child.setX(getRowLeft());
            child.setWidth(getRowWidth());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void removeEntryFromTop(final E entry) {
        double scrollFromBottom = maxScrollAmount() - scrollAmount();
        removeEntry(entry);
        setScrollAmount(maxScrollAmount() - scrollFromBottom);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getItemCount() {
        return children().size();
    }

    protected boolean entriesCanBeSelected() {
        return true;
    }

    protected final E getEntryAtPosition(final double posX, final double posY) {
        for (E child : this.children) {
            if (child.isMouseOver(posX, posY)) {
                return child;
            }
        }
        return null;
    }

    public void updateSize(final int width, final HeaderAndFooterLayout layout) {
        updateSizeAndPosition(width, layout.getContentHeight(), layout.getHeaderHeight());
    }

    public void updateSizeAndPosition(final int width, final int height, final int y) {
        updateSizeAndPosition(width, height, 0, y);
    }

    public void updateSizeAndPosition(final int width, final int height, final int x, final int y) {
        setSize(width, height);
        setPosition(x, y);
        repositionEntries();
        if (getSelected() != null) {
            scrollToEntry(getSelected());
        }
        refreshScrollAmount();
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int contentHeight() {
        int totalHeight = 0;
        for (E child : this.children) {
            totalHeight += child.getHeight();
        }
        return totalHeight + 4;
    }

    @Override // net.minecraft.client.gui.components.Updatable
    public void update(final DeltaTracker deltaTracker) {
        if (this.minecraft.gui.overlay() != null) {
            this.hovered = null;
            return;
        }
        int mouseX = (int) this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        int mouseY = (int) this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        this.hovered = isMouseOver((double) mouseX, (double) mouseY) ? getEntryAtPosition(mouseX, mouseY) : null;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        extractListBackground(graphics);
        enableScissor(graphics);
        extractListItems(graphics);
        graphics.disableScissor();
        extractListSeparators(graphics);
        extractScrollbar(graphics);
    }

    protected void extractListSeparators(final GuiGraphicsExtractor graphics) {
        Screen.extractListSeparators(graphics, getX(), getY(), getBottom(), getWidth(), 2, this.minecraft.level != null);
    }

    protected void extractListBackground(final GuiGraphicsExtractor graphics) {
        Identifier menuListBackground = this.minecraft.level == null ? Screen.MENU_LIST_BACKGROUND : Screen.INWORLD_MENU_LIST_BACKGROUND;
        graphics.blit(GuiPipeline.TEXTURED, menuListBackground, getX(), getY(), getRight(), getBottom() + ((int) scrollAmount()), getWidth(), getHeight(), 32, 32);
    }

    protected void enableScissor(final GuiGraphicsExtractor graphics) {
        graphics.enableScissor(Math.clamp(getX(), 0, graphics.guiWidth()), Math.clamp(getY(), 0, graphics.guiHeight()), Math.clamp(getRight(), 0, graphics.guiWidth()), Math.clamp(getBottom(), 0, graphics.guiHeight()));
    }

    protected void scrollToEntry(final E entry) {
        int topDelta = (entry.getY() - getY()) - 2;
        if (topDelta < 0) {
            scroll(topDelta);
        }
        int bottomDelta = ((getBottom() - entry.getY()) - entry.getHeight()) - 2;
        if (bottomDelta < 0) {
            scroll(-bottomDelta);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void centerScrollOn(final E entry) {
        int y = 0;
        Iterator<E> it = this.children.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            E child = it.next();
            if (child == entry) {
                y += child.getHeight() / 2;
                break;
            }
            y += child.getHeight();
        }
        setScrollAmount(y - (this.height / 2.0d));
    }

    private void scroll(final int amount) {
        setScrollAmount(scrollAmount() + amount);
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    public void setScrollAmount(final double scrollAmount) {
        super.setScrollAmount(scrollAmount);
        repositionEntries();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    public int scrollBarX() {
        return getRowRight() + scrollbarWidth() + 2;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public Optional<GuiEventListener> getChildAt(final double x, final double y) {
        return Optional.ofNullable(getEntryAtPosition(x, y));
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.events.ContainerEventHandler
    public void setFocused(final GuiEventListener focused) {
        E oldFocus = getFocused();
        if (oldFocus != focused && (oldFocus instanceof ContainerEventHandler)) {
            ContainerEventHandler oldFocusContainer = (ContainerEventHandler) oldFocus;
            oldFocusContainer.setFocused((GuiEventListener) null);
        }
        super.setFocused(focused);
        int index = this.children.indexOf(focused);
        if (index >= 0) {
            E magicallyCastEntry = this.children.get(index);
            setSelected(magicallyCastEntry);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public E nextEntry(final ScreenDirection dir) {
        return nextEntry(dir, entry -> {
            return true;
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public E nextEntry(final ScreenDirection dir, final Predicate<E> canSelect) {
        return nextEntry(dir, canSelect, getSelected());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public E nextEntry(final ScreenDirection dir, final Predicate<E> canSelect, final E startEntry) {
        int i;
        int index;
        switch (dir) {
            case RIGHT:
            case LEFT:
                i = 0;
                break;
            case UP:
                i = -1;
                break;
            case DOWN:
                i = 1;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        int delta = i;
        if (!children().isEmpty() && delta != 0) {
            if (startEntry == null) {
                index = delta > 0 ? 0 : children().size() - 1;
            } else {
                index = children().indexOf(startEntry) + delta;
            }
            int i2 = index;
            while (true) {
                int i3 = i2;
                if (i3 >= 0 && i3 < this.children.size()) {
                    E selected = children().get(i3);
                    if (!canSelect.test(selected)) {
                        i2 = i3 + delta;
                    } else {
                        return selected;
                    }
                } else {
                    return null;
                }
            }
        } else {
            return null;
        }
    }

    protected void extractListItems(final GuiGraphicsExtractor graphics) {
        for (E child : this.children) {
            if (child.getY() + child.getHeight() >= getY() && child.getY() <= getBottom()) {
                extractItem(graphics, child);
            }
        }
    }

    protected void extractItem(final GuiGraphicsExtractor graphics, final E entry) {
        boolean hoveringEntry = Objects.equals(getHovered(), entry);
        if (entriesCanBeSelected()) {
            if (getSelected() == entry) {
                extractSelection(graphics, entry, isFocused() ? -1 : CommonColors.GRAY);
            } else if (hoveringEntry && this.minecraft.getLastInputType().isMouse()) {
                extractSelection(graphics, entry, CommonColors.GRAY);
            }
        }
        entry.extractContent(graphics, hoveringEntry);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractSelection(final GuiGraphicsExtractor graphics, final E entry, final int outlineColor) {
        int outlineX0 = entry.getX();
        int outlineY0 = entry.getY();
        int outlineX1 = outlineX0 + entry.getWidth();
        int outlineY1 = outlineY0 + entry.getHeight();
        graphics.fill(outlineX0, outlineY0, outlineX1, outlineY1, outlineColor);
        graphics.fill(outlineX0 + 1, outlineY0 + 1, outlineX1 - 1, outlineY1 - 1, -16777216);
    }

    public int getRowLeft() {
        return (getX() + (this.width / 2)) - (getRowWidth() / 2);
    }

    public int getRowRight() {
        return getRowLeft() + getRowWidth();
    }

    public int getRowTop(final int row) {
        return this.children.get(row).getY();
    }

    public int getRowBottom(final int row) {
        E child = this.children.get(row);
        return child.getY() + child.getHeight();
    }

    public int getRowWidth() {
        return InputConstants.KEY_NUMPADCOMMA;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public NarratableEntry.NarrationPriority narrationPriority(final NarrationTrigger narrationTrigger) {
        return NarratableEntry.NarrationPriority.of(isFocused(), this.hovered != null, narrationTrigger);
    }

    protected void removeEntries(final List<E> entries) {
        entries.forEach(this::removeEntry);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void removeEntry(final E entry) {
        boolean removed = this.children.remove(entry);
        if (removed) {
            repositionEntries();
            if (entry == getSelected()) {
                setSelected(null);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public E getHovered() {
        return this.hovered;
    }

    private void bindEntryToSelf(final Entry<E> entry) {
        ((Entry) entry).list = this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractSelectionList$Entry.class */
    public static abstract class Entry<E extends Entry<E>> implements LayoutElement, GuiEventListener {
        public static final int CONTENT_PADDING = 2;
        private int x = 0;
        private int y = 0;
        private int width = 0;
        private int height;
        @Deprecated
        private AbstractSelectionList<E> list;

        public abstract void extractContent(final GuiGraphicsExtractor graphics, boolean hovered);

        @Override // net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
        public void setFocused(final boolean focused) {
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
        public boolean isFocused() {
            return this.list.getFocused() == this;
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean isMouseOver(final double mx, final double my) {
            return getRectangle().containsPoint((int) mx, (int) my);
        }

        @Override // net.minecraft.client.gui.layouts.LayoutElement
        public void setX(final int x) {
            this.x = x;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutElement
        public void setY(final int y) {
            this.y = y;
        }

        public void setWidth(final int width) {
            this.width = width;
        }

        public void setHeight(final int height) {
            this.height = height;
        }

        public int getContentX() {
            return getX() + 2;
        }

        public int getContentY() {
            return getY() + 2;
        }

        public int getContentHeight() {
            return getHeight() - 4;
        }

        public int getContentYMiddle() {
            return getContentY() + (getContentHeight() / 2);
        }

        public int getContentBottom() {
            return getContentY() + getContentHeight();
        }

        public int getContentWidth() {
            return getWidth() - 4;
        }

        public int getContentXMiddle() {
            return getContentX() + (getContentWidth() / 2);
        }

        public int getContentRight() {
            return getContentX() + getContentWidth();
        }

        @Override // net.minecraft.client.gui.layouts.LayoutElement
        public int getX() {
            return this.x;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutElement
        public int getY() {
            return this.y;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutElement
        public int getWidth() {
            return this.width;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutElement
        public int getHeight() {
            return this.height;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutElement
        public void visitWidgets(final Consumer<AbstractWidget> widgetVisitor) {
        }

        @Override // net.minecraft.client.gui.layouts.LayoutElement, net.minecraft.client.gui.components.events.GuiEventListener
        public ScreenRectangle getRectangle() {
            return super.getRectangle();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractSelectionList$TrackedList.class */
    private class TrackedList extends AbstractList<E> {
        private final List<E> delegate;
        final /* synthetic */ AbstractSelectionList this$0;

        private TrackedList(final AbstractSelectionList this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.delegate = new ArrayList();
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.util.AbstractList, java.util.List
        public /* bridge */ /* synthetic */ void add(final int index, final Object element) {
            add(index, (int) ((Entry) element));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.util.AbstractList, java.util.List
        public /* bridge */ /* synthetic */ Object set(final int index, final Object element) {
            return set(index, (int) ((Entry) element));
        }

        @Override // java.util.AbstractList, java.util.List
        public E get(final int index) {
            return this.delegate.get(index);
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
        public int size() {
            return this.delegate.size();
        }

        public E set(final int index, final E element) {
            E entry = this.delegate.set(index, element);
            this.this$0.bindEntryToSelf(element);
            return entry;
        }

        public void add(final int index, final E element) {
            this.delegate.add(index, element);
            this.this$0.bindEntryToSelf(element);
        }

        @Override // java.util.AbstractList, java.util.List
        public E remove(final int index) {
            return this.delegate.remove(index);
        }
    }
}
