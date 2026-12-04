package net.minecraft.data.structures;

import com.mojang.logging.LogUtils;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.structures.SnbtToNbt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/data/structures/StructureUpdater.class */
public class StructureUpdater implements SnbtToNbt.Filter {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PREFIX = PackType.SERVER_DATA.getDirectory() + "/minecraft/structure/";

    @Override // net.minecraft.data.structures.SnbtToNbt.Filter
    public CompoundTag apply(final String name, final CompoundTag input) {
        if (name.startsWith(PREFIX)) {
            return update(name, input);
        }
        return input;
    }

    public static CompoundTag update(final String name, final CompoundTag tag) {
        int fromVersion = NbtUtils.getDataVersion(tag, 500);
        if (fromVersion < 5116) {
            LOGGER.warn("SNBT Too old, do not forget to update: {} < {}: {}", new Object[]{Integer.valueOf(fromVersion), Integer.valueOf((int) SharedConstants.SNBT_NAG_VERSION), name});
        }
        CompoundTag updated = DataFixTypes.STRUCTURE.updateToCurrentVersion(DataFixers.getDataFixer(), tag, fromVersion);
        StructureTemplate structureTemplate = StructureTemplate.load(BuiltInRegistries.BLOCK, updated);
        return structureTemplate.save(new CompoundTag());
    }
}
