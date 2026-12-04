package net.minecraft.world.level.validation;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.ComponentUtils;

/* loaded from: client (1).jar:net/minecraft/world/level/validation/ContentValidationException.class */
public class ContentValidationException extends Exception {
    private final Path path;
    private final List<ForbiddenLinkInfo> entries;

    public ContentValidationException(final Path path, final List<ForbiddenLinkInfo> entries) {
        this.path = path;
        this.entries = entries;
    }

    @Override // java.lang.Throwable
    public String getMessage() {
        return "Failed to validate '" + String.valueOf(this.path) + "'. Found forbidden symlinks: " + ((String) this.entries.stream().map(e -> {
            return String.valueOf(e.link()) + "->" + String.valueOf(e.target()) + (e.isJuction() ? " (Allowing Junctions is not supported)" : LocalTime.ROOT_LOCALE);
        }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT)));
    }

    public List<ForbiddenLinkInfo> getIssues() {
        return this.entries;
    }
}
