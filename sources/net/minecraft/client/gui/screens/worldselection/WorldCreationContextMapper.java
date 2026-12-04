package net.minecraft.client.gui.screens.worldselection;

import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldCreationContextMapper.class */
public interface WorldCreationContextMapper {
    WorldCreationContext apply(final ReloadableServerResources managers, final LayeredRegistryAccess<RegistryLayer> registries, final DataPackReloadCookie cookie);
}
