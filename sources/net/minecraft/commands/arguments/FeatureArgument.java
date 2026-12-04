package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/FeatureArgument.class */
public class FeatureArgument extends ResourceOrIdArgument.Simple<Feature> {
    public static final FeatureArgument INSTANCE = new FeatureArgument();
    public static final SerializableArgument.Type<FeatureArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    private FeatureArgument() {
        super(Registries.FEATURE, Feature.DIRECT_CODEC);
    }

    @Override // net.minecraft.commands.arguments.ResourceOrIdArgument.Simple, net.minecraft.commands.arguments.ResourceOrIdArgument, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<FeatureArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Holder<Feature>> feature() {
        return INSTANCE.toBrigadier();
    }

    public static Holder<Feature> getFeature(final CommandContext<?> context, final String name) {
        return getResource(context, name);
    }
}
