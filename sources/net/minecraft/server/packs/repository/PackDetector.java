package net.minecraft.server.packs.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import net.minecraft.server.packs.PackResources;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraft.world.level.validation.DirectoryValidator;

/* loaded from: client (1).jar:net/minecraft/server/packs/repository/PackDetector.class */
public abstract class PackDetector<T> {
    private final DirectoryValidator validator;

    protected abstract T createZipPack(final Path content) throws IOException;

    protected abstract T createDirectoryPack(final Path content) throws IOException;

    /* JADX INFO: Access modifiers changed from: protected */
    public PackDetector(final DirectoryValidator validator) {
        this.validator = validator;
    }

    public T detectPackResources(final Path content) throws IOException, ContentValidationException {
        Path targetContext = content;
        try {
            BasicFileAttributes attributes = Files.readAttributes(content, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            Path linkTarget = this.validator.validateAndResolveLink(content, attributes);
            if (linkTarget != null) {
                targetContext = linkTarget;
                attributes = Files.readAttributes(targetContext, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            }
            if (attributes.isDirectory()) {
                this.validator.validateKnownDirectory(targetContext);
                if (!Files.isRegularFile(targetContext.resolve(PackResources.PACK_META), new LinkOption[0])) {
                    return null;
                }
                return createDirectoryPack(targetContext);
            } else if (attributes.isRegularFile() && targetContext.getFileName().toString().endsWith(".zip")) {
                return createZipPack(targetContext);
            } else {
                return null;
            }
        } catch (NoSuchFileException e) {
            return null;
        }
    }
}
