package hu.nye.progtech.rushhour.model;

import java.util.Objects;

/**
 * Egyetlen játékbeli lépést (jármű azonosító, irány, lépésszám) reprezentáló immutable modell osztály.
 */
public final class Move {

    private final char vehicleId;
    private final int steps;

    public Move(char vehicleId, int steps) {
        if (steps == 0) {
            throw new IllegalArgumentException("A lépésszám nem lehet 0.");
        }
        this.vehicleId = vehicleId;
        this.steps = steps;
    }

    public char getVehicleId() {
        return vehicleId;
    }

    public int getSteps() {
        return steps;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Move move = (Move) o;
        return vehicleId == move.vehicleId && steps == move.steps;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, steps);
    }

    @Override
    public String toString() {
        return "Move{" + "vehicleId=" + vehicleId + ", steps=" + steps + '}';
    }
}