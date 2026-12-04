package net.minecraft.util;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.util.DependencySorter.Entry;

/* loaded from: client (1).jar:net/minecraft/util/DependencySorter.class */
public class DependencySorter<K, V extends Entry<K>> {
    private final Map<K, V> contents = new HashMap();

    /* loaded from: client (1).jar:net/minecraft/util/DependencySorter$Entry.class */
    public interface Entry<K> {
        void visitRequiredDependencies(final Consumer<K> output);

        void visitOptionalDependencies(final Consumer<K> output);
    }

    public DependencySorter<K, V> addEntry(final K id, final V value) {
        this.contents.put(id, value);
        return this;
    }

    private void visitDependenciesAndElement(final Multimap<K, K> dependencies, final Set<K> alreadyVisited, final K id, final BiConsumer<K, V> output) {
        if (!alreadyVisited.add(id)) {
            return;
        }
        dependencies.get(id).forEach(dependency -> {
            visitDependenciesAndElement(dependencies, alreadyVisited, dependency, output);
        });
        V current = this.contents.get(id);
        if (current != null) {
            output.accept(id, current);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <K> boolean isCyclic(final Multimap<K, K> directDependencies, final K from, final K to) {
        Collection<K> dependencies = directDependencies.get(to);
        if (dependencies.contains(from)) {
            return true;
        }
        return dependencies.stream().anyMatch(dep -> {
            return isCyclic(directDependencies, from, dep);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <K> void addDependencyIfNotCyclic(final Multimap<K, K> directDependencies, final K from, final K to) {
        if (!isCyclic(directDependencies, from, to)) {
            directDependencies.put(from, to);
        }
    }

    public void orderByDependencies(final BiConsumer<K, V> output) {
        HashMultimap create = HashMultimap.create();
        this.contents.forEach(id, value -> {
            value.visitRequiredDependencies(dep -> {
                addDependencyIfNotCyclic(create, id, dep);
            });
        });
        this.contents.forEach(id2, value2 -> {
            value2.visitOptionalDependencies(dep -> {
                addDependencyIfNotCyclic(create, id2, dep);
            });
        });
        Set<K> alreadyVisited = new HashSet<>();
        this.contents.keySet().forEach(topId -> {
            visitDependenciesAndElement(create, alreadyVisited, topId, output);
        });
    }
}
