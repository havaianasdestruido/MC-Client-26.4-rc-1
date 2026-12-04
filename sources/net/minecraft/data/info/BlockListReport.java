package net.minecraft.data.info;

import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;

/* loaded from: client (1).jar:net/minecraft/data/info/BlockListReport.class */
public class BlockListReport implements DataProvider {
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public BlockListReport(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        this.output = output;
        this.registries = registries;
    }

    @Override // net.minecraft.data.DataProvider
    public CompletableFuture<?> run(final CachedOutput cache) {
        Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("blocks.json");
        return this.registries.thenCompose(registries -> {
            JsonObject root = new JsonObject();
            registries.lookupOrThrow((ResourceKey) Registries.BLOCK).listElements().forEach(block -> {
                JsonObject entry = new JsonObject();
                StateDefinition<Block, BlockState> definition = ((Block) block.value()).getStateDefinition();
                if (!definition.getProperties().isEmpty()) {
                    JsonObject properties = new JsonObject();
                    for (Property<?> property : definition.getProperties()) {
                        JsonArray values = new JsonArray();
                        Iterator i$ = property.getPossibleValues().iterator();
                        while (i$.hasNext()) {
                            Comparable<?> value = (Comparable) i$.next();
                            values.add(Util.getPropertyName(property, value));
                        }
                        properties.add(property.getName(), values);
                    }
                    entry.add(StateHolder.PROPERTIES_TAG, properties);
                }
                JsonArray protocol = new JsonArray();
                UnmodifiableIterator it = definition.getPossibleStates().iterator();
                while (it.hasNext()) {
                    BlockState state = (BlockState) it.next();
                    JsonObject stateEntry = new JsonObject();
                    JsonObject properties2 = new JsonObject();
                    for (Property<?> property2 : definition.getProperties()) {
                        properties2.addProperty(property2.getName(), Util.getPropertyName(property2, state.getValue(property2)));
                    }
                    if (!properties2.isEmpty()) {
                        stateEntry.add(StateHolder.PROPERTIES_TAG, properties2);
                    }
                    stateEntry.addProperty("id", Integer.valueOf(Block.getId(state)));
                    if (state == ((Block) block.value()).defaultBlockState()) {
                        stateEntry.addProperty("default", true);
                    }
                    protocol.add(stateEntry);
                }
                entry.add("states", protocol);
                String id = block.getRegisteredName();
                root.add(id, entry);
            });
            return DataProvider.saveStable(cache, root, path);
        });
    }

    @Override // net.minecraft.data.DataProvider
    public final String getName() {
        return "Block List";
    }
}
