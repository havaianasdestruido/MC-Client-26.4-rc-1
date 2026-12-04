package net.minecraft.client.gui.layouts;

import com.mojang.math.Divisor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.gui.layouts.AbstractLayout;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/layouts/GridLayout.class */
public class GridLayout extends AbstractLayout {
    private final List<ChildContainer> children;
    private final LayoutSettings defaultCellSettings;
    private int rowSpacing;
    private int columnSpacing;

    public GridLayout() {
        this(0, 0);
    }

    public GridLayout(final int x, final int y) {
        super(x, y, 0, 0);
        this.children = new ArrayList();
        this.defaultCellSettings = LayoutSettings.defaults();
        this.rowSpacing = 0;
        this.columnSpacing = 0;
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void arrangeElements() {
        super.arrangeElements();
        int maxRow = 0;
        int maxColumn = 0;
        for (ChildContainer child : this.children) {
            maxRow = Math.max(child.getLastOccupiedRow(), maxRow);
            maxColumn = Math.max(child.getLastOccupiedColumn(), maxColumn);
        }
        int[] maxColumnWidths = new int[maxColumn + 1];
        int[] maxRowHeights = new int[maxRow + 1];
        for (ChildContainer child2 : this.children) {
            int childHeight = child2.getHeight() - ((child2.occupiedRows - 1) * this.rowSpacing);
            Divisor heightDivisor = new Divisor(childHeight, child2.occupiedRows);
            for (int row = child2.row; row <= child2.getLastOccupiedRow(); row++) {
                maxRowHeights[row] = Math.max(maxRowHeights[row], heightDivisor.nextInt());
            }
            int childWidth = child2.getWidth() - ((child2.occupiedColumns - 1) * this.columnSpacing);
            Divisor widthDivisor = new Divisor(childWidth, child2.occupiedColumns);
            for (int column = child2.column; column <= child2.getLastOccupiedColumn(); column++) {
                maxColumnWidths[column] = Math.max(maxColumnWidths[column], widthDivisor.nextInt());
            }
        }
        int[] columnXOffsets = new int[maxColumn + 1];
        int[] rowYOffsets = new int[maxRow + 1];
        columnXOffsets[0] = 0;
        for (int column2 = 1; column2 <= maxColumn; column2++) {
            columnXOffsets[column2] = columnXOffsets[column2 - 1] + maxColumnWidths[column2 - 1] + this.columnSpacing;
        }
        rowYOffsets[0] = 0;
        for (int row2 = 1; row2 <= maxRow; row2++) {
            rowYOffsets[row2] = rowYOffsets[row2 - 1] + maxRowHeights[row2 - 1] + this.rowSpacing;
        }
        for (ChildContainer child3 : this.children) {
            int availableWidth = 0;
            for (int column3 = child3.column; column3 <= child3.getLastOccupiedColumn(); column3++) {
                availableWidth += maxColumnWidths[column3];
            }
            child3.setX(getX() + columnXOffsets[child3.column], availableWidth + (this.columnSpacing * (child3.occupiedColumns - 1)));
            int availableHeight = 0;
            for (int row3 = child3.row; row3 <= child3.getLastOccupiedRow(); row3++) {
                availableHeight += maxRowHeights[row3];
            }
            child3.setY(getY() + rowYOffsets[child3.row], availableHeight + (this.rowSpacing * (child3.occupiedRows - 1)));
        }
        this.width = columnXOffsets[maxColumn] + maxColumnWidths[maxColumn];
        this.height = rowYOffsets[maxRow] + maxRowHeights[maxRow];
    }

    public <T extends LayoutElement> T addChild(final T child, final int row, final int column) {
        return (T) addChild((GridLayout) child, row, column, newCellSettings());
    }

    public <T extends LayoutElement> T addChild(final T child, final int row, final int column, final LayoutSettings cellSettings) {
        return (T) addChild((GridLayout) child, row, column, 1, 1, cellSettings);
    }

    public <T extends LayoutElement> T addChild(final T child, final int row, final int column, final Consumer<LayoutSettings> layoutSettingsAdjustments) {
        return (T) addChild((GridLayout) child, row, column, 1, 1, (LayoutSettings) Util.make(newCellSettings(), layoutSettingsAdjustments));
    }

    public <T extends LayoutElement> T addChild(final T child, final int row, final int column, final int rows, final int columns) {
        return (T) addChild((GridLayout) child, row, column, rows, columns, newCellSettings());
    }

    public <T extends LayoutElement> T addChild(final T child, final int row, final int column, final int rows, final int columns, final LayoutSettings cellSettings) {
        if (rows < 1) {
            throw new IllegalArgumentException("Occupied rows must be at least 1");
        }
        if (columns < 1) {
            throw new IllegalArgumentException("Occupied columns must be at least 1");
        }
        this.children.add(new ChildContainer(child, row, column, rows, columns, cellSettings));
        return child;
    }

    public <T extends LayoutElement> T addChild(final T child, final int row, final int column, final int rows, final int columns, final Consumer<LayoutSettings> layoutSettingsAdjustments) {
        return (T) addChild((GridLayout) child, row, column, rows, columns, (LayoutSettings) Util.make(newCellSettings(), layoutSettingsAdjustments));
    }

    public GridLayout columnSpacing(final int columnSpacing) {
        this.columnSpacing = columnSpacing;
        return this;
    }

    public GridLayout rowSpacing(final int rowSpacing) {
        this.rowSpacing = rowSpacing;
        return this;
    }

    public GridLayout spacing(final int spacing) {
        return columnSpacing(spacing).rowSpacing(spacing);
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void visitChildren(final Consumer<LayoutElement> layoutElementVisitor) {
        this.children.forEach(child -> {
            layoutElementVisitor.accept(child.child);
        });
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void removeChildren() {
        this.children.clear();
    }

    public LayoutSettings newCellSettings() {
        return this.defaultCellSettings.copy();
    }

    public LayoutSettings defaultCellSetting() {
        return this.defaultCellSettings;
    }

    public RowHelper createRowHelper(final int columns) {
        return new RowHelper(this, columns);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/layouts/GridLayout$ChildContainer.class */
    public static class ChildContainer extends AbstractLayout.AbstractChildWrapper {
        private final int row;
        private final int column;
        private final int occupiedRows;
        private final int occupiedColumns;

        private ChildContainer(final LayoutElement widget, final int row, final int column, final int occupiedRows, final int occupiedColumns, final LayoutSettings cellSettings) {
            super(widget, cellSettings.getExposed());
            this.row = row;
            this.column = column;
            this.occupiedRows = occupiedRows;
            this.occupiedColumns = occupiedColumns;
        }

        public int getLastOccupiedRow() {
            return (this.row + this.occupiedRows) - 1;
        }

        public int getLastOccupiedColumn() {
            return (this.column + this.occupiedColumns) - 1;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/layouts/GridLayout$RowHelper.class */
    public final class RowHelper {
        private final int columns;
        private int index;
        final /* synthetic */ GridLayout this$0;

        private RowHelper(final GridLayout this$0, final int columns) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.columns = columns;
        }

        public <T extends LayoutElement> T addChild(final T widget) {
            return (T) addChild((RowHelper) widget, 1);
        }

        public <T extends LayoutElement> T addChild(final T widget, final int columnWidth) {
            return (T) addChild(widget, columnWidth, defaultCellSetting());
        }

        public <T extends LayoutElement> T addChild(final T widget, final LayoutSettings layoutSettings) {
            return (T) addChild(widget, 1, layoutSettings);
        }

        public <T extends LayoutElement> T addChild(final T widget, final int columnWidth, final LayoutSettings layoutSettings) {
            int row = this.index / this.columns;
            int columnBegin = this.index % this.columns;
            if (columnBegin + columnWidth > this.columns) {
                row++;
                columnBegin = 0;
                this.index = Mth.roundToward(this.index, this.columns);
            }
            this.index += columnWidth;
            return (T) this.this$0.addChild((GridLayout) widget, row, columnBegin, 1, columnWidth, layoutSettings);
        }

        public GridLayout getGrid() {
            return this.this$0;
        }

        public LayoutSettings newCellSettings() {
            return this.this$0.newCellSettings();
        }

        public LayoutSettings defaultCellSetting() {
            return this.this$0.defaultCellSetting();
        }
    }
}
