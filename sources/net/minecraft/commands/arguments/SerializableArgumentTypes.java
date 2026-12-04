package net.minecraft.commands.arguments;

import com.mojang.serialization.Codec;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.SwizzleArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.level.SpawnData;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/SerializableArgumentTypes.class */
public class SerializableArgumentTypes {
    public static final Codec<SerializableArgument<?>> CODEC = BuiltInRegistries.COMMAND_ARGUMENT_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.codec();
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, SerializableArgument<?>> STREAM_CODEC = ByteBufCodecs.registry(Registries.COMMAND_ARGUMENT_TYPE).dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.streamCodec();
    });

    public static void bootstrap(final WritableRegistry<SerializableArgument.Type<?>> registry) {
        Registry.register((WritableRegistry<? super SerializableArgument.Type<AngleArgument>>) registry, "angle", AngleArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<BlockPosArgument>>) registry, BlockAttachedEntity.TAG_BLOCK_POS, BlockPosArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<BlockPredicateArgument>>) registry, "block_predicate", BlockPredicateArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<BlockStateArgument>>) registry, Display.BlockDisplay.TAG_BLOCK_STATE, BlockStateArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<BooleanArgument>>) registry, "bool", BooleanArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ColumnPosArgument>>) registry, "column_pos", ColumnPosArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ComponentArgument>>) registry, "component", ComponentArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ContextFloatProviderArgument>>) registry, "context_float_provider", ContextFloatProviderArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ContextIntProviderArgument>>) registry, "context_int_provider", ContextIntProviderArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<DialogArgument>>) registry, "dialog", DialogArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<DimensionArgument>>) registry, ChunkRegionIoEvent.Fields.DIMENSION, DimensionArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<DoubleArgument>>) registry, "double", DoubleArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<EntityArgument>>) registry, SpawnData.ENTITY_TAG, EntityArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<EntityAnchorArgument>>) registry, "entity_anchor", EntityAnchorArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<FeatureArgument>>) registry, "feature", FeatureArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<FloatArgument>>) registry, "float", FloatArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<RangeArgument.Floats>>) registry, "float_range", RangeArgument.Floats.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<FunctionArgument>>) registry, "function", FunctionArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<GameProfileArgument>>) registry, "game_profile", GameProfileArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<GameModeArgument>>) registry, "gamemode", GameModeArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<StringArgument.Greedy>>) registry, "greedy_string", StringArgument.Greedy.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<HeightmapTypeArgument>>) registry, "heightmap", HeightmapTypeArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<HexColorArgument>>) registry, "hex_color", HexColorArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<RangeArgument.Ints>>) registry, "int_range", RangeArgument.Ints.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<IntegerArgument>>) registry, "integer", IntegerArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ItemPredicateArgument>>) registry, "item_predicate", ItemPredicateArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<SlotArgument>>) registry, "item_slot", SlotArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<SlotsArgument>>) registry, "item_slots", SlotsArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ItemArgument>>) registry, "item_stack", ItemArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<LongArgument>>) registry, "long", LongArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<LootModifierArgument>>) registry, "loot_modifier", LootModifierArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<LootPredicateArgument>>) registry, "loot_predicate", LootPredicateArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<LootTableArgument>>) registry, "loot_table", LootTableArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<MessageArgument>>) registry, "message", MessageArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<CompoundTagArgument>>) registry, "nbt_compound_tag", CompoundTagArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<NbtPathArgument>>) registry, "nbt_path", NbtPathArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<NbtTagArgument>>) registry, "nbt_tag", NbtTagArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ObjectiveArgument>>) registry, "objective", ObjectiveArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ObjectiveCriteriaArgument>>) registry, "objective_criteria", ObjectiveCriteriaArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<OperationArgument>>) registry, "operation", OperationArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ParticleArgument>>) registry, UnbakedModel.PARTICLE_TEXTURE_REFERENCE, ParticleArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<PatternStringArgument>>) registry, "pattern", PatternStringArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<StringArgument.Quoted>>) registry, "quoted_string", StringArgument.Quoted.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ResourceArgument>>) registry, "resource", ResourceArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<IdentifierArgument>>) registry, "resource_location", IdentifierArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ResourceOrTagArgument>>) registry, "resource_or_tag", ResourceOrTagArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ResourceSelectorArgument>>) registry, "resource_selector", ResourceSelectorArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<RotationArgument>>) registry, "rotation", RotationArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ScoreHolderArgument>>) registry, "score_holder", ScoreHolderArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<ScoreboardSlotArgument>>) registry, "scoreboard_slot", ScoreboardSlotArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<SlotSourceArgument>>) registry, "slot_source", SlotSourceArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<StyleArgument>>) registry, "style", StyleArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<SwingAnimationArgument>>) registry, "swing_animation", SwingAnimationArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<SwizzleArgument>>) registry, "swizzle", SwizzleArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<TeamArgument>>) registry, "team", TeamArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<TeamColorArgument>>) registry, "team_color", TeamColorArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<TemplateMirrorArgument>>) registry, "template_mirror", TemplateMirrorArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<TemplateRotationArgument>>) registry, "template_rotation", TemplateRotationArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<TimeArgument>>) registry, "time", TimeArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<UuidArgument>>) registry, "uuid", UuidArgument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<Vec2Argument>>) registry, "vec2", Vec2Argument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<Vec3Argument>>) registry, "vec3", Vec3Argument.TYPE);
        Registry.register((WritableRegistry<? super SerializableArgument.Type<StringArgument.Word>>) registry, "word", StringArgument.Word.TYPE);
    }
}
