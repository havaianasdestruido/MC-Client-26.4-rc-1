package net.minecraft.server.permissions;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;

/* loaded from: client (1).jar:net/minecraft/server/permissions/PermissionTypes.class */
public class PermissionTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends Permission>> registry) {
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace("atom"), Permission.Atom.MAP_CODEC);
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace("command_level"), Permission.HasCommandLevel.MAP_CODEC);
    }
}
