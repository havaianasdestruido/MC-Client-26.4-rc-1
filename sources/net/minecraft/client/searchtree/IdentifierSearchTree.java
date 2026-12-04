package net.minecraft.client.searchtree;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/searchtree/IdentifierSearchTree.class */
public interface IdentifierSearchTree<T> {
    List<T> searchNamespace(String namespace);

    List<T> searchPath(String path);

    static <T> IdentifierSearchTree<T> empty() {
        return new IdentifierSearchTree<T>() { // from class: net.minecraft.client.searchtree.IdentifierSearchTree.1
            @Override // net.minecraft.client.searchtree.IdentifierSearchTree
            public List<T> searchNamespace(final String namespace) {
                return List.of();
            }

            @Override // net.minecraft.client.searchtree.IdentifierSearchTree
            public List<T> searchPath(final String path) {
                return List.of();
            }
        };
    }

    static <T> IdentifierSearchTree<T> create(final List<T> elements, final Function<T, Stream<Identifier>> idGetter) {
        if (elements.isEmpty()) {
            return empty();
        }
        final SuffixArray<T> namespaceTree = new SuffixArray<>();
        final SuffixArray<T> pathTree = new SuffixArray<>();
        for (T element : elements) {
            idGetter.apply(element).forEach(elementId -> {
                namespaceTree.add(element, elementId.getNamespace().toLowerCase(Locale.ROOT));
                pathTree.add(element, elementId.getPath().toLowerCase(Locale.ROOT));
            });
        }
        namespaceTree.generate();
        pathTree.generate();
        return new IdentifierSearchTree<T>() { // from class: net.minecraft.client.searchtree.IdentifierSearchTree.2
            @Override // net.minecraft.client.searchtree.IdentifierSearchTree
            public List<T> searchNamespace(final String namespace) {
                return SuffixArray.this.search(namespace);
            }

            @Override // net.minecraft.client.searchtree.IdentifierSearchTree
            public List<T> searchPath(final String path) {
                return pathTree.search(path);
            }
        };
    }
}
