package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Egy járművet (céljárművet vagy akadályt) reprezentáló immutable értékobjektum (VO).
 */
public final class Vehicle {

    private final char id;
    private final Coordinate startPosition;
    private final int length;
    private final Orientation orientation;

    public Vehicle(char id, Coordinate startPosition, int length, Orientation orientation) {
        if (length < 1) {
            throw new IllegalArgumentException("A jármű hossza legalább 1 kell legyen.");
        }
        this.id = id;
        this.startPosition = Objects.requireNonNull(startPosition, "A kezdőpozíció nem lehet null.");
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation, "Az orientáció nem lehet null.");
    }

    public char getId() {
        return id;
    }

    public Coordinate getStartPosition() {
        return startPosition;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Visszaadja az összes koordinátát, amelyet a jármű elfoglal a táblán.
     */
    public List<Coordinate> getOccupiedCoordinates() {
        List<Coordinate> coordinates = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                coordinates.add(new Coordinate(startPosition.getRow(), startPosition.getCol() + i));
            } else {
                coordinates.add(new Coordinate(startPosition.getRow() + i, startPosition.getCol()));
            }
        }
        return Collections.unmodifiableList(coordinates);
    }

    /**
     * Létrehoz egy új Vehicle objektumot a megadott lépésszámmal eltolva
     * (pozitív: jobbra/le, negatív: balra/fel).
     */
    public Vehicle move(int steps) {
        Coordinate newPos;
        if (orientation == Orientation.HORIZONTAL) {
            newPos = new Coordinate(startPosition.getRow(), startPosition.getCol() + steps);
        } else {
            newPos = new Coordinate(startPosition.getRow() + steps, startPosition.getCol());
        }
        return new Vehicle(this.id, newPos, this.length, this.orientation);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Vehicle vehicle = (Vehicle) o;
        return id == vehicle.id
                && length == vehicle.length
                && Objects.equals(startPosition, vehicle.startPosition)
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, startPosition, length, orientation);
    }

    @Override
    public String toString() {
        return "Vehicle{"
                + "id=" + id
                + ", startPosition=" + startPosition
                + ", length=" + length
                + ", orientation=" + orientation
                + '}';
    }
}