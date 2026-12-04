package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.PostSpawnProcessor;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ArmorStandItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/PlaceArmorStandDispenseBehavior.class */
public class PlaceArmorStandDispenseBehavior implements DispenseBehavior {
    public static final PlaceArmorStandDispenseBehavior INSTANCE = new PlaceArmorStandDispenseBehavior();
    public static final MapCodec<PlaceArmorStandDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private PlaceArmorStandDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        Direction direction = (Direction) source.state().getValue(DispenserBlock.FACING);
        BlockPos pos = source.pos().relative(direction);
        ServerLevel serverLevel = source.level();
        PostSpawnProcessor<ArmorStand> postSpawnConfig = EntityType.appendDefaultStackConfig(armorStand -> {
            armorStand.setYRot(direction.toYRot());
        }, serverLevel, dispensed, null);
        ArmorStand armorStand2 = EntityTypes.ARMOR_STAND.spawn(serverLevel, postSpawnConfig, pos, EntitySpawnReason.DISPENSER, false, false);
        if (armorStand2 != null) {
            ArmorStandItem.playSound(serverLevel, armorStand2);
            dispensed.shrink(1);
        }
        return DispenseBehavior.DispenseResult.success(dispensed);
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<PlaceArmorStandDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
