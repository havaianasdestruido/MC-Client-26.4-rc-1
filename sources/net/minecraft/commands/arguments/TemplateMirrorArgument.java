package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.world.level.block.Mirror;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/TemplateMirrorArgument.class */
public class TemplateMirrorArgument extends StringRepresentableArgument<Mirror> {
    public static final TemplateMirrorArgument INSTANCE = new TemplateMirrorArgument();
    public static final SerializableArgument.Type<TemplateMirrorArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    private TemplateMirrorArgument() {
        super(Mirror.CODEC, Mirror::values);
    }

    @Override // net.minecraft.commands.arguments.StringRepresentableArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<TemplateMirrorArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Mirror> templateMirror() {
        return INSTANCE.toBrigadier();
    }

    public static Mirror getMirror(final CommandContext<?> context, final String name) {
        return (Mirror) context.getArgument(name, Mirror.class);
    }
}
