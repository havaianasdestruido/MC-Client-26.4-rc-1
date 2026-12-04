package net.minecraft.client.gui.layouts;

import com.mojang.math.Divisor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.layouts.AbstractLayout;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/layouts/EqualSpacingLayout.class */
public class EqualSpacingLayout extends AbstractLayout {
    private final Orientation orientation;
    private final List<ChildContainer> children;
    private final LayoutSettings defaultChildLayoutSettings;

    public EqualSpacingLayout(final int width, final int height, final Orientation orientation) {
        this(0, 0, width, height, orientation);
    }

    public EqualSpacingLayout(final int x, final int y, final int width, final int height, final Orientation orientation) {
        super(x, y, width, height);
        this.children = new ArrayList();
        this.defaultChildLayoutSettings = LayoutSettings.defaults();
        this.orientation = orientation;
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void arrangeElements() {
        super.arrangeElements();
        if (this.children.isEmpty()) {
            return;
        }
        int totalChildPrimaryLength = 0;
        int maxChildSecondaryLength = this.orientation.getSecondaryLength(this);
        for (ChildContainer child : this.children) {
            totalChildPrimaryLength += this.orientation.getPrimaryLength(child);
            maxChildSecondaryLength = Math.max(maxChildSecondaryLength, this.orientation.getSecondaryLength(child));
        }
        int remainingSpace = this.orientation.getPrimaryLength(this) - totalChildPrimaryLength;
        int position = this.orientation.getPrimaryPosition(this);
        Iterator<ChildContainer> childIterator = this.children.iterator();
        ChildContainer firstChild = childIterator.next();
        this.orientation.setPrimaryPosition(firstChild, position);
        int position2 = position + this.orientation.getPrimaryLength(firstChild);
        if (this.children.size() >= 2) {
            Divisor divisor = new Divisor(remainingSpace, this.children.size() - 1);
            while (divisor.hasNext()) {
                int position3 = position2 + divisor.nextInt();
                ChildContainer child2 = childIterator.next();
                this.orientation.setPrimaryPosition(child2, position3);
                position2 = position3 + this.orientation.getPrimaryLength(child2);
            }
        }
        int thisSecondaryPosition = this.orientation.getSecondaryPosition(this);
        for (ChildContainer child3 : this.children) {
            this.orientation.setSecondaryPosition(child3, thisSecondaryPosition, maxChildSecondaryLength);
        }
        switch (this.orientation.ordinal()) {
            case 0:
                this.height = maxChildSecondaryLength;
                return;
            case 1:
                this.width = maxChildSecondaryLength;
                return;
            default:
                return;
        }
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void visitChildren(final Consumer<LayoutElement> layoutElementVisitor) {
        this.children.forEach(wrapper -> {
            layoutElementVisitor.accept(wrapper.child);
        });
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void removeChildren() {
        this.children.clear();
    }

    public LayoutSettings newChildLayoutSettings() {
        return this.defaultChildLayoutSettings.copy();
    }

    public LayoutSettings defaultChildLayoutSetting() {
        return this.defaultChildLayoutSettings;
    }

    public <T extends LayoutElement> T addChild(final T child) {
        return (T) addChild((EqualSpacingLayout) child, newChildLayoutSettings());
    }

    public <T extends LayoutElement> T addChild(final T child, final LayoutSettings layoutSettings) {
        this.children.add(new ChildContainer(child, layoutSettings));
        return child;
    }

    public <T extends LayoutElement> T addChild(final T child, final Consumer<LayoutSettings> layoutSettingsAdjustments) {
        return (T) addChild((EqualSpacingLayout) child, (LayoutSettings) Util.make(newChildLayoutSettings(), layoutSettingsAdjustments));
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/layouts/EqualSpacingLayout$Orientation.class */
    public enum Orientation {
        HORIZONTAL,
        VERTICAL;

        private int getPrimaryLength(final LayoutElement widget) {
            switch (ordinal()) {
                case 0:
                    return widget.getWidth();
                case 1:
                    return widget.getHeight();
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        private int getPrimaryLength(final ChildContainer childContainer) {
            switch (ordinal()) {
                case 0:
                    return childContainer.getWidth();
                case 1:
                    return childContainer.getHeight();
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        private int getSecondaryLength(final LayoutElement widget) {
            switch (ordinal()) {
                case 0:
                    return widget.getHeight();
                case 1:
                    return widget.getWidth();
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        private int getSecondaryLength(final ChildContainer childContainer) {
            switch (ordinal()) {
                case 0:
                    return childContainer.getHeight();
                case 1:
                    return childContainer.getWidth();
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        private void setPrimaryPosition(final ChildContainer childContainer, final int position) {
            switch (ordinal()) {
                case 0:
                    childContainer.setX(position, childContainer.getWidth());
                    return;
                case 1:
                    childContainer.setY(position, childContainer.getHeight());
                    return;
                default:
                    return;
            }
        }

        private void setSecondaryPosition(final ChildContainer childContainer, final int position, final int availableSpace) {
            switch (ordinal()) {
                case 0:
                    childContainer.setY(position, availableSpace);
                    return;
                case 1:
                    childContainer.setX(position, availableSpace);
                    return;
                default:
                    return;
            }
        }

        private int getPrimaryPosition(final LayoutElement widget) {
            switch (ordinal()) {
                case 0:
                    return widget.getX();
                case 1:
                    return widget.getY();
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        private int getSecondaryPosition(final LayoutElement widget) {
            switch (ordinal()) {
                case 0:
                    return widget.getY();
                case 1:
                    return widget.getX();
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/layouts/EqualSpacingLayout$ChildContainer.class */
    public static class ChildContainer extends AbstractLayout.AbstractChildWrapper {
        protected ChildContainer(final LayoutElement child, final LayoutSettings layoutSettings) {
            super(child, layoutSettings);
        }
    }
}
