package net.minecraft.world.level.storage.loot.providers.score;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.scores.ScoreHolder;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/score/ScoreboardNameProvider.class */
public interface ScoreboardNameProvider extends Validatable {
    ScoreHolder getScoreHolder(LootContext context);

    MapCodec<? extends ScoreboardNameProvider> codec();
}
