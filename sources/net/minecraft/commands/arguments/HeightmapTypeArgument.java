package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.Heightmap;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/HeightmapTypeArgument.class */
public class HeightmapTypeArgument extends StringRepresentableArgument<Heightmap.Types> {
    public static final HeightmapTypeArgument INSTANCE = new HeightmapTypeArgument();
    public static final SerializableArgument.Type<HeightmapTypeArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    private static Heightmap.Types[] keptTypes() {
        return (Heightmap.Types[]) Arrays.stream(Heightmap.Types.values()).filter((v0) -> {
            return v0.keepAfterWorldgen();
        }).toArray(x$0 -> {
            return new Heightmap.Types[x$0];
        });
    }

    private HeightmapTypeArgument() {
        super(StringRepresentable.fromEnumWithMapping(HeightmapTypeArgument::keptTypes, s -> {
            return s.toLowerCase(Locale.ROOT);
        }), HeightmapTypeArgument::keptTypes);
    }

    @Override // net.minecraft.commands.arguments.StringRepresentableArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<HeightmapTypeArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Heightmap.Types> heightmap() {
        return INSTANCE.toBrigadier();
    }

    public static Heightmap.Types getHeightmap(final CommandContext<?> context, final String name) {
        return (Heightmap.Types) context.getArgument(name, Heightmap.Types.class);
    }

    @Override // net.minecraft.commands.arguments.StringRepresentableArgument
    protected String convertId(final String id) {
        return id.toLowerCase(Locale.ROOT);
    }
}
