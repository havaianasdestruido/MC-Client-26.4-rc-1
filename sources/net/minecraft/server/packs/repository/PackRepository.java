package net.minecraft.server.packs.repository;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.packs.PackResources;
import net.minecraft.util.Util;
import net.minecraft.world.flag.FeatureFlagSet;

/* loaded from: client (1).jar:net/minecraft/server/packs/repository/PackRepository.class */
public class PackRepository {
    private final Set<RepositorySource> sources;
    private Map<String, Pack> available = ImmutableMap.of();
    private List<Pack> selected = ImmutableList.of();

    public PackRepository(final RepositorySource... sources) {
        this.sources = ImmutableSet.copyOf(sources);
    }

    public static String displayPackList(final Collection<Pack> packs) {
        return (String) packs.stream().map(pack -> {
            return pack.getId() + (pack.getCompatibility().isCompatible() ? LocalTime.ROOT_LOCALE : " (incompatible)");
        }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
    }

    public void reload() {
        List<String> currentlySelectedNames = (List) this.selected.stream().map((v0) -> {
            return v0.getId();
        }).collect(ImmutableList.toImmutableList());
        this.available = discoverAvailable();
        this.selected = rebuildSelected(currentlySelectedNames);
    }

    private Map<String, Pack> discoverAvailable() {
        Map<String, Pack> discovered = new TreeMap<>();
        for (RepositorySource source : this.sources) {
            source.loadPacks(pack -> {
                discovered.put(pack.getId(), pack);
            });
        }
        return ImmutableMap.copyOf(discovered);
    }

    public boolean isAbleToClearAnyPack() {
        List<Pack> newSelected = rebuildSelected(List.of());
        return !this.selected.equals(newSelected);
    }

    public void setSelected(final Collection<String> packs) {
        this.selected = rebuildSelected(packs);
    }

    public boolean addPack(final String packId) {
        Pack pack = this.available.get(packId);
        if (pack != null && !this.selected.contains(pack)) {
            List<Pack> selectedCopy = new ArrayList<>(this.selected);
            selectedCopy.add(pack);
            this.selected = selectedCopy;
            return true;
        }
        return false;
    }

    public boolean removePack(final String packId) {
        Pack pack = this.available.get(packId);
        if (pack != null && this.selected.contains(pack)) {
            List<Pack> selectedCopy = new ArrayList<>(this.selected);
            selectedCopy.remove(pack);
            this.selected = selectedCopy;
            return true;
        }
        return false;
    }

    private List<Pack> rebuildSelected(final Collection<String> selectedNames) {
        List<Pack> selectedAndPresent = (List) getAvailablePacks(selectedNames).collect(Util.toMutableList());
        for (Pack pack : this.available.values()) {
            if (pack.isRequired() && !selectedAndPresent.contains(pack)) {
                pack.getDefaultPosition().insert(selectedAndPresent, pack, (v0) -> {
                    return v0.selectionConfig();
                }, false);
            }
        }
        return ImmutableList.copyOf(selectedAndPresent);
    }

    private Stream<Pack> getAvailablePacks(final Collection<String> ids) {
        Stream<String> stream = ids.stream();
        Map<String, Pack> map = this.available;
        Objects.requireNonNull(map);
        return stream.map((v1) -> {
            return r1.get(v1);
        }).filter((v0) -> {
            return Objects.nonNull(v0);
        });
    }

    public Collection<String> getAvailableIds() {
        return this.available.keySet();
    }

    public Collection<Pack> getAvailablePacks() {
        return this.available.values();
    }

    public Collection<String> getSelectedIds() {
        return (Collection) this.selected.stream().map((v0) -> {
            return v0.getId();
        }).collect(ImmutableSet.toImmutableSet());
    }

    public FeatureFlagSet getRequestedFeatureFlags() {
        return (FeatureFlagSet) getSelectedPacks().stream().map((v0) -> {
            return v0.getRequestedFeatures();
        }).reduce((v0, v1) -> {
            return v0.join(v1);
        }).orElse(FeatureFlagSet.of());
    }

    public Collection<Pack> getSelectedPacks() {
        return this.selected;
    }

    public Pack getPack(final String id) {
        return this.available.get(id);
    }

    public boolean isAvailable(final String id) {
        return this.available.containsKey(id);
    }

    public List<PackResources> openAllSelected() {
        return (List) this.selected.stream().flatMap((v0) -> {
            return v0.open();
        }).collect(ImmutableList.toImmutableList());
    }
}
