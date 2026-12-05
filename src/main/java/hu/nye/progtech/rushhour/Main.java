package hu.nye.progtech.rushhour;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.persistence.BoardFileRepository;
import hu.nye.progtech.rushhour.persistence.ScoreRepository;
import hu.nye.progtech.rushhour.service.AiPlayerService;
import hu.nye.progtech.rushhour.service.Game;
import hu.nye.progtech.rushhour.service.GameService;
import hu.nye.progtech.rushhour.ui.ConsoleUI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;

/**
 * Az alkalmazás belépési pontja.
 */
public class Main {

    private static final String DEFAULT_BOARD_FILE = "board.txt";

    /**
     * A program fő belépési pontja.
     */
    public static void main(String[] args) {
        Path boardPath = args.length > 0 ? Path.of(args[0]) : Path.of(DEFAULT_BOARD_FILE);

        BoardFileRepository boardRepository = new BoardFileRepository();
        Board initialBoard = boardRepository.loadBoard(boardPath);

        GameService gameService = new GameService();
        AiPlayerService aiPlayerService = new AiPlayerService(gameService, new Random());
        ScoreRepository scoreRepository = new ScoreRepository();
        ConsoleUI ui = new ConsoleUI(new Scanner(System.in, StandardCharsets.UTF_8), System.out);

        Game game = new Game(gameService, aiPlayerService, boardRepository, scoreRepository, ui, initialBoard);
        game.start();
    }
}