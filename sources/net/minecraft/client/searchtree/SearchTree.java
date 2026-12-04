package net.minecraft.client.searchtree;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/searchtree/SearchTree.class */
public interface SearchTree<T> {
    List<T> search(String text);

    static <T> SearchTree<T> empty() {
        return text -> {
            return List.of();
        };
    }

    static <T> SearchTree<T> plainText(final List<T> elements, final Function<T, Stream<String>> idGetter) {
        if (elements.isEmpty()) {
            return empty();
        }
        SuffixArray<T> tree = new SuffixArray<>();
        for (T element : elements) {
            idGetter.apply(element).forEach(elementId -> {
                tree.add(element, elementId.toLowerCase(Locale.ROOT));
            });
        }
        tree.generate();
        Objects.requireNonNull(tree);
        return this::search;
    }
}
