package net.minecraft.client.renderer.texture;

import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureProvider.IntermediaryResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/TextureProvider.class */
public interface TextureProvider<ResourcesType extends IntermediaryResources, HandleType extends TextureHandle> {

    /* loaded from: client (1).jar:net/minecraft/client/renderer/texture/TextureProvider$IntermediaryResources.class */
    public interface IntermediaryResources extends UncheckedAutoCloseable {
    }

    ResourcesType prepareState(ResourceManager resourceManager, Identifier identifier) throws IOException;

    ResourcesType missingState();

    HandleType createTexture(ResourcesType state, Identifier identifier);

    void dumpContents(Identifier identifier, Path outputDirectory, HandleType texture);

    void releaseTexture(HandleType texture);
}
