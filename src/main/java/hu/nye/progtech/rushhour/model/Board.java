package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A játéktábla aktuális állapotát reprezentáló immutable modell osztály.
 */
public final class Board {

    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;
    private final Coordinate humanExit;
    private final Coordinate aiExit;

    public Board(int rows, int cols, List<Vehicle> vehicles, Coordinate humanExit, Coordinate aiExit) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("A tábla méreteinek pozitívnak kell lenniük.");
        }
        this.rows = rows;
        this.cols = cols;
        this.vehicles = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(vehicles, "A járművek listája nem lehet null.")
        ));
        this.humanExit = Objects.requireNonNull(humanExit, "A humán kijárat nem lehet null.");
        this.aiExit = Objects.requireNonNull(aiExit, "A gépi kijárat nem lehet null.");
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public Coordinate getHumanExit() {
        return humanExit;
    }

    public Coordinate getAiExit() {
        return aiExit;
    }

    /**
     * Megkeres egy járművet az azonosítója alapján.
     */
    public Optional<Vehicle> findVehicleById(char id) {
        return vehicles.stream()
                .filter(v -> v.getId() == id)
                .findFirst();
    }

    /**
     * Ellenőrzi, hogy az adott koordináta a tábla határain belül van-e.
     */
    public boolean isInside(Coordinate coord) {
        return coord.getRow() >= 0 && coord.getRow() < rows
                && coord.getCol() >= 0 && coord.getCol() < cols;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Board board = (Board) o;
        return rows == board.rows
                && cols == board.cols
                && Objects.equals(vehicles, board.vehicles)
                && Objects.equals(humanExit, board.humanExit)
                && Objects.equals(aiExit, board.aiExit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, vehicles, humanExit, aiExit);
    }

    @Override
    public String toString() {
        return "Board{"
                + "rows=" + rows
                + ", cols=" + cols
                + ", vehicles=" + vehicles
                + ", humanExit=" + humanExit
                + ", aiExit=" + aiExit
                + '}';
    }
}