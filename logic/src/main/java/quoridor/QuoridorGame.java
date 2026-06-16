package quoridor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;

public class QuoridorGame {
    public static final int BOARD_SIZE = 9;
    public static final int WALL_GRID_SIZE = BOARD_SIZE - 1;
    public static final int INITIAL_WALLS_PER_PLAYER = 10;

    private static final int PLAYER_ONE_GOAL_ROW = 0;
    private static final int PLAYER_TWO_GOAL_ROW = BOARD_SIZE - 1;

    private final Position[] positions;
    private final int[] remainingWalls;
    private final Set<Wall> walls;
    private PlayerId currentPlayer;
    private PlayerId winner;

    public QuoridorGame() {
        this(
                new Position(BOARD_SIZE - 1, BOARD_SIZE / 2),
                new Position(0, BOARD_SIZE / 2),
                INITIAL_WALLS_PER_PLAYER,
                INITIAL_WALLS_PER_PLAYER,
                new LinkedHashSet<Wall>(),
                PlayerId.PLAYER_ONE,
                null);
    }

    QuoridorGame(
            Position playerOnePosition,
            Position playerTwoPosition,
            int playerOneWalls,
            int playerTwoWalls,
            Set<Wall> walls,
            PlayerId currentPlayer,
            PlayerId winner) {
        this.positions = new Position[PlayerId.values().length];
        this.remainingWalls = new int[PlayerId.values().length];
        this.walls = new LinkedHashSet<Wall>();

        validateBoardPosition(playerOnePosition);
        validateBoardPosition(playerTwoPosition);
        if (playerOnePosition.equals(playerTwoPosition)) {
            throw new IllegalArgumentException("Players cannot start on the same square.");
        }
        if (playerOneWalls < 0 || playerTwoWalls < 0) {
            throw new IllegalArgumentException("Remaining walls cannot be negative.");
        }

        this.positions[PlayerId.PLAYER_ONE.ordinal()] = playerOnePosition;
        this.positions[PlayerId.PLAYER_TWO.ordinal()] = playerTwoPosition;
        this.remainingWalls[PlayerId.PLAYER_ONE.ordinal()] = playerOneWalls;
        this.remainingWalls[PlayerId.PLAYER_TWO.ordinal()] = playerTwoWalls;
        this.currentPlayer = Objects.requireNonNull(currentPlayer, "currentPlayer");
        this.winner = winner;

        for (Wall wall : Objects.requireNonNull(walls, "walls")) {
            validateWallRange(wall);
            if (hasWallConflict(wall, this.walls)) {
                throw new IllegalArgumentException("Conflicting wall in initial state: " + wall);
            }
            this.walls.add(wall);
        }
    }

    public static QuoridorGame standardGame() {
        return new QuoridorGame();
    }

    public PlayerId getCurrentPlayer() {
        return currentPlayer;
    }

    public PlayerId getWinner() {
        return winner;
    }

    public boolean isGameOver() {
        return winner != null;
    }

    public PlayerState getPlayerState(PlayerId player) {
        Objects.requireNonNull(player, "player");
        return new PlayerState(player, getPosition(player), getRemainingWalls(player), getGoalRow(player));
    }

    public Position getPosition(PlayerId player) {
        Objects.requireNonNull(player, "player");
        return positions[player.ordinal()];
    }

    public int getRemainingWalls(PlayerId player) {
        Objects.requireNonNull(player, "player");
        return remainingWalls[player.ordinal()];
    }

    public Set<Wall> getWalls() {
        return Collections.unmodifiableSet(walls);
    }

    public List<Position> getLegalPawnMoves(PlayerId player) {
        Objects.requireNonNull(player, "player");
        Position current = getPosition(player);
        Position opponent = getPosition(player.opponent());
        Set<Position> result = new LinkedHashSet<Position>();

        for (Direction direction : Direction.values()) {
            Position next = current.move(direction);
            if (!isInsideBoard(next) || isWallBetween(current, next)) {
                continue;
            }

            if (!next.equals(opponent)) {
                result.add(next);
                continue;
            }

            Position jump = opponent.move(direction);
            if (isInsideBoard(jump) && !isWallBetween(opponent, jump)) {
                result.add(jump);
            } else {
                for (Direction sideDirection : perpendicularDirections(direction)) {
                    Position diagonal = opponent.move(sideDirection);
                    if (isInsideBoard(diagonal) && !isWallBetween(opponent, diagonal)) {
                        result.add(diagonal);
                    }
                }
            }
        }

        return new ArrayList<Position>(result);
    }

    public boolean canMovePawn(Position destination) {
        Objects.requireNonNull(destination, "destination");
        return getLegalPawnMoves(currentPlayer).contains(destination);
    }

    public void movePawn(Position destination) {
        ensureGameIsActive();
        validateBoardPosition(destination);
        if (!canMovePawn(destination)) {
            throw new IllegalMoveException("Illegal pawn move for " + currentPlayer + " to " + destination);
        }

        positions[currentPlayer.ordinal()] = destination;
        if (destination.row() == getGoalRow(currentPlayer)) {
            winner = currentPlayer;
            return;
        }
        advanceTurn();
    }

    public void movePawn(Direction direction) {
        Objects.requireNonNull(direction, "direction");
        movePawn(getPosition(currentPlayer).move(direction));
    }

    public boolean canPlaceWall(Wall wall) {
        Objects.requireNonNull(wall, "wall");
        return isWallPlacementLegal(currentPlayer, wall);
    }

    public boolean isWallPlacementLegal(PlayerId player, Wall wall) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(wall, "wall");
        if (isGameOver() || getRemainingWalls(player) <= 0) {
            return false;
        }
        if (!isWallInsideRange(wall) || hasWallConflict(wall, walls)) {
            return false;
        }

        Set<Wall> nextWalls = new LinkedHashSet<Wall>(walls);
        nextWalls.add(wall);
        return hasPathToGoal(PlayerId.PLAYER_ONE, nextWalls) && hasPathToGoal(PlayerId.PLAYER_TWO, nextWalls);
    }

    public void placeWall(int row, int col, WallOrientation orientation) {
        placeWall(new Wall(row, col, orientation));
    }

    public void placeWall(Wall wall) {
        ensureGameIsActive();
        Objects.requireNonNull(wall, "wall");
        if (!canPlaceWall(wall)) {
            throw new IllegalMoveException("Illegal wall placement for " + currentPlayer + ": " + wall);
        }

        walls.add(wall);
        remainingWalls[currentPlayer.ordinal()]--;
        advanceTurn();
    }

    public boolean isWallBetween(Position first, Position second) {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
        if (!isInsideBoard(first) || !isInsideBoard(second) || first.manhattanDistance(second) != 1) {
            return false;
        }
        return isWallBetween(first, second, walls);
    }

    private boolean isWallBetween(Position first, Position second, Set<Wall> wallSet) {
        if (first.row() == second.row()) {
            int row = first.row();
            int col = Math.min(first.col(), second.col());
            return wallSet.contains(new Wall(row, col, WallOrientation.VERTICAL))
                    || wallSet.contains(new Wall(row - 1, col, WallOrientation.VERTICAL));
        }

        int row = Math.min(first.row(), second.row());
        int col = first.col();
        return wallSet.contains(new Wall(row, col, WallOrientation.HORIZONTAL))
                || wallSet.contains(new Wall(row, col - 1, WallOrientation.HORIZONTAL));
    }

    private boolean hasPathToGoal(PlayerId player, Set<Wall> wallSet) {
        boolean[][] visited = new boolean[BOARD_SIZE][BOARD_SIZE];
        Queue<Position> queue = new ArrayDeque<Position>();
        Position start = getPosition(player);
        int goalRow = getGoalRow(player);

        queue.add(start);
        visited[start.row()][start.col()] = true;

        while (!queue.isEmpty()) {
            Position current = queue.remove();
            if (current.row() == goalRow) {
                return true;
            }

            for (Direction direction : Direction.values()) {
                Position next = current.move(direction);
                if (!isInsideBoard(next)
                        || visited[next.row()][next.col()]
                        || isWallBetween(current, next, wallSet)) {
                    continue;
                }
                visited[next.row()][next.col()] = true;
                queue.add(next);
            }
        }

        return false;
    }

    private List<Direction> perpendicularDirections(Direction direction) {
        if (direction == Direction.UP || direction == Direction.DOWN) {
            List<Direction> directions = new ArrayList<Direction>();
            directions.add(Direction.LEFT);
            directions.add(Direction.RIGHT);
            return directions;
        }

        List<Direction> directions = new ArrayList<Direction>();
        directions.add(Direction.UP);
        directions.add(Direction.DOWN);
        return directions;
    }

    private boolean hasWallConflict(Wall newWall, Set<Wall> existingWalls) {
        for (Wall existing : existingWalls) {
            if (existing.equals(newWall)) {
                return true;
            }

            if (existing.orientation() == newWall.orientation()) {
                if (newWall.orientation() == WallOrientation.HORIZONTAL
                        && existing.row() == newWall.row()
                        && Math.abs(existing.col() - newWall.col()) <= 1) {
                    return true;
                }
                if (newWall.orientation() == WallOrientation.VERTICAL
                        && existing.col() == newWall.col()
                        && Math.abs(existing.row() - newWall.row()) <= 1) {
                    return true;
                }
            } else if (existing.row() == newWall.row() && existing.col() == newWall.col()) {
                return true;
            }
        }
        return false;
    }

    private void advanceTurn() {
        currentPlayer = currentPlayer.opponent();
    }

    private void ensureGameIsActive() {
        if (isGameOver()) {
            throw new IllegalMoveException("The game is already over. Winner: " + winner);
        }
    }

    private int getGoalRow(PlayerId player) {
        return player == PlayerId.PLAYER_ONE ? PLAYER_ONE_GOAL_ROW : PLAYER_TWO_GOAL_ROW;
    }

    private boolean isInsideBoard(Position position) {
        return position.row() >= 0
                && position.row() < BOARD_SIZE
                && position.col() >= 0
                && position.col() < BOARD_SIZE;
    }

    private void validateBoardPosition(Position position) {
        Objects.requireNonNull(position, "position");
        if (!isInsideBoard(position)) {
            throw new IllegalArgumentException("Position is outside the board: " + position);
        }
    }

    private boolean isWallInsideRange(Wall wall) {
        return wall.row() >= 0
                && wall.row() < WALL_GRID_SIZE
                && wall.col() >= 0
                && wall.col() < WALL_GRID_SIZE;
    }

    private void validateWallRange(Wall wall) {
        Objects.requireNonNull(wall, "wall");
        if (!isWallInsideRange(wall)) {
            throw new IllegalArgumentException("Wall is outside the wall grid: " + wall);
        }
    }
}
