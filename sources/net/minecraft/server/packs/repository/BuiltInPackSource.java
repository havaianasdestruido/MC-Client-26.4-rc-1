package net.minecraft.server.packs.repository;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.world.level.validation.DirectoryValidator;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/packs/repository/BuiltInPackSource.class */
public abstract class BuiltInPackSource implements RepositorySource {
    public static final String VANILLA_ID = "vanilla";
    public static final String TESTS_ID = "tests";
    private final PackType packType;
    private final VanillaPackResources vanillaPack;
    private final Identifier packDir;
    private final DirectoryValidator validator;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final KnownPack CORE_PACK_INFO = KnownPack.vanilla("core");

    protected abstract Pack createVanillaPack(final Pack.ResourcesSupplier resources);

    protected abstract Component getPackTitle(String id);

    protected abstract Pack createBuiltinPack(final String id, final Pack.ResourcesSupplier resources, final Component name);

    public BuiltInPackSource(final PackType packType, final VanillaPackResources vanillaPack, final Identifier packDir, final DirectoryValidator validator) {
        this.packType = packType;
        this.vanillaPack = vanillaPack;
        this.packDir = packDir;
        this.validator = validator;
    }

    @Override // net.minecraft.server.packs.repository.RepositorySource
    public void loadPacks(final Consumer<Pack> result) {
        Pack vanilla = createVanillaPack(this.vanillaPack.asResourcesSupplier());
        if (vanilla != null) {
            result.accept(vanilla);
        }
        listBundledPacks(result);
    }

    public VanillaPackResources getVanillaPack() {
        return this.vanillaPack;
    }

    private void listBundledPacks(final Consumer<Pack> packConsumer) {
        Map<String, Function<String, Pack>> discoveredPacks = new HashMap<>();
        Objects.requireNonNull(discoveredPacks);
        populatePackList((v1, v2) -> {
            r1.put(v1, v2);
        });
        discoveredPacks.forEach(id, packSupplier -> {
            Pack pack = (Pack) packSupplier.apply(id);
            if (pack != null) {
                packConsumer.accept(pack);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void populatePackList(final BiConsumer<String, Function<String, Pack>> discoveredPacks) {
        this.vanillaPack.listRawPaths(this.packType, this.packDir, path -> {
            discoverPacksInPath(path, discoveredPacks);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void discoverPacksInPath(final Path targetDir, final BiConsumer<String, Function<String, Pack>> discoveredPacks) {
        if (targetDir != null && Files.isDirectory(targetDir, new LinkOption[0])) {
            try {
                FolderRepositorySource.discoverPacks(targetDir, this.validator, path, resources -> {
                    discoveredPacks.accept(pathToId(path), id -> {
                        return createBuiltinPack(id, resources, getPackTitle(id));
                    });
                });
            } catch (IOException e) {
                LOGGER.warn("Failed to discover packs in {}", targetDir, e);
            }
        }
    }

    private static String pathToId(final Path path) {
        return StringUtils.removeEnd(path.getFileName().toString(), ".zip");
    }
}
