package net.minecraft.world.level.block.entity;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.IdentifierException;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.entity.BoundingBoxRenderable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/StructureBlockEntity.class */
public class StructureBlockEntity extends BlockEntity implements BoundingBoxRenderable {
    private static final int SCAN_CORNER_BLOCKS_RANGE = 80;
    public static final int MAX_OFFSET_PER_AXIS = 48;
    public static final int MAX_SIZE_PER_AXIS = 48;
    public static final String AUTHOR_TAG = "author";
    private static final String DEFAULT_AUTHOR = "";
    private static final String DEFAULT_METADATA = "";
    private static final BlockPos DEFAULT_POS = new BlockPos(0, 1, 0);
    private static final Vec3i DEFAULT_SIZE = Vec3i.ZERO;
    private static final Rotation DEFAULT_ROTATION = Rotation.NONE;
    private static final Mirror DEFAULT_MIRROR = Mirror.NONE;
    private static final boolean DEFAULT_IGNORE_ENTITIES = true;
    private static final boolean DEFAULT_STRICT = false;
    private static final boolean DEFAULT_POWERED = false;
    private static final boolean DEFAULT_SHOW_AIR = false;
    private static final boolean DEFAULT_SHOW_BOUNDING_BOX = true;
    private static final float DEFAULT_INTEGRITY = 1.0f;
    private static final long DEFAULT_SEED = 0;
    private Identifier structureName;
    private String author;
    private String metaData;
    private BlockPos structurePos;
    private Vec3i structureSize;
    private Mirror mirror;
    private Rotation rotation;
    private StructureMode mode;
    private boolean ignoreEntities;
    private boolean strict;
    private boolean powered;
    private boolean showAir;
    private boolean showBoundingBox;
    private float integrity;
    private long seed;

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/StructureBlockEntity$UpdateType.class */
    public enum UpdateType {
        UPDATE_DATA,
        SAVE_AREA,
        LOAD_AREA,
        SCAN_AREA
    }

    public StructureBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.STRUCTURE_BLOCK, worldPosition, blockState);
        this.author = LocalTime.ROOT_LOCALE;
        this.metaData = LocalTime.ROOT_LOCALE;
        this.structurePos = DEFAULT_POS;
        this.structureSize = DEFAULT_SIZE;
        this.mirror = Mirror.NONE;
        this.rotation = Rotation.NONE;
        this.ignoreEntities = true;
        this.strict = false;
        this.powered = false;
        this.showAir = false;
        this.showBoundingBox = true;
        this.integrity = 1.0f;
        this.seed = 0L;
        this.mode = (StructureMode) blockState.getValue(StructureBlock.MODE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putString(JigsawBlockEntity.NAME, getStructureName());
        output.putString(AUTHOR_TAG, this.author);
        output.putString("metadata", this.metaData);
        output.putInt("posX", this.structurePos.getX());
        output.putInt("posY", this.structurePos.getY());
        output.putInt("posZ", this.structurePos.getZ());
        output.putInt("sizeX", this.structureSize.getX());
        output.putInt("sizeY", this.structureSize.getY());
        output.putInt("sizeZ", this.structureSize.getZ());
        output.store("rotation", Rotation.LEGACY_CODEC, this.rotation);
        output.store("mirror", Mirror.LEGACY_CODEC, this.mirror);
        output.store("mode", StructureMode.LEGACY_CODEC, this.mode);
        output.putBoolean("ignoreEntities", this.ignoreEntities);
        output.putBoolean("strict", this.strict);
        output.putBoolean("powered", this.powered);
        output.putBoolean("showair", this.showAir);
        output.putBoolean("showboundingbox", this.showBoundingBox);
        output.putFloat("integrity", this.integrity);
        output.putLong("seed", this.seed);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        setStructureName(input.getStringOr(JigsawBlockEntity.NAME, LocalTime.ROOT_LOCALE));
        this.author = input.getStringOr(AUTHOR_TAG, LocalTime.ROOT_LOCALE);
        this.metaData = input.getStringOr("metadata", LocalTime.ROOT_LOCALE);
        int xOffset = Math.clamp(input.getIntOr("posX", DEFAULT_POS.getX()), -48, 48);
        int yOffset = Math.clamp(input.getIntOr("posY", DEFAULT_POS.getY()), -48, 48);
        int zOffset = Math.clamp(input.getIntOr("posZ", DEFAULT_POS.getZ()), -48, 48);
        this.structurePos = new BlockPos(xOffset, yOffset, zOffset);
        int width = Math.clamp(input.getIntOr("sizeX", DEFAULT_SIZE.getX()), 0, 48);
        int height = Math.clamp(input.getIntOr("sizeY", DEFAULT_SIZE.getY()), 0, 48);
        int depth = Math.clamp(input.getIntOr("sizeZ", DEFAULT_SIZE.getZ()), 0, 48);
        this.structureSize = new Vec3i(width, height, depth);
        this.rotation = (Rotation) input.read("rotation", Rotation.LEGACY_CODEC).orElse(DEFAULT_ROTATION);
        this.mirror = (Mirror) input.read("mirror", Mirror.LEGACY_CODEC).orElse(DEFAULT_MIRROR);
        this.mode = (StructureMode) input.read("mode", StructureMode.LEGACY_CODEC).orElse(StructureMode.DATA);
        this.ignoreEntities = input.getBooleanOr("ignoreEntities", true);
        this.strict = input.getBooleanOr("strict", false);
        this.powered = input.getBooleanOr("powered", false);
        this.showAir = input.getBooleanOr("showair", false);
        this.showBoundingBox = input.getBooleanOr("showboundingbox", true);
        this.integrity = input.getFloatOr("integrity", 1.0f);
        this.seed = input.getLongOr("seed", 0L);
        updateBlockState();
    }

    private void updateBlockState() {
        if (this.level == null) {
            return;
        }
        BlockPos pos = getBlockPos();
        BlockState blockState = this.level.getBlockState(pos);
        if (blockState.is((BlockState) Blocks.STRUCTURE_BLOCK)) {
            this.level.setBlock(pos, blockState.setValue(StructureBlock.MODE, this.mode), 2);
        }
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    public boolean usedBy(final Player player) {
        if (!player.canUseGameMasterBlocks()) {
            return false;
        }
        if (player.level().isClientSide()) {
            player.openStructureBlock(this);
            return true;
        }
        return true;
    }

    public String getStructureName() {
        return this.structureName == null ? LocalTime.ROOT_LOCALE : this.structureName.toString();
    }

    public boolean hasStructureName() {
        return this.structureName != null;
    }

    public void setStructureName(final String structureName) {
        setStructureName(StringUtil.isNullOrEmpty(structureName) ? null : Identifier.tryParse(structureName));
    }

    public void setStructureName(final Identifier structureName) {
        this.structureName = structureName;
    }

    public void createdBy(final LivingEntity creator) {
        this.author = creator.getPlainTextName();
    }

    public BlockPos getStructurePos() {
        return this.structurePos;
    }

    public void setStructurePos(final BlockPos structurePos) {
        this.structurePos = structurePos;
    }

    public Vec3i getStructureSize() {
        return this.structureSize;
    }

    public void setStructureSize(final Vec3i structureSize) {
        this.structureSize = structureSize;
    }

    public Mirror getMirror() {
        return this.mirror;
    }

    public void setMirror(final Mirror mirror) {
        this.mirror = mirror;
    }

    public Rotation getRotation() {
        return this.rotation;
    }

    public void setRotation(final Rotation rotation) {
        this.rotation = rotation;
    }

    public String getMetaData() {
        return this.metaData;
    }

    public void setMetaData(final String metaData) {
        this.metaData = metaData;
    }

    public StructureMode getMode() {
        return this.mode;
    }

    public void setMode(final StructureMode mode) {
        this.mode = mode;
        BlockState state = this.level.getBlockState(getBlockPos());
        if (state.is((BlockState) Blocks.STRUCTURE_BLOCK)) {
            this.level.setBlock(getBlockPos(), state.setValue(StructureBlock.MODE, mode), 2);
        }
    }

    public boolean isIgnoreEntities() {
        return this.ignoreEntities;
    }

    public boolean isStrict() {
        return this.strict;
    }

    public void setIgnoreEntities(final boolean ignoreEntities) {
        this.ignoreEntities = ignoreEntities;
    }

    public void setStrict(final boolean strict) {
        this.strict = strict;
    }

    public float getIntegrity() {
        return this.integrity;
    }

    public void setIntegrity(final float integrity) {
        this.integrity = integrity;
    }

    public long getSeed() {
        return this.seed;
    }

    public void setSeed(final long seed) {
        this.seed = seed;
    }

    public boolean detectSize() {
        if (this.mode != StructureMode.SAVE) {
            return false;
        }
        BlockPos pos = getBlockPos();
        return getEnclosingBoundingBox(this.level, pos, this.structureName).filter(bb -> {
            int deltaX = bb.maxX() - bb.minX();
            int deltaY = bb.maxY() - bb.minY();
            int deltaZ = bb.maxZ() - bb.minZ();
            if (deltaX > 1 && deltaY > 1 && deltaZ > 1) {
                this.structurePos = new BlockPos((bb.minX() - pos.getX()) + 1, (bb.minY() - pos.getY()) + 1, (bb.minZ() - pos.getZ()) + 1);
                this.structureSize = new Vec3i(deltaX - 1, deltaY - 1, deltaZ - 1);
                setChanged();
                BlockState state = this.level.getBlockState(pos);
                this.level.sendBlockUpdated(pos, state, state, 3);
                return true;
            }
            return false;
        }).isPresent();
    }

    private static Optional<BoundingBox> getEnclosingBoundingBox(final Level level, final BlockPos selfPos, final Identifier structureName) {
        MutableInt cornerCount = new MutableInt();
        MutableObject<BoundingBox> result = new MutableObject<>();
        BlockPos corner1 = new BlockPos(selfPos.getX() - 80, level.getMinY(), selfPos.getZ() - 80);
        BlockPos corner2 = new BlockPos(selfPos.getX() + 80, level.getMaxY(), selfPos.getZ() + 80);
        level.findBlocksIn(corner1, corner2).filterState(state -> {
            return state.is((BlockState) Blocks.STRUCTURE_BLOCK);
        }).forEach(pos, blockState -> {
            level.getBlockEntity(pos, BlockEntityTypes.STRUCTURE_BLOCK).ifPresent(blockEntity -> {
                if (blockEntity.mode == StructureMode.CORNER && Objects.equals(structureName, blockEntity.structureName)) {
                    cornerCount.increment();
                    BoundingBox boundingBox = (BoundingBox) result.get();
                    if (boundingBox == null) {
                        result.setValue(new BoundingBox(pos));
                    } else {
                        boundingBox.encapsulate(pos);
                    }
                }
            });
        });
        switch (((Number) cornerCount.get()).intValue()) {
            case 0:
                return Optional.empty();
            case 1:
                return Optional.of(((BoundingBox) Objects.requireNonNull((BoundingBox) result.get())).encapsulate(selfPos));
            default:
                return Optional.of((BoundingBox) Objects.requireNonNull((BoundingBox) result.get()));
        }
    }

    public boolean saveStructure() {
        if (this.mode != StructureMode.SAVE) {
            return false;
        }
        return saveStructure(true);
    }

    public boolean saveStructure(final boolean saveToDisk) {
        if (this.structureName != null) {
            Level level = this.level;
            if (!(level instanceof ServerLevel)) {
                return false;
            }
            ServerLevel serverLevel = (ServerLevel) level;
            BlockPos pos = getBlockPos().offset((Vec3i) this.structurePos);
            return saveStructure(serverLevel, this.structureName, pos, this.structureSize, this.ignoreEntities, this.author, saveToDisk, List.of());
        }
        return false;
    }

    public static boolean saveStructure(final ServerLevel level, final Identifier structureName, final BlockPos pos, final Vec3i structureSize, final boolean ignoreEntities, final String author, final boolean saveToDisk, final List<Block> ignoreBlocks) {
        StructureTemplateManager manager = level.getStructureTemplateManager();
        StructureTemplate structureTemplate = StructureTemplate.createFromWorld(level, pos, structureSize, author, !ignoreEntities, Stream.concat(ignoreBlocks.stream(), Stream.of(Blocks.STRUCTURE_VOID)).toList());
        manager.store(structureName, structureTemplate);
        if (saveToDisk) {
            try {
                return manager.save(structureName);
            } catch (IdentifierException e) {
                return false;
            }
        }
        return true;
    }

    public static RandomSource createRandom(final long seed) {
        if (seed == 0) {
            return RandomSource.create(Util.getMillis());
        }
        return RandomSource.create(seed);
    }

    public boolean placeStructureIfSameSize(final ServerLevel level) {
        StructureTemplate template;
        if (this.mode != StructureMode.LOAD || this.structureName == null || (template = level.getStructureTemplateManager().get(this.structureName).orElse(null)) == null) {
            return false;
        }
        if (template.getSize().equals(this.structureSize)) {
            placeStructure(level, template);
            return true;
        }
        loadStructureInfo(template);
        return false;
    }

    public boolean loadStructureInfo(final ServerLevel level) {
        StructureTemplate template = getStructureTemplate(level);
        if (template == null) {
            return false;
        }
        loadStructureInfo(template);
        return true;
    }

    private void loadStructureInfo(final StructureTemplate structureTemplate) {
        this.author = !StringUtil.isNullOrEmpty(structureTemplate.getAuthor()) ? structureTemplate.getAuthor() : LocalTime.ROOT_LOCALE;
        this.structureSize = structureTemplate.getSize();
        setChanged();
    }

    public void placeStructure(final ServerLevel level) {
        StructureTemplate template = getStructureTemplate(level);
        if (template != null) {
            placeStructure(level, template);
        }
    }

    private StructureTemplate getStructureTemplate(final ServerLevel level) {
        if (this.structureName == null) {
            return null;
        }
        return level.getStructureTemplateManager().get(this.structureName).orElse(null);
    }

    private void placeStructure(final ServerLevel level, final StructureTemplate template) {
        loadStructureInfo(template);
        StructurePlaceSettings placeSettings = new StructurePlaceSettings().setMirror(this.mirror).setRotation(this.rotation).setIgnoreEntities(this.ignoreEntities).setKnownShape(this.strict);
        if (this.integrity < 1.0f) {
            placeSettings.clearProcessors().addProcessor(new BlockRotProcessor(Math.clamp(this.integrity, 0.0f, 1.0f))).setRandom(createRandom(this.seed));
        }
        BlockPos pos = getBlockPos().offset((Vec3i) this.structurePos);
        if (SharedConstants.DEBUG_STRUCTURE_EDIT_MODE) {
            BlockPos.betweenClosed(pos, pos.offset(this.structureSize)).forEach(p -> {
                level.setBlock(p, Blocks.STRUCTURE_VOID.defaultBlockState(), 2);
            });
        }
        template.placeInWorld(level, pos, pos, placeSettings, createRandom(this.seed), 2 | (this.strict ? Block.UPDATE_SKIP_ALL_SIDEEFFECTS : 0));
    }

    public void unloadStructure() {
        if (this.structureName == null) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) this.level;
        StructureTemplateManager manager = serverLevel.getStructureTemplateManager();
        manager.remove(this.structureName);
    }

    public boolean isStructureLoadable() {
        if (this.mode != StructureMode.LOAD || this.level.isClientSide() || this.structureName == null) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel) this.level;
        StructureTemplateManager manager = serverLevel.getStructureTemplateManager();
        try {
            return manager.get(this.structureName).isPresent();
        } catch (IdentifierException e) {
            return false;
        }
    }

    public boolean isPowered() {
        return this.powered;
    }

    public void setPowered(final boolean powered) {
        this.powered = powered;
    }

    public boolean getShowAir() {
        return this.showAir;
    }

    public void setShowAir(final boolean showAir) {
        this.showAir = showAir;
    }

    public boolean getShowBoundingBox() {
        return this.showBoundingBox;
    }

    public void setShowBoundingBox(final boolean showBoundingBox) {
        this.showBoundingBox = showBoundingBox;
    }

    @Override // net.minecraft.world.level.block.entity.BoundingBoxRenderable
    public BoundingBoxRenderable.Mode renderMode() {
        if (this.mode != StructureMode.SAVE && this.mode != StructureMode.LOAD) {
            return BoundingBoxRenderable.Mode.NONE;
        }
        if (this.mode == StructureMode.SAVE && this.showAir) {
            return BoundingBoxRenderable.Mode.BOX_AND_INVISIBLE_BLOCKS;
        }
        if (this.mode == StructureMode.SAVE || this.showBoundingBox) {
            return BoundingBoxRenderable.Mode.BOX;
        }
        return BoundingBoxRenderable.Mode.NONE;
    }

    @Override // net.minecraft.world.level.block.entity.BoundingBoxRenderable
    public BoundingBoxRenderable.RenderableBox getRenderableBox() {
        int xDiff;
        int zDiff;
        int x0;
        int z0;
        int x1;
        int z1;
        BlockPos pos = getStructurePos();
        Vec3i size = getStructureSize();
        int xOrigin = pos.getX();
        int zOrigin = pos.getZ();
        int y0 = pos.getY();
        int y1 = y0 + size.getY();
        switch (this.mirror) {
            case LEFT_RIGHT:
                xDiff = size.getX();
                zDiff = -size.getZ();
                break;
            case FRONT_BACK:
                xDiff = -size.getX();
                zDiff = size.getZ();
                break;
            default:
                xDiff = size.getX();
                zDiff = size.getZ();
                break;
        }
        switch (this.rotation) {
            case CLOCKWISE_90:
                x0 = zDiff < 0 ? xOrigin : xOrigin + 1;
                z0 = xDiff < 0 ? zOrigin + 1 : zOrigin;
                x1 = x0 - zDiff;
                z1 = z0 + xDiff;
                break;
            case CLOCKWISE_180:
                x0 = xDiff < 0 ? xOrigin : xOrigin + 1;
                z0 = zDiff < 0 ? zOrigin : zOrigin + 1;
                x1 = x0 - xDiff;
                z1 = z0 - zDiff;
                break;
            case COUNTERCLOCKWISE_90:
                x0 = zDiff < 0 ? xOrigin + 1 : xOrigin;
                z0 = xDiff < 0 ? zOrigin : zOrigin + 1;
                x1 = x0 + zDiff;
                z1 = z0 - xDiff;
                break;
            default:
                x0 = xDiff < 0 ? xOrigin + 1 : xOrigin;
                z0 = zDiff < 0 ? zOrigin + 1 : zOrigin;
                x1 = x0 + xDiff;
                z1 = z0 + zDiff;
                break;
        }
        return BoundingBoxRenderable.RenderableBox.fromCorners(x0, y0, z0, x1, y1, z1);
    }
}
