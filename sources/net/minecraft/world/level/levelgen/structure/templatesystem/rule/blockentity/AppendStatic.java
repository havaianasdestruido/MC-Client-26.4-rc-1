package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/rule/blockentity/AppendStatic.class */
public class AppendStatic implements RuleBlockEntityModifier {
    public static final MapCodec<AppendStatic> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(CompoundTag.CODEC.fieldOf("data").forGetter(r -> {
            return r.tag;
        })).apply(i, AppendStatic::new);
    });
    private final CompoundTag tag;

    public AppendStatic(final CompoundTag tag) {
        this.tag = tag;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifier
    public CompoundTag apply(final RandomSource random, final CompoundTag existingTag) {
        return existingTag == null ? this.tag.copy() : existingTag.merge(this.tag);
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifier
    public RuleBlockEntityModifierType<?> getType() {
        return RuleBlockEntityModifierType.APPEND_STATIC;
    }
}
