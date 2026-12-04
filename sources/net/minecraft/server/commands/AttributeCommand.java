package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.stream.Stream;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/AttributeCommand.class */
public class AttributeCommand {
    private static final DynamicCommandExceptionType ERROR_NOT_LIVING_ENTITY = new DynamicCommandExceptionType(target -> {
        return Component.translatableEscape("commands.attribute.failed.entity", target);
    });
    private static final Dynamic2CommandExceptionType ERROR_NO_SUCH_ATTRIBUTE = new Dynamic2CommandExceptionType(target, attribute -> {
        return Component.translatableEscape("commands.attribute.failed.no_attribute", target, attribute);
    });
    private static final Dynamic3CommandExceptionType ERROR_NO_SUCH_MODIFIER = new Dynamic3CommandExceptionType(target, attribute, modifier -> {
        return Component.translatableEscape("commands.attribute.failed.no_modifier", attribute, target, modifier);
    });
    private static final Dynamic3CommandExceptionType ERROR_MODIFIER_ALREADY_PRESENT = new Dynamic3CommandExceptionType(target, attribute, modifier -> {
        return Component.translatableEscape("commands.attribute.failed.modifier_already_present", modifier, attribute, target);
    });

    private static SuggestionProvider<CommandSourceStack> suggestEntityAttributeModifiers() {
        return SuggestionProviders.serverOnly(server, context, builder -> {
            return SuggestionContext.suggestResource(getAttributeModifierSuggestions(EntityArgument.getSuggestedEntities(server, context, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(context, "attribute")), builder);
        });
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("attribute").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.entity()).then(Commands.argument("attribute", ResourceArgument.resource(Registries.ATTRIBUTE)).then(Commands.literal("get").executes(c -> {
            return getAttributeValue((CommandSourceStack) c.getSource(), EntityArgument.getEntity(c, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c, "attribute"), 1.0d);
        }).then(Commands.argument("scale", DoubleArgument.doubleArg()).executes(c2 -> {
            return getAttributeValue((CommandSourceStack) c2.getSource(), EntityArgument.getEntity(c2, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c2, "attribute"), DoubleArgument.getDouble(c2, "scale"));
        }))).then(Commands.literal("base").then(Commands.literal("set").then(Commands.argument("value", DoubleArgument.doubleArg()).executes(c3 -> {
            return setAttributeBase((CommandSourceStack) c3.getSource(), EntityArgument.getEntity(c3, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c3, "attribute"), DoubleArgument.getDouble(c3, "value"));
        }))).then(Commands.literal("get").executes(c4 -> {
            return getAttributeBase((CommandSourceStack) c4.getSource(), EntityArgument.getEntity(c4, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c4, "attribute"), 1.0d);
        }).then(Commands.argument("scale", DoubleArgument.doubleArg()).executes(c5 -> {
            return getAttributeBase((CommandSourceStack) c5.getSource(), EntityArgument.getEntity(c5, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c5, "attribute"), DoubleArgument.getDouble(c5, "scale"));
        }))).then(Commands.literal("reset").executes(c6 -> {
            return resetAttributeBase((CommandSourceStack) c6.getSource(), EntityArgument.getEntity(c6, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c6, "attribute"));
        }))).then(Commands.literal("modifier").then(Commands.literal("add").then(Commands.argument("id", IdentifierArgument.id()).then(Commands.argument("value", DoubleArgument.doubleArg()).then(Commands.literal("add_value").executes(c7 -> {
            return addModifier((CommandSourceStack) c7.getSource(), EntityArgument.getEntity(c7, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c7, "attribute"), IdentifierArgument.getId(c7, "id"), DoubleArgument.getDouble(c7, "value"), AttributeModifier.Operation.ADD_VALUE);
        })).then(Commands.literal("add_multiplied_base").executes(c8 -> {
            return addModifier((CommandSourceStack) c8.getSource(), EntityArgument.getEntity(c8, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c8, "attribute"), IdentifierArgument.getId(c8, "id"), DoubleArgument.getDouble(c8, "value"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        })).then(Commands.literal("add_multiplied_total").executes(c9 -> {
            return addModifier((CommandSourceStack) c9.getSource(), EntityArgument.getEntity(c9, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c9, "attribute"), IdentifierArgument.getId(c9, "id"), DoubleArgument.getDouble(c9, "value"), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }))))).then(Commands.literal("remove").then(Commands.argument("id", IdentifierArgument.id()).suggests(suggestEntityAttributeModifiers()).executes(c10 -> {
            return removeModifier((CommandSourceStack) c10.getSource(), EntityArgument.getEntity(c10, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c10, "attribute"), IdentifierArgument.getId(c10, "id"));
        }))).then(Commands.literal("value").then(Commands.literal("get").then(Commands.argument("id", IdentifierArgument.id()).suggests(suggestEntityAttributeModifiers()).executes(c11 -> {
            return getAttributeModifier((CommandSourceStack) c11.getSource(), EntityArgument.getEntity(c11, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c11, "attribute"), IdentifierArgument.getId(c11, "id"), 1.0d);
        }).then(Commands.argument("scale", DoubleArgument.doubleArg()).executes(c12 -> {
            return getAttributeModifier((CommandSourceStack) c12.getSource(), EntityArgument.getEntity(c12, JigsawBlockEntity.TARGET), ResourceArgument.getAttribute(c12, "attribute"), IdentifierArgument.getId(c12, "id"), DoubleArgument.getDouble(c12, "scale"));
        })))))))));
    }

    private static AttributeInstance getAttributeInstance(final Entity target, final Holder<Attribute> attribute) throws CommandSyntaxException {
        AttributeInstance attributeInstance = getLivingEntity(target).getAttributes().getInstance(attribute);
        if (attributeInstance == null) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(target.getDisplayName(), getAttributeDescription(attribute));
        }
        return attributeInstance;
    }

    private static LivingEntity getLivingEntity(final Entity target) throws CommandSyntaxException {
        if (!(target instanceof LivingEntity)) {
            throw ERROR_NOT_LIVING_ENTITY.create(target.getDisplayName());
        }
        LivingEntity livingEntity = (LivingEntity) target;
        return livingEntity;
    }

    private static LivingEntity getEntityWithAttribute(final Entity target, final Holder<Attribute> attribute) throws CommandSyntaxException {
        LivingEntity livingEntity = getLivingEntity(target);
        if (!livingEntity.getAttributes().hasAttribute(attribute)) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(target.getDisplayName(), getAttributeDescription(attribute));
        }
        return livingEntity;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getAttributeValue(final CommandSourceStack source, final Entity target, final Holder<Attribute> attribute, final double scale) throws CommandSyntaxException {
        LivingEntity livingEntity = getEntityWithAttribute(target, attribute);
        double result = livingEntity.getAttributeValue(attribute);
        source.sendSuccess(() -> {
            return Component.translatable("commands.attribute.value.get.success", getAttributeDescription(attribute), target.getDisplayName(), Double.valueOf(result));
        }, false);
        return (int) (result * scale);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getAttributeBase(final CommandSourceStack source, final Entity target, final Holder<Attribute> attribute, final double scale) throws CommandSyntaxException {
        LivingEntity livingEntity = getEntityWithAttribute(target, attribute);
        double result = livingEntity.getAttributeBaseValue(attribute);
        source.sendSuccess(() -> {
            return Component.translatable("commands.attribute.base_value.get.success", getAttributeDescription(attribute), target.getDisplayName(), Double.valueOf(result));
        }, false);
        return (int) (result * scale);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getAttributeModifier(final CommandSourceStack source, final Entity target, final Holder<Attribute> attribute, final Identifier id, final double scale) throws CommandSyntaxException {
        LivingEntity livingEntity = getEntityWithAttribute(target, attribute);
        AttributeMap attributes = livingEntity.getAttributes();
        if (!attributes.hasModifier(attribute, id)) {
            throw ERROR_NO_SUCH_MODIFIER.create(target.getDisplayName(), getAttributeDescription(attribute), id);
        }
        double result = attributes.getModifierValue(attribute, id);
        source.sendSuccess(() -> {
            return Component.translatable("commands.attribute.modifier.value.get.success", Component.translationArg(id), getAttributeDescription(attribute), target.getDisplayName(), Double.valueOf(result));
        }, false);
        return (int) (result * scale);
    }

    private static Stream<Identifier> getAttributeModifierSuggestions(final Stream<? extends Entity> targets, final Holder<Attribute> attribute) {
        return targets.flatMap(target -> {
            if (target instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) target;
                return Stream.ofNullable(livingEntity.getAttributes().getInstance(attribute));
            }
            return Stream.empty();
        }).flatMap(attributeInstance -> {
            return attributeInstance.getModifiers().stream();
        }).map((v0) -> {
            return v0.id();
        }).distinct();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setAttributeBase(final CommandSourceStack source, final Entity target, final Holder<Attribute> attribute, final double value) throws CommandSyntaxException {
        getAttributeInstance(target, attribute).setBaseValue(value);
        source.sendSuccess(() -> {
            return Component.translatable("commands.attribute.base_value.set.success", getAttributeDescription(attribute), target.getDisplayName(), Double.valueOf(value));
        }, false);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetAttributeBase(final CommandSourceStack source, final Entity target, final Holder<Attribute> attribute) throws CommandSyntaxException {
        LivingEntity livingTarget = getLivingEntity(target);
        if (!livingTarget.getAttributes().resetBaseValue(attribute)) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(target.getDisplayName(), getAttributeDescription(attribute));
        }
        double value = livingTarget.getAttributeBaseValue(attribute);
        source.sendSuccess(() -> {
            return Component.translatable("commands.attribute.base_value.reset.success", getAttributeDescription(attribute), target.getDisplayName(), Double.valueOf(value));
        }, false);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int addModifier(final CommandSourceStack source, final Entity target, final Holder<Attribute> attribute, final Identifier id, final double value, final AttributeModifier.Operation operation) throws CommandSyntaxException {
        AttributeInstance attributeInstance = getAttributeInstance(target, attribute);
        AttributeModifier modifier = new AttributeModifier(id, value, operation);
        if (attributeInstance.hasModifier(id)) {
            throw ERROR_MODIFIER_ALREADY_PRESENT.create(target.getDisplayName(), getAttributeDescription(attribute), id);
        }
        attributeInstance.addPermanentModifier(modifier);
        source.sendSuccess(() -> {
            return Component.translatable("commands.attribute.modifier.add.success", Component.translationArg(id), getAttributeDescription(attribute), target.getDisplayName());
        }, false);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int removeModifier(final CommandSourceStack source, final Entity target, final Holder<Attribute> attribute, final Identifier id) throws CommandSyntaxException {
        AttributeInstance attributeInstance = getAttributeInstance(target, attribute);
        if (attributeInstance.removeModifier(id)) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.attribute.modifier.remove.success", Component.translationArg(id), getAttributeDescription(attribute), target.getDisplayName());
            }, false);
            return 1;
        }
        throw ERROR_NO_SUCH_MODIFIER.create(target.getDisplayName(), getAttributeDescription(attribute), id);
    }

    private static Component getAttributeDescription(final Holder<Attribute> attribute) {
        return Component.translatable(attribute.value().getDescriptionId());
    }
}
