package net.minecraft.server.packs.repository;

import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/server/packs/repository/PackSource.class */
public interface PackSource {
    public static final UnaryOperator<Component> NO_DECORATION = UnaryOperator.identity();
    public static final PackSource DEFAULT = create(NO_DECORATION, true);
    public static final PackSource BUILT_IN = create(decorateWithSource("pack.source.builtin"), true);
    public static final PackSource FEATURE = create(decorateWithSource("pack.source.feature"), false);
    public static final PackSource WORLD = create(decorateWithSource("pack.source.world"), true);
    public static final PackSource SERVER = create(decorateWithSource("pack.source.server"), true);

    Component decorate(final Component packDescription);

    boolean shouldAddAutomatically();

    static PackSource create(final UnaryOperator<Component> decorator, final boolean addAutomatically) {
        return new PackSource() { // from class: net.minecraft.server.packs.repository.PackSource.1
            @Override // net.minecraft.server.packs.repository.PackSource
            public Component decorate(final Component packDescription) {
                return (Component) decorator.apply(packDescription);
            }

            @Override // net.minecraft.server.packs.repository.PackSource
            public boolean shouldAddAutomatically() {
                return addAutomatically;
            }
        };
    }

    private static UnaryOperator<Component> decorateWithSource(final String descriptionId) {
        Component description = Component.translatable(descriptionId);
        return packDescription -> {
            return Component.translatable("pack.nameAndSource", packDescription, description).withStyle(ChatFormatting.GRAY);
        };
    }
}
