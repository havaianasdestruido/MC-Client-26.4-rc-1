package net.minecraft.world.level.validation;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/level/validation/DirectoryValidator.class */
public class DirectoryValidator {
    private static final int FILE_ATTRIBUTE_REPARSE_POINT = 1024;
    private static final boolean IS_WINDOWS;
    private final PathMatcher symlinkTargetAllowList;

    static {
        IS_WINDOWS = Util.getPlatform() == Util.OS.WINDOWS;
    }

    public DirectoryValidator(final PathMatcher symlinkTargetAllowList) {
        this.symlinkTargetAllowList = symlinkTargetAllowList;
    }

    public Path validateAndResolveLink(final Path path) throws IOException, ContentValidationException {
        return validateAndResolveLink(path, Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS));
    }

    public Path validateAndResolveLink(final Path path, final BasicFileAttributes attributes) throws IOException, ContentValidationException {
        if (attributes.isSymbolicLink()) {
            Path target = Files.readSymbolicLink(path);
            if (!this.symlinkTargetAllowList.matches(target)) {
                throw new ContentValidationException(path, List.of(new ForbiddenLinkInfo(path, target)));
            }
            return target;
        } else if (IS_WINDOWS && attributes.isOther()) {
            Map<String, Object> dosAttributes = Files.readAttributes(path, "dos:attributes", LinkOption.NOFOLLOW_LINKS);
            int flags = ((Integer) dosAttributes.get(LivingEntity.TAG_ATTRIBUTES)).intValue();
            if ((flags & 1024) != 0) {
                throw new ContentValidationException(path, List.of(new ForbiddenLinkInfo(path, path.toRealPath(new LinkOption[0]), true)));
            }
            return null;
        } else {
            return null;
        }
    }

    public void validateDirectory(Path directory, final boolean allowTopSymlink) throws IOException, ContentValidationException {
        try {
            BasicFileAttributes targetAttributes = Files.readAttributes(directory, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (targetAttributes.isRegularFile()) {
                throw new IOException("Path " + String.valueOf(directory) + " is not a directory");
            }
            if (allowTopSymlink) {
                if (targetAttributes.isSymbolicLink()) {
                    directory = Files.readSymbolicLink(directory);
                }
            } else {
                validateAndResolveLink(directory, targetAttributes);
            }
            validateKnownDirectory(directory);
        } catch (NoSuchFileException e) {
        }
    }

    public void validateKnownDirectory(final Path directory) throws IOException, ContentValidationException {
        final List<ForbiddenLinkInfo> issues = new ArrayList<>();
        Files.walkFileTree(directory, new SimpleFileVisitor<Path>(this) { // from class: net.minecraft.world.level.validation.DirectoryValidator.1
            final /* synthetic */ DirectoryValidator this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            private void validateSymlink(final Path path, final BasicFileAttributes attrs) throws IOException {
                try {
                    this.this$0.validateAndResolveLink(path, attrs);
                } catch (ContentValidationException e) {
                    issues.addAll(e.getIssues());
                }
            }

            @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
            public FileVisitResult preVisitDirectory(final Path dir, final BasicFileAttributes attrs) throws IOException {
                validateSymlink(dir, attrs);
                return super.preVisitDirectory((AnonymousClass1) dir, attrs);
            }

            @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
            public FileVisitResult visitFile(final Path file, final BasicFileAttributes attrs) throws IOException {
                validateSymlink(file, attrs);
                return super.visitFile((AnonymousClass1) file, attrs);
            }
        });
        if (!issues.isEmpty()) {
            throw new ContentValidationException(directory, issues);
        }
    }
}
