package net.minecraft.client.gui.components;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractCycleButton;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/SpriteIconCycleButton.class */
public class SpriteIconCycleButton<Value> extends AbstractCycleButton<Value> {
    private final Function<Value, ScaledWidgetSprites> valueSprite;

    private SpriteIconCycleButton(final int x, final int y, final int width, final int height, final Component name, final int index, final Value value, final Supplier<Value> defaultValueSupplier, final AbstractCycleButton.ValueListSupplier<Value> values, final Function<Value, Component> valueStringifier, final Function<Value, ScaledWidgetSprites> valueSprite, final AbstractCycleButton.OnValueChange<Value> onValueChange, final OptionInstance.TooltipSupplier<Value> tooltipSupplier) {
        super(x, y, width, height, name, index, value, defaultValueSupplier, values, valueStringifier, onValueChange, tooltipSupplier);
        this.valueSprite = valueSprite;
        updateValue(value);
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    protected void extractContents(final GuiGraphicsExtractor graphics) {
        extractDefaultSprite(graphics);
        this.valueSprite.apply(this.value).extractCenteredSprite(this, graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public MutableComponent createNarrationMessage() {
        return wrapDefaultNarrationMessage(this.name);
    }

    public static <Value> Builder<Value> builder(final Component message, final Function<Value, Component> valueStringifier, final Supplier<Value> defaultValueSupplier) {
        return new Builder<>(message, valueStringifier, defaultValueSupplier);
    }

    public static <Value> Builder<Value> builder(final Component message, final Function<Value, Component> valueStringifier, final Value defaultValue) {
        return new Builder<>(message, valueStringifier, () -> {
            return defaultValue;
        });
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/SpriteIconCycleButton$Builder.class */
    public static class Builder<Value> extends AbstractCycleButton.Builder<Value, Builder<Value>> {
        private final Component message;
        private int width;
        private int height;
        private Function<Value, ScaledWidgetSprites> valueSprite;

        public Builder(final Component message, final Function<Value, Component> valueStringifier, final Supplier<Value> defaultValueSupplier) {
            super(valueStringifier, defaultValueSupplier);
            this.width = 150;
            this.height = 20;
            this.message = message;
        }

        public Builder<Value> width(final int width) {
            this.width = width;
            return this;
        }

        public Builder<Value> size(final int width, final int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public Builder<Value> sprite(final Function<Value, ScaledWidgetSprites> valueSprite) {
            this.valueSprite = valueSprite;
            return this;
        }

        public SpriteIconCycleButton<Value> build(final int x, final int y) {
            return build(x, y, abstractCycleButton, obj -> {
            });
        }

        public SpriteIconCycleButton<Value> build(final AbstractCycleButton.OnValueChange<Value> valueChangeListener) {
            return build(0, 0, valueChangeListener);
        }

        public SpriteIconCycleButton<Value> build(final int x, final int y, final AbstractCycleButton.OnValueChange<Value> valueChangeListener) {
            List<Value> values = this.values.getDefaultList();
            if (values.isEmpty()) {
                throw new IllegalStateException("No values for cycle button");
            }
            if (this.valueSprite == null) {
                throw new IllegalStateException("Sprite not set");
            }
            Value initialValue = this.defaultValueSupplier.get();
            int initialIndex = values.indexOf(initialValue);
            return new SpriteIconCycleButton<>(x, y, this.width, this.height, this.message, initialIndex, initialValue, this.defaultValueSupplier, this.values, this.valueStringifier, this.valueSprite, valueChangeListener, this.tooltipSupplier);
        }
    }
}
