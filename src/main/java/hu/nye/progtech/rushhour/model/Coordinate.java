package hu.nye.progtech.rushhour.model;

import java.util.Objects;

/**
 * A játéktábla egy adott mezőjének pozícióját (sor és oszlop indexét) reprezentáló immutable modell osztály.
 */

public final class Coordinate {

    private final int row;
    private final int col;

    public Coordinate(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Coordinate that = (Coordinate) o;
        return row == that.row && col == that.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return "Coordinate{" + "row=" + row + ", col=" + col + '}';
    }
}
