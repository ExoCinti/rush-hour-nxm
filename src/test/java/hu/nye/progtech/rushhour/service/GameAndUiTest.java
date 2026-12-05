package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Coordinate;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.persistence.BoardFileRepository;
import hu.nye.progtech.rushhour.persistence.ScoreRepository;
import hu.nye.progtech.rushhour.ui.ConsoleUI;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameAndUiTest {

    @TempDir
    Path tempDir;

    @Test
    void testFullGameFlowCommandsAndHumanVictory() {
        Path savePath = tempDir.resolve("game_save.txt");
        String simulatedInput = String.join("\n",
                "",
                "TesztElek",
                "help",
                "scores",
                "save " + savePath,
                "load " + savePath,
                "hibas parancs",
                "A 2"
        ) + "\n";

        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
        ConsoleUI ui = new ConsoleUI(
                new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8),
                new PrintStream(outputBuffer, true, StandardCharsets.UTF_8)
        );

        Board initialBoard = new Board(
                4, 5,
                List.of(
                        new Vehicle('A', new Coordinate(1, 1), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Coordinate(2, 3), 2, Orientation.HORIZONTAL)
                ),
                new Coordinate(1, 4),
                new Coordinate(2, 0)
        );

        String memUrl = "jdbc:h2:mem:gametest_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        ScoreRepository scoreRepo = new ScoreRepository(memUrl, "sa", "");
        GameService gameService = new GameService();
        AiPlayerService aiService = new AiPlayerService(gameService, new Random(42));
        BoardFileRepository boardRepo = new BoardFileRepository();

        Game game = new Game(gameService, aiService, boardRepo, scoreRepo, ui, initialBoard);
        game.start();

        String consoleOutput = outputBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(consoleOutput.contains("A név nem lehet üres!"));
        assertTrue(consoleOutput.contains("GRATULÁLOK, TesztElek!"));
        assertTrue(consoleOutput.contains("1. TesztElek - 1 győzelem"));
    }
}