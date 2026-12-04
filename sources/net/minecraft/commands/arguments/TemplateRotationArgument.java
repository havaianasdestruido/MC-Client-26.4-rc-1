package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.world.level.block.Rotation;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/TemplateRotationArgument.class */
public class TemplateRotationArgument extends StringRepresentableArgument<Rotation> {
    public static final TemplateRotationArgument INSTANCE = new TemplateRotationArgument();
    public static final SerializableArgument.Type<TemplateRotationArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    private TemplateRotationArgument() {
        super(Rotation.CODEC, Rotation::values);
    }

    @Override // net.minecraft.commands.arguments.StringRepresentableArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<TemplateRotationArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Rotation> templateRotation() {
        return INSTANCE.toBrigadier();
    }

    public static Rotation getRotation(final CommandContext<?> context, final String name) {
        return (Rotation) context.getArgument(name, Rotation.class);
    }
}
