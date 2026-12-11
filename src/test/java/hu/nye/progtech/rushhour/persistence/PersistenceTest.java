package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Coordinate;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PersistenceTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadBoardFromFile() throws IOException {
        BoardFileRepository repo = new BoardFileRepository();
        Board original = new Board(
                6, 12,
                List.of(new Vehicle('A', new Coordinate(2, 1), 2, Orientation.HORIZONTAL)),
                new Coordinate(2, 11),
                new Coordinate(3, 0)
        );

        Path savedFile = tempDir.resolve("saved_board.txt");
        repo.saveBoard(original, savedFile);
        assertTrue(Files.exists(savedFile));

        Board loaded = repo.loadBoard(savedFile);
        assertEquals(6, loaded.getRows());
        assertEquals(12, loaded.getCols());
        assertEquals(new Coordinate(2, 11), loaded.getHumanExit());
        assertEquals(1, loaded.getVehicles().size());
        assertEquals('A', loaded.getVehicles().get(0).getId());
    }

    @Test
    void testLoadMissingOrInvalidFileFallsBackToDefaultBoard() throws IOException {
        BoardFileRepository repo = new BoardFileRepository();

        Path missingFile = tempDir.resolve("non_existent.txt");
        Board fromMissing = repo.loadBoard(missingFile);
        assertEquals(6, fromMissing.getRows());
        assertFalse(fromMissing.getVehicles().isEmpty());
        assertThrows(IOException.class, () -> repo.loadBoardStrict(missingFile));

        Path invalidFile = tempDir.resolve("invalid.txt");
        Files.writeString(invalidFile, "hibás tartalom");
        Board fromInvalid = repo.loadBoard(invalidFile);
        assertEquals(6, fromInvalid.getRows());
        assertThrows(IllegalArgumentException.class, () -> repo.loadBoardStrict(invalidFile));

        Path badFormatFile = tempDir.resolve("bad_format.txt");
        Files.writeString(badFormatFile, "6 12\n2 11\n3 0\nA 2 1\n");
        assertThrows(IllegalArgumentException.class, () -> repo.loadBoardStrict(badFormatFile));
    }

    @Test
    void testScoreRepositoryRecordsAndOrdersWins() {
        String memUrl = "jdbc:h2:mem:testdb_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        ScoreRepository scoreRepo = new ScoreRepository(memUrl, "sa", "");

        assertTrue(scoreRepo.getHighScores().isEmpty());

        scoreRepo.recordWin("Anna");
        scoreRepo.recordWin("Bence");
        scoreRepo.recordWin("Bence");

        Map<String, Integer> scores = scoreRepo.getHighScores();
        assertEquals(2, scores.size());
        assertEquals(2, scores.get("Bence"));
        assertEquals(1, scores.get("Anna"));

        List<String> orderedNames = new ArrayList<>(scores.keySet());
        assertEquals(List.of("Bence", "Anna"), orderedNames);
    }
}