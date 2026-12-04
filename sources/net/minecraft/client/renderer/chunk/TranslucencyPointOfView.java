package net.minecraft.client.renderer.chunk;

import java.util.Objects;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/TranslucencyPointOfView.class */
public final class TranslucencyPointOfView {
    private int x;
    private int y;
    private int z;

    public static TranslucencyPointOfView of(final Vec3 cameraPos, final long sectionNode) {
        return new TranslucencyPointOfView().set(cameraPos, sectionNode);
    }

    public TranslucencyPointOfView set(final Vec3 cameraPos, final long sectionPos) {
        this.x = getCoordinate(cameraPos.x(), SectionPos.x(sectionPos));
        this.y = getCoordinate(cameraPos.y(), SectionPos.y(sectionPos));
        this.z = getCoordinate(cameraPos.z(), SectionPos.z(sectionPos));
        return this;
    }

    private static int getCoordinate(final double cameraCoordinate, final int section) {
        int relativeSection = SectionPos.blockToSectionCoord(cameraCoordinate) - section;
        return Math.clamp(relativeSection, -1, 1);
    }

    public boolean isAxisAligned() {
        return this.x == 0 || this.y == 0 || this.z == 0;
    }

    public boolean equals(final Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof TranslucencyPointOfView) {
            TranslucencyPointOfView otherPerspective = (TranslucencyPointOfView) other;
            return this.x == otherPerspective.x && this.y == otherPerspective.y && this.z == otherPerspective.z;
        }
        return false;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.x), Integer.valueOf(this.y), Integer.valueOf(this.z));
    }
}
