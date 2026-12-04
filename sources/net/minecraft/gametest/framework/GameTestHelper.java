package net.minecraft.gametest.framework;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import io.netty.channel.ChannelHandler;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.LongStream;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestHelper.class */
public class GameTestHelper {
    private final GameTestInfo testInfo;
    private boolean finalCheckAdded;

    public GameTestHelper(final GameTestInfo testInfo) {
        this.testInfo = testInfo;
    }

    public GameTestAssertException assertionException(final Component description) {
        return new GameTestAssertException(description, this.testInfo.getTick());
    }

    public GameTestAssertException assertionException(final String descriptionId, final Object... arguments) {
        return assertionException(Component.translatableEscape(descriptionId, arguments));
    }

    public GameTestAssertPosException assertionException(final BlockPos pos, final Component description) {
        return new GameTestAssertPosException(description, absolutePos(pos), pos, this.testInfo.getTick());
    }

    public GameTestAssertPosException assertionException(final BlockPos pos, final String descriptionId, final Object... arguments) {
        return assertionException(pos, Component.translatableEscape(descriptionId, arguments));
    }

    public ServerLevel getLevel() {
        return this.testInfo.getLevel();
    }

    public BlockState getBlockState(final BlockPos pos) {
        return getLevel().getBlockState(absolutePos(pos));
    }

    public <T extends BlockEntity> T getBlockEntity(final BlockPos pos, final Class<T> type) {
        BlockEntity blockEntity = getLevel().getBlockEntity(absolutePos(pos));
        if (blockEntity == null) {
            throw assertionException(pos, "test.error.missing_block_entity", new Object[0]);
        }
        if (type.isInstance(blockEntity)) {
            return type.cast(blockEntity);
        }
        throw assertionException(pos, "test.error.wrong_block_entity", blockEntity.typeHolder().getRegisteredName());
    }

    public void killAllEntities() {
        killAllEntitiesOfClass(Entity.class);
    }

    public void killAllEntitiesOfClass(final Class<? extends Entity> baseClass) {
        AABB bounds = getBounds();
        List<? extends Entity> entities = getLevel().getEntitiesOfClass(baseClass, bounds.inflate(1.0d), GameTestHelper::isNonPlayerEntity);
        entities.forEach(entity -> {
            entity.kill(getLevel());
        });
    }

    public ItemEntity spawnItem(final Item item, final Vec3 pos) {
        ServerLevel level = getLevel();
        Vec3 absoluteVec = absoluteVec(pos);
        ItemEntity itemEntity = new ItemEntity(level, absoluteVec.x, absoluteVec.y, absoluteVec.z, new ItemStack(item, 1));
        itemEntity.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(itemEntity);
        return itemEntity;
    }

    public ItemEntity spawnItem(final Item item, final float x, final float y, final float z) {
        return spawnItem(item, new Vec3(x, y, z));
    }

    public ItemEntity spawnItem(final Item item, final BlockPos pos) {
        return spawnItem(item, pos.getX(), pos.getY(), pos.getZ());
    }

    public void despawnItem(final BlockPos pos, final double distance) {
        BlockPos absolutePos = absolutePos(pos);
        List<ItemEntity> despawnItem = getLevel().getEntities(EntityTypes.ITEM, new AABB(absolutePos).inflate(distance), (v0) -> {
            return v0.isAlive();
        });
        for (ItemEntity entity : despawnItem) {
            entity.remove(Entity.RemovalReason.KILLED);
        }
    }

    public <E extends Entity> E spawn(final EntityType<E> entityType, final BlockPos pos) {
        return (E) spawn(entityType, Vec3.atBottomCenterOf(pos));
    }

    public <E extends Entity> List<E> spawn(final EntityType<E> entityType, final BlockPos pos, final int amount) {
        return spawn(entityType, Vec3.atBottomCenterOf(pos), amount);
    }

    public <E extends Entity> List<E> spawn(final EntityType<E> entityType, final Vec3 pos, final int amount) {
        return spawnEntity(entityType, pos).spawn(amount);
    }

    public <E extends Entity> E spawn(final EntityType<E> entityType, final Vec3 pos) {
        return (E) spawn(entityType, pos, (EntitySpawnReason) null);
    }

    public <E extends Mob> E spawn(final EntityType<E> entityType, final double x, final double y, final double z, final EntitySpawnReason entitySpawnReason) {
        return (E) spawn(entityType, new Vec3(x, y, z), entitySpawnReason);
    }

    public <E extends Entity> E spawn(final EntityType<E> entityType, final BlockPos pos, final EntitySpawnReason spawnReason) {
        return spawnEntity(entityType, pos).spawnReason(spawnReason).spawn();
    }

    public <E extends Entity> E spawn(final EntityType<E> entityType, final Vec3 pos, final EntitySpawnReason spawnReason) {
        return spawnEntity(entityType, pos).spawnReason(spawnReason).spawn();
    }

    public <E extends Entity> GameTestEntityBuilder<E> spawnEntity(final EntityType<E> entityType, final Vec3 position) {
        return new GameTestEntityBuilder<>(this, entityType, position);
    }

    public <E extends Entity> GameTestEntityBuilder<E> spawnEntity(final EntityType<E> entityType, final BlockPos position) {
        return spawnEntity(entityType, Vec3.atBottomCenterOf(position));
    }

    public <E extends Entity> GameTestEntityBuilder<E> spawnEntity(final EntityType<E> entityType, final int x, final int y, final int z) {
        return spawnEntity(entityType, new BlockPos(x, y, z));
    }

    public <E extends Entity> GameTestEntityBuilder<E> spawnEntity(final EntityType<E> entityType, final float x, final float y, final float z) {
        return spawnEntity(entityType, new Vec3(x, y, z));
    }

    public <E extends Mob> GameTestMobBuilder<E> spawnMob(final EntityType<E> entityType, final Vec3 position) {
        return new GameTestMobBuilder<>(this, entityType, position);
    }

    public <E extends Mob> GameTestMobBuilder<E> spawnMob(final EntityType<E> entityType, final BlockPos position) {
        return spawnMob(entityType, Vec3.atBottomCenterOf(position));
    }

    public <E extends Mob> GameTestMobBuilder<E> spawnMob(final EntityType<E> entityType, final int x, final int y, final int z) {
        return spawnMob(entityType, new BlockPos(x, y, z));
    }

    public <E extends Mob> GameTestMobBuilder<E> spawnMob(final EntityType<E> entityType, final float x, final float y, final float z) {
        return spawnMob(entityType, new Vec3(x, y, z));
    }

    public void hurt(final Entity entity, final DamageSource source, final float damage) {
        entity.hurtServer(getLevel(), source, damage);
    }

    public void kill(final Entity entity) {
        entity.kill(getLevel());
    }

    public void discard(final Entity entity) {
        entity.discard();
    }

    public <E extends Entity> E findOneEntity(final EntityType<E> entityType) {
        return (E) findClosestEntity(entityType, 0, 0, 0, 2.147483647E9d);
    }

    public <E extends Entity> E findClosestEntity(final EntityType<E> entityType, final int x, final int y, final int z, final double distance) {
        List<E> entities = findEntities(entityType, x, y, z, distance);
        if (entities.isEmpty()) {
            throw assertionException("test.error.expected_entity_around", entityType.getDescription(), Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
        }
        if (entities.size() > 1) {
            throw assertionException("test.error.too_many_entities", entityType.toShortString(), Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z), Integer.valueOf(entities.size()));
        }
        Vec3 center = absoluteVec(new Vec3(x, y, z));
        entities.sort(e1, e2 -> {
            double d1 = e1.position().distanceTo(center);
            double d2 = e2.position().distanceTo(center);
            return Double.compare(d1, d2);
        });
        return entities.get(0);
    }

    public <E extends Entity> List<E> findEntities(final EntityType<E> entityType, final int x, final int y, final int z, final double distance) {
        return findEntities(entityType, Vec3.atBottomCenterOf(new BlockPos(x, y, z)), distance);
    }

    public <E extends Entity> List<E> findEntities(final EntityType<E> entityType, final Vec3 pos, final double distance) {
        ServerLevel level = getLevel();
        Vec3 absoluteVec = absoluteVec(pos);
        AABB structureBounds = this.testInfo.getStructureBounds();
        AABB containedBounds = new AABB(absoluteVec.add(-distance, -distance, -distance), absoluteVec.add(distance, distance, distance));
        return level.getEntities(entityType, structureBounds, e -> {
            return e.getBoundingBox().intersects(containedBounds) && e.isAlive();
        });
    }

    public <E extends Entity> E spawn(final EntityType<E> entityType, final int x, final int y, final int z) {
        return (E) spawn(entityType, new BlockPos(x, y, z));
    }

    public <E extends Entity> E spawn(final EntityType<E> entityType, final float x, final float y, final float z) {
        return (E) spawn(entityType, new Vec3(x, y, z));
    }

    public <E extends Mob> E spawnWithNoFreeWill(final EntityType<E> entityType, final BlockPos pos) {
        return spawnMob(entityType, pos).withNoFreeWill().spawn();
    }

    public <E extends Mob> E spawnWithNoFreeWill(final EntityType<E> entityType, final BlockPos pos, final EntitySpawnReason spawnReason) {
        return (E) spawnMob(entityType, pos).withNoFreeWill().spawnReason(spawnReason).spawn();
    }

    public <E extends Mob> E spawnWithNoFreeWill(final EntityType<E> entityType, final int x, final int y, final int z) {
        return (E) spawnWithNoFreeWill(entityType, new BlockPos(x, y, z));
    }

    public <E extends Mob> E spawnWithNoFreeWill(final EntityType<E> entityType, final Vec3 pos) {
        E entity = (E) spawn(entityType, pos);
        entity.removeFreeWill();
        return entity;
    }

    public <E extends Mob> E spawnWithNoFreeWill(final EntityType<E> entityType, final float x, final float y, final float z) {
        return (E) spawnWithNoFreeWill(entityType, new Vec3(x, y, z));
    }

    public void moveTo(final Entity entity, final float x, final float y, final float z) {
        moveTo(entity, new Vec3(x, y, z));
    }

    public void moveTo(final Entity entity, final BlockPos pos) {
        moveTo(entity, Vec3.atBottomCenterOf(pos));
    }

    public void moveTo(final Entity entity, final Vec3 pos) {
        Vec3 absoluteVec = absoluteVec(pos);
        entity.snapTo(absoluteVec.x, absoluteVec.y, absoluteVec.z, entity.getYRot(), entity.getXRot());
    }

    public GameTestSequence walkTo(final Mob mob, final BlockPos targetPos, final float speedModifier) {
        return startSequence().thenExecuteAfter(2, () -> {
            Path path = mob.getNavigation().createPath(absolutePos(targetPos), 0);
            mob.getNavigation().moveTo(path, speedModifier);
        });
    }

    public void pressButton(final int x, final int y, final int z) {
        pressButton(new BlockPos(x, y, z));
    }

    public void pressButton(final BlockPos buttonPos) {
        assertBlockTag(BlockTags.BUTTONS, buttonPos);
        BlockPos absolutePos = absolutePos(buttonPos);
        BlockState blockState = getLevel().getBlockState(absolutePos);
        ButtonBlock buttonBlock = (ButtonBlock) blockState.getBlock();
        buttonBlock.press(blockState, getLevel(), absolutePos, null);
    }

    public void useBlock(final BlockPos relativePos) {
        useBlock(relativePos, makeMockPlayer(GameType.CREATIVE));
    }

    public void useBlock(final BlockPos relativePos, final Player player) {
        BlockPos absolutePos = absolutePos(relativePos);
        useBlock(relativePos, player, new BlockHitResult(Vec3.atCenterOf(absolutePos), Direction.NORTH, absolutePos, true));
    }

    public void useBlock(final BlockPos relativePos, final Player player, final BlockHitResult hitResult) {
        BlockPos absolutePos = absolutePos(relativePos);
        BlockState blockState = getLevel().getBlockState(absolutePos);
        InteractionHand hand = InteractionHand.MAIN_HAND;
        InteractionResult itemInteractionResult = blockState.useItemOn(player.getItemInHand(hand), getLevel(), player, hand, hitResult);
        if (itemInteractionResult.consumesAction()) {
            return;
        }
        if ((itemInteractionResult instanceof InteractionResult.TryEmptyHandInteraction) && blockState.useWithoutItem(getLevel(), player, hitResult).consumesAction()) {
            return;
        }
        UseOnContext context = new UseOnContext(player, hand, hitResult);
        player.getItemInHand(hand).useOn(context);
    }

    public LivingEntity makeAboutToDrown(final LivingEntity entity) {
        entity.setAirSupply(0);
        entity.setHealth(0.25f);
        return entity;
    }

    public LivingEntity withLowHealth(final LivingEntity entity) {
        entity.setHealth(0.25f);
        return entity;
    }

    public Player makeMockPlayer(final GameType gameType) {
        return new Player(this, getLevel(), new GameProfile(UUID.randomUUID(), "test-mock-player")) { // from class: net.minecraft.gametest.framework.GameTestHelper.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.entity.player.Player
            public GameType gameMode() {
                return gameType;
            }

            @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.Entity
            public boolean isClientAuthoritative() {
                return false;
            }

            @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
            public void tick() {
                super.tick();
                Gizmos.cuboid(getBoundingBox(), GizmoStyle.stroke(-1));
            }
        };
    }

    public Player makeMockServerPlayer(final GameType gameType) {
        ServerPlayer serverPlayer = new ServerPlayer(this, getLevel().getServer(), getLevel(), new GameProfile(UUID.randomUUID(), "test-mock-player"), ClientInformation.createDefault()) { // from class: net.minecraft.gametest.framework.GameTestHelper.2
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.server.level.ServerPlayer, net.minecraft.world.entity.player.Player
            public GameType gameMode() {
                return gameType;
            }

            @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.Entity
            public boolean isClientAuthoritative() {
                return false;
            }
        };
        gameType.updatePlayerAbilities(serverPlayer.getAbilities());
        return serverPlayer;
    }

    public void rotateEntityWithTest(final Entity entity) {
        float yRot = getTestRotation().rotate(Direction.SOUTH).toYRot();
        entity.setYRot(yRot);
    }

    @Deprecated(forRemoval = true)
    public ServerPlayer makeMockServerPlayerInLevel() {
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-mock-player"), false);
        ServerPlayer player = new ServerPlayer(this, getLevel().getServer(), getLevel(), cookie.gameProfile(), cookie.clientInformation()) { // from class: net.minecraft.gametest.framework.GameTestHelper.3
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.server.level.ServerPlayer, net.minecraft.world.entity.player.Player
            public GameType gameMode() {
                return GameType.CREATIVE;
            }
        };
        ChannelHandler connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(new ChannelHandler[]{connection});
        getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        return player;
    }

    public void pullLever(final int x, final int y, final int z) {
        pullLever(new BlockPos(x, y, z));
    }

    public void pullLever(final BlockPos leverPos) {
        assertBlockPresent(Blocks.LEVER, leverPos);
        BlockPos absolutePos = absolutePos(leverPos);
        BlockState blockState = getLevel().getBlockState(absolutePos);
        LeverBlock leverBlock = (LeverBlock) blockState.getBlock();
        leverBlock.pull(blockState, getLevel(), absolutePos, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestHelper$TestBlockPlaceContext.class */
    public class TestBlockPlaceContext extends BlockPlaceContext {
        private final Direction placeDirection;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TestBlockPlaceContext(final GameTestHelper this$0, final Level level, final InteractionHand hand, final ItemStack itemStackInHand, final BlockHitResult hitResult, final Direction placeDirection) {
            super(level, null, hand, itemStackInHand, hitResult);
            Objects.requireNonNull(this$0);
            this.placeDirection = placeDirection;
        }

        @Override // net.minecraft.world.item.context.BlockPlaceContext
        public Direction getNearestLookingDirection() {
            return this.placeDirection;
        }

        @Override // net.minecraft.world.item.context.BlockPlaceContext
        public Direction[] getNearestLookingDirections() {
            Direction[] directions = Direction.values();
            Arrays.sort(directions, Comparator.comparingDouble(d -> {
                return d.getUnitVec3().distanceTo(this.placeDirection.getUnitVec3());
            }));
            return directions;
        }
    }

    public void placeBlock(final BlockPos relativePos, final Block block, final Direction relativePlaceDirection) {
        BlockPos pos = absolutePos(relativePos);
        Direction placeDirection = getAbsoluteDirection(relativePlaceDirection);
        Item item = block.asItem();
        if (item instanceof BlockItem) {
            BlockItem blockItem = (BlockItem) item;
            BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.DOWN, pos, true);
            BlockPlaceContext context = new TestBlockPlaceContext(this, getLevel(), InteractionHand.MAIN_HAND, item.getDefaultInstance(), hitResult, placeDirection);
            blockItem.place(context);
            return;
        }
        fail(Component.translatable("test.error.not_a_block_item"));
    }

    public void placeBlock(final int x, final int y, final int z, final Block block, final Direction placeDirection) {
        placeBlock(new BlockPos(x, y, z), block, placeDirection);
    }

    public void pulseRedstone(final BlockPos pos, final long duration) {
        setBlock(pos, Blocks.REDSTONE_BLOCK);
        runAfterDelay(duration, () -> {
            setBlock(pos, Blocks.AIR);
        });
    }

    public void destroyBlock(final BlockPos pos) {
        getLevel().destroyBlock(absolutePos(pos), false, null);
    }

    public void setBlock(final int x, final int y, final int z, final Block block) {
        setBlock(new BlockPos(x, y, z), block);
    }

    public void setBlock(final int x, final int y, final int z, final BlockState state) {
        setBlock(new BlockPos(x, y, z), state);
    }

    public void setBlock(final BlockPos blockPos, final Block block) {
        setBlock(blockPos, block.defaultBlockState());
    }

    public void setBlock(final BlockPos blockPos, final Block block, final int flags) {
        setBlock(blockPos, block.defaultBlockState(), flags);
    }

    public void setBlock(final BlockPos blockPos, final BlockState state) {
        setBlock(blockPos, state, 3);
    }

    public void setBlock(final BlockPos blockPos, final BlockState state, final int flags) {
        getLevel().setBlock(absolutePos(blockPos), state, flags);
    }

    public void setBlock(final BlockPos blockPos, final Block block, final Direction direction) {
        setBlock(blockPos, block.defaultBlockState(), direction);
    }

    public void setBlock(final BlockPos blockPos, final BlockState blockState, final Direction direction) {
        BlockState state = blockState.trySetValue(HorizontalDirectionalBlock.FACING, direction).trySetValue(BlockStateProperties.FACING, direction);
        getLevel().setBlockAndUpdate(absolutePos(blockPos), state);
    }

    public void placeAt(final Player player, final ItemStack blockStack, final BlockPos pos, final Direction face) {
        BlockPos absolute = absolutePos(pos.relative(face));
        BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(absolute), face, absolute, false);
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND, hitResult);
        blockStack.useOn(context);
    }

    public void useItemOnBlock(final Player player, final Item item, final BlockPos pos) {
        Vec3 playerStandPos = absoluteVec(Vec3.atBottomCenterOf(pos));
        Vec3 playerLookPos = absoluteVec(Vec3.atCenterOf(pos));
        player.setPos(playerStandPos.x, playerStandPos.y, playerStandPos.z);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, playerLookPos);
        item.use(getLevel(), player, InteractionHand.MAIN_HAND);
    }

    public void assertBlockPresent(final Block blockType, final int x, final int y, final int z) {
        assertBlockPresent(blockType, new BlockPos(x, y, z));
    }

    public void assertBlockPresent(final Block blockType, final BlockPos pos) {
        BlockState state = getBlockState(pos);
        assertBlock(pos, block -> {
            return state.is((BlockState) blockType);
        }, block2 -> {
            return Component.translatable("test.error.expected_block", blockType.getName(), block2.getName());
        });
    }

    public void assertBlockPresent(final Block blockType, final BlockPos from, final BlockPos to) {
        boolean foundBlock = BlockPos.betweenClosedStream(from, to).anyMatch(pos -> {
            return getBlockState(pos).is((BlockState) blockType);
        });
        if (!foundBlock) {
            throw assertionException(from, Component.translatable("test.error.expected_block_present", blockType.getName()));
        }
    }

    public void assertBlockPresent(final Block blockType) {
        AABB aabb = getRelativeBounds().contract(1.0d, 1.0d, 1.0d);
        boolean foundBlock = BlockPos.MutableBlockPos.betweenClosedStream(aabb).anyMatch(blockPos -> {
            return getBlockState(blockPos).is((BlockState) blockType);
        });
        if (!foundBlock) {
            throw assertionException(Component.translatable("test.error.expected_block_present", blockType.getName()));
        }
    }

    public void assertBlockNotPresent(final Block blockType, final int x, final int y, final int z) {
        assertBlockNotPresent(blockType, new BlockPos(x, y, z));
    }

    public void assertBlockNotPresent(final Block blockType, final BlockPos from, final BlockPos to) {
        boolean foundBlock = BlockPos.betweenClosedStream(from, to).anyMatch(pos -> {
            return getBlockState(pos).is((BlockState) blockType);
        });
        if (foundBlock) {
            throw assertionException(from, Component.translatable("test.error.unexpected_block", blockType.getName()));
        }
    }

    public void assertBlockNotPresent(final Block blockType, final BlockPos pos) {
        assertBlock(pos, block -> {
            return !getBlockState(pos).is((BlockState) blockType);
        }, block2 -> {
            return Component.translatable("test.error.unexpected_block", blockType.getName());
        });
    }

    public void assertBlockTag(final TagKey<Block> tag, final BlockPos pos) {
        assertBlockState(pos, state -> {
            return state.is(tag);
        }, state2 -> {
            return Component.translatable("test.error.expected_block_tag", Component.translationArg(tag.location()), state2.getBlock().getName());
        });
    }

    public void succeedWhenBlockPresent(final Block block, final int x, final int y, final int z) {
        succeedWhenBlockPresent(block, new BlockPos(x, y, z));
    }

    public void succeedWhenBlockPresent(final Block block, final BlockPos pos) {
        succeedWhen(() -> {
            assertBlockPresent(block, pos);
        });
    }

    public void assertBlock(final BlockPos pos, final Predicate<Block> predicate, final Function<Block, Component> errorMessage) {
        assertBlockState(pos, blockState -> {
            return predicate.test(blockState.getBlock());
        }, state -> {
            return (Component) errorMessage.apply(state.getBlock());
        });
    }

    public <T extends Comparable<T>> void assertBlockProperty(final BlockPos pos, final Property<T> property, final T value) {
        BlockState blockState = getBlockState(pos);
        Comparable valueOrElse = blockState.getValueOrElse(property, null);
        if (valueOrElse == null) {
            throw assertionException(pos, "test.error.block_property_missing", property.getName(), value);
        }
        if (!valueOrElse.equals(value)) {
            throw assertionException(pos, "test.error.block_property_mismatch", property.getName(), value, blockState.getValue(property));
        }
    }

    public <T extends Comparable<T>> void assertBlockProperty(final BlockPos pos, final Property<T> property, final Predicate<T> predicate, final Component errorMessage) {
        assertBlockState(pos, blockState -> {
            Comparable valueOrElse = blockState.getValueOrElse(property, null);
            return valueOrElse != null && predicate.test(valueOrElse);
        }, state -> {
            return errorMessage;
        });
    }

    public void assertBlockState(final BlockPos pos, final BlockState expected) {
        BlockState blockState = getBlockState(pos);
        if (!blockState.equals(expected)) {
            throw assertionException(pos, "test.error.state_not_equal", expected, blockState);
        }
    }

    public void assertBlockState(final BlockPos pos, final Predicate<BlockState> predicate, final Function<BlockState, Component> errorMessage) {
        BlockState blockState = getBlockState(pos);
        if (!predicate.test(blockState)) {
            throw assertionException(pos, errorMessage.apply(blockState));
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T extends BlockEntity> void assertBlockEntityData(final BlockPos pos, final Class<T> type, final Predicate<T> predicate, final Supplier<Component> errorMessage) {
        if (!predicate.test(getBlockEntity(pos, type))) {
            throw assertionException(pos, errorMessage.get());
        }
    }

    public void assertRedstoneSignal(final BlockPos pos, final Direction direction, final IntPredicate levelPredicate, final Supplier<Component> errorMessage) {
        BlockPos blockPos = absolutePos(pos);
        ServerLevel level = getLevel();
        BlockState blockState = level.getBlockState(blockPos);
        int signal = blockState.getSignal(level, blockPos, direction);
        if (!levelPredicate.test(signal)) {
            throw assertionException(pos, errorMessage.get());
        }
    }

    public void assertEntityPresent(final EntityType<?> entityType) {
        if (!getLevel().hasEntities(entityType, getBounds(), (v0) -> {
            return v0.isAlive();
        })) {
            throw assertionException("test.error.expected_entity_in_test", entityType.getDescription());
        }
    }

    public void assertEntityPresent(final EntityType<?> entityType, final int x, final int y, final int z) {
        assertEntityPresent(entityType, new BlockPos(x, y, z));
    }

    public void assertEntityPresent(final EntityType<?> entityType, final BlockPos pos) {
        BlockPos absolutePos = absolutePos(pos);
        if (!getLevel().hasEntities(entityType, new AABB(absolutePos), (v0) -> {
            return v0.isAlive();
        })) {
            throw assertionException(pos, "test.error.expected_entity", entityType.getDescription());
        }
    }

    public void assertEntityPresent(final EntityType<?> entityType, final AABB relativeAABB) {
        AABB absoluteAABB = absoluteAABB(relativeAABB);
        if (!getLevel().hasEntities(entityType, absoluteAABB, (v0) -> {
            return v0.isAlive();
        })) {
            throw assertionException(BlockPos.containing(relativeAABB.getCenter()), "test.error.expected_entity", entityType.getDescription());
        }
    }

    public void assertEntityPresent(final EntityType<?> entityType, final AABB relativeAABB, final Component message) {
        AABB absoluteAABB = absoluteAABB(relativeAABB);
        if (!getLevel().hasEntities(entityType, absoluteAABB, (v0) -> {
            return v0.isAlive();
        })) {
            throw assertionException(BlockPos.containing(relativeAABB.getCenter()), message);
        }
    }

    public void assertEntitiesPresent(final EntityType<?> entityType, final int expectedEntities) {
        List<? extends Entity> entities = getLevel().getEntities(entityType, getBounds(), (v0) -> {
            return v0.isAlive();
        });
        if (entities.size() != expectedEntities) {
            throw assertionException("test.error.expected_entity_count", Integer.valueOf(expectedEntities), entityType.getDescription(), Integer.valueOf(entities.size()));
        }
    }

    public void assertEntitiesPresent(final EntityType<?> entityType, final BlockPos pos, final int numOfExpectedEntities, final double distance) {
        absolutePos(pos);
        List<? extends Entity> entities = getEntities(entityType, pos, distance);
        if (entities.size() != numOfExpectedEntities) {
            throw assertionException(pos, "test.error.expected_entity_count", Integer.valueOf(numOfExpectedEntities), entityType.getDescription(), Integer.valueOf(entities.size()));
        }
    }

    public void assertEntityPresent(final EntityType<?> entityType, final BlockPos pos, final double distance) {
        List<? extends Entity> entities = getEntities(entityType, pos, distance);
        if (entities.isEmpty()) {
            absolutePos(pos);
            throw assertionException(pos, "test.error.expected_entity", entityType.getDescription());
        }
    }

    public <T extends Entity> List<T> getEntities(final EntityType<T> entityType, final BlockPos pos, final double distance) {
        BlockPos absolutePos = absolutePos(pos);
        return getLevel().getEntities(entityType, new AABB(absolutePos).inflate(distance), (v0) -> {
            return v0.isAlive();
        });
    }

    public <T extends Entity> List<T> getEntities(final EntityType<T> entityType) {
        return getLevel().getEntities(entityType, getBounds(), (v0) -> {
            return v0.isAlive();
        });
    }

    public void assertEntityInstancePresent(final Entity entity, final int x, final int y, final int z) {
        assertEntityInstancePresent(entity, new BlockPos(x, y, z));
    }

    public void assertEntityInstancePresent(final Entity entity, final BlockPos pos) {
        assertEntityInstancePresent(entity, pos, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    public void assertEntityInstancePresent(final Entity entity, final BlockPos pos, final double inflate) {
        BlockPos absolutePos = absolutePos(pos);
        List<? extends Entity> entities = getLevel().getEntities(entity.getType(), new AABB(absolutePos).inflate(inflate), (v0) -> {
            return v0.isAlive();
        });
        entities.stream().filter(it -> {
            return it == entity;
        }).findFirst().orElseThrow(() -> {
            return assertionException(pos, "test.error.expected_entity", entity.getType().getDescription());
        });
    }

    public void assertItemEntityCountIs(final Item itemType, final BlockPos pos, final double distance, final int count) {
        BlockPos absolutePos = absolutePos(pos);
        List<ItemEntity> entities = getLevel().getEntities(EntityTypes.ITEM, new AABB(absolutePos).inflate(distance), (v0) -> {
            return v0.isAlive();
        });
        int num = 0;
        for (ItemEntity entity : entities) {
            ItemStack itemStack = entity.getItem();
            if (itemStack.is((ItemStack) itemType)) {
                num += itemStack.getCount();
            }
        }
        if (num != count) {
            throw assertionException(pos, "test.error.expected_items_count", Integer.valueOf(count), getItemName(itemType), Integer.valueOf(num));
        }
    }

    public void assertItemEntityPresent(final Item itemType, final BlockPos pos, final double distance) {
        BlockPos absolutePos = absolutePos(pos);
        Predicate<ItemEntity> isSameItem = entity -> {
            return entity.isAlive() && entity.getItem().is((ItemStack) itemType);
        };
        if (!getLevel().hasEntities(EntityTypes.ITEM, new AABB(absolutePos).inflate(distance), isSameItem)) {
            throw assertionException(pos, "test.error.expected_item", getItemName(itemType));
        }
    }

    public void assertItemEntityNotPresent(final Item itemType, final BlockPos pos, final double distance) {
        BlockPos absolutePos = absolutePos(pos);
        Predicate<ItemEntity> isSameItem = entity -> {
            return entity.isAlive() && entity.getItem().is((ItemStack) itemType);
        };
        if (getLevel().hasEntities(EntityTypes.ITEM, new AABB(absolutePos).inflate(distance), isSameItem)) {
            throw assertionException(pos, "test.error.unexpected_item", getItemName(itemType));
        }
    }

    public void assertItemEntityPresent(final Item itemType) {
        Predicate<ItemEntity> isSameItem = entity -> {
            return entity.isAlive() && entity.getItem().is((ItemStack) itemType);
        };
        if (!getLevel().hasEntities(EntityTypes.ITEM, getBounds(), isSameItem)) {
            throw assertionException("test.error.expected_item", getItemName(itemType));
        }
    }

    public void assertItemEntityNotPresent(final Item itemType) {
        Predicate<ItemEntity> isSameItem = entity -> {
            return entity.isAlive() && entity.getItem().is((ItemStack) itemType);
        };
        if (getLevel().hasEntities(EntityTypes.ITEM, getBounds(), isSameItem)) {
            throw assertionException("test.error.unexpected_item", getItemName(itemType));
        }
    }

    public void assertEntityNotPresent(final EntityType<?> entityType) {
        List<? extends Entity> entities = getLevel().getEntities(entityType, getBounds(), (v0) -> {
            return v0.isAlive();
        });
        if (!entities.isEmpty()) {
            throw assertionException(((Entity) entities.getFirst()).blockPosition(), "test.error.unexpected_entity", entityType.getDescription());
        }
    }

    public void assertEntityNotPresent(final EntityType<?> entityType, final int x, final int y, final int z) {
        assertEntityNotPresent(entityType, new BlockPos(x, y, z));
    }

    public void assertEntityNotPresent(final EntityType<?> entityType, final BlockPos pos) {
        BlockPos absolutePos = absolutePos(pos);
        if (getLevel().hasEntities(entityType, new AABB(absolutePos), (v0) -> {
            return v0.isAlive();
        })) {
            throw assertionException(pos, "test.error.unexpected_entity", entityType.getDescription());
        }
    }

    public void assertEntityNotPresent(final EntityType<?> entityType, final AABB relativeAABB) {
        AABB absoluteAABB = absoluteAABB(relativeAABB);
        List<? extends Entity> entities = getLevel().getEntities(entityType, absoluteAABB, (v0) -> {
            return v0.isAlive();
        });
        if (!entities.isEmpty()) {
            throw assertionException(((Entity) entities.getFirst()).blockPosition(), "test.error.unexpected_entity", entityType.getDescription());
        }
    }

    public void assertEntityTouching(final EntityType<?> entityType, final double x, final double y, final double z) {
        Vec3 vec = new Vec3(x, y, z);
        Vec3 absoluteVec = absoluteVec(vec);
        Predicate<? super Entity> predicate = e -> {
            return e.getBoundingBox().intersects(absoluteVec, absoluteVec);
        };
        if (!getLevel().hasEntities(entityType, getBounds(), predicate)) {
            throw assertionException("test.error.expected_entity_touching", entityType.getDescription(), Double.valueOf(absoluteVec.x()), Double.valueOf(absoluteVec.y()), Double.valueOf(absoluteVec.z()), Double.valueOf(x), Double.valueOf(y), Double.valueOf(z));
        }
    }

    public void assertEntityNotTouching(final EntityType<?> entityType, final double x, final double y, final double z) {
        Vec3 vec = new Vec3(x, y, z);
        Vec3 absoluteVec = absoluteVec(vec);
        Predicate<? super Entity> predicate = e -> {
            return !e.getBoundingBox().intersects(absoluteVec, absoluteVec);
        };
        if (!getLevel().hasEntities(entityType, getBounds(), predicate)) {
            throw assertionException("test.error.expected_entity_not_touching", entityType.getDescription(), Double.valueOf(absoluteVec.x()), Double.valueOf(absoluteVec.y()), Double.valueOf(absoluteVec.z()), Double.valueOf(x), Double.valueOf(y), Double.valueOf(z));
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <E extends Entity, T> void assertEntityData(final BlockPos pos, final EntityType<E> entityType, final Predicate<E> test) {
        BlockPos absolutePos = absolutePos(pos);
        List<E> entities = getLevel().getEntities(entityType, new AABB(absolutePos), (v0) -> {
            return v0.isAlive();
        });
        if (entities.isEmpty()) {
            throw assertionException(pos, "test.error.expected_entity", entityType.getDescription());
        }
        for (E entity : entities) {
            if (!test.test(entity)) {
                throw assertionException(entity.blockPosition(), "test.error.expected_entity_data_predicate", entity.getName());
            }
        }
    }

    public <E extends Entity, T> void assertEntityData(final BlockPos pos, final EntityType<E> entityType, final Function<? super E, T> dataAccessor, final T data) {
        assertEntityData(new AABB(pos), (EntityType) entityType, (Function<? super E, Function<? super E, T>>) dataAccessor, (Function<? super E, T>) data);
    }

    public <E extends Entity, T> void assertEntityData(final AABB box, final EntityType<E> entityType, final Function<? super E, T> dataAccessor, final T data) {
        List<E> entities = getLevel().getEntities(entityType, absoluteAABB(box), (v0) -> {
            return v0.isAlive();
        });
        if (entities.isEmpty()) {
            throw assertionException(BlockPos.containing(box.getBottomCenter()), "test.error.expected_entity", entityType.getDescription());
        }
        for (E entity : entities) {
            T actual = dataAccessor.apply(entity);
            if (!Objects.equals(actual, data)) {
                throw assertionException(BlockPos.containing(box.getBottomCenter()), "test.error.expected_entity_data", data, actual);
            }
        }
    }

    public <E extends LivingEntity> void assertEntityIsHolding(final BlockPos pos, final EntityType<E> entityType, final Item item) {
        BlockPos absolutePos = absolutePos(pos);
        List<E> entities = getLevel().getEntities(entityType, new AABB(absolutePos), (v0) -> {
            return v0.isAlive();
        });
        if (entities.isEmpty()) {
            throw assertionException(pos, "test.error.expected_entity", entityType.getDescription());
        }
        for (E entity : entities) {
            if (entity.isHolding(item)) {
                return;
            }
        }
        throw assertionException(pos, "test.error.expected_entity_holding", getItemName(item));
    }

    public <E extends Entity & InventoryCarrier> void assertEntityInventoryContains(final BlockPos pos, final EntityType<E> entityType, final Item item) {
        BlockPos absolutePos = absolutePos(pos);
        List<E> entities = getLevel().getEntities(entityType, new AABB(absolutePos), rec$ -> {
            return rec$.isAlive();
        });
        if (entities.isEmpty()) {
            throw assertionException(pos, "test.error.expected_entity", entityType.getDescription());
        }
        for (E entity : entities) {
            if (entity.getInventory().hasAnyMatching(itemStack -> {
                return itemStack.is((ItemStack) item);
            })) {
                return;
            }
        }
        throw assertionException(pos, "test.error.expected_entity_having", getItemName(item));
    }

    public void assertContainerEmpty(final BlockPos pos) {
        BaseContainerBlockEntity container = (BaseContainerBlockEntity) getBlockEntity(pos, BaseContainerBlockEntity.class);
        if (!container.isEmpty()) {
            throw assertionException(pos, "test.error.expected_empty_container", new Object[0]);
        }
    }

    public void assertContainerContainsSingle(final BlockPos pos, final Item item) {
        BaseContainerBlockEntity container = (BaseContainerBlockEntity) getBlockEntity(pos, BaseContainerBlockEntity.class);
        if (container.countItem(item) != 1) {
            throw assertionException(pos, "test.error.expected_container_contents_single", getItemName(item));
        }
    }

    public void assertContainerContains(final BlockPos pos, final Item item) {
        BaseContainerBlockEntity container = (BaseContainerBlockEntity) getBlockEntity(pos, BaseContainerBlockEntity.class);
        if (container.countItem(item) == 0) {
            throw assertionException(pos, "test.error.expected_container_contents", getItemName(item));
        }
    }

    public void assertSameBlockStates(final BoundingBox sourceBoundingBox, final BlockPos targetBoundingBoxCorner) {
        BlockPos.betweenClosedStream(sourceBoundingBox).forEach(sourcePos -> {
            BlockPos targetPos = targetBoundingBoxCorner.offset(sourcePos.getX() - sourceBoundingBox.minX(), sourcePos.getY() - sourceBoundingBox.minY(), sourcePos.getZ() - sourceBoundingBox.minZ());
            assertSameBlockState(sourcePos, targetPos);
        });
    }

    public void assertSameBlockState(final BlockPos sourcePos, final BlockPos targetPos) {
        BlockState sourceState = getBlockState(sourcePos);
        BlockState targetState = getBlockState(targetPos);
        if (sourceState != targetState) {
            throw assertionException(sourcePos, "test.error.state_not_equal", targetState, sourceState);
        }
    }

    public void assertAtTickTimeContainerContains(final long time, final BlockPos pos, final Item item) {
        runAtTickTime(time, () -> {
            assertContainerContainsSingle(pos, item);
        });
    }

    public void assertAtTickTimeContainerEmpty(final long time, final BlockPos pos) {
        runAtTickTime(time, () -> {
            assertContainerEmpty(pos);
        });
    }

    public <E extends Entity, T> void succeedWhenEntityData(final BlockPos pos, final EntityType<E> entityType, final Function<E, T> dataAccessor, final T data) {
        succeedWhen(() -> {
            assertEntityData(pos, entityType, (Function<? super E, Function>) dataAccessor, (Function) data);
        });
    }

    public <E extends Entity> void assertEntityProperty(final E entity, final Predicate<E> test, final Component description) {
        if (!test.test(entity)) {
            throw assertionException(entity.blockPosition(), "test.error.entity_property", entity.getName(), description);
        }
    }

    public <E extends Entity, T> void assertEntityProperty(final E entity, final Function<E, T> test, final T expected, final Component description) {
        T actual = test.apply(entity);
        if (!actual.equals(expected)) {
            throw assertionException(entity.blockPosition(), "test.error.entity_property_details", entity.getName(), description, actual, expected);
        }
    }

    public void assertLivingEntityHasMobEffect(final LivingEntity entity, final Holder<MobEffect> mobEffect, final int amplifier) {
        MobEffectInstance mobEffectInstance = entity.getEffect(mobEffect);
        if (mobEffectInstance == null || mobEffectInstance.getAmplifier() != amplifier) {
            throw assertionException("test.error.expected_entity_effect", entity.getName(), PotionContents.getPotionDescription(mobEffect, amplifier));
        }
    }

    public void succeedWhenEntityPresent(final EntityType<?> entityType, final int x, final int y, final int z) {
        succeedWhenEntityPresent(entityType, new BlockPos(x, y, z));
    }

    public void succeedWhenEntityPresent(final EntityType<?> entityType, final BlockPos pos) {
        succeedWhen(() -> {
            assertEntityPresent(entityType, pos);
        });
    }

    public void succeedWhenEntityNotPresent(final EntityType<?> entityType, final int x, final int y, final int z) {
        succeedWhenEntityNotPresent(entityType, new BlockPos(x, y, z));
    }

    public void succeedWhenEntityNotPresent(final EntityType<?> entityType, final BlockPos pos) {
        succeedWhen(() -> {
            assertEntityNotPresent(entityType, pos);
        });
    }

    public void succeed() {
        this.testInfo.succeed();
    }

    private void ensureSingleFinalCheck() {
        if (this.finalCheckAdded) {
            throw new IllegalStateException("This test already has final clause");
        }
        this.finalCheckAdded = true;
    }

    public void succeedIf(final Runnable asserter) {
        ensureSingleFinalCheck();
        this.testInfo.createSequence().thenWaitUntil(0L, asserter).thenSucceed();
    }

    public void succeedWhen(final Runnable asserter) {
        ensureSingleFinalCheck();
        this.testInfo.createSequence().thenWaitUntil(asserter).thenSucceed();
    }

    public void succeedOnTickWhen(final int tick, final Runnable asserter) {
        ensureSingleFinalCheck();
        this.testInfo.createSequence().thenWaitUntil(tick, asserter).thenSucceed();
    }

    public void runAtTickTime(final long time, final Runnable asserter) {
        this.testInfo.setRunAtTickTime(time, asserter);
    }

    public void runBeforeTestEnd(final Runnable asserter) {
        runAtTickTime(this.testInfo.getTimeoutTicks() - 1, asserter);
    }

    public void runAfterDelay(final long ticksToDelay, final Runnable whatToRun) {
        runAtTickTime(this.testInfo.getTick() + ticksToDelay, whatToRun);
    }

    public void setTime(final long ticks) {
        ServerLevel level = getLevel();
        Holder<WorldClock> clock = (Holder) level.dimensionType().defaultClock().orElseThrow();
        level.clockManager().setTotalTicks(clock, ticks);
    }

    public void randomTick(final BlockPos pos) {
        BlockPos absolutePos = absolutePos(pos);
        ServerLevel level = getLevel();
        level.getBlockState(absolutePos).randomTick(level, absolutePos, level.getRandom());
    }

    public void tickBlock(final BlockPos pos) {
        BlockPos absolutePos = absolutePos(pos);
        ServerLevel level = getLevel();
        level.getBlockState(absolutePos).tick(level, absolutePos, level.getRandom());
    }

    public void tickPrecipitation(final BlockPos pos) {
        BlockPos absolutePos = absolutePos(pos);
        ServerLevel level = getLevel();
        level.tickPrecipitation(absolutePos);
    }

    public void tickPrecipitation() {
        AABB aabb = getRelativeBounds();
        int maxX = (int) Math.floor(aabb.maxX);
        int maxZ = (int) Math.floor(aabb.maxZ);
        int maxY = (int) Math.floor(aabb.maxY);
        for (int x = (int) Math.floor(aabb.minX); x < maxX; x++) {
            for (int z = (int) Math.floor(aabb.minZ); z < maxZ; z++) {
                tickPrecipitation(new BlockPos(x, maxY, z));
            }
        }
    }

    public int getHeight(final Heightmap.Types heightmap, final int x, final int z) {
        BlockPos absolutePos = absolutePos(new BlockPos(x, 0, z));
        return relativePos(getLevel().getHeightmapPos(heightmap, absolutePos)).getY();
    }

    public void fail(final Component message, final BlockPos pos) {
        throw assertionException(pos, message);
    }

    public void fail(final Component message, final Entity entity) {
        throw assertionException(entity.blockPosition(), message);
    }

    public void fail(final Component message) {
        throw assertionException(message);
    }

    public void fail(final String message) {
        throw assertionException(Component.literal(message));
    }

    public void failIf(final Runnable asserter) {
        this.testInfo.createSequence().thenWaitUntil(asserter).thenFail(() -> {
            return assertionException("test.error.fail", new Object[0]);
        });
    }

    public void failIfEver(final Runnable asserter) {
        LongStream.range(this.testInfo.getTick(), this.testInfo.getTimeoutTicks()).forEach(i -> {
            GameTestInfo gameTestInfo = this.testInfo;
            Objects.requireNonNull(asserter);
            gameTestInfo.setRunAtTickTime(i, this::run);
        });
    }

    public GameTestSequence startSequence() {
        return this.testInfo.createSequence();
    }

    public BlockPos absolutePos(final BlockPos relativePos) {
        BlockPos testPos = this.testInfo.getTestOrigin();
        BlockPos absolutePosBeforeTransform = testPos.offset((Vec3i) relativePos);
        return StructureTemplate.transform(absolutePosBeforeTransform, Mirror.NONE, this.testInfo.getRotation(), testPos);
    }

    public BlockPos relativePos(final BlockPos absolutePos) {
        BlockPos testPos = this.testInfo.getTestOrigin();
        Rotation inverseRotation = this.testInfo.getRotation().getRotated(Rotation.CLOCKWISE_180);
        BlockPos absolutePosBeforeTransform = StructureTemplate.transform(absolutePos, Mirror.NONE, inverseRotation, testPos);
        return absolutePosBeforeTransform.subtract((Vec3i) testPos);
    }

    public AABB absoluteAABB(final AABB relativeAABB) {
        Vec3 min = absoluteVec(relativeAABB.getMinPosition());
        Vec3 max = absoluteVec(relativeAABB.getMaxPosition());
        return new AABB(min, max);
    }

    public AABB relativeAABB(final AABB absoluteAABB) {
        Vec3 min = relativeVec(absoluteAABB.getMinPosition());
        Vec3 max = relativeVec(absoluteAABB.getMaxPosition());
        return new AABB(min, max);
    }

    public Vec3 absoluteVec(final Vec3 relativeVec) {
        Vec3 testPosVec = Vec3.atLowerCornerOf(this.testInfo.getTestOrigin());
        return StructureTemplate.transform(testPosVec.add(relativeVec), Mirror.NONE, this.testInfo.getRotation(), this.testInfo.getTestOrigin());
    }

    public Vec3 relativeVec(final Vec3 absoluteVec) {
        Vec3 testPosVec = Vec3.atLowerCornerOf(this.testInfo.getTestOrigin());
        return StructureTemplate.transform(absoluteVec.subtract(testPosVec), Mirror.NONE, this.testInfo.getRotation(), this.testInfo.getTestOrigin());
    }

    public Rotation getTestRotation() {
        return this.testInfo.getRotation();
    }

    public Direction getTestDirection() {
        return this.testInfo.getRotation().rotate(Direction.SOUTH);
    }

    public Direction getAbsoluteDirection(final Direction direction) {
        return getTestRotation().rotate(direction);
    }

    public void assertTrue(final boolean condition, final Component errorMessage) {
        if (!condition) {
            throw assertionException(errorMessage);
        }
    }

    public void assertTrue(final boolean condition, final String errorMessage) {
        assertTrue(condition, Component.literal(errorMessage));
    }

    public <N> void assertValueEqual(final N value, final N expected, final String valueName) {
        assertValueEqual(value, expected, Component.literal(valueName));
    }

    public <N> void assertValueEqual(final N value, final N expected, final Component valueName) {
        if (!value.equals(expected)) {
            throw assertionException("test.error.value_not_equal", valueName, expected, value);
        }
    }

    public <N extends Comparable<N>> void assertValueInBetween(final N lowerBound, final N value, final N upperBound, final String valueName) {
        assertValueInBetween(lowerBound, value, upperBound, Component.literal(valueName));
    }

    public <N extends Comparable<N>> void assertValueInBetween(final N lowerBound, final N value, final N upperBound, final Component valueName) {
        if (value.compareTo(lowerBound) < 0 || value.compareTo(upperBound) > 0) {
            throw assertionException("test.error.value_not_in_between", valueName, lowerBound, upperBound, value);
        }
    }

    public void assertFalse(final boolean condition, final Component errorMessage) {
        assertTrue(!condition, errorMessage);
    }

    public void assertFalse(final boolean condition, final String errorMessage) {
        assertFalse(condition, Component.literal(errorMessage));
    }

    public long getTick() {
        return this.testInfo.getTick();
    }

    public AABB getBounds() {
        return this.testInfo.getStructureBounds();
    }

    public AABB getBoundsWithPadding() {
        return getBounds().inflate(this.testInfo.getTest().padding());
    }

    public AABB getRelativeBounds() {
        AABB absolute = this.testInfo.getStructureBounds();
        Rotation rotation = this.testInfo.getRotation();
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                return new AABB(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, absolute.getZsize(), absolute.getYsize(), absolute.getXsize());
            default:
                return new AABB(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, absolute.getXsize(), absolute.getYsize(), absolute.getZsize());
        }
    }

    public void forEveryBlockInStructure(final Consumer<BlockPos> forBlock) {
        AABB aabb = getRelativeBounds().contract(1.0d, 1.0d, 1.0d);
        BlockPos.MutableBlockPos.betweenClosedStream(aabb).forEach(forBlock);
    }

    public void onEachTick(final Runnable action) {
        LongStream.range(this.testInfo.getTick(), this.testInfo.getTimeoutTicks()).forEach(i -> {
            GameTestInfo gameTestInfo = this.testInfo;
            Objects.requireNonNull(action);
            gameTestInfo.setRunAtTickTime(i, this::run);
        });
    }

    public void setBiome(final ResourceKey<Biome> biome) {
        AABB bounds = getBoundsWithPadding();
        BlockPos low = BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ);
        BlockPos high = BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ);
        Either<Integer, CommandSyntaxException> result = FillBiomeCommand.fill(getLevel(), low, high, getLevel().registryAccess().lookupOrThrow((ResourceKey) Registries.BIOME).getOrThrow(biome));
        if (result.right().isPresent() && ((CommandSyntaxException) result.right().get()).getType() != FillBiomeCommand.ERROR_NO_BIOMES_SET) {
            throw assertionException("test.error.set_biome", new Object[0]);
        }
    }

    private static Component getItemName(final Item itemType) {
        return (Component) itemType.components().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
    }

    public static boolean isNonPlayerEntity(final Entity entity) {
        return ((entity instanceof Player) && entity.isClientAuthoritative()) ? false : true;
    }
}
