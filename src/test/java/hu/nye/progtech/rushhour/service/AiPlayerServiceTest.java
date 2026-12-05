package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Coordinate;
import hu.nye.progtech.rushhour.model.Move;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;

class AiPlayerServiceTest {

    @Test
    void testChooseMovePicksRandomValidMove() {
        GameService mockGameService = mock(GameService.class);
        Random mockRandom = mock(Random.class);
        Board dummyBoard = new Board(5, 5, List.of(), new Coordinate(0, 4), new Coordinate(4, 0));

        List<Move> possibleMoves = List.of(new Move('B', -1), new Move('B', -2));
        when(mockGameService.getAllValidMoves(dummyBoard)).thenReturn(possibleMoves);
        when(mockRandom.nextInt(2)).thenReturn(1);

        AiPlayerService aiService = new AiPlayerService(mockGameService, mockRandom);
        Optional<Move> chosen = aiService.chooseMove(dummyBoard);

        assertTrue(chosen.isPresent());
        assertEquals(new Move('B', -2), chosen.get());
    }

    @Test
    void testChooseMoveReturnsEmptyWhenNoMovesAvailable() {
        GameService mockGameService = mock(GameService.class);
        Random mockRandom = mock(Random.class);
        Board dummyBoard = new Board(5, 5, List.of(), new Coordinate(0, 4), new Coordinate(4, 0));

        when(mockGameService.getAllValidMoves(dummyBoard)).thenReturn(List.of());

        AiPlayerService aiService = new AiPlayerService(mockGameService, mockRandom);
        Optional<Move> chosen = aiService.chooseMove(dummyBoard);

        assertTrue(chosen.isEmpty());
    }
}