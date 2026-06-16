package quoridor;

import java.util.Objects;

public final class Wall {
    private final int row;
    private final int col;
    private final WallOrientation orientation;

    public Wall(int row, int col, WallOrientation orientation) {
        this.row = row;
        this.col = col;
        this.orientation = Objects.requireNonNull(orientation, "orientation");
    }

    public int row() {
        return row;
    }

    public int col() {
        return col;
    }

    public WallOrientation orientation() {
        return orientation;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Wall)) {
            return false;
        }
        Wall other = (Wall) obj;
        return row == other.row && col == other.col && orientation == other.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col, orientation);
    }

    @Override
    public String toString() {
        return orientation + " wall at (" + row + ", " + col + ")";
    }
}
