package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/EntityAttachments.class */
public class EntityAttachments {
    private final Map<EntityAttachment, List<Vec3>> attachments;

    private EntityAttachments(final Map<EntityAttachment, List<Vec3>> attachments) {
        this.attachments = attachments;
    }

    public static EntityAttachments createDefault(final float width, final float height) {
        return builder().build(width, height);
    }

    public static Builder builder() {
        return new Builder();
    }

    public EntityAttachments scale(final float x, final float y, final float z) {
        return new EntityAttachments(Util.makeEnumMap(EntityAttachment.class, attachment -> {
            List<Vec3> list = new ArrayList<>();
            for (Vec3 vec3 : this.attachments.get(attachment)) {
                list.add(vec3.multiply(x, y, z));
            }
            return list;
        }));
    }

    public Vec3 getNullable(final EntityAttachment attachment, final int index, final float rotY) {
        List<Vec3> points = this.attachments.get(attachment);
        if (index < 0 || index >= points.size()) {
            return null;
        }
        return transformPoint(points.get(index), rotY);
    }

    public Vec3 get(final EntityAttachment attachment, final int index, final float rotY) {
        Vec3 point = getNullable(attachment, index, rotY);
        if (point == null) {
            throw new IllegalStateException("Had no attachment point of type: " + String.valueOf(attachment) + " for index: " + index);
        }
        return point;
    }

    public Vec3 getAverage(final EntityAttachment attachment) {
        List<Vec3> points = this.attachments.get(attachment);
        if (points == null || points.isEmpty()) {
            throw new IllegalStateException("No attachment points of type: PASSENGER");
        }
        Vec3 sum = Vec3.ZERO;
        for (Vec3 point : points) {
            sum = sum.add(point);
        }
        return sum.scale(1.0f / points.size());
    }

    public Vec3 getClamped(final EntityAttachment attachment, final int index, final float rotY) {
        List<Vec3> points = this.attachments.get(attachment);
        if (points.isEmpty()) {
            throw new IllegalStateException("Had no attachment points of type: " + String.valueOf(attachment));
        }
        Vec3 point = points.get(Math.clamp(index, 0, points.size() - 1));
        return transformPoint(point, rotY);
    }

    private static Vec3 transformPoint(final Vec3 point, final float rotY) {
        return point.yRot((-rotY) * 0.017453292f);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/EntityAttachments$Builder.class */
    public static class Builder {
        private final Map<EntityAttachment, List<Vec3>> attachments = new EnumMap(EntityAttachment.class);

        private Builder() {
        }

        public Builder attach(final EntityAttachment attachment, final float x, final float y, final float z) {
            return attach(attachment, new Vec3(x, y, z));
        }

        public Builder attach(final EntityAttachment attachment, final Vec3 point) {
            this.attachments.computeIfAbsent(attachment, a -> {
                return new ArrayList(1);
            }).add(point);
            return this;
        }

        public EntityAttachments build(final float width, final float height) {
            Map<EntityAttachment, List<Vec3>> attachments = Util.makeEnumMap(EntityAttachment.class, attachment -> {
                List<Vec3> points = this.attachments.get(attachment);
                return points == null ? attachment.createFallbackPoints(width, height) : List.copyOf(points);
            });
            return new EntityAttachments(attachments);
        }
    }
}
