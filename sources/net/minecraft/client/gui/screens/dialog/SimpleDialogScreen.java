package net.minecraft.client.gui.screens.dialog;

import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.SimpleDialog;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/SimpleDialogScreen.class */
public class SimpleDialogScreen<T extends SimpleDialog> extends DialogScreen<T> {
    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.gui.screens.dialog.DialogScreen
    public /* bridge */ /* synthetic */ void updateHeaderAndFooter(final HeaderAndFooterLayout layout, final DialogControlSet controlSet, final Dialog dialog, final DialogConnectionAccess connectionAccess) {
        updateHeaderAndFooter(layout, controlSet, (DialogControlSet) ((SimpleDialog) dialog), connectionAccess);
    }

    public SimpleDialogScreen(final Screen previousScreen, final T dialog, final DialogConnectionAccess connectionAccess) {
        super(previousScreen, dialog, connectionAccess);
    }

    protected void updateHeaderAndFooter(final HeaderAndFooterLayout layout, final DialogControlSet controlSet, final T dialog, final DialogConnectionAccess connectionAccess) {
        super.updateHeaderAndFooter(layout, controlSet, (DialogControlSet) dialog, connectionAccess);
        LinearLayout buttonLayout = LinearLayout.horizontal().spacing(8);
        for (ActionButton action : dialog.mainActions()) {
            buttonLayout.addChild(controlSet.createActionButton(action).build());
        }
        layout.addToFooter(buttonLayout);
    }
}
