package net.minecraft.world.level.levelgen.structure.pieces;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pieces/StructurePiecesBuilder.class */
public class StructurePiecesBuilder {
    private final List<StructurePiece> pieces = new ArrayList();

    public void addPiece(final StructurePiece piece) {
        this.pieces.add(piece);
    }

    public StructurePiece findCollisionPiece(final BoundingBox box) {
        return StructurePiece.findCollisionPiece(this.pieces, box);
    }

    @Deprecated
    public void offsetPiecesVertically(final int dy) {
        for (StructurePiece piece : this.pieces) {
            piece.move(0, dy, 0);
        }
    }

    @Deprecated
    public int moveBelowSeaLevel(final int seaLevel, final int minY, final RandomSource random, final int offset) {
        int maxY = seaLevel - offset;
        BoundingBox boundingBox = getBoundingBox();
        int y1Pos = boundingBox.getYSpan() + minY + 1;
        if (y1Pos < maxY) {
            y1Pos += random.nextInt(maxY - y1Pos);
        }
        int dy = y1Pos - boundingBox.maxY();
        offsetPiecesVertically(dy);
        return dy;
    }

    public void moveInsideHeights(final RandomSource random, final int lowestAllowed, final int highestAllowed) {
        int y0Pos;
        BoundingBox boundingBox = getBoundingBox();
        int heightSpan = ((highestAllowed - lowestAllowed) + 1) - boundingBox.getYSpan();
        if (heightSpan > 1) {
            y0Pos = lowestAllowed + random.nextInt(heightSpan);
        } else {
            y0Pos = lowestAllowed;
        }
        int dy = y0Pos - boundingBox.minY();
        offsetPiecesVertically(dy);
    }

    public PiecesContainer build() {
        if (this.pieces.isEmpty()) {
            return null;
        }
        return buildOrThrow();
    }

    public PiecesContainer buildOrThrow() {
        return new PiecesContainer(this.pieces);
    }

    public void clear() {
        this.pieces.clear();
    }

    public boolean isEmpty() {
        return this.pieces.isEmpty();
    }

    public BoundingBox getBoundingBox() {
        return StructurePiece.createBoundingBox(this.pieces.stream());
    }
}
