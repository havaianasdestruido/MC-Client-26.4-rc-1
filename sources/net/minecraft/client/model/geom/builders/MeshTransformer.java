package net.minecraft.client.model.geom.builders;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/model/geom/builders/MeshTransformer.class */
public interface MeshTransformer {
    public static final MeshTransformer IDENTITY = mesh -> {
        return mesh;
    };

    MeshDefinition apply(MeshDefinition mesh);

    static MeshTransformer scaling(final float factor) {
        float yOffset = 24.016f * (1.0f - factor);
        return mesh -> {
            return mesh.transformed(pose -> {
                return pose.scaled(factor).translated(0.0f, yOffset, 0.0f);
            });
        };
    }

    static MeshTransformer scaled(final float factor) {
        return mesh -> {
            return mesh.transformed(pose -> {
                return pose.scaled(factor);
            });
        };
    }

    static MeshTransformer translating(final float dx, final float dy, final float dz) {
        return mesh -> {
            return mesh.transformed(pose -> {
                return pose.translated(dx, dy, dz);
            });
        };
    }
}
