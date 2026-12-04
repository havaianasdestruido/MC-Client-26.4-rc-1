package net.minecraft.client.model;

import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;

/* loaded from: client (1).jar:net/minecraft/client/model/ArmorStandModelTransformer.class */
public class ArmorStandModelTransformer implements MeshTransformer {
    public static final MeshTransformer ARMOR_STAND_SMALL = new ArmorStandModelTransformer(false);
    public static final MeshTransformer ARMOR_STAND_SMALL_ARMOR = new ArmorStandModelTransformer(true);
    private static final float HEAD_OFFSET_Y = 16.0f;
    private static final float SMALL_SCALE_FACTOR = 2.0f;
    private static final float BODY_OFFSET_Y = 24.0f;
    private static final float HEAD_SCALE_BASE = 1.5f;
    private static final float BODY_SCALE_BASE = 1.0f;
    private final boolean armor;

    private ArmorStandModelTransformer(final boolean armor) {
        this.armor = armor;
    }

    @Override // net.minecraft.client.model.geom.builders.MeshTransformer
    public MeshDefinition apply(final MeshDefinition mesh) {
        PartDefinition transformed;
        UnaryOperator<PartPose> headTransform = p -> {
            return p.translated(0.0f, 16.0f, 0.0f).scaled(0.75f);
        };
        UnaryOperator<PartPose> bodyTransform = p2 -> {
            return p2.translated(0.0f, 24.0f, 0.0f).scaled(0.5f);
        };
        MeshDefinition smallMesh = new MeshDefinition();
        for (Map.Entry<String, PartDefinition> entry : mesh.getRoot().getChildren()) {
            String name = entry.getKey();
            PartDefinition part = entry.getValue();
            boolean isHead = PartNames.HEAD.equals(name);
            if (isHead && this.armor) {
                transformed = part.transformed(headTransform);
            } else if (isHead) {
                PartDefinition smallPart = part.transformed(headTransform);
                transformed = smallPart.transformCubes(c -> {
                    return c.growByFactor(0.6666667f, 1.0f, 0.6666667f);
                });
            } else {
                transformed = part.transformed(bodyTransform);
            }
            PartDefinition transformed2 = transformed;
            smallMesh.getRoot().addOrReplaceChild(name, transformed2);
        }
        return smallMesh;
    }
}
