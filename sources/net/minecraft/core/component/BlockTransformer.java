package net.minecraft.core.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CopperChestBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import net.minecraft.world.level.storage.loot.LootTable;

/* loaded from: client (1).jar:net/minecraft/core/component/BlockTransformer.class */
public final class BlockTransformer extends Record {
    private final List<BlockTransformData> transforms;
    public static final Codec<BlockTransformer> DIRECT_CODEC = BlockTransformData.CODEC.listOf(1, 200).xmap(BlockTransformer::new, (v0) -> {
        return v0.transforms();
    });
    public static final Codec<Holder<BlockTransformer>> CODEC = RegistryCodecs.holder(Registries.BLOCK_TRANSFORMER);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<BlockTransformer>> STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.BLOCK_TRANSFORMER);

    /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.component.BlockTransformer.toString():java.lang.String
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final java.lang.String toString() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.component.BlockTransformer.toString():java.lang.String");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.component.BlockTransformer.hashCode():int
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final int hashCode() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.component.BlockTransformer.hashCode():int");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.core.component.BlockTransformer.equals(java.lang.Object):boolean
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final boolean equals(java.lang.Object r4) {
        /*
            r3 = this;
            r0 = r3
            r1 = r4
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.component.BlockTransformer.equals(java.lang.Object):boolean");
    }

    public BlockTransformer(List<BlockTransformData> transforms) {
        this.transforms = transforms;
    }

    public List<BlockTransformData> transforms() {
        return this.transforms;
    }

    public InteractionResult transformBlock(final UseOnContext context) {
        ServerPlayer serverPlayer;
        if (playerHasBlockingItemUseIntent(context)) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        for (BlockTransformData transformData : this.transforms) {
            Direction clickedFace = context.getClickedFace();
            if (!transformData.disallowedFaces().contains(clickedFace)) {
                BlockState newBlockState = transformData.blockStateProvider.value().getOptionalState(level, level.getRandom(), pos);
                if (newBlockState != null) {
                    BlockState updatedShape = transformData.updateFromNeighbors ? Block.updateFromNeighbourShapes(newBlockState, level, pos) : newBlockState;
                    Player player = context.getPlayer();
                    ItemStack itemInHand = context.getItemInHand();
                    if (player instanceof ServerPlayer) {
                        ServerPlayer serverPlayer2 = (ServerPlayer) player;
                        CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer2, pos, itemInHand);
                    }
                    BlockState oldBlockState = level.getBlockState(pos);
                    if (level instanceof ServerLevel) {
                        ServerLevel serverLevel = (ServerLevel) level;
                        transformData.loot.ifPresent(lt -> {
                            Block.dropFromBlockInteractLootTable(serverLevel, lt, pos, oldBlockState, level.getBlockEntity(pos), itemInHand, player, sl, stack -> {
                                transformData.dropStrategy.resourcePopper.pop(sl, pos, clickedFace, stack);
                            });
                        });
                    }
                    if (itemInHand.isStackable()) {
                        itemInHand.consume(transformData.consumeOnUse ? 1 : 0, player);
                    } else if (level instanceof ServerLevel) {
                        ServerLevel serverLevel2 = (ServerLevel) level;
                        int i = transformData.itemDamagePerUse;
                        if (player instanceof ServerPlayer) {
                            ServerPlayer p = (ServerPlayer) player;
                            serverPlayer = p;
                        } else {
                            serverPlayer = null;
                        }
                        itemInHand.hurtAndBreak(i, serverLevel2, serverPlayer, brokenItem -> {
                            if (player != null) {
                                player.onEquippedItemBroken(brokenItem, context.getHand().asEquipmentSlot());
                            }
                        });
                    }
                    if (!level.isClientSide()) {
                        level.setBlock(pos, updatedShape, 11);
                    }
                    Holder<SoundEvent> sound = transformData.sound.orElse(null);
                    if (sound != null) {
                        level.playSound(player, pos, sound.value(), SoundSource.BLOCKS);
                    }
                    transformData.particle.send(level, player, pos);
                    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, updatedShape));
                    if (transformData.transformType == TransformType.COPPER_CHEST && (oldBlockState.getBlock() instanceof CopperChestBlock) && oldBlockState.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
                        BlockPos neighborPos = ChestBlock.getConnectedBlockPos(pos, oldBlockState);
                        level.gameEvent(GameEvent.BLOCK_CHANGE, neighborPos, GameEvent.Context.of(player, level.getBlockState(neighborPos)));
                        transformData.particle.send(level, player, neighborPos);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    private static boolean playerHasBlockingItemUseIntent(final UseOnContext context) {
        Player player = context.getPlayer();
        return player != null && context.getHand().equals(InteractionHand.MAIN_HAND) && player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS) && !player.isSecondaryUseActive();
    }

    /* loaded from: client (1).jar:net/minecraft/core/component/BlockTransformer$BlockTransformData.class */
    public static final class BlockTransformData extends Record {
        private final Holder<BlockStateProvider> blockStateProvider;
        private final Optional<Holder<SoundEvent>> sound;
        private final TransformParticle particle;
        private final List<Direction> disallowedFaces;
        private final Optional<ResourceKey<LootTable>> loot;
        private final DropStrategy dropStrategy;
        private final boolean updateFromNeighbors;
        private final TransformType transformType;
        private final boolean consumeOnUse;
        private final int itemDamagePerUse;
        public static final Codec<BlockTransformData> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(BlockStateProvider.CODEC.fieldOf("block_state_provider").forGetter((v0) -> {
                return v0.blockStateProvider();
            }), SoundEvent.CODEC.optionalFieldOf("sound").forGetter((v0) -> {
                return v0.sound();
            }), TransformParticle.CODEC.optionalFieldOf(UnbakedModel.PARTICLE_TEXTURE_REFERENCE, TransformParticle.NONE).forGetter((v0) -> {
                return v0.particle();
            }), Direction.CODEC.listOf().optionalFieldOf("disallowed_faces", List.of()).forGetter((v0) -> {
                return v0.disallowedFaces();
            }), LootTable.KEY_CODEC.optionalFieldOf("loot").forGetter((v0) -> {
                return v0.loot();
            }), DropStrategy.CODEC.optionalFieldOf("drop_strategy", DropStrategy.FROM_MIDDLE).forGetter((v0) -> {
                return v0.dropStrategy();
            }), Codec.BOOL.optionalFieldOf("update_from_neighbors", true).forGetter((v0) -> {
                return v0.updateFromNeighbors();
            }), TransformType.CODEC.optionalFieldOf("transform_type", TransformType.SINGLE_BLOCK).forGetter((v0) -> {
                return v0.transformType();
            }), Codec.BOOL.optionalFieldOf("consume_on_use", true).forGetter((v0) -> {
                return v0.consumeOnUse();
            }), ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("item_damage_per_use", 0).forGetter((v0) -> {
                return v0.itemDamagePerUse();
            })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9, v10) -> {
                return new BlockTransformData(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10);
            });
        });
        public static final StreamCodec<RegistryFriendlyByteBuf, BlockTransformData> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.fromCodecWithRegistries(BlockStateProvider.CODEC), (v0) -> {
            return v0.blockStateProvider();
        }, SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), (v0) -> {
            return v0.sound();
        }, TransformParticle.STREAM_CODEC, (v0) -> {
            return v0.particle();
        }, Direction.STREAM_CODEC.apply(ByteBufCodecs.list()), (v0) -> {
            return v0.disallowedFaces();
        }, ResourceKey.streamCodec(Registries.LOOT_TABLE).apply(ByteBufCodecs::optional), (v0) -> {
            return v0.loot();
        }, DropStrategy.STREAM_CODEC, (v0) -> {
            return v0.dropStrategy();
        }, ByteBufCodecs.BOOL, (v0) -> {
            return v0.updateFromNeighbors();
        }, TransformType.STREAM_CODEC, (v0) -> {
            return v0.transformType();
        }, ByteBufCodecs.BOOL, (v0) -> {
            return v0.consumeOnUse();
        }, ByteBufCodecs.VAR_INT, (v0) -> {
            return v0.itemDamagePerUse();
        }, (v1, v2, v3, v4, v5, v6, v7, v8, v9, v10) -> {
            return new BlockTransformData(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10);
        });

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.component.BlockTransformer.BlockTransformData.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.component.BlockTransformer.BlockTransformData.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.component.BlockTransformer.BlockTransformData.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.component.BlockTransformer.BlockTransformData.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.core.component.BlockTransformer.BlockTransformData.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.component.BlockTransformer.BlockTransformData.equals(java.lang.Object):boolean");
        }

        public BlockTransformData(Holder<BlockStateProvider> blockStateProvider, Optional<Holder<SoundEvent>> sound, TransformParticle particle, List<Direction> disallowedFaces, Optional<ResourceKey<LootTable>> loot, DropStrategy dropStrategy, boolean updateFromNeighbors, TransformType transformType, boolean consumeOnUse, int itemDamagePerUse) {
            this.blockStateProvider = blockStateProvider;
            this.sound = sound;
            this.particle = particle;
            this.disallowedFaces = disallowedFaces;
            this.loot = loot;
            this.dropStrategy = dropStrategy;
            this.updateFromNeighbors = updateFromNeighbors;
            this.transformType = transformType;
            this.consumeOnUse = consumeOnUse;
            this.itemDamagePerUse = itemDamagePerUse;
        }

        public Holder<BlockStateProvider> blockStateProvider() {
            return this.blockStateProvider;
        }

        public Optional<Holder<SoundEvent>> sound() {
            return this.sound;
        }

        public TransformParticle particle() {
            return this.particle;
        }

        public List<Direction> disallowedFaces() {
            return this.disallowedFaces;
        }

        public Optional<ResourceKey<LootTable>> loot() {
            return this.loot;
        }

        public DropStrategy dropStrategy() {
            return this.dropStrategy;
        }

        public boolean updateFromNeighbors() {
            return this.updateFromNeighbors;
        }

        public TransformType transformType() {
            return this.transformType;
        }

        public boolean consumeOnUse() {
            return this.consumeOnUse;
        }

        public int itemDamagePerUse() {
            return this.itemDamagePerUse;
        }

        public static Builder builder(final Holder<BlockStateProvider> targetStateProvider) {
            return new Builder(targetStateProvider);
        }

        public static Builder builder(final BlockStateProvider targetStateProvider) {
            return builder(Holder.direct(targetStateProvider));
        }

        public static Builder builder(final BlockPredicate predicate, final Block block) {
            return builder(RuleBasedStateProvider.builder().ifTrueThenProvide(predicate, block).build());
        }

        /* loaded from: client (1).jar:net/minecraft/core/component/BlockTransformer$BlockTransformData$Builder.class */
        public static class Builder {
            private final Holder<BlockStateProvider> targetStateProvider;
            private Optional<Holder<SoundEvent>> sound = Optional.empty();
            private TransformParticle particle = TransformParticle.NONE;
            private List<Direction> disallowedFaces = List.of();
            private Optional<ResourceKey<LootTable>> loot = Optional.empty();
            private DropStrategy dropStrategy = DropStrategy.FROM_MIDDLE;
            private boolean updateFromNeighbors = true;
            private TransformType transformType = TransformType.SINGLE_BLOCK;
            private boolean consumeOnUse = true;
            private int itemDamagePerUse = 1;

            private Builder(final Holder<BlockStateProvider> targetStateProvider) {
                this.targetStateProvider = targetStateProvider;
            }

            public Builder sound(final Holder<SoundEvent> sound) {
                this.sound = Optional.of(sound);
                return this;
            }

            public Builder particle(final TransformParticle particle) {
                this.particle = particle;
                return this;
            }

            public Builder disallowedFaces(final List<Direction> disallowedFaces) {
                this.disallowedFaces = disallowedFaces;
                return this;
            }

            public Builder loot(final ResourceKey<LootTable> loot) {
                this.loot = Optional.of(loot);
                return this;
            }

            public Builder dropStrategy(final DropStrategy dropStrategy) {
                this.dropStrategy = dropStrategy;
                return this;
            }

            public Builder updateFromNeighbors(final boolean updateFromNeighbors) {
                this.updateFromNeighbors = updateFromNeighbors;
                return this;
            }

            public Builder transformType(final TransformType transformType) {
                this.transformType = transformType;
                return this;
            }

            public Builder consumeOnUse(final boolean consumeOnUse) {
                this.consumeOnUse = consumeOnUse;
                return this;
            }

            public Builder itemDamagePerUse(final int itemDamagePerUse) {
                this.itemDamagePerUse = itemDamagePerUse;
                return this;
            }

            public BlockTransformData build() {
                return new BlockTransformData(this.targetStateProvider, this.sound, this.particle, this.disallowedFaces, this.loot, this.dropStrategy, this.updateFromNeighbors, this.transformType, this.consumeOnUse, this.itemDamagePerUse);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/component/BlockTransformer$TransformParticle.class */
    public enum TransformParticle implements StringRepresentable {
        NONE(0, "none", 0),
        SCRAPE(1, "scrape", LevelEvent.PARTICLES_SCRAPE),
        WAX_ON(2, "wax_on", LevelEvent.PARTICLES_WAX_ON),
        WAX_OFF(3, "wax_off", LevelEvent.PARTICLES_WAX_OFF);
        
        private final int id;
        private final String name;
        private final int levelEvent;
        public static final Codec<TransformParticle> CODEC = StringRepresentable.fromValues(TransformParticle::values);
        public static final StreamCodec<ByteBuf, TransformParticle> STREAM_CODEC = ByteBufCodecs.enumCodec(TransformParticle.class, (v0) -> {
            return v0.getId();
        });

        TransformParticle(final int id, final String name, final int levelEvent) {
            this.id = id;
            this.name = name;
            this.levelEvent = levelEvent;
        }

        public void send(final Level level, final Entity player, final BlockPos pos) {
            if (!equals(NONE)) {
                level.levelEvent(player, getLevelEvent(), pos, 0);
            }
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public int getId() {
            return this.id;
        }

        public int getLevelEvent() {
            return this.levelEvent;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/component/BlockTransformer$DropStrategy.class */
    public enum DropStrategy implements StringRepresentable {
        CLICKED_FACE(0, "clicked_face", ResourcePopper.FROM_FACE),
        FROM_MIDDLE(1, "from_middle", ResourcePopper.FROM_MIDDLE);
        
        private final int id;
        private final String name;
        private final ResourcePopper resourcePopper;
        public static final Codec<DropStrategy> CODEC = StringRepresentable.fromValues(DropStrategy::values);
        public static final StreamCodec<ByteBuf, DropStrategy> STREAM_CODEC = ByteBufCodecs.enumCodec(DropStrategy.class, (v0) -> {
            return v0.getId();
        });

        @FunctionalInterface
        /* loaded from: client (1).jar:net/minecraft/core/component/BlockTransformer$DropStrategy$ResourcePopper.class */
        public interface ResourcePopper {
            public static final ResourcePopper FROM_FACE = Block::popResourceFromFace;
            public static final ResourcePopper FROM_MIDDLE = level, pos, direction, stack -> {
                Block.popResource(level, pos, stack);
            };

            void pop(final Level level, final BlockPos pos, final Direction direction, final ItemStack stack);
        }

        DropStrategy(final int id, final String name, final ResourcePopper resourcePopper) {
            this.id = id;
            this.name = name;
            this.resourcePopper = resourcePopper;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public int getId() {
            return this.id;
        }

        public void pop(final Level level, final BlockPos pos, final Direction direction, final ItemStack stack) {
            this.resourcePopper.pop(level, pos, direction, stack);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/component/BlockTransformer$TransformType.class */
    public enum TransformType implements StringRepresentable {
        SINGLE_BLOCK(0, "single_block"),
        COPPER_CHEST(1, "copper_chest");
        
        private final int id;
        private final String name;
        public static final Codec<TransformType> CODEC = StringRepresentable.fromValues(TransformType::values);
        public static final StreamCodec<ByteBuf, TransformType> STREAM_CODEC = ByteBufCodecs.enumCodec(TransformType.class, (v0) -> {
            return v0.getId();
        });

        TransformType(final int id, final String name) {
            this.id = id;
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public int getId() {
            return this.id;
        }
    }
}
