package net.minecraft.server.permissions;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionCheck;

/* loaded from: client (1).jar:net/minecraft/server/permissions/PermissionCheckTypes.class */
public class PermissionCheckTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends PermissionCheck>> registry) {
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace("always_pass"), PermissionCheck.AlwaysPass.MAP_CODEC);
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace("require"), PermissionCheck.Require.MAP_CODEC);
    }
}
