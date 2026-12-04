package net.minecraft.server.dialog.body;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/dialog/body/DialogBodyTypes.class */
public class DialogBodyTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends DialogBody>> registry) {
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace(DecoratedPotBlockEntity.TAG_ITEM), ItemBody.MAP_CODEC);
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace("plain_message"), PlainMessage.MAP_CODEC);
    }
}
