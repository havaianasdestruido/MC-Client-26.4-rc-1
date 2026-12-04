package net.minecraft.client.renderer.entity.state;

import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/LlamaRenderState.class */
public class LlamaRenderState extends LivingEntityRenderState {
    public boolean hasChest;
    public boolean isTraderLlama;
    public Llama.Variant variant = Llama.Variant.DEFAULT;
    public ItemStack bodyItem = ItemStack.EMPTY;
}
