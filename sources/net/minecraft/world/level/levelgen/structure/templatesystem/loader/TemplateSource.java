package net.minecraft.world.level.levelgen.structure.templatesystem.loader;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFixer;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/loader/TemplateSource.class */
public abstract class TemplateSource {
    private final DataFixer fixerUpper;
    private final HolderGetter<Block> blockLookup;

    public abstract Optional<StructureTemplate> load(Identifier id);

    public abstract Stream<Identifier> list();

    /* JADX INFO: Access modifiers changed from: protected */
    public TemplateSource(final DataFixer fixerUpper, final HolderGetter<Block> blockLookup) {
        this.fixerUpper = fixerUpper;
        this.blockLookup = blockLookup;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Optional<StructureTemplate> load(final IoSupplier<InputStream> opener, final boolean asText, final Consumer<Throwable> onError) {
        CompoundTag structureTag;
        try {
            InputStream rawInput = opener.get();
            try {
                InputStream input = new FastBufferedInputStream(rawInput);
                try {
                    if (asText) {
                        structureTag = readTextStructure(input);
                    } else {
                        structureTag = readStructure(input);
                    }
                    Optional<StructureTemplate> of = Optional.of(readStructure(structureTag));
                    input.close();
                    if (rawInput != null) {
                        rawInput.close();
                    }
                    return of;
                } catch (Throwable th) {
                    try {
                        input.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (Throwable th3) {
                if (rawInput != null) {
                    try {
                        rawInput.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                }
                throw th3;
            }
        } catch (FileNotFoundException e) {
            return Optional.empty();
        } catch (Throwable e2) {
            onError.accept(e2);
            return Optional.empty();
        }
    }

    private static CompoundTag readStructure(final InputStream input) throws IOException {
        return NbtIo.readCompressed(input, NbtAccounter.unlimitedHeap());
    }

    private static CompoundTag readTextStructure(final InputStream input) throws IOException, CommandSyntaxException {
        Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8);
        try {
            String contents = reader.readAllAsString();
            CompoundTag snbtToStructure = NbtUtils.snbtToStructure(contents);
            reader.close();
            return snbtToStructure;
        } catch (Throwable th) {
            try {
                reader.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private StructureTemplate readStructure(final CompoundTag tag) {
        int version = NbtUtils.getDataVersion(tag, 500);
        return StructureTemplate.load(this.blockLookup, DataFixTypes.STRUCTURE.updateToCurrentVersion(this.fixerUpper, tag, version));
    }
}
