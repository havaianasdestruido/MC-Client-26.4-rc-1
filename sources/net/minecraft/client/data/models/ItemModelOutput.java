package net.minecraft.client.data.models;

import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.world.item.Item;

/* loaded from: client (1).jar:net/minecraft/client/data/models/ItemModelOutput.class */
public interface ItemModelOutput {
    void accept(Item item, ItemModel.Unbaked generator, ClientItem.Properties properties);

    void copy(Item donor, Item acceptor);

    default void accept(final Item item, final ItemModel.Unbaked generator) {
        accept(item, generator, ClientItem.Properties.DEFAULT);
    }
}
