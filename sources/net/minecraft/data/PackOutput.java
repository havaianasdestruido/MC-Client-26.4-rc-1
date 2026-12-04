package net.minecraft.data;

import java.nio.file.Path;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/data/PackOutput.class */
public class PackOutput {
    private final Path outputFolder;

    public PackOutput(final Path outputFolder) {
        this.outputFolder = outputFolder;
    }

    public Path getOutputFolder() {
        return this.outputFolder;
    }

    public Path getOutputFolder(final Target target) {
        return getOutputFolder().resolve(target.directory);
    }

    /* loaded from: client (1).jar:net/minecraft/data/PackOutput$Target.class */
    public enum Target {
        DATA_PACK("data"),
        RESOURCE_PACK("assets"),
        REPORTS("reports");
        
        private final String directory;

        Target(final String directory) {
            this.directory = directory;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/data/PackOutput$PathProvider.class */
    public static class PathProvider {
        private final Path root;
        private final String kind;

        private PathProvider(final PackOutput output, final Target target, final String kind) {
            this.root = output.getOutputFolder(target);
            this.kind = kind;
        }

        public Path file(final Identifier element, final String extension) {
            return element.withPath(path -> {
                return this.kind + "/" + path + "." + extension;
            }).resolveAgainst(this.root);
        }

        public Path json(final Identifier element) {
            return element.withPath(path -> {
                return this.kind + "/" + path + ".json";
            }).resolveAgainst(this.root);
        }

        public Path json(final ResourceKey<?> element) {
            return json(element.identifier());
        }
    }

    public PathProvider createPathProvider(final Target target, final String kind) {
        return new PathProvider(this, target, kind);
    }

    public PathProvider createRegistryElementsPathProvider(final ResourceKey<? extends Registry<?>> registryKey) {
        return createPathProvider(Target.DATA_PACK, Registries.elementsDirPath(registryKey));
    }

    public PathProvider createRegistryTagsPathProvider(final ResourceKey<? extends Registry<?>> registryKey) {
        return createPathProvider(Target.DATA_PACK, Registries.tagsDirPath(registryKey));
    }

    public PathProvider createRegistryComponentPathProvider(final ResourceKey<? extends Registry<?>> registryKey) {
        return createPathProvider(Target.REPORTS, Registries.componentsDirPath(registryKey));
    }
}
