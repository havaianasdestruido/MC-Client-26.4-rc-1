package net.minecraft.client.gui.components.events;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import org.joml.Vector2i;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/events/ContainerEventHandler.class */
public interface ContainerEventHandler extends GuiEventListener {
    List<? extends GuiEventListener> children();

    boolean isDragging();

    void setDragging(boolean dragging);

    GuiEventListener getFocused();

    void setFocused(final GuiEventListener focused);

    default Optional<GuiEventListener> getChildAt(final double x, final double y) {
        for (GuiEventListener child : children()) {
            if (child.isMouseOver(x, y)) {
                return Optional.of(child);
            }
        }
        return Optional.empty();
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    default boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        Optional<GuiEventListener> child = getChildAt(event.x(), event.y());
        if (child.isEmpty()) {
            return false;
        }
        GuiEventListener widget = child.get();
        boolean mouseClicked = widget.mouseClicked(event, doubleClick);
        if (mouseClicked && widget.shouldTakeFocusAfterInteraction()) {
            setFocused(widget);
            if (event.isLeftMouse()) {
                setDragging(true);
            }
        }
        return mouseClicked;
    }

    @Override // 
    default boolean mouseReleased(final MouseButtonEvent event) {
        if (event.isLeftMouse() && isDragging()) {
            setDragging(false);
            if (getFocused() != null) {
                return getFocused().mouseReleased(event);
            }
            return false;
        }
        return false;
    }

    @Override // 
    default boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        if (getFocused() != null && isDragging() && event.isLeftMouse()) {
            return getFocused().mouseDragged(event, dx, dy);
        }
        return false;
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    default boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        return getChildAt(x, y).filter(child -> {
            return child.mouseScrolled(x, y, scrollX, scrollY);
        }).isPresent();
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    default boolean keyPressed(final KeyEvent event) {
        return getFocused() != null && getFocused().keyPressed(event);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    default boolean keyReleased(final KeyEvent event) {
        return getFocused() != null && getFocused().keyReleased(event);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    default boolean charTyped(final CharacterEvent event) {
        return getFocused() != null && getFocused().charTyped(event);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    default boolean preeditUpdated(final PreeditEvent event) {
        return getFocused() != null && getFocused().preeditUpdated(event);
    }

    @Override // 
    default ScreenRectangle getBorderForArrowNavigation(final ScreenDirection opposite) {
        GuiEventListener focused = getFocused();
        return focused != null ? focused.getBorderForArrowNavigation(opposite) : super.getBorderForArrowNavigation(opposite);
    }

    @Override // 
    default void setFocused(final boolean focused) {
        if (!focused) {
            setFocused((GuiEventListener) null);
        }
    }

    @Override // 
    default boolean isFocused() {
        return getFocused() != null;
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    default ComponentPath getCurrentFocusPath() {
        GuiEventListener focused = getFocused();
        if (focused != null) {
            return ComponentPath.path(this, focused.getCurrentFocusPath());
        }
        return null;
    }

    @Override // 
    default ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        ComponentPath focusPath;
        GuiEventListener focus = getFocused();
        if (focus != null && (focusPath = focus.nextFocusPath(navigationEvent)) != null) {
            return ComponentPath.path(this, focusPath);
        }
        if (navigationEvent instanceof FocusNavigationEvent.TabNavigation) {
            FocusNavigationEvent.TabNavigation tabNavigation = (FocusNavigationEvent.TabNavigation) navigationEvent;
            return handleTabNavigation(tabNavigation);
        } else if (navigationEvent instanceof FocusNavigationEvent.ArrowNavigation) {
            FocusNavigationEvent.ArrowNavigation arrowNavigation = (FocusNavigationEvent.ArrowNavigation) navigationEvent;
            return handleArrowNavigation(arrowNavigation);
        } else {
            return null;
        }
    }

    private default ComponentPath handleTabNavigation(final FocusNavigationEvent.TabNavigation tabNavigation) {
        int newIndex;
        BooleanSupplier booleanSupplier;
        Supplier<? extends GuiEventListener> supplier;
        boolean forward = tabNavigation.forward();
        GuiEventListener focus = getFocused();
        List<? extends GuiEventListener> sortedChildren = new ArrayList<>(children());
        Collections.sort(sortedChildren, Comparator.comparingInt(child -> {
            return child.getTabOrderGroup();
        }));
        int index = sortedChildren.indexOf(focus);
        if (focus != null && index >= 0) {
            newIndex = index + (forward ? 1 : 0);
        } else if (forward) {
            newIndex = 0;
        } else {
            newIndex = sortedChildren.size();
        }
        ListIterator<? extends GuiEventListener> iterator = sortedChildren.listIterator(newIndex);
        if (forward) {
            Objects.requireNonNull(iterator);
            booleanSupplier = this::hasNext;
        } else {
            Objects.requireNonNull(iterator);
            booleanSupplier = this::hasPrevious;
        }
        BooleanSupplier test = booleanSupplier;
        if (forward) {
            Objects.requireNonNull(iterator);
            supplier = this::next;
        } else {
            Objects.requireNonNull(iterator);
            supplier = this::previous;
        }
        Supplier<? extends GuiEventListener> getter = supplier;
        while (test.getAsBoolean()) {
            GuiEventListener child2 = (GuiEventListener) getter.get();
            ComponentPath focusPath = child2.nextFocusPath(tabNavigation);
            if (focusPath != null) {
                return ComponentPath.path(this, focusPath);
            }
        }
        return null;
    }

    private default ComponentPath handleArrowNavigation(final FocusNavigationEvent.ArrowNavigation arrowNavigation) {
        GuiEventListener focus = getFocused();
        ScreenDirection direction = arrowNavigation.direction();
        if (focus == null) {
            if (arrowNavigation.previousFocus() != null) {
                return ComponentPath.path(this, nextFocusPathInDirection(arrowNavigation.previousFocus(), arrowNavigation.direction(), null, arrowNavigation));
            }
            ScreenRectangle borderRectangle = getBorderForArrowNavigation(direction.getOpposite());
            return ComponentPath.path(this, nextFocusPathInDirection(borderRectangle, direction, null, arrowNavigation));
        }
        ScreenRectangle focusedRectangle = focus.getBorderForArrowNavigation(direction);
        return ComponentPath.path(this, nextFocusPathInDirection(focusedRectangle, arrowNavigation.direction(), focus, arrowNavigation.with(focusedRectangle)));
    }

    private default ComponentPath nextFocusPathInDirection(final ScreenRectangle focusedRectangle, final ScreenDirection direction, final GuiEventListener excluded, final FocusNavigationEvent.ArrowNavigation navigationEvent) {
        ScreenAxis axis = direction.getAxis();
        ScreenAxis otherAxis = axis.orthogonal();
        ScreenDirection positiveDirectionOtherAxis = otherAxis.getPositive();
        int focusedFirstBound = focusedRectangle.getBoundInDirection(direction.getOpposite());
        List<GuiEventListener> potentialChildren = new ArrayList<>();
        for (GuiEventListener child : children()) {
            if (child != excluded) {
                ScreenRectangle childRectangle = child.getRectangle();
                if (childRectangle.overlapsInAxis(focusedRectangle, otherAxis)) {
                    int childFirstBound = childRectangle.getBoundInDirection(direction.getOpposite());
                    if (direction.isAfter(childFirstBound, focusedFirstBound)) {
                        potentialChildren.add(child);
                    } else if (childFirstBound == focusedFirstBound && direction.isAfter(childRectangle.getBoundInDirection(direction), focusedRectangle.getBoundInDirection(direction))) {
                        potentialChildren.add(child);
                    }
                }
            }
        }
        Comparator<GuiEventListener> primaryComparator = Comparator.comparing(child2 -> {
            return Integer.valueOf(child2.getRectangle().getBoundInDirection(direction.getOpposite()));
        }, direction.coordinateValueComparator());
        Comparator<GuiEventListener> secondaryComparator = Comparator.comparing(child3 -> {
            return Integer.valueOf(child3.getRectangle().getBoundInDirection(positiveDirectionOtherAxis.getOpposite()));
        }, positiveDirectionOtherAxis.coordinateValueComparator());
        potentialChildren.sort(primaryComparator.thenComparing(secondaryComparator));
        for (GuiEventListener child4 : potentialChildren) {
            ComponentPath componentPath = child4.nextFocusPath(navigationEvent);
            if (componentPath != null) {
                return componentPath;
            }
        }
        return nextFocusPathVaguelyInDirection(focusedRectangle, direction, excluded, navigationEvent);
    }

    private default ComponentPath nextFocusPathVaguelyInDirection(final ScreenRectangle focusedRectangle, final ScreenDirection direction, final GuiEventListener excluded, final FocusNavigationEvent navigationEvent) {
        ScreenAxis axis = direction.getAxis();
        ScreenAxis otherAxis = axis.orthogonal();
        List<Pair<GuiEventListener, Long>> potentialChildren = new ArrayList<>();
        ScreenPosition focusedSideCenter = ScreenPosition.of(axis, focusedRectangle.getBoundInDirection(direction), focusedRectangle.getCenterInAxis(otherAxis));
        for (GuiEventListener child : children()) {
            if (child != excluded) {
                ScreenRectangle childRectangle = child.getRectangle();
                ScreenPosition childOpposingSideCenter = ScreenPosition.of(axis, childRectangle.getBoundInDirection(direction.getOpposite()), childRectangle.getCenterInAxis(otherAxis));
                if (direction.isAfter(childOpposingSideCenter.getCoordinate(axis), focusedSideCenter.getCoordinate(axis))) {
                    long distanceSquared = Vector2i.distanceSquared(focusedSideCenter.x(), focusedSideCenter.y(), childOpposingSideCenter.x(), childOpposingSideCenter.y());
                    potentialChildren.add(Pair.of(child, Long.valueOf(distanceSquared)));
                }
            }
        }
        potentialChildren.sort(Comparator.comparingDouble((v0) -> {
            return v0.getSecond();
        }));
        for (Pair<GuiEventListener, Long> child2 : potentialChildren) {
            ComponentPath componentPath = ((GuiEventListener) child2.getFirst()).nextFocusPath(navigationEvent);
            if (componentPath != null) {
                return componentPath;
            }
        }
        return null;
    }
}
