package net.minecraft.server.dialog;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/server/dialog/DialogTypes.class */
public class DialogTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends Dialog>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<NoticeDialog>>) registry, "notice", NoticeDialog.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ServerLinksDialog>>) registry, "server_links", ServerLinksDialog.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DialogListDialog>>) registry, "dialog_list", DialogListDialog.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<MultiActionDialog>>) registry, "multi_action", MultiActionDialog.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ConfirmationDialog>>) registry, "confirmation", ConfirmationDialog.MAP_CODEC);
    }
}
