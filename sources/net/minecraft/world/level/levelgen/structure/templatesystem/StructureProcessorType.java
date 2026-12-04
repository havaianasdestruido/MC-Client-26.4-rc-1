package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureProcessorType.class */
public interface StructureProcessorType {
    public static final Codec<StructureProcessor> SINGLE_CODEC = BuiltInRegistries.STRUCTURE_PROCESSOR.byNameCodec().dispatch("processor_type", (v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });
    public static final Codec<StructureProcessorList> LIST_OBJECT_CODEC = SINGLE_CODEC.listOf().xmap(StructureProcessorList::new, (v0) -> {
        return v0.list();
    });
    public static final Codec<StructureProcessorList> DIRECT_CODEC = Codec.withAlternative(LIST_OBJECT_CODEC.fieldOf("processors").codec(), LIST_OBJECT_CODEC);
    public static final Codec<Holder<StructureProcessorList>> LIST_CODEC = RegistryCodecs.holder(Registries.PROCESSOR_LIST, DIRECT_CODEC);
}
