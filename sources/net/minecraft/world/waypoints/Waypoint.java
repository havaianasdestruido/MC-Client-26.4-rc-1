package net.minecraft.world.waypoints;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.scores.TeamColor;

/* loaded from: client (1).jar:net/minecraft/world/waypoints/Waypoint.class */
public interface Waypoint {
    public static final AttributeModifier WAYPOINT_TRANSMIT_RANGE_HIDE_MODIFIER = new AttributeModifier(Identifier.withDefaultNamespace("waypoint_transmit_range_hide"), -1.0d, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    static Item.Properties addHideAttribute(final Item.Properties properties) {
        return properties.component(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().add(Attributes.WAYPOINT_TRANSMIT_RANGE, WAYPOINT_TRANSMIT_RANGE_HIDE_MODIFIER, EquipmentSlotGroup.HEAD, ItemAttributeModifiers.Display.hidden()).build());
    }

    /* loaded from: client (1).jar:net/minecraft/world/waypoints/Waypoint$Icon.class */
    public static class Icon {
        public static final Codec<Icon> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(ResourceKey.codec(WaypointStyleAssets.ROOT_ID).fieldOf("style").forGetter(icon -> {
                return icon.style;
            }), ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("color").forGetter(icon2 -> {
                return icon2.color;
            })).apply(i, Icon::new);
        });
        public static final StreamCodec<ByteBuf, Icon> STREAM_CODEC = StreamCodec.composite(ResourceKey.streamCodec(WaypointStyleAssets.ROOT_ID), icon -> {
            return icon.style;
        }, ByteBufCodecs.optional(ByteBufCodecs.RGB_COLOR), icon2 -> {
            return icon2.color;
        }, Icon::new);
        public static final Icon NULL = new Icon();
        public ResourceKey<WaypointStyleAsset> style;
        public Optional<Integer> color;

        public Icon() {
            this.style = WaypointStyleAssets.DEFAULT;
            this.color = Optional.empty();
        }

        private Icon(final ResourceKey<WaypointStyleAsset> style, final Optional<Integer> color) {
            this.style = WaypointStyleAssets.DEFAULT;
            this.color = Optional.empty();
            this.style = style;
            this.color = color;
        }

        public boolean hasData() {
            return this.style != WaypointStyleAssets.DEFAULT || this.color.isPresent();
        }

        public Icon cloneAndAssignStyle(final LivingEntity livingEntity) {
            ResourceKey<WaypointStyleAsset> overrideStyle = getOverrideStyle();
            Optional<Integer> colorOverride = this.color.or(() -> {
                return Optional.ofNullable(livingEntity.getTeam()).flatMap(t -> {
                    return t.getColor();
                }).map(teamColor -> {
                    return Integer.valueOf(teamColor == TeamColor.BLACK ? -13619152 : teamColor.rgb());
                });
            });
            if (overrideStyle == this.style && colorOverride.isEmpty()) {
                return this;
            }
            return new Icon(overrideStyle, colorOverride);
        }

        public void copyFrom(final Icon other) {
            this.color = other.color;
            this.style = other.style;
        }

        private ResourceKey<WaypointStyleAsset> getOverrideStyle() {
            return this.style != WaypointStyleAssets.DEFAULT ? this.style : WaypointStyleAssets.DEFAULT;
        }
    }
}
