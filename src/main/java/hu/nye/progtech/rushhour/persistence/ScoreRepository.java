package hu.nye.progtech.rushhour.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játékosok győzelmeinek (high score) relációs adatbázisban történő tárolásáért felelős osztály.
 */
public class ScoreRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScoreRepository.class);
    public static final String DEFAULT_JDBC_URL = "jdbc:h2:./rushhour_scores";

    private final String jdbcUrl;
    private final String username;
    private final String password;

    public ScoreRepository() {
        this(DEFAULT_JDBC_URL, "sa", "");
    }

    public ScoreRepository(String jdbcUrl, String username, String password) {
        this.jdbcUrl = Objects.requireNonNull(jdbcUrl, "A JDBC URL nem lehet null.");
        this.username = Objects.requireNonNull(username, "A felhasználónév nem lehet null.");
        this.password = Objects.requireNonNull(password, "A jelszó nem lehet null.");
        initDatabase();
    }

    private void initDatabase() {
        String createTableSql = """
                CREATE TABLE IF NOT EXISTS player_scores (
                    player_name VARCHAR(100) PRIMARY KEY,
                    wins INT NOT NULL
                )
                """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
            LOGGER.info("Az adatbázis tábla sikeresen inicializálva.");
        } catch (SQLException e) {
            LOGGER.error("Hiba az adatbázis inicializálásakor.", e);
            throw new RuntimeException("Nem sikerült inicializálni az adatbázist.", e);
        }
    }

    /**
     * Eggyel növeli az adott játékos győzelmeinek számát (ha még nem szerepel, 1-gyel felveszi).
     */
    public void recordWin(String playerName) {
        String mergeSql = """
                MERGE INTO player_scores (player_name, wins)
                KEY (player_name)
                VALUES (?, COALESCE((SELECT wins FROM player_scores WHERE player_name = ?), 0) + 1)
                """;
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(mergeSql)) {
            pstmt.setString(1, playerName);
            pstmt.setString(2, playerName);
            pstmt.executeUpdate();
            LOGGER.info("Győzelem rögzítve a következő játékosnak: {}", playerName);
        } catch (SQLException e) {
            LOGGER.error("Hiba a győzelem mentésekor: {}", playerName, e);
        }
    }

    /**
     * Lekérdezi a ranglistát (játékosnév -> győzelmek száma) győzelmek szerint csökkenő sorrendben.
     */
    public Map<String, Integer> getHighScores() {
        String querySql = "SELECT player_name, wins FROM player_scores ORDER BY wins DESC, player_name ASC";
        Map<String, Integer> highScores = new LinkedHashMap<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(querySql)) {
            while (rs.next()) {
                highScores.put(rs.getString("player_name"), rs.getInt("wins"));
            }
        } catch (SQLException e) {
            LOGGER.error("Hiba a ranglista lekérdezésekor.", e);
        }
        return highScores;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, username, password);
    }
}