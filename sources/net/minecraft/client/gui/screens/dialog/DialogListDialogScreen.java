package net.minecraft.client.gui.screens.dialog;

import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.DialogListDialog;
import net.minecraft.server.dialog.action.StaticAction;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/DialogListDialogScreen.class */
public class DialogListDialogScreen extends ButtonListDialogScreen<DialogListDialog> {
    public DialogListDialogScreen(final Screen previousScreen, final DialogListDialog dialog, final DialogConnectionAccess connectionAccess) {
        super(previousScreen, dialog, connectionAccess);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.dialog.ButtonListDialogScreen
    public Stream<ActionButton> createListActions(final DialogListDialog data, final DialogConnectionAccess connectionAccess) {
        return data.dialogs().stream().map(subDialog -> {
            return createDialogClickAction(data, subDialog);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static ActionButton createDialogClickAction(final DialogListDialog data, final Holder<Dialog> subDialog) {
        return new ActionButton(new CommonButtonData(subDialog.value().common().computeExternalTitle(), data.buttonWidth()), Optional.of(new StaticAction(new ClickEvent.ShowDialog(subDialog))));
    }
}
