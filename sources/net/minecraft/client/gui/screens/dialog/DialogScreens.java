package net.minecraft.client.gui.screens.dialog;

import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.ConfirmationDialog;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.DialogListDialog;
import net.minecraft.server.dialog.MultiActionDialog;
import net.minecraft.server.dialog.NoticeDialog;
import net.minecraft.server.dialog.ServerLinksDialog;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/DialogScreens.class */
public class DialogScreens {
    private static final Map<MapCodec<? extends Dialog>, Factory<?>> FACTORIES = new HashMap();

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/DialogScreens$Factory.class */
    public interface Factory<T extends Dialog> {
        DialogScreen<T> create(Screen previousScreen, T data, DialogConnectionAccess connectionAccess);
    }

    private static <T extends Dialog> void register(final MapCodec<T> type, final Factory<? super T> factory) {
        FACTORIES.put(type, factory);
    }

    public static <T extends Dialog> DialogScreen<T> createFromData(final T dialog, final Screen previousScreen, final DialogConnectionAccess connectionAccess) {
        Factory<?> factory = FACTORIES.get(dialog.codec());
        if (factory != null) {
            return (DialogScreen<T>) factory.create(previousScreen, dialog, connectionAccess);
        }
        return null;
    }

    public static void bootstrap() {
        register(ConfirmationDialog.MAP_CODEC, (v1, v2, v3) -> {
            return new SimpleDialogScreen(v1, v2, v3);
        });
        register(NoticeDialog.MAP_CODEC, (v1, v2, v3) -> {
            return new SimpleDialogScreen(v1, v2, v3);
        });
        register(DialogListDialog.MAP_CODEC, DialogListDialogScreen::new);
        register(MultiActionDialog.MAP_CODEC, MultiButtonDialogScreen::new);
        register(ServerLinksDialog.MAP_CODEC, ServerLinksDialogScreen::new);
    }
}
