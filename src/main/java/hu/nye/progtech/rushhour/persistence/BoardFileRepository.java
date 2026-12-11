package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Coordinate;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játéktábla szövegfájlból történő betöltéséért és mentéséért felelős osztály.
 */
public class BoardFileRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardFileRepository.class);

    /**
     * Betölt egy pályát a megadott fájlból. Induláskor hiányzó vagy hibás fájl esetén
     * alapértelmezett pályát ad vissza.
     */
    public Board loadBoard(Path filePath) {
        try {
            return loadBoardStrict(filePath);
        } catch (Exception e) {
            LOGGER.warn("Nem sikerült betölteni a pályafájlt ({}), alapértelmezett pálya betöltése: {}",
                    filePath, e.getMessage());
            return createDefaultBoard();
        }
    }

    /**
     * Szigorú pályabetöltés: nem létező vagy sérült fájl esetén kivételt dob.
     */
    public Board loadBoardStrict(Path filePath) throws IOException {
        if (filePath == null || !Files.exists(filePath)) {
            throw new FileNotFoundException("A megadott fájl nem található: " + filePath);
        }

        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8).stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();

        if (lines.size() < 3) {
            throw new IllegalArgumentException("A pályafájl túl kevés sort tartalmaz.");
        }

        try {
            String[] dimensions = lines.get(0).split("\\s+");
            int rows = Integer.parseInt(dimensions[0]);
            int cols = Integer.parseInt(dimensions[1]);

            String[] humanExitParts = lines.get(1).split("\\s+");
            Coordinate humanExit = new Coordinate(
                    Integer.parseInt(humanExitParts[0]),
                    Integer.parseInt(humanExitParts[1])
            );

            String[] aiExitParts = lines.get(2).split("\\s+");
            Coordinate aiExit = new Coordinate(
                    Integer.parseInt(aiExitParts[0]),
                    Integer.parseInt(aiExitParts[1])
            );

            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 3; i < lines.size(); i++) {
                String[] parts = lines.get(i).split("\\s+");
                if (parts.length < 5) {
                    throw new IllegalArgumentException("Hiányos járműadat a(z) " + (i + 1) + ". sorban.");
                }
                char id = parts[0].charAt(0);
                int startRow = Integer.parseInt(parts[1]);
                int startCol = Integer.parseInt(parts[2]);
                int length = Integer.parseInt(parts[3]);
                Orientation orientation = Orientation.valueOf(parts[4].toUpperCase());
                vehicles.add(new Vehicle(id, new Coordinate(startRow, startCol), length, orientation));
            }

            LOGGER.info("Pálya sikeresen betöltve a fájlból: {}", filePath);
            return new Board(rows, cols, vehicles, humanExit, aiExit);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("A pályafájl formátuma hibás: " + e.getMessage(), e);
        }
    }

    /**
     * Elmenti az aktuális táblaállapotot a megadott szövegfájlba.
     */
    public void saveBoard(Board board, Path filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(board.getRows() + " " + board.getCols());
        lines.add(board.getHumanExit().getRow() + " " + board.getHumanExit().getCol());
        lines.add(board.getAiExit().getRow() + " " + board.getAiExit().getCol());

        for (Vehicle v : board.getVehicles()) {
            lines.add(String.format("%c %d %d %d %s",
                    v.getId(),
                    v.getStartPosition().getRow(),
                    v.getStartPosition().getCol(),
                    v.getLength(),
                    v.getOrientation().name()));
        }

        Files.write(filePath, lines, StandardCharsets.UTF_8);
        LOGGER.info("Pálya sikeresen elmentve a fájlba: {}", filePath);
    }

    /**
     * Létrehoz egy alapértelmezett (beégetett) 6x12-es kezdőpályát.
     */
    public Board createDefaultBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Coordinate(2, 1), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Coordinate(3, 9), 2, Orientation.HORIZONTAL),
                new Vehicle('1', new Coordinate(1, 4), 3, Orientation.VERTICAL),
                new Vehicle('2', new Coordinate(2, 7), 3, Orientation.VERTICAL),
                new Vehicle('3', new Coordinate(0, 6), 2, Orientation.HORIZONTAL),
                new Vehicle('4', new Coordinate(4, 2), 2, Orientation.HORIZONTAL)
        );
        return new Board(6, 12, vehicles, new Coordinate(2, 11), new Coordinate(3, 0));
    }
}