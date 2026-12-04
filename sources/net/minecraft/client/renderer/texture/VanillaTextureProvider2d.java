package net.minecraft.client.renderer.texture;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/VanillaTextureProvider2d.class */
public class VanillaTextureProvider2d extends TextureProvider2d {
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.texture.TextureProvider2d, net.minecraft.client.renderer.texture.TextureProvider
    public TextureContents prepareState(final ResourceManager resourceManager, final Identifier identifier) throws IOException {
        return TextureContents.load(Minecraft.getInstance().getVanillaPackResources().asResourceManager(), identifier);
    }
}
