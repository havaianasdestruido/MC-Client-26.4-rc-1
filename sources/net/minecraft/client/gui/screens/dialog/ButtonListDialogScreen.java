package net.minecraft.client.gui.screens.dialog;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.ButtonListDialog;
import net.minecraft.server.dialog.Dialog;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/ButtonListDialogScreen.class */
public abstract class ButtonListDialogScreen<T extends ButtonListDialog> extends DialogScreen<T> {
    public static final int FOOTER_MARGIN = 5;

    protected abstract Stream<ActionButton> createListActions(T dialog, DialogConnectionAccess connectionAccess);

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.gui.screens.dialog.DialogScreen
    public /* bridge */ /* synthetic */ void updateHeaderAndFooter(final HeaderAndFooterLayout layout, final DialogControlSet controlSet, final Dialog dialog, final DialogConnectionAccess connectionAccess) {
        updateHeaderAndFooter(layout, controlSet, (DialogControlSet) ((ButtonListDialog) dialog), connectionAccess);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.gui.screens.dialog.DialogScreen
    public /* bridge */ /* synthetic */ void populateBodyElements(final LinearLayout layout, final DialogControlSet controlSet, final Dialog dialog, final DialogConnectionAccess connectionAccess) {
        populateBodyElements(layout, controlSet, (DialogControlSet) ((ButtonListDialog) dialog), connectionAccess);
    }

    public ButtonListDialogScreen(final Screen previousScreen, final T dialog, final DialogConnectionAccess connectionAccess) {
        super(previousScreen, dialog, connectionAccess);
    }

    protected void populateBodyElements(final LinearLayout layout, final DialogControlSet controlSet, final T dialog, final DialogConnectionAccess connectionAccess) {
        super.populateBodyElements(layout, controlSet, (DialogControlSet) dialog, connectionAccess);
        List<Button> buttons = createListActions(dialog, connectionAccess).map(d -> {
            return controlSet.createActionButton(d).build();
        }).toList();
        layout.addChild(packControlsIntoColumns(buttons, dialog.columns()));
    }

    protected void updateHeaderAndFooter(final HeaderAndFooterLayout layout, final DialogControlSet controlSet, final T dialog, final DialogConnectionAccess connectionAccess) {
        super.updateHeaderAndFooter(layout, controlSet, (DialogControlSet) dialog, connectionAccess);
        dialog.exitAction().ifPresentOrElse(exitButton -> {
            layout.addToFooter(controlSet.createActionButton(exitButton).build());
        }, () -> {
            layout.setFooterHeight(5);
        });
    }
}
