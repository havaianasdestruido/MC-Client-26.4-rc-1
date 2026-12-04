package net.minecraft.client.gui.screens.dialog;

import java.util.stream.Stream;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.MultiActionDialog;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/MultiButtonDialogScreen.class */
public class MultiButtonDialogScreen extends ButtonListDialogScreen<MultiActionDialog> {
    public MultiButtonDialogScreen(final Screen previousScreen, final MultiActionDialog dialog, final DialogConnectionAccess connectionAccess) {
        super(previousScreen, dialog, connectionAccess);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.dialog.ButtonListDialogScreen
    public Stream<ActionButton> createListActions(final MultiActionDialog dialog, final DialogConnectionAccess connectionAccess) {
        return dialog.actions().stream();
    }
}
