package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Coordinate;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameServiceTest {

    private GameService gameService;
    private Board board;

    @BeforeEach
    void setUp() {
        gameService = new GameService();
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Coordinate(1, 1), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Coordinate(3, 3), 2, Orientation.HORIZONTAL),
                new Vehicle('1', new Coordinate(0, 4), 3, Orientation.VERTICAL)
        );
        board = new Board(5, 6, vehicles, new Coordinate(1, 5), new Coordinate(3, 0));
    }

    @Test
    void testValidHorizontalMoveReturnsNewBoard() {
        Move move = new Move('A', 1);
        assertTrue(gameService.isValidMove(board, move));

        Board nextBoard = gameService.applyMove(board, move);
        assertNotSame(board, nextBoard);
        assertEquals(new Coordinate(1, 2), nextBoard.findVehicleById('A').orElseThrow().getStartPosition());
        assertEquals(new Coordinate(1, 1), board.findVehicleById('A').orElseThrow().getStartPosition());
    }

    @Test
    void testMoveBlockedByObstacleOrJumpIsInvalid() {
        Move jumpMove = new Move('A', 3);
        assertFalse(gameService.isValidMove(board, jumpMove));
        assertThrows(IllegalArgumentException.class, () -> gameService.applyMove(board, jumpMove));
    }

    @Test
    void testMoveOutOfBoundsIsInvalid() {
        Move outLeft = new Move('A', -2);
        assertFalse(gameService.isValidMove(board, outLeft));
    }

    @Test
    void testNullAndUnknownVehicleMovesAreInvalid() {
        assertFalse(gameService.isValidMove(null, new Move('A', 1)));
        assertFalse(gameService.isValidMove(board, null));
        assertFalse(gameService.isValidMove(board, new Move('Z', 1)));
    }

    @Test
    void testHumanAndAiWinConditions() {
        assertFalse(gameService.isGameOver(board));

        Board afterAiMoved = gameService.applyMove(board, new Move('B', -1));
        Board afterBlockerMoved = gameService.applyMove(afterAiMoved, new Move('1', 2));
        Board humanWinBoard = gameService.applyMove(afterBlockerMoved, new Move('A', 3));
        assertTrue(gameService.isHumanWinner(humanWinBoard));
        assertTrue(gameService.isGameOver(humanWinBoard));

        Board aiWinBoard = gameService.applyMove(board, new Move('B', -3));
        assertTrue(gameService.isAiWinner(aiWinBoard));
        assertTrue(gameService.isGameOver(aiWinBoard));
    }

    @Test
    void testGetAllValidMovesReturnsNonEmptyList() {
        List<Move> moves = gameService.getAllValidMoves(board);
        assertFalse(moves.isEmpty());
        assertTrue(moves.contains(new Move('A', 1)));
        assertTrue(moves.contains(new Move('A', -1)));
    }
}