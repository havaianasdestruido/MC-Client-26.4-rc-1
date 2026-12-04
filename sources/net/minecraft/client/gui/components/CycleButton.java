package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractCycleButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/CycleButton.class */
public class CycleButton<Value> extends AbstractCycleButton<Value> {
    private static final List<Boolean> BOOLEAN_OPTIONS = ImmutableList.of(Boolean.TRUE, Boolean.FALSE);
    private final Function<CycleButton<Value>, MutableComponent> narrationProvider;
    private final DisplayState displayState;
    private final SpriteSupplier<Value> spriteSupplier;

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/CycleButton$DisplayState.class */
    public enum DisplayState {
        NAME_AND_VALUE,
        VALUE,
        HIDE
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/CycleButton$SpriteSupplier.class */
    public interface SpriteSupplier<Value> {
        Identifier apply(CycleButton<Value> button, Value value);
    }

    private CycleButton(final int x, final int y, final int width, final int height, final Component name, final int index, final Value value, final Supplier<Value> defaultValueSupplier, final AbstractCycleButton.ValueListSupplier<Value> values, final Function<Value, Component> valueStringifier, final Function<CycleButton<Value>, MutableComponent> narrationProvider, final AbstractCycleButton.OnValueChange<Value> onValueChange, final OptionInstance.TooltipSupplier<Value> tooltipSupplier, final DisplayState displayState, final SpriteSupplier<Value> spriteSupplier) {
        super(x, y, width, height, name, index, value, defaultValueSupplier, values, valueStringifier, onValueChange, tooltipSupplier);
        this.narrationProvider = narrationProvider;
        this.displayState = displayState;
        this.spriteSupplier = spriteSupplier;
        updateValue(value);
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    protected void extractContents(final GuiGraphicsExtractor graphics) {
        Identifier sprite = this.spriteSupplier.apply(this, getValue());
        if (sprite != null) {
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, getX(), getY(), getWidth(), getHeight());
        } else {
            extractDefaultSprite(graphics);
        }
        if (this.displayState != DisplayState.HIDE) {
            extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractCycleButton
    protected Component createLabelForValue(final Value newValue) {
        return this.displayState == DisplayState.NAME_AND_VALUE ? createFullName(newValue) : this.valueStringifier.apply(newValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public MutableComponent createNarrationMessage() {
        return this.narrationProvider.apply(this);
    }

    public MutableComponent createDefaultNarrationMessage() {
        return wrapDefaultNarrationMessage(this.displayState == DisplayState.NAME_AND_VALUE ? getMessage() : createFullName(this.value));
    }

    public static <Value> Builder<Value> builder(final Function<Value, Component> valueStringifier, final Supplier<Value> defaultValueSupplier) {
        return new Builder<>(valueStringifier, defaultValueSupplier);
    }

    public static <Value> Builder<Value> builder(final Function<Value, Component> valueStringifier, final Value defaultValue) {
        return new Builder<>(valueStringifier, () -> {
            return defaultValue;
        });
    }

    public static Builder<Boolean> booleanBuilder(final Component trueText, final Component falseText, final boolean defaultValue) {
        return (Builder) ((Builder<Value>) new Builder(b -> {
            return b == Boolean.TRUE ? trueText : falseText;
        }, () -> {
            return Boolean.valueOf(defaultValue);
        }).withValues(BOOLEAN_OPTIONS));
    }

    public static Builder<Boolean> onOffBuilder(final boolean initialValue) {
        return (Builder) ((Builder<Value>) new Builder(b -> {
            return b == Boolean.TRUE ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
        }, () -> {
            return Boolean.valueOf(initialValue);
        }).withValues(BOOLEAN_OPTIONS));
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/CycleButton$Builder.class */
    public static class Builder<Value> extends AbstractCycleButton.Builder<Value, Builder<Value>> {
        private SpriteSupplier<Value> spriteSupplier;
        private Function<CycleButton<Value>, MutableComponent> narrationProvider;
        private DisplayState displayState;

        public Builder(final Function<Value, Component> valueStringifier, final Supplier<Value> defaultValueSupplier) {
            super(valueStringifier, defaultValueSupplier);
            this.spriteSupplier = cycleButton, obj -> {
                return null;
            };
            this.narrationProvider = (v0) -> {
                return v0.createDefaultNarrationMessage();
            };
            this.displayState = DisplayState.NAME_AND_VALUE;
        }

        public Builder<Value> withCustomNarration(final Function<CycleButton<Value>, MutableComponent> narrationProvider) {
            this.narrationProvider = narrationProvider;
            return this;
        }

        public Builder<Value> withSprite(final SpriteSupplier<Value> spriteSupplier) {
            this.spriteSupplier = spriteSupplier;
            return this;
        }

        public Builder<Value> displayState(final DisplayState state) {
            this.displayState = state;
            return this;
        }

        public Builder<Value> displayOnlyValue() {
            return displayState(DisplayState.VALUE);
        }

        public CycleButton<Value> create(final Component name, final AbstractCycleButton.OnValueChange<Value> valueChangeListener) {
            return create(0, 0, 150, 20, name, valueChangeListener);
        }

        public CycleButton<Value> create(final int x, final int y, final int width, final int height, final Component name) {
            return create(x, y, width, height, name, abstractCycleButton, obj -> {
            });
        }

        public CycleButton<Value> create(final int x, final int y, final int width, final int height, final Component name, final AbstractCycleButton.OnValueChange<Value> valueChangeListener) {
            List<Value> values = this.values.getDefaultList();
            if (values.isEmpty()) {
                throw new IllegalStateException("No values for cycle button");
            }
            Value initialValue = this.defaultValueSupplier.get();
            int initialIndex = values.indexOf(initialValue);
            return new CycleButton<>(x, y, width, height, name, initialIndex, initialValue, this.defaultValueSupplier, this.values, this.valueStringifier, this.narrationProvider, valueChangeListener, this.tooltipSupplier, this.displayState, this.spriteSupplier);
        }
    }
}
