package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/JigsawBlockEntity.class */
public class JigsawBlockEntity extends BlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<ResourceKey<StructureTemplatePool>> POOL_CODEC = ResourceKey.codec(Registries.TEMPLATE_POOL);
    public static final Identifier EMPTY_ID = Identifier.withDefaultNamespace("empty");
    private static final int DEFAULT_PLACEMENT_PRIORITY = 0;
    private static final int DEFAULT_SELECTION_PRIORITY = 0;
    public static final String TARGET = "target";
    public static final String POOL = "pool";
    public static final String JOINT = "joint";
    public static final String PLACEMENT_PRIORITY = "placement_priority";
    public static final String SELECTION_PRIORITY = "selection_priority";
    public static final String NAME = "name";
    public static final String FINAL_STATE = "final_state";
    public static final String DEFAULT_FINAL_STATE = "minecraft:air";
    private Identifier name;
    private Identifier target;
    private ResourceKey<StructureTemplatePool> pool;
    private JointType joint;
    private String finalState;
    private int placementPriority;
    private int selectionPriority;

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/JigsawBlockEntity$JointType.class */
    public enum JointType implements StringRepresentable {
        ROLLABLE("rollable"),
        ALIGNED("aligned");
        
        public static final StringRepresentable.EnumCodec<JointType> CODEC = StringRepresentable.fromEnum(JointType::values);
        private final String name;

        JointType(final String name) {
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public Component getTranslatedName() {
            return Component.translatable("jigsaw_block.joint." + this.name);
        }
    }

    public JigsawBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.JIGSAW, worldPosition, blockState);
        this.name = EMPTY_ID;
        this.target = EMPTY_ID;
        this.pool = Pools.EMPTY;
        this.joint = JointType.ROLLABLE;
        this.finalState = DEFAULT_FINAL_STATE;
        this.placementPriority = 0;
        this.selectionPriority = 0;
    }

    public Identifier getName() {
        return this.name;
    }

    public Identifier getTarget() {
        return this.target;
    }

    public ResourceKey<StructureTemplatePool> getPool() {
        return this.pool;
    }

    public String getFinalState() {
        return this.finalState;
    }

    public JointType getJoint() {
        return this.joint;
    }

    public int getPlacementPriority() {
        return this.placementPriority;
    }

    public int getSelectionPriority() {
        return this.selectionPriority;
    }

    public void setName(final Identifier name) {
        this.name = name;
    }

    public void setTarget(final Identifier target) {
        this.target = target;
    }

    public void setPool(final ResourceKey<StructureTemplatePool> pool) {
        this.pool = pool;
    }

    public void setFinalState(final String finalState) {
        this.finalState = finalState;
    }

    public void setJoint(final JointType joint) {
        this.joint = joint;
    }

    public void setPlacementPriority(final int placementPriority) {
        this.placementPriority = placementPriority;
    }

    public void setSelectionPriority(final int selectionPriority) {
        this.selectionPriority = selectionPriority;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.store(NAME, Identifier.CODEC, this.name);
        output.store(TARGET, Identifier.CODEC, this.target);
        output.store(POOL, POOL_CODEC, this.pool);
        output.putString(FINAL_STATE, this.finalState);
        output.store(JOINT, JointType.CODEC, this.joint);
        output.putInt(PLACEMENT_PRIORITY, this.placementPriority);
        output.putInt(SELECTION_PRIORITY, this.selectionPriority);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.name = (Identifier) input.read(NAME, Identifier.CODEC).orElse(EMPTY_ID);
        this.target = (Identifier) input.read(TARGET, Identifier.CODEC).orElse(EMPTY_ID);
        this.pool = (ResourceKey) input.read(POOL, POOL_CODEC).orElse(Pools.EMPTY);
        this.finalState = input.getStringOr(FINAL_STATE, DEFAULT_FINAL_STATE);
        this.joint = (JointType) input.read(JOINT, JointType.CODEC).orElseGet(() -> {
            return StructureTemplate.getDefaultJointType(getBlockState());
        });
        this.placementPriority = input.getIntOr(PLACEMENT_PRIORITY, 0);
        this.selectionPriority = input.getIntOr(SELECTION_PRIORITY, 0);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    public void generate(final ServerLevel level, final int levels, final boolean keepJigsaws) {
        BlockPos position = getBlockPos().relative(((FrontAndTop) getBlockState().getValue(JigsawBlock.ORIENTATION)).front());
        Registry<StructureTemplatePool> poolRegistry = level.registryAccess().lookupOrThrow((ResourceKey) Registries.TEMPLATE_POOL);
        Optional<Holder.Reference<StructureTemplatePool>> pool = poolRegistry.get(this.pool);
        if (pool.isPresent()) {
            JigsawPlacement.generateJigsaw(level, pool.get(), this.target, levels, position, keepJigsaws);
        } else {
            LOGGER.error("Unable to generate jigsaw with missing target pool {}", this.pool.identifier());
        }
    }
}
