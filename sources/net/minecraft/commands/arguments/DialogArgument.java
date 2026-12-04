package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.dialog.Dialog;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/DialogArgument.class */
public class DialogArgument extends ResourceOrIdArgument.Simple<Dialog> {
    public static final DialogArgument INSTANCE = new DialogArgument();
    public static final SerializableArgument.Type<DialogArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    private DialogArgument() {
        super(Registries.DIALOG, Dialog.DIRECT_CODEC);
    }

    @Override // net.minecraft.commands.arguments.ResourceOrIdArgument.Simple, net.minecraft.commands.arguments.ResourceOrIdArgument, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<DialogArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Holder<Dialog>> dialog() {
        return INSTANCE.toBrigadier();
    }

    public static Holder<Dialog> getDialog(final CommandContext<?> context, final String name) {
        return getResource(context, name);
    }
}
