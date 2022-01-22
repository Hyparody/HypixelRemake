package net.hypixel.util.ugmenus.shapes;

import net.hypixel.util.ugmenus.Menu;

public class MenuRect extends MenuShape {
    private int minColumn;
    private int minRow;
    private int maxColumn;
    private int maxRow;

    private int[] slots;

    public MenuRect(Menu menu, int minRow, int minColumn, int maxRow, int maxColumn) {
        super(menu);

        this.minRow = minRow;
        this.minColumn = minColumn;
        this.maxRow = maxRow;
        this.maxColumn = maxColumn;

        this.slots = new int[(this.maxColumn - this.minColumn + 1) * (this.maxRow - this.minRow + 1)];
        int i = 0;
        for (int r = minRow; r <= maxRow; r++) {
            for (int c = minColumn; c <= maxColumn; c++) {
                this.slots[i++] = r * 9 + c;
            }
        }
    }

    @Override
    public int[] getSlots() {
        return this.slots;
    }
}
