package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collection;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractCycleButton.class */
public abstract class AbstractCycleButton<Value> extends AbstractButton implements ResettableOptionWidget {
    public static final BooleanSupplier DEFAULT_ALT_LIST_SELECTOR = () -> {
        return Minecraft.getInstance().hasAltDown();
    };
    protected final Supplier<Value> defaultValueSupplier;
    protected final Component name;
    protected int index;
    protected Value value;
    protected final ValueListSupplier<Value> values;
    protected final Function<Value, Component> valueStringifier;
    protected final OnValueChange<Value> onValueChange;
    protected final OptionInstance.TooltipSupplier<Value> tooltipSupplier;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractCycleButton$OnValueChange.class */
    public interface OnValueChange<Value> {
        void onValueChange(AbstractCycleButton<Value> button, Value value);
    }

    public AbstractCycleButton(final int x, final int y, final int width, final int height, final Component name, final int index, final Value value, final Supplier<Value> defaultValueSupplier, final ValueListSupplier<Value> values, final Function<Value, Component> valueStringifier, final OnValueChange<Value> onValueChange, final OptionInstance.TooltipSupplier<Value> tooltipSupplier) {
        super(x, y, width, height, Component.empty());
        this.name = name;
        this.index = index;
        this.defaultValueSupplier = defaultValueSupplier;
        this.value = value;
        this.values = values;
        this.valueStringifier = valueStringifier;
        this.onValueChange = onValueChange;
        this.tooltipSupplier = tooltipSupplier;
    }

    protected void updateTooltip() {
        setTooltip(this.tooltipSupplier.apply(this.value));
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    public void onPress(final InputWithModifiers input) {
        if (input.hasShiftDown()) {
            cycleValue(-1);
        } else {
            cycleValue(1);
        }
    }

    private void cycleValue(final int delta) {
        List<Value> list = this.values.getSelectedList();
        this.index = Mth.positiveModulo(this.index + delta, list.size());
        Value newValue = list.get(this.index);
        updateValue(newValue);
        this.onValueChange.onValueChange(this, newValue);
    }

    protected Value getCycledValue(final int delta) {
        List<Value> list = this.values.getSelectedList();
        return list.get(Mth.positiveModulo(this.index + delta, list.size()));
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        if (scrollY > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            cycleValue(-1);
            return true;
        } else if (scrollY < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            cycleValue(1);
            return true;
        } else {
            return true;
        }
    }

    public void setValue(final Value newValue) {
        List<Value> list = this.values.getSelectedList();
        int newIndex = list.indexOf(newValue);
        if (newIndex != -1) {
            this.index = newIndex;
        }
        updateValue(newValue);
    }

    @Override // net.minecraft.client.gui.components.ResettableOptionWidget
    public void resetValue() {
        setValue(this.defaultValueSupplier.get());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateValue(final Value newValue) {
        Component newMessage = createLabelForValue(newValue);
        setMessage(newMessage);
        this.value = newValue;
        updateTooltip();
    }

    public Value getValue() {
        return this.value;
    }

    protected Component createLabelForValue(final Value newValue) {
        return createFullName(newValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public MutableComponent createFullName(final Value newValue) {
        return CommonComponents.optionNameValue(this.name, this.valueStringifier.apply(newValue));
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, createNarrationMessage());
        if (this.active) {
            Value nextValue = getCycledValue(1);
            Component nextValueText = createLabelForValue(nextValue);
            if (isFocused()) {
                output.add(NarratedElementType.USAGE, Component.translatable("narration.cycle_button.usage.focused", nextValueText));
            } else {
                output.add(NarratedElementType.USAGE, Component.translatable("narration.cycle_button.usage.hovered", nextValueText));
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractCycleButton$Builder.class */
    public static abstract class Builder<Value, B extends Builder<Value, B>> {
        protected final Function<Value, Component> valueStringifier;
        protected final Supplier<Value> defaultValueSupplier;
        protected OptionInstance.TooltipSupplier<Value> tooltipSupplier = obj -> {
            return null;
        };
        protected ValueListSupplier<Value> values = ValueListSupplier.create(ImmutableList.of());

        public Builder(final Function<Value, Component> valueStringifier, final Supplier<Value> defaultValueSupplier) {
            this.valueStringifier = valueStringifier;
            this.defaultValueSupplier = defaultValueSupplier;
        }

        public B withValues(final Collection<Value> values) {
            return withValues(ValueListSupplier.create(values));
        }

        @SafeVarargs
        public final B withValues(final Value... values) {
            return withValues((Collection) ImmutableList.copyOf(values));
        }

        public B withValues(final List<Value> values, final List<Value> altValues) {
            return withValues(ValueListSupplier.create(AbstractCycleButton.DEFAULT_ALT_LIST_SELECTOR, values, altValues));
        }

        public B withValues(final BooleanSupplier altCondition, final List<Value> values, final List<Value> altValues) {
            return withValues(ValueListSupplier.create(altCondition, values, altValues));
        }

        public B withValues(final ValueListSupplier<Value> valueListSupplier) {
            this.values = valueListSupplier;
            return this;
        }

        public B withTooltip(final OptionInstance.TooltipSupplier<Value> tooltipSupplier) {
            this.tooltipSupplier = tooltipSupplier;
            return this;
        }

        public B withTooltip() {
            return withTooltip(value -> {
                return Tooltip.create(this.valueStringifier.apply(value));
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractCycleButton$ValueListSupplier.class */
    public interface ValueListSupplier<Value> {
        List<Value> getSelectedList();

        List<Value> getDefaultList();

        static <Value> ValueListSupplier<Value> create(final Collection<Value> values) {
            final ImmutableList copyOf = ImmutableList.copyOf(values);
            return new ValueListSupplier<Value>() { // from class: net.minecraft.client.gui.components.AbstractCycleButton.ValueListSupplier.1
                @Override // net.minecraft.client.gui.components.AbstractCycleButton.ValueListSupplier
                public List<Value> getSelectedList() {
                    return copyOf;
                }

                @Override // net.minecraft.client.gui.components.AbstractCycleButton.ValueListSupplier
                public List<Value> getDefaultList() {
                    return copyOf;
                }
            };
        }

        static <Value> ValueListSupplier<Value> create(final BooleanSupplier altSelector, final List<Value> defaultList, final List<Value> altList) {
            final ImmutableList copyOf = ImmutableList.copyOf(defaultList);
            final ImmutableList copyOf2 = ImmutableList.copyOf(altList);
            return new ValueListSupplier<Value>() { // from class: net.minecraft.client.gui.components.AbstractCycleButton.ValueListSupplier.2
                @Override // net.minecraft.client.gui.components.AbstractCycleButton.ValueListSupplier
                public List<Value> getSelectedList() {
                    return altSelector.getAsBoolean() ? copyOf2 : copyOf;
                }

                @Override // net.minecraft.client.gui.components.AbstractCycleButton.ValueListSupplier
                public List<Value> getDefaultList() {
                    return copyOf;
                }
            };
        }
    }
}
