package quoridor;

import java.util.Objects;

public final class PlayerState {
    private final PlayerId id;
    private final Position position;
    private final int remainingWalls;
    private final int goalRow;

    public PlayerState(PlayerId id, Position position, int remainingWalls, int goalRow) {
        this.id = Objects.requireNonNull(id, "id");
        this.position = Objects.requireNonNull(position, "position");
        this.remainingWalls = remainingWalls;
        this.goalRow = goalRow;
    }

    public PlayerId id() {
        return id;
    }

    public Position position() {
        return position;
    }

    public int remainingWalls() {
        return remainingWalls;
    }

    public int goalRow() {
        return goalRow;
    }

    @Override
    public String toString() {
        return id + " at " + position + ", walls=" + remainingWalls + ", goalRow=" + goalRow;
    }
}
