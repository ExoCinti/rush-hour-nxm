package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.persistence.BoardFileRepository;
import hu.nye.progtech.rushhour.persistence.ScoreRepository;
import hu.nye.progtech.rushhour.ui.ConsoleUI;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A teljes játékmenetet és a körökre osztott vezérlést összefogó osztály.
 */
public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private final GameService gameService;
    private final AiPlayerService aiPlayerService;
    private final BoardFileRepository boardRepository;
    private final ScoreRepository scoreRepository;
    private final ConsoleUI ui;
    private Board board;

    public Game(
            GameService gameService,
            AiPlayerService aiPlayerService,
            BoardFileRepository boardRepository,
            ScoreRepository scoreRepository,
            ConsoleUI ui,
            Board initialBoard) {
        this.gameService = Objects.requireNonNull(gameService);
        this.aiPlayerService = Objects.requireNonNull(aiPlayerService);
        this.boardRepository = Objects.requireNonNull(boardRepository);
        this.scoreRepository = Objects.requireNonNull(scoreRepository);
        this.ui = Objects.requireNonNull(ui);
        this.board = Objects.requireNonNull(initialBoard);
    }

    /**
     * Elindítja a játék főciklusát.
     */
    public void start() {
        ui.printMessage("=== Üdvözöllek a Rush Hour NxM játékban! ===");
        String playerName = ui.readPlayerName();
        LOGGER.info("Játék indult a következő játékossal: {}", playerName);
        ui.printHelp();

        while (!gameService.isGameOver(board)) {
            ui.printBoard(board);
            String input = ui.readCommand();

            if (input.isEmpty()) {
                continue;
            }

            if (handleMetaCommand(input)) {
                if ("exit".equalsIgnoreCase(input)) {
                    return;
                }
                continue;
            }

            if (processHumanMove(input)) {
                if (gameService.isHumanWinner(board)) {
                    ui.printBoard(board);
                    ui.printMessage("\nGRATULÁLOK, " + playerName + "! Megnyerted a játékot!");
                    scoreRepository.recordWin(playerName);
                    ui.printHighScores(scoreRepository.getHighScores());
                    return;
                }

                processAiTurn();
                if (gameService.isAiWinner(board)) {
                    ui.printBoard(board);
                    ui.printMessage("\nSajnálom, a gépi ellenfél (B) ért ki előbb a kijáratához!");
                    return;
                }
            }
        }
    }

    private boolean handleMetaCommand(String input) {
        String[] parts = input.split("\\s+", 2);
        String command = parts[0].toLowerCase();

        switch (command) {
            case "exit":
                ui.printMessage("Kilépés a játékból. Viszlát!");
                return true;
            case "help":
                ui.printHelp();
                return true;
            case "scores":
                ui.printHighScores(scoreRepository.getHighScores());
                return true;
            case "save":
                if (parts.length < 2 || parts[1].isBlank()) {
                    ui.printMessage("Használat: save <fájlnév>");
                } else {
                    saveBoardToFile(parts[1].trim());
                }
                return true;
            case "load":
                if (parts.length < 2 || parts[1].isBlank()) {
                    ui.printMessage("Használat: load <fájlnév>");
                } else {
                    loadBoardFromFile(parts[1].trim());
                }
                return true;
            default:
                return false;
        }
    }

    private void saveBoardToFile(String fileName) {
        try {
            boardRepository.saveBoard(board, Path.of(fileName));
            ui.printMessage("Pálya sikeresen elmentve: " + fileName);
        } catch (IOException e) {
            LOGGER.error("Nem sikerült elmenteni a pályát: {}", fileName, e);
            ui.printMessage("Hiba történt a fájl mentése közben: " + e.getMessage());
        }
    }

    private void loadBoardFromFile(String fileName) {
        try {
            board = boardRepository.loadBoardStrict(Path.of(fileName));
            ui.printMessage("Pálya sikeresen betöltve: " + fileName);
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Nem sikerült betölteni a pályát ({}): {}", fileName, e.getMessage());
            ui.printMessage("Hiba a betöltéskor (" + e.getMessage() + "). Az aktuális játékállás megmaradt.");
        }
    }

    private boolean processHumanMove(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length != 2 || parts[0].length() != 1) {
            ui.printMessage("Hibás parancs! Használd a '<jármű> <lépés>' formátumot (pl. 'A 2'), vagy írd be: 'help'.");
            return false;
        }

        try {
            char vehicleId = parts[0].charAt(0);
            int steps = Integer.parseInt(parts[1]);
            Move move = new Move(vehicleId, steps);
            board = gameService.applyMove(board, move);
            return true;
        } catch (IllegalArgumentException e) {
            ui.printMessage("Érvénytelen lépés: " + e.getMessage());
            return false;
        }
    }

    private void processAiTurn() {
        Optional<Move> aiMoveOpt = aiPlayerService.chooseMove(board);
        if (aiMoveOpt.isEmpty()) {
            ui.printMessage("A gépi ellenfél nem tudott lépni, passzol.");
            return;
        }
        Move aiMove = aiMoveOpt.get();
        board = gameService.applyMove(board, aiMove);
        ui.printMessage("A gépi ellenfél lépett: " + aiMove.getVehicleId() + " (" + aiMove.getSteps() + ")");
    }
}