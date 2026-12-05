package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Coordinate;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A Rush Hour játék szabályait és lépéslogikáját megvalósító szolgáltatás osztály.
 */
public class GameService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameService.class);
    public static final char HUMAN_TARGET_ID = 'A';
    public static final char AI_TARGET_ID = 'B';

    /**
     * Ellenőrzi, hogy az adott lépés szabályos-e az aktuális táblán.
     */
    public boolean isValidMove(Board board, Move move) {
        if (board == null || move == null) {
            return false;
        }
        Optional<Vehicle> vehicleOpt = board.findVehicleById(move.getVehicleId());
        if (vehicleOpt.isEmpty()) {
            return false;
        }

        Vehicle vehicle = vehicleOpt.get();
        Set<Coordinate> otherOccupied = getOccupiedCoordinatesExcept(board, vehicle.getId());

        int totalSteps = move.getSteps();
        int direction = totalSteps > 0 ? 1 : -1;
        int distance = Math.abs(totalSteps);

        for (int step = 1; step <= distance; step++) {
            Vehicle steppedVehicle = vehicle.move(step * direction);
            for (Coordinate coord : steppedVehicle.getOccupiedCoordinates()) {
                if (!board.isInside(coord) || otherOccupied.contains(coord)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Végrehajtja a lépést a táblán, és visszaadja az új táblaállapotot.
     */
    public Board applyMove(Board board, Move move) {
        if (!isValidMove(board, move)) {
            LOGGER.warn("Érvénytelen lépési kísérlet: {}", move);
            throw new IllegalArgumentException("Érvénytelen lépés: " + move);
        }

        List<Vehicle> updatedVehicles = new ArrayList<>();
        for (Vehicle vehicle : board.getVehicles()) {
            if (vehicle.getId() == move.getVehicleId()) {
                updatedVehicles.add(vehicle.move(move.getSteps()));
            } else {
                updatedVehicles.add(vehicle);
            }
        }

        LOGGER.info("Lépés végrehajtva: {}", move);
        return new Board(
                board.getRows(),
                board.getCols(),
                updatedVehicles,
                board.getHumanExit(),
                board.getAiExit()
        );
    }

    /**
     * Visszaadja az összes lehetséges érvényes lépést a táblán.
     */
    public List<Move> getAllValidMoves(Board board) {
        List<Move> validMoves = new ArrayList<>();
        int maxDimension = Math.max(board.getRows(), board.getCols());

        for (Vehicle vehicle : board.getVehicles()) {
            for (int steps = -maxDimension; steps <= maxDimension; steps++) {
                if (steps == 0) {
                    continue;
                }
                Move candidate = new Move(vehicle.getId(), steps);
                if (isValidMove(board, candidate)) {
                    validMoves.add(candidate);
                }
            }
        }
        return validMoves;
    }

    /**
     * Igazat ad vissza, ha a humán játékos céljárműve (A) elérte a kijáratát.
     */
    public boolean isHumanWinner(Board board) {
        return hasVehicleReachedExit(board, HUMAN_TARGET_ID, board.getHumanExit());
    }

    /**
     * Igazat ad vissza, ha a gépi játékos céljárműve (B) elérte a kijáratát.
     */
    public boolean isAiWinner(Board board) {
        return hasVehicleReachedExit(board, AI_TARGET_ID, board.getAiExit());
    }

    /**
     * Igazat ad vissza, ha valamelyik játékos megnyerte a játékot.
     */
    public boolean isGameOver(Board board) {
        return isHumanWinner(board) || isAiWinner(board);
    }

    private boolean hasVehicleReachedExit(Board board, char targetId, Coordinate exit) {
        return board.findVehicleById(targetId)
                .map(vehicle -> vehicle.getOccupiedCoordinates().contains(exit))
                .orElse(false);
    }

    private Set<Coordinate> getOccupiedCoordinatesExcept(Board board, char excludedVehicleId) {
        Set<Coordinate> occupied = new HashSet<>();
        for (Vehicle vehicle : board.getVehicles()) {
            if (vehicle.getId() != excludedVehicleId) {
                occupied.addAll(vehicle.getOccupiedCoordinates());
            }
        }
        return occupied;
    }
}