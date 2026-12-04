package net.minecraft.world.level.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/CommandStorage.class */
public class CommandStorage {
    private static final String COMMAND_STORAGE = "command_storage";
    private final Map<String, Container> namespaces = new HashMap();
    private final SavedDataStorage savedDataStorage;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/CommandStorage$Container.class */
    public static class Container extends SavedData {
        public static final Codec<Container> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.unboundedMap(ExtraCodecs.RESOURCE_PATH_CODEC, CompoundTag.CODEC).fieldOf("contents").forGetter(container -> {
                return container.storage;
            })).apply(i, Container::new);
        });
        private final Map<String, CompoundTag> storage;

        private Container(final Map<String, CompoundTag> storage) {
            this.storage = new HashMap(storage);
        }

        private Container() {
            this(new HashMap());
        }

        public static SavedDataType<Container> type(final String namespace) {
            return new SavedDataType<>(Identifier.fromNamespaceAndPath(namespace, CommandStorage.COMMAND_STORAGE), Container::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
        }

        public CompoundTag get(final String id) {
            CompoundTag result = this.storage.get(id);
            return result != null ? result : new CompoundTag();
        }

        public void put(final String id, final CompoundTag contents) {
            if (contents.isEmpty()) {
                this.storage.remove(id);
            } else {
                this.storage.put(id, contents);
            }
            setDirty();
        }

        public Stream<Identifier> getKeys(final String namespace) {
            return this.storage.keySet().stream().map(p -> {
                return Identifier.fromNamespaceAndPath(namespace, p);
            });
        }
    }

    public CommandStorage(final SavedDataStorage savedDataStorage) {
        this.savedDataStorage = savedDataStorage;
    }

    public CompoundTag get(final Identifier id) {
        Container container = getContainer(id.getNamespace());
        if (container != null) {
            return container.get(id.getPath());
        }
        return new CompoundTag();
    }

    private Container getContainer(final String namespace) {
        Container container = this.namespaces.get(namespace);
        if (container != null) {
            return container;
        }
        Container newContainer = (Container) this.savedDataStorage.get(Container.type(namespace));
        if (newContainer != null) {
            this.namespaces.put(namespace, newContainer);
        }
        return newContainer;
    }

    private Container getOrCreateContainer(final String namespace) {
        Container container = this.namespaces.get(namespace);
        if (container != null) {
            return container;
        }
        Container newContainer = (Container) this.savedDataStorage.computeIfAbsent(Container.type(namespace));
        this.namespaces.put(namespace, newContainer);
        return newContainer;
    }

    public void set(final Identifier id, final CompoundTag contents) {
        getOrCreateContainer(id.getNamespace()).put(id.getPath(), contents);
    }

    public Stream<Identifier> keys() {
        return this.namespaces.entrySet().stream().flatMap(e -> {
            return ((Container) e.getValue()).getKeys((String) e.getKey());
        });
    }
}
