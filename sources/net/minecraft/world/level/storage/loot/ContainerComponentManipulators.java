package net.minecraft.world.level.storage.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ItemContainerContents;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/ContainerComponentManipulators.class */
public interface ContainerComponentManipulators {
    public static final ContainerComponentManipulator<ItemContainerContents> CONTAINER = new ContainerComponentManipulator<>(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    public static final ContainerComponentManipulator<BundleContents> BUNDLE_CONTENTS = new ContainerComponentManipulator<>(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
    public static final ContainerComponentManipulator<ChargedProjectiles> CHARGED_PROJECTILES = new ContainerComponentManipulator<>(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
    public static final Map<DataComponentType<?>, ContainerComponentManipulator<?>> ALL_MANIPULATORS = (Map) Stream.of((Object[]) new ContainerComponentManipulator[]{CONTAINER, BUNDLE_CONTENTS, CHARGED_PROJECTILES}).collect(Collectors.toMap((v0) -> {
        return v0.type();
    }, e -> {
        return e;
    }));
    public static final Codec<ContainerComponentManipulator<?>> CODEC = BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec().comapFlatMap(type -> {
        ContainerComponentManipulator<?> manipulator = ALL_MANIPULATORS.get(type);
        return manipulator != null ? DataResult.success(manipulator) : DataResult.error(() -> {
            return "No items in component";
        });
    }, (v0) -> {
        return v0.type();
    });
}
