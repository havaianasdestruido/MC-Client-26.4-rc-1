package net.minecraft.client.gui.screens.dialog.body;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.ItemDisplayWidget;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.dialog.body.ItemBody;
import net.minecraft.server.dialog.body.PlainMessage;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/body/DialogBodyHandlers.class */
public class DialogBodyHandlers {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<MapCodec<? extends DialogBody>, DialogBodyHandler<?>> HANDLERS = new HashMap();

    private static <B extends DialogBody> void register(final MapCodec<B> type, final DialogBodyHandler<? super B> handler) {
        HANDLERS.put(type, handler);
    }

    private static <B extends DialogBody> DialogBodyHandler<B> getHandler(final B body) {
        return (DialogBodyHandler<B>) HANDLERS.get(body.mapCodec());
    }

    public static <B extends DialogBody> LayoutElement createBodyElement(final DialogScreen<?> screen, final B body) {
        DialogBodyHandler<B> handler = getHandler(body);
        if (handler == null) {
            LOGGER.warn("Unrecognized dialog body {}", body);
            return null;
        }
        return handler.createControls(screen, body);
    }

    public static void bootstrap() {
        register(PlainMessage.MAP_CODEC, new PlainMessageHandler());
        register(ItemBody.MAP_CODEC, new ItemHandler());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void runActionOnParent(final DialogScreen<?> parent, final Style clickedStyle) {
        ClickEvent clickEvent;
        if (clickedStyle != null && (clickEvent = clickedStyle.getClickEvent()) != null) {
            parent.runAction(Optional.of(clickEvent));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/body/DialogBodyHandlers$PlainMessageHandler.class */
    private static class PlainMessageHandler implements DialogBodyHandler<PlainMessage> {
        private PlainMessageHandler() {
        }

        @Override // net.minecraft.client.gui.screens.dialog.body.DialogBodyHandler
        public /* bridge */ /* synthetic */ LayoutElement createControls(final DialogScreen parent, final PlainMessage message) {
            return createControls2((DialogScreen<?>) parent, message);
        }

        /* renamed from: createControls  reason: avoid collision after fix types in other method */
        public LayoutElement createControls2(final DialogScreen<?> parent, final PlainMessage message) {
            return FocusableTextWidget.builder(message.contents(), parent.getFont()).maxWidth(message.width()).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.NEVER).build().setCentered(true).setComponentClickHandler(style -> {
                DialogBodyHandlers.runActionOnParent(parent, style);
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/body/DialogBodyHandlers$ItemHandler.class */
    private static class ItemHandler implements DialogBodyHandler<ItemBody> {
        private ItemHandler() {
        }

        @Override // net.minecraft.client.gui.screens.dialog.body.DialogBodyHandler
        public /* bridge */ /* synthetic */ LayoutElement createControls(final DialogScreen parent, final ItemBody item) {
            return createControls2((DialogScreen<?>) parent, item);
        }

        /* renamed from: createControls  reason: avoid collision after fix types in other method */
        public LayoutElement createControls2(final DialogScreen<?> parent, final ItemBody item) {
            ItemStack displayStack = item.item().create();
            if (item.description().isPresent()) {
                PlainMessage description = item.description().get();
                LinearLayout layout = LinearLayout.horizontal().spacing(2);
                layout.defaultCellSetting().alignVerticallyMiddle();
                ItemDisplayWidget itemWidget = new ItemDisplayWidget(Minecraft.getInstance(), 0, 0, item.width(), item.height(), CommonComponents.EMPTY, displayStack, item.showDecorations(), item.showTooltip());
                layout.addChild(itemWidget);
                layout.addChild(FocusableTextWidget.builder(description.contents(), parent.getFont()).maxWidth(description.width()).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.NEVER).build().setComponentClickHandler(style -> {
                    DialogBodyHandlers.runActionOnParent(parent, style);
                }));
                return layout;
            }
            return new ItemDisplayWidget(Minecraft.getInstance(), 0, 0, item.width(), item.height(), displayStack.getHoverName(), displayStack, item.showDecorations(), item.showTooltip());
        }
    }
}
