package net.minecraft.client.gui.screens.dialog.input;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.input.InputControlHandler;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.dialog.action.Action;
import net.minecraft.server.dialog.input.BooleanInput;
import net.minecraft.server.dialog.input.InputControl;
import net.minecraft.server.dialog.input.NumberRangeInput;
import net.minecraft.server.dialog.input.SingleOptionInput;
import net.minecraft.server.dialog.input.TextInput;
import net.minecraft.util.CommonColors;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/input/InputControlHandlers.class */
public class InputControlHandlers {
    private static final Logger LOGGER = LogUtils.getLogger();
    @VisibleForTesting
    public static final Predicate<String> EMAIL_PREDICATE = Pattern.compile("\\S*\\w@\\w\\S*\\.\\S+").asPredicate();
    private static final Map<MapCodec<? extends InputControl>, InputControlHandler<?>> HANDLERS = new HashMap();

    private static <T extends InputControl> void register(final MapCodec<T> type, final InputControlHandler<? super T> handler) {
        HANDLERS.put(type, handler);
    }

    private static <T extends InputControl> InputControlHandler<T> get(final T inputControl) {
        return (InputControlHandler<T>) HANDLERS.get(inputControl.mapCodec());
    }

    public static <T extends InputControl> void createHandler(final T inputControl, final Screen screen, final InputControlHandler.Output outputConsumer) {
        InputControlHandler<T> handler = get(inputControl);
        if (handler == null) {
            LOGGER.warn("Unrecognized input control {}", inputControl);
        } else {
            handler.addControl(inputControl, screen, outputConsumer);
        }
    }

    public static void bootstrap() {
        register(TextInput.MAP_CODEC, new TextInputHandler());
        register(SingleOptionInput.MAP_CODEC, new SingleOptionHandler());
        register(BooleanInput.MAP_CODEC, new BooleanHandler());
        register(NumberRangeInput.MAP_CODEC, new NumberRangeHandler());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void checkForSignsOfPII(final AbstractWidget widget, final String input) {
        if (EMAIL_PREDICATE.test(input)) {
            if (widget instanceof EditBox) {
                EditBox editBox = (EditBox) widget;
                editBox.setTextColor(CommonColors.RED);
            } else if (widget instanceof MultiLineEditBox) {
                MultiLineEditBox editBox2 = (MultiLineEditBox) widget;
                editBox2.setTextColor(CommonColors.RED);
            }
            MutableComponent tooltip = Component.translatable("menu.custom_screen_info.input.tooltip").withStyle(ChatFormatting.RED);
            widget.setTooltip(Tooltip.create(tooltip));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/input/InputControlHandlers$TextInputHandler.class */
    private static class TextInputHandler implements InputControlHandler<TextInput> {
        private TextInputHandler() {
        }

        @Override // net.minecraft.client.gui.screens.dialog.input.InputControlHandler
        public void addControl(final TextInput input, final Screen screen, final InputControlHandler.Output output) {
            MultiLineEditBox multiLineEditBox;
            Supplier<String> getter;
            Font font = screen.getFont();
            if (input.multiline().isPresent()) {
                TextInput.MultilineOptions multiline = input.multiline().get();
                int computedHeight = multiline.height().orElseGet(() -> {
                    int lineCountToFit = multiline.maxLines().orElse(4).intValue();
                    Objects.requireNonNull(font);
                    return Integer.valueOf(Math.min((9 * lineCountToFit) + 8, 512));
                }).intValue();
                MultiLineEditBox editBox = MultiLineEditBox.builder().build(font, input.width(), computedHeight, input.label());
                editBox.setCharacterLimit(input.maxLength());
                Optional<Integer> maxLines = multiline.maxLines();
                Objects.requireNonNull(editBox);
                maxLines.ifPresent((v1) -> {
                    r1.setLineLimit(v1);
                });
                editBox.setValue(input.initial());
                multiLineEditBox = editBox;
                Objects.requireNonNull(editBox);
                getter = this::getValue;
                editBox.setValueListener(text -> {
                    InputControlHandlers.checkForSignsOfPII(editBox, text);
                });
            } else {
                EditBox editBox2 = new EditBox(font, input.width(), 20, input.label());
                editBox2.setMaxLength(input.maxLength());
                editBox2.setValue(input.initial());
                multiLineEditBox = editBox2;
                Objects.requireNonNull(editBox2);
                getter = this::getValue;
                editBox2.setResponder(text2 -> {
                    InputControlHandlers.checkForSignsOfPII(editBox2, text2);
                });
            }
            LayoutElement wrappedControl = input.labelVisible() ? CommonLayouts.labeledElement(font, multiLineEditBox, input.label()) : multiLineEditBox;
            final Supplier<String> supplier = getter;
            output.accept(wrappedControl, new Action.ValueGetter(this) { // from class: net.minecraft.client.gui.screens.dialog.input.InputControlHandlers.TextInputHandler.1
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public String asTemplateSubstitution() {
                    return StringTag.escapeWithoutQuotes((String) supplier.get());
                }

                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public Tag asTag() {
                    return StringTag.valueOf((String) supplier.get());
                }
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/input/InputControlHandlers$SingleOptionHandler.class */
    private static class SingleOptionHandler implements InputControlHandler<SingleOptionInput> {
        private SingleOptionHandler() {
        }

        @Override // net.minecraft.client.gui.screens.dialog.input.InputControlHandler
        public void addControl(final SingleOptionInput input, final Screen screen, final InputControlHandler.Output output) {
            SingleOptionInput.Entry initial = input.initial().orElse((SingleOptionInput.Entry) input.entries().getFirst());
            CycleButton.Builder<SingleOptionInput.Entry> controlBuilder = CycleButton.builder((v0) -> {
                return v0.displayOrDefault();
            }, initial).withValues(input.entries()).displayState(!input.labelVisible() ? CycleButton.DisplayState.VALUE : CycleButton.DisplayState.NAME_AND_VALUE);
            CycleButton<SingleOptionInput.Entry> control = controlBuilder.create(0, 0, input.width(), 20, input.label());
            output.accept(control, Action.ValueGetter.of(() -> {
                return ((SingleOptionInput.Entry) control.getValue()).id();
            }));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/input/InputControlHandlers$BooleanHandler.class */
    private static class BooleanHandler implements InputControlHandler<BooleanInput> {
        private BooleanHandler() {
        }

        @Override // net.minecraft.client.gui.screens.dialog.input.InputControlHandler
        public void addControl(final BooleanInput input, final Screen screen, final InputControlHandler.Output output) {
            Font font = screen.getFont();
            final Checkbox control = Checkbox.builder(input.label(), font).selected(input.initial()).build();
            output.accept(control, new Action.ValueGetter(this) { // from class: net.minecraft.client.gui.screens.dialog.input.InputControlHandlers.BooleanHandler.1
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public String asTemplateSubstitution() {
                    return control.selected() ? input.onTrue() : input.onFalse();
                }

                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public Tag asTag() {
                    return ByteTag.valueOf(control.selected());
                }
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/input/InputControlHandlers$NumberRangeHandler.class */
    private static class NumberRangeHandler implements InputControlHandler<NumberRangeInput> {
        private NumberRangeHandler() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/input/InputControlHandlers$NumberRangeHandler$SliderImpl.class */
        public static class SliderImpl extends AbstractSliderButton {
            private final NumberRangeInput input;

            private SliderImpl(final NumberRangeInput input, final double initialSliderValue) {
                super(0, 0, input.width(), 20, computeMessage(input, initialSliderValue), initialSliderValue);
                this.input = input;
            }

            @Override // net.minecraft.client.gui.components.AbstractSliderButton
            protected void updateMessage() {
                setMessage(computeMessage(this.input, this.value));
            }

            @Override // net.minecraft.client.gui.components.AbstractSliderButton
            protected void applyValue() {
            }

            public String stringValueToSend() {
                return sliderValueToString(this.input, this.value);
            }

            public float floatValueToSend() {
                return scaledValue(this.input, this.value);
            }

            private static float scaledValue(final NumberRangeInput input, final double sliderValue) {
                return input.rangeInfo().computeScaledValue((float) sliderValue);
            }

            private static String sliderValueToString(final NumberRangeInput input, final double sliderValue) {
                return valueToString(scaledValue(input, sliderValue));
            }

            private static Component computeMessage(final NumberRangeInput input, final double sliderValue) {
                return input.computeLabel(sliderValueToString(input, sliderValue));
            }

            private static String valueToString(final float v) {
                int intV = (int) v;
                if (intV == v) {
                    return Integer.toString(intV);
                }
                return Float.toString(v);
            }
        }

        @Override // net.minecraft.client.gui.screens.dialog.input.InputControlHandler
        public void addControl(final NumberRangeInput input, final Screen screen, final InputControlHandler.Output output) {
            float initialValue = input.rangeInfo().initialSliderValue();
            final SliderImpl control = new SliderImpl(input, initialValue);
            output.accept(control, new Action.ValueGetter(this) { // from class: net.minecraft.client.gui.screens.dialog.input.InputControlHandlers.NumberRangeHandler.1
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public String asTemplateSubstitution() {
                    return control.stringValueToSend();
                }

                @Override // net.minecraft.server.dialog.action.Action.ValueGetter
                public Tag asTag() {
                    return FloatTag.valueOf(control.floatValueToSend());
                }
            });
        }
    }
}
