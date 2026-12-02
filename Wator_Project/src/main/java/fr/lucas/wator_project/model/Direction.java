package fr.lucas.wator_project.model;

/** Les quatre directions qui mènent d'une case à ses voisines. */
enum Direction {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    private final int rowOffset;
    private final int columnOffset;

    Direction(int rowOffset, int columnOffset) {
        this.rowOffset = rowOffset;
        this.columnOffset = columnOffset;
    }

    int getRowOffset() {
        return rowOffset;
    }

    int getColumnOffset() {
        return columnOffset;
    }
}
