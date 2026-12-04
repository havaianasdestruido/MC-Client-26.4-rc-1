package net.minecraft.client.gui.components.inventory;

import it.unimi.dsi.fastutil.ints.IntAVLTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/inventory/SlotGroup.class */
public final class SlotGroup extends AbstractContainerWidget {
    private static final String USAGE_KEY = "narration.group_navigation.usage.slot";
    private final List<SlotWidget> slots;

    public SlotGroup(final Component name, final List<SlotWidget> slots) {
        super(0, 0, 0, 0, name);
        this.slots = slots;
        allowTabNavigationInside(false);
        updateBounds();
    }

    public void updateX(final int leftPos) {
        this.slots.forEach(slot -> {
            slot.updateX(leftPos);
        });
        updateBounds();
    }

    private void updateBounds() {
        int left = Integer.MAX_VALUE;
        int top = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (SlotWidget slot : this.slots) {
            left = Math.min(left, slot.getX());
            top = Math.min(top, slot.getY());
            right = Math.max(right, slot.getRight());
            bottom = Math.max(bottom, slot.getBottom());
        }
        setPosition(left, top);
        setSize(right - left, bottom - top);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public List<SlotWidget> children() {
        return this.slots;
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int contentHeight() {
        return this.height;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        for (SlotWidget slot : this.slots) {
            if (slot.slot().isActive()) {
                slot.extractRenderState(graphics);
            }
        }
    }

    public SlotWidget getHoveredSlot() {
        for (SlotWidget slot : this.slots) {
            if (slot.isHovered() && slot.slot().isActive()) {
                return slot;
            }
        }
        return null;
    }

    private SlotWidget getFocusedSlot() {
        GuiEventListener focused = getFocused();
        if (focused instanceof SlotWidget) {
            SlotWidget slot = (SlotWidget) focused;
            return slot;
        }
        return null;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public NarratableEntry.NarrationPriority narrationPriority(final NarrationTrigger narrationTrigger) {
        return NarratableEntry.NarrationPriority.of(isFocused(), getHoveredSlot() != null, narrationTrigger);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
        SlotWidget narrated = (SlotWidget) getNarratedChild(output.narrationTrigger(), getHoveredSlot(), getFocusedSlot());
        List<SlotWidget> activeSlots = getActiveSlots();
        GroupNarration groupNarration = getGroupNarration(activeSlots);
        if (narrated != null) {
            narrated.updateNarration(output.nest(), getMessage(), groupNarration.createPositionNarration(activeSlots, narrated));
        }
        if (isFocused()) {
            groupNarration.narrateUsage(output, activeSlots);
        }
    }

    private GroupNarration getGroupNarration(final List<SlotWidget> activeSlots) {
        IntAVLTreeSet intAVLTreeSet = new IntAVLTreeSet();
        IntAVLTreeSet intAVLTreeSet2 = new IntAVLTreeSet();
        for (SlotWidget slot : activeSlots) {
            intAVLTreeSet.add(slot.getX());
            intAVLTreeSet2.add(slot.getY());
        }
        if (intAVLTreeSet.size() > 1 && intAVLTreeSet2.size() > 1 && intAVLTreeSet.size() * intAVLTreeSet2.size() == activeSlots.size()) {
            return GroupNarration.grid(intAVLTreeSet.size(), USAGE_KEY);
        }
        return GroupNarration.list("narrator.position.slot", USAGE_KEY, getListAxis(intAVLTreeSet, intAVLTreeSet2));
    }

    private static ScreenAxis getListAxis(final IntSortedSet columns, final IntSortedSet rows) {
        if (rows.size() == 1) {
            return ScreenAxis.HORIZONTAL;
        }
        if (columns.size() == 1) {
            return ScreenAxis.VERTICAL;
        }
        return null;
    }

    private List<SlotWidget> getActiveSlots() {
        List<SlotWidget> activeSlots = new ArrayList<>();
        for (SlotWidget slot : this.slots) {
            if (slot.slot().isActive()) {
                activeSlots.add(slot);
            }
        }
        return activeSlots;
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        return getChildAt(x, y).filter(child -> {
            return child.mouseScrolled(x, y, scrollX, scrollY);
        }).isPresent();
    }
}
