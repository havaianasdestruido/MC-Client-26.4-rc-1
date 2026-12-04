package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/MapBannerBlockPosFormatFix.class */
public class MapBannerBlockPosFormatFix extends DataFix {
    public MapBannerBlockPosFormatFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> type = getInputSchema().getType(References.SAVED_DATA_MAP_DATA);
        OpticFinder<?> dataF = type.findField("data");
        OpticFinder<?> bannersF = dataF.type().findField("banners");
        OpticFinder<?> bannerF = DSL.typeFinder(bannersF.type().getElement());
        return fixTypeEverywhereTyped("MapBannerBlockPosFormatFix", type, input -> {
            return input.updateTyped(dataF, data -> {
                return data.updateTyped(bannersF, banners -> {
                    return banners.updateTyped(bannerF, banner -> {
                        return banner.update(DSL.remainderFinder(), bannerTag -> {
                            return bannerTag.update(Entity.TAG_POS, ExtraDataFixUtils::fixBlockPos);
                        });
                    });
                });
            });
        });
    }
}
