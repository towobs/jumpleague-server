package de.tobs.jumpleague.data.sql;

import com.sun.rowset.CachedRowSetImpl;
import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;

import javax.sql.rowset.CachedRowSet;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;

/**
 * Die Klasse {@code SqLiteManager} ist für die Verwaltung der SQLite-Datenbankverbindung
 * sowie die Durchführung von Datenbankoperationen verantwortlich.
 * <p>
 * Sie wird verwendet, um spielbezogene Daten persistent zu speichern.
 */
public class SqLiteManager {
    private Connection connection;
    private final String createTablePlayerSQL = sqlFromFile("createTablePlayer");
    private final String createTableHighscoreSQL = sqlFromFile("createTableHighscore");
    private final String createTableBreakMessageSQL = sqlFromFile("createTableBreakMessage");
    private final String insertPlayerSQL = sqlFromFile("insertPlayer");
    private final String insertHighscoreSQL = sqlFromFile("insertHighscore");
    private final String insertBreakMessageSQL = sqlFromFile("insertBreakMessage");
    private final String createViewRankSQL = sqlFromFile("createViewRank");
    private final String getTablePlayerSQL = sqlFromFile("getTablePlayer");
    private final String getTableHighscoreSQL = sqlFromFile("getTableHighscore");
    private final String getPlayedSQL = sqlFromFile("getPlayed");
    private final String getTimesSQL = sqlFromFile("getTimes");
    private final String getRanksSQL = sqlFromFile("getRanks");
    private final String getPunkteSQL = sqlFromFile("getPunkte");
    private final String getRecordsSQL = sqlFromFile("getRecords");
    private final String getRecordsSingleSQL = sqlFromFile("getRecordsSingle");
    private final String getRankedIdsSQL = sqlFromFile("getRankedIds");
    private final String getBreakMessageSQL = sqlFromFile("getBreakMessage");
    private final String deleteBreakMessageSQL = sqlFromFile("deleteBreakMessage");

    /**
     * Stellt eine Verbindung zur Datenbank her
     */
    public SqLiteManager() {
        boolean isNew = !(new File("plugins/JumpLeagueServer/sql/database.db").exists());

        connection = null;
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
        try {
            this.connection = DriverManager.getConnection("jdbc:sqlite:plugins/JumpLeagueServer/sql/database.db");
            Bukkit.getLogger().log(Level.INFO, "Connected to database");
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
        createTables();
        createViews();
        if (isNew) {
            insertDefaultData();
        }
    }

    /**
     * Erstellt die Tabellen der Datenbank
     */
    private void createTables() {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createTablePlayerSQL);
            stmt.executeUpdate(createTableHighscoreSQL);
            stmt.executeUpdate(createTableBreakMessageSQL);
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
    }

    /**
     * Erstellt die Tabellen der Datenbank
     */
    private void createViews() {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createViewRankSQL);
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
    }

    /**
     * Fuegt einen Spieler-Datensatz in die player-Tabelle ein oder aktualisiert ihn.
     *
     * @param uuid des Spielers
     * @param name des Spielers
     */
    public void insertPlayer(String uuid, String name, int modul) {
        try (PreparedStatement ps = connection.prepareStatement(insertPlayerSQL)) {
            ps.setString(1, uuid);
            ps.setString(2, name);
            ps.setInt(3, modul);
            ps.executeUpdate();
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
    }

    /**
     * Fuegt einen Highscore-Datensatz in die highscore-Tabelle ein oder aktualisiert ihn.
     *
     * @param uuid      des Spielers der den Highscore aufgestellt hat
     * @param modulId   des Moduls bei dem der Highscore aufgestellt wurde
     * @param highscore Zeit in ms
     */
    public void insertHighscore(String uuid, int modulId, int highscore) {
        try (PreparedStatement ps = connection.prepareStatement(insertHighscoreSQL)) {
            ps.setString(1, uuid);
            ps.setInt(2, modulId);
            ps.setInt(3, highscore);
            ps.executeUpdate();
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
    }

    public void insertBreakMessage(String uuid, String breakMessage) {
        try (PreparedStatement ps = connection.prepareStatement(insertBreakMessageSQL)) {
            ps.setString(1, uuid);
            ps.setString(2, breakMessage);
            ps.executeUpdate();
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
    }

    public List<String> getBreakMessages(String uuid) {
        List<String> breakMessages = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(getBreakMessageSQL)) {
            ps.setString(1, uuid);
            ResultSet resultSet = ps.executeQuery();
            while (resultSet.next()) {
                breakMessages.add(resultSet.getString("MESSAGE"));
            }

            try (PreparedStatement ps2 = connection.prepareStatement(deleteBreakMessageSQL)) {
                ps2.setString(1, uuid);
                ps2.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return breakMessages;
    }

    public CachedRowSet loadPlayerDataFromDB() throws SQLException {
        CachedRowSet crs = new CachedRowSetImpl();
        try (Statement stmt = connection.createStatement()) {
            ResultSet resultSet = stmt.executeQuery(getTablePlayerSQL);
            crs.populate(resultSet);

        }
        return crs;
    }

    public CachedRowSet loadHighscoreDataFromDB() throws SQLException {
        CachedRowSet crs = new CachedRowSetImpl();
        try (Statement stmt = connection.createStatement()) {
            ResultSet resultSet = stmt.executeQuery(getTableHighscoreSQL);
            crs.populate(resultSet);

        }
        return crs;
    }

    public Map<String, Integer> getPlayed() {
        Map<String, Integer> played = new HashMap<>();
        try (PreparedStatement ps = connection.prepareStatement(getPlayedSQL)) {
            ResultSet resultSet = ps.executeQuery();
            while (resultSet.next()) {
                played.put(resultSet.getString("UUID"), resultSet.getInt("PLAYED"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return played;
    }

    public Map<String, Integer> getPunkte() {
        Map<String, Integer> punkte = new HashMap<>();
        try (PreparedStatement ps = connection.prepareStatement(getPunkteSQL)) {
            ResultSet resultSet = ps.executeQuery();
            while (resultSet.next()) {
                punkte.put(resultSet.getString("UUID"), resultSet.getInt("PUNKTE"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return punkte;
    }

    public Map<String, Map<Integer, Integer>> getRanks() {
        Map<String, Map<Integer, Integer>> ranks = new HashMap<>();
        try (PreparedStatement ps = connection.prepareStatement(getRanksSQL)) {
            ResultSet resultSet = ps.executeQuery();
            while (resultSet.next()) {
                String uuid = resultSet.getString("UUID");
                if (!ranks.containsKey(uuid)) {
                    ranks.put(uuid, new HashMap<>());
                }
                ranks.get(uuid).put(resultSet.getInt("MODULE"), resultSet.getInt("RANK"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return ranks;
    }

    public Map<String, int[]> getTimes() {
        return getInts(getTimesSQL);
    }

    public Map<String, int[]> getRecords() {
        return getInts(getRecordsSQL);
    }

    public Map<String, int[]> getRecordsSingle() {
        return getInts(getRecordsSingleSQL);
    }

    private Map<String, int[]> getInts(String getSQL) {
        Map<String, int[]> map = new HashMap<>();
        try (PreparedStatement ps = connection.prepareStatement(getSQL)) {
            ResultSet resultSet = ps.executeQuery();
            while (resultSet.next()) {
                int[] ints = new int[5];
                for (int i = 0; i < 5; i++) {
                    ints[i] = resultSet.getInt(i + 2);
                }
                map.put(resultSet.getString("UUID"), ints);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return map;
    }

    @SuppressWarnings("unchecked")
    public Map<Integer, List<String>> getRankedIds() {
        Map<Integer, List<String>> rankedIds = new HashMap<>();

        try (PreparedStatement ps = connection.prepareStatement(getRankedIdsSQL)) {
            ResultSet resultSet = ps.executeQuery();
            while (resultSet.next()) {
                int modul = resultSet.getInt("MODULE");
                if (!rankedIds.containsKey(modul)) {
                    rankedIds.put(modul, new ArrayList<>());
                }
                rankedIds.get(modul).add(resultSet.getString("UUID"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return rankedIds;
    }

    private String sqlFromFile(String fileName) {
        InputStream resourceAsStream = null;
        String result;
        try {
            resourceAsStream = getClass().getClassLoader().getResourceAsStream("sql/" + fileName + ".sql");
            result = IOUtils.toString(Objects.requireNonNull(resourceAsStream), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
            return null;
        } finally {
            IOUtils.closeQuietly(resourceAsStream);
        }
        return result;
    }

    private String sqlFromFileDefault(String fileName) {
        try {
            return IOUtils.toString(new File(Bukkit.getWorldContainer(), "plugins/JumpLeagueServer/sql/default/" + fileName).toURI(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
            return null;
        }
    }

    /**
     * Initialisiert die Datenbank mit den Werten des PlayerDataManagers
     */
    private void insertDefaultData() {
        Bukkit.getLogger().log(Level.INFO, "Datenbank wird initialisiert...");

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sqlFromFileDefault("player.sql"));
            stmt.executeUpdate(sqlFromFileDefault("highscore.sql"));
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
        Bukkit.getLogger().log(Level.INFO, "Datenbank wurde initialisiert");
    }
}
