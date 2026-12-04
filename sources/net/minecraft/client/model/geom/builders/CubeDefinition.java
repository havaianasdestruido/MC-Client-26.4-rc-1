package net.minecraft.client.model.geom.builders;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/model/geom/builders/CubeDefinition.class */
public final class CubeDefinition {
    private final String comment;
    private final Vector3fc origin;
    private final Vector3fc dimensions;
    private final CubeDeformation grow;
    private final boolean mirror;
    private final UVPair texCoord;
    private final UVPair texScale;
    private final Set<Direction> visibleFaces;

    public CubeDefinition(final String comment, final float xTexOffs, final float yTexOffs, final float minX, final float minY, final float minZ, final float width, final float height, final float depth, final CubeDeformation grow, final boolean mirror, final float xTexScale, final float yTexScale, final Set<Direction> visibleFaces) {
        this.comment = comment;
        this.texCoord = new UVPair(xTexOffs, yTexOffs);
        this.origin = new Vector3f(minX, minY, minZ);
        this.dimensions = new Vector3f(width, height, depth);
        this.grow = grow;
        this.mirror = mirror;
        this.texScale = new UVPair(xTexScale, yTexScale);
        this.visibleFaces = visibleFaces;
    }

    public CubeDefinition growByFactor(final float scaleX, final float scaleY, final float scaleZ) {
        Vector3f newDimensions = new Vector3f(this.dimensions.x() * scaleX, this.dimensions.y() * scaleY, this.dimensions.z() * scaleZ);
        CubeDeformation newGrow = new CubeDeformation(this.grow.growX + ((newDimensions.x() - this.dimensions.x()) / 2.0f), this.grow.growY + ((newDimensions.y() - this.dimensions.y()) / 2.0f), this.grow.growZ + ((newDimensions.z() - this.dimensions.z()) / 2.0f));
        return new CubeDefinition(this.comment, this.texCoord.u(), this.texCoord.v(), this.origin.x(), this.origin.y(), this.origin.z(), this.dimensions.x(), this.dimensions.y(), this.dimensions.z(), newGrow, this.mirror, this.texScale.u(), this.texScale.v(), this.visibleFaces);
    }

    public ModelPart.Cube bake(final int texScaleX, final int texScaleY) {
        return new ModelPart.Cube((int) this.texCoord.u(), (int) this.texCoord.v(), this.origin.x(), this.origin.y(), this.origin.z(), this.dimensions.x(), this.dimensions.y(), this.dimensions.z(), this.grow.growX, this.grow.growY, this.grow.growZ, this.mirror, texScaleX * this.texScale.u(), texScaleY * this.texScale.v(), this.visibleFaces);
    }
}
