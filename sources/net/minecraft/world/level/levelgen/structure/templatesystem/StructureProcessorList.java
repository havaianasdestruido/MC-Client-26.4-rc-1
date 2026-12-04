package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.List;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureProcessorList.class */
public class StructureProcessorList {
    private final List<StructureProcessor> list;

    public StructureProcessorList(final List<StructureProcessor> list) {
        this.list = list;
    }

    public List<StructureProcessor> list() {
        return this.list;
    }

    public String toString() {
        return "ProcessorList[" + String.valueOf(this.list) + "]";
    }
}
