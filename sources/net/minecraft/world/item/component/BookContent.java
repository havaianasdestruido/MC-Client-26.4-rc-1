package net.minecraft.world.item.component;

import java.util.List;
import net.minecraft.server.network.Filterable;

/* loaded from: client (1).jar:net/minecraft/world/item/component/BookContent.class */
public interface BookContent<T, C> {
    List<Filterable<T>> pages();

    C withReplacedPages(List<Filterable<T>> newPages);
}
