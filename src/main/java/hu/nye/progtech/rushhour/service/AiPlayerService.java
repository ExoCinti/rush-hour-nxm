package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A gépi ellenfél (AI) lépéseinek kiválasztásáért felelős szolgáltatás.
 */
public class AiPlayerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiPlayerService.class);

    private final GameService gameService;
    private final Random random;

    public AiPlayerService(GameService gameService, Random random) {
        this.gameService = Objects.requireNonNull(gameService, "A GameService nem lehet null.");
        this.random = Objects.requireNonNull(random, "A Random példány nem lehet null.");
    }

    /**
     * Véletlenszerűen kiválaszt egy érvényes lépést a táblán található lehetséges lépések közül.
     */
    public Optional<Move> chooseMove(Board board) {
        List<Move> validMoves = gameService.getAllValidMoves(board);
        if (validMoves.isEmpty()) {
            LOGGER.warn("A gépi játékosnak nincs egyetlen érvényes lépése sem.");
            return Optional.empty();
        }
        int randomIndex = random.nextInt(validMoves.size());
        Move chosen = validMoves.get(randomIndex);
        LOGGER.info("A gépi játékos a következő lépést választotta: {}", chosen);
        return Optional.of(chosen);
    }
}