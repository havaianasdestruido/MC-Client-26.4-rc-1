package net.minecraft.world.level.storage.loot.functions;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetNameFunction.class */
public class SetNameFunction extends LootItemConditionalFunction.ContextUser {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<SetNameFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(ComponentSerialization.CODEC.optionalFieldOf(JigsawBlockEntity.NAME).forGetter(f -> {
            return f.name;
        }), LootContext.EntityTarget.CODEC.optionalFieldOf(SpawnData.ENTITY_TAG).forGetter(f2 -> {
            return f2.resolutionContext;
        }), Target.CODEC.optionalFieldOf(JigsawBlockEntity.TARGET, Target.CUSTOM_NAME).forGetter(f3 -> {
            return f3.target;
        }))).apply(i, SetNameFunction::new);
    });
    private final Optional<Component> name;
    private final Optional<LootContext.EntityTarget> resolutionContext;
    private final Target target;

    private SetNameFunction(final Optional<Holder<LootItemCondition>> condition, final Optional<Component> name, final Optional<LootContext.EntityTarget> resolutionContext, final Target target) {
        super(condition);
        this.name = name;
        this.resolutionContext = resolutionContext;
        this.target = target;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.ContextUser, net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetNameFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.LootContextUser
    public Set<ContextKey<?>> getRequiredParams() {
        return (Set) DataFixUtils.orElse(this.resolutionContext.map(target -> {
            return Set.of(target.contextParam());
        }), Set.of());
    }

    public static UnaryOperator<Component> createResolver(final LootContext context, final LootContext.EntityTarget entityTarget) {
        Entity entity;
        if (entityTarget != null && (entity = (Entity) context.getOptional(entityTarget.contextParam())) != null) {
            CommandSourceStack commandSourceStack = entity.createCommandSourceStackForNameResolution(context.getLevel()).withPermission(LevelBasedPermissionSet.GAMEMASTER);
            ResolutionContext resolutionContext = ResolutionContext.create(commandSourceStack);
            return line -> {
                try {
                    return ComponentUtils.resolve(resolutionContext, line);
                } catch (CommandSyntaxException e) {
                    LOGGER.warn("Failed to resolve text component", e);
                    return line;
                }
            };
        }
        return line2 -> {
            return line2;
        };
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        this.name.ifPresent(name -> {
            itemStack.set(this.target.component(), (Component) createResolver(context, this.resolutionContext.orElse(null)).apply(name));
        });
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> setName(final Component value, final Target target) {
        return simpleBuilder(conditions -> {
            return new SetNameFunction(conditions, Optional.of(value), Optional.empty(), target);
        });
    }

    public static LootItemConditionalFunction.Builder<?> setName(final Component value, final Target target, final LootContext.EntityTarget resolutionContext) {
        return simpleBuilder(conditions -> {
            return new SetNameFunction(conditions, Optional.of(value), Optional.of(resolutionContext), target);
        });
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetNameFunction$Target.class */
    public enum Target implements StringRepresentable {
        CUSTOM_NAME("custom_name"),
        ITEM_NAME("item_name");
        
        public static final Codec<Target> CODEC = StringRepresentable.fromEnum(Target::values);
        private final String name;

        Target(final String name) {
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public DataComponentType<Component> component() {
            switch (ordinal()) {
                case 0:
                    return DataComponents.CUSTOM_NAME;
                case 1:
                    return DataComponents.ITEM_NAME;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }
    }
}
