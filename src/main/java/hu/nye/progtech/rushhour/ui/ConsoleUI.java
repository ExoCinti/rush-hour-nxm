package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Coordinate;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Map;
import java.util.Scanner;

/**
 * A konzolos megjelenítésért és felhasználói bemenet olvasásáért felelős osztály.
 */
public class ConsoleUI {

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleUI(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    /**
     * Kiír egy üzenetet sortöréssel a konzolra.
     */
    public void printMessage(String message) {
        out.println(message);
    }

    /**
     * Bekéri a játékos nevét (nem enged üres nevet).
     */
    public String readPlayerName() {
        while (true) {
            out.print("Add meg a neved: ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) {
                return name;
            }
            out.println("A név nem lehet üres!");
        }
    }

    /**
     * Beolvas egy parancssort a felhasználótól.
     */
    public String readCommand() {
        out.print("\nParancs (pl. 'A 2', 'load <fájl>', 'save <fájl>', 'scores', 'help', 'exit'): ");
        return scanner.nextLine().trim();
    }

    /**
     * Kirajzolja az aktuális játéktáblát a járművekkel és a kijáratokkal.
     */
    public void printBoard(Board board) {
        char[][] grid = new char[board.getRows()][board.getCols()];
        for (char[] row : grid) {
            Arrays.fill(row, '.');
        }

        for (Vehicle vehicle : board.getVehicles()) {
            for (Coordinate coord : vehicle.getOccupiedCoordinates()) {
                grid[coord.getRow()][coord.getCol()] = vehicle.getId();
            }
        }

        out.println();
        out.print("    ");
        for (int c = 0; c < board.getCols(); c++) {
            out.printf("%2d ", c);
        }
        out.println();

        for (int r = 0; r < board.getRows(); r++) {
            Coordinate leftEdge = new Coordinate(r, 0);
            String leftMarker = board.getHumanExit().equals(leftEdge) ? "A>"
                    : (board.getAiExit().equals(leftEdge) ? "B>" : "  ");

            out.printf("%2d%s", r, leftMarker);
            for (int c = 0; c < board.getCols(); c++) {
                out.printf(" %c ", grid[r][c]);
            }

            Coordinate rightEdge = new Coordinate(r, board.getCols() - 1);
            if (board.getHumanExit().equals(rightEdge)) {
                out.print("<A (Humán kijárat)");
            } else if (board.getAiExit().equals(rightEdge)) {
                out.print("<B (AI kijárat)");
            }
            out.println();
        }
        out.println("Kijáratok -> Humán (A): (" + board.getHumanExit().getRow() + ", "
                + board.getHumanExit().getCol() + ") | AI (B): ("
                + board.getAiExit().getRow() + ", " + board.getAiExit().getCol() + ")");
    }

    /**
     * Megjeleníti a ranglistát (High Score táblázatot).
     */
    public void printHighScores(Map<String, Integer> highScores) {
        out.println("\n=== RANGLISTA (HIGH SCORES) ===");
        if (highScores.isEmpty()) {
            out.println("Még nincs rögzített győzelem.");
            return;
        }
        int rank = 1;
        for (Map.Entry<String, Integer> entry : highScores.entrySet()) {
            out.printf("%d. %s - %d győzelem%n", rank++, entry.getKey(), entry.getValue());
        }
    }

    /**
     * Kiírja az elérhető parancsok súgóját.
     */
    public void printHelp() {
        out.println("\nElérhető parancsok:");
        out.println("  <jármű> <lépés>  - Jármű mozgatása (pl. 'A 3' jobbra/le, '1 -2' balra/fel)");
        out.println("  save <fájlnév>   - Aktuális pálya mentése szövegfájlba");
        out.println("  load <fájlnév>   - Pálya betöltése szövegfájlból");
        out.println("  scores           - High Score ranglista megjelenítése");
        out.println("  help             - Súgó megjelenítése");
        out.println("  exit             - Kilépés a játékból");
    }
}