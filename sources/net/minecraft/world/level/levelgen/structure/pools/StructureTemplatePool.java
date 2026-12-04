package net.minecraft.world.level.levelgen.structure.pools;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.GravityProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/StructureTemplatePool.class */
public class StructureTemplatePool {
    private static final int SIZE_UNSET = Integer.MIN_VALUE;
    private static final MutableObject<Codec<Holder<StructureTemplatePool>>> CODEC_REFERENCE = new MutableObject<>();
    public static final Codec<StructureTemplatePool> DIRECT_CODEC = RecordCodecBuilder.create(i -> {
        return i.group(Codec.lazyInitialized(CODEC_REFERENCE).fieldOf("fallback").forGetter((v0) -> {
            return v0.getFallback();
        }), Codec.mapPair(StructurePoolElement.CODEC.fieldOf("element"), Codec.intRange(1, 150).fieldOf("weight")).codec().listOf().fieldOf("elements").forGetter(p -> {
            return p.rawTemplates;
        })).apply(i, StructureTemplatePool::new);
    });
    public static final Codec<Holder<StructureTemplatePool>> CODEC;
    private final List<Pair<StructurePoolElement, Integer>> rawTemplates;
    private final ObjectArrayList<StructurePoolElement> templates;
    private final Holder<StructureTemplatePool> fallback;
    private int maxSize;

    static {
        Codec holder = RegistryCodecs.holder(Registries.TEMPLATE_POOL, DIRECT_CODEC);
        MutableObject<Codec<Holder<StructureTemplatePool>>> mutableObject = CODEC_REFERENCE;
        Objects.requireNonNull(mutableObject);
        CODEC = (Codec) Util.make(holder, (v1) -> {
            r1.setValue(v1);
        });
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/StructureTemplatePool$Projection.class */
    public enum Projection implements StringRepresentable {
        TERRAIN_MATCHING("terrain_matching", ImmutableList.of(new GravityProcessor(Heightmap.Types.WORLD_SURFACE_WG, -1))),
        RIGID("rigid", ImmutableList.of());
        
        public static final StringRepresentable.EnumCodec<Projection> CODEC = StringRepresentable.fromEnum(Projection::values);
        private final String name;
        private final ImmutableList<StructureProcessor> processors;

        Projection(final String name, final ImmutableList processors) {
            this.name = name;
            this.processors = processors;
        }

        public String getName() {
            return this.name;
        }

        public static Projection byName(final String name) {
            return (Projection) CODEC.byName(name);
        }

        public ImmutableList<StructureProcessor> getProcessors() {
            return this.processors;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }

    public StructureTemplatePool(final Holder<StructureTemplatePool> fallback, final List<Pair<StructurePoolElement, Integer>> templates) {
        this.maxSize = Integer.MIN_VALUE;
        this.rawTemplates = templates;
        this.templates = new ObjectArrayList<>();
        for (Pair<StructurePoolElement, Integer> templateDef : templates) {
            StructurePoolElement element = (StructurePoolElement) templateDef.getFirst();
            for (int i = 0; i < ((Integer) templateDef.getSecond()).intValue(); i++) {
                this.templates.add(element);
            }
        }
        this.fallback = fallback;
    }

    public StructureTemplatePool(final Holder<StructureTemplatePool> fallback, final List<Pair<Function<Projection, ? extends StructurePoolElement>, Integer>> templates, final Projection projection) {
        this.maxSize = Integer.MIN_VALUE;
        this.rawTemplates = new ArrayList();
        this.templates = new ObjectArrayList<>();
        for (Pair<Function<Projection, ? extends StructurePoolElement>, Integer> templateDef : templates) {
            StructurePoolElement element = (StructurePoolElement) ((Function) templateDef.getFirst()).apply(projection);
            this.rawTemplates.add(Pair.of(element, (Integer) templateDef.getSecond()));
            for (int i = 0; i < ((Integer) templateDef.getSecond()).intValue(); i++) {
                this.templates.add(element);
            }
        }
        this.fallback = fallback;
    }

    public int getMaxSize(final StructureTemplateManager manager) {
        if (this.maxSize == Integer.MIN_VALUE) {
            this.maxSize = this.templates.stream().filter(t -> {
                return t != EmptyPoolElement.INSTANCE;
            }).mapToInt(t2 -> {
                return t2.getBoundingBox(manager, BlockPos.ZERO, Rotation.NONE).getYSpan();
            }).max().orElse(0);
        }
        return this.maxSize;
    }

    @VisibleForTesting
    public List<Pair<StructurePoolElement, Integer>> getTemplates() {
        return this.rawTemplates;
    }

    public Holder<StructureTemplatePool> getFallback() {
        return this.fallback;
    }

    public StructurePoolElement getRandomTemplate(final RandomSource random) {
        if (this.templates.isEmpty()) {
            return EmptyPoolElement.INSTANCE;
        }
        return (StructurePoolElement) this.templates.get(random.nextInt(this.templates.size()));
    }

    public List<StructurePoolElement> getShuffledTemplates(final RandomSource random) {
        return Util.shuffledCopy(this.templates, random);
    }

    public int size() {
        return this.templates.size();
    }
}
