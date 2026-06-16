package quoridor;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class QuoridorGameTest {
    public static void main(String[] args) {
        initialStateIsCorrect();
        pawnMovesAndTurnsAdvance();
        wallBlocksMovement();
        wallConflictsAreRejected();
        jumpingOverOpponentWorks();
        diagonalMoveWorksWhenJumpIsBlocked();
        reachingGoalEndsGame();
        System.out.println("All Quoridor logic checks passed.");
    }

    private static void initialStateIsCorrect() {
        QuoridorGame game = new QuoridorGame();
        assertEquals(PlayerId.PLAYER_ONE, game.getCurrentPlayer(), "first player starts");
        assertEquals(new Position(8, 4), game.getPosition(PlayerId.PLAYER_ONE), "player one position");
        assertEquals(new Position(0, 4), game.getPosition(PlayerId.PLAYER_TWO), "player two position");
        assertEquals(10, game.getRemainingWalls(PlayerId.PLAYER_ONE), "player one wall count");
        assertEquals(10, game.getRemainingWalls(PlayerId.PLAYER_TWO), "player two wall count");
    }

    private static void pawnMovesAndTurnsAdvance() {
        QuoridorGame game = new QuoridorGame();
        game.movePawn(Direction.UP);
        assertEquals(new Position(7, 4), game.getPosition(PlayerId.PLAYER_ONE), "player one moved up");
        assertEquals(PlayerId.PLAYER_TWO, game.getCurrentPlayer(), "turn advanced after pawn move");
    }

    private static void wallBlocksMovement() {
        QuoridorGame game = new QuoridorGame();
        game.placeWall(7, 4, WallOrientation.HORIZONTAL);

        List<Position> moves = game.getLegalPawnMoves(PlayerId.PLAYER_ONE);
        assertFalse(moves.contains(new Position(7, 4)), "horizontal wall blocks player one moving up");
        assertEquals(9, game.getRemainingWalls(PlayerId.PLAYER_ONE), "wall count decreased");
    }

    private static void wallConflictsAreRejected() {
        QuoridorGame game = new QuoridorGame();
        game.placeWall(4, 4, WallOrientation.HORIZONTAL);

        assertFalse(
                game.isWallPlacementLegal(PlayerId.PLAYER_TWO, new Wall(4, 4, WallOrientation.VERTICAL)),
                "crossing wall is illegal");
        assertFalse(
                game.isWallPlacementLegal(PlayerId.PLAYER_TWO, new Wall(4, 5, WallOrientation.HORIZONTAL)),
                "overlapping horizontal wall is illegal");
        assertTrue(
                game.isWallPlacementLegal(PlayerId.PLAYER_TWO, new Wall(4, 6, WallOrientation.HORIZONTAL)),
                "end-to-end horizontal wall is legal");
    }

    private static void jumpingOverOpponentWorks() {
        QuoridorGame game = new QuoridorGame();
        game.movePawn(Direction.UP);
        game.movePawn(Direction.DOWN);
        game.movePawn(Direction.UP);
        game.movePawn(Direction.DOWN);
        game.movePawn(Direction.UP);
        game.movePawn(Direction.DOWN);
        game.movePawn(Direction.UP);

        assertEquals(new Position(4, 4), game.getPosition(PlayerId.PLAYER_ONE), "player one before jump");
        assertEquals(new Position(3, 4), game.getPosition(PlayerId.PLAYER_TWO), "player two before jump");

        List<Position> moves = game.getLegalPawnMoves(PlayerId.PLAYER_TWO);
        assertTrue(moves.contains(new Position(5, 4)), "player two can jump over player one");
    }

    private static void diagonalMoveWorksWhenJumpIsBlocked() {
        Set<Wall> walls = new LinkedHashSet<Wall>();
        walls.add(new Wall(4, 4, WallOrientation.HORIZONTAL));
        QuoridorGame game = new QuoridorGame(
                new Position(4, 4),
                new Position(3, 4),
                10,
                10,
                walls,
                PlayerId.PLAYER_TWO,
                null);

        List<Position> moves = game.getLegalPawnMoves(PlayerId.PLAYER_TWO);
        assertFalse(moves.contains(new Position(5, 4)), "jump is blocked by wall");
        assertTrue(moves.contains(new Position(4, 3)), "left diagonal is legal");
        assertTrue(moves.contains(new Position(4, 5)), "right diagonal is legal");
    }

    private static void reachingGoalEndsGame() {
        QuoridorGame game = new QuoridorGame(
                new Position(1, 4),
                new Position(8, 4),
                10,
                10,
                new LinkedHashSet<Wall>(),
                PlayerId.PLAYER_ONE,
                null);

        game.movePawn(Direction.UP);
        assertTrue(game.isGameOver(), "game is over");
        assertEquals(PlayerId.PLAYER_ONE, game.getWinner(), "winner is player one");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + ": expected " + expected + " but was " + actual);
        }
    }
}
