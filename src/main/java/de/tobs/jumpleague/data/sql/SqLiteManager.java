package de.tobs.jumpleague.data.sql;

import com.sun.rowset.CachedRowSetImpl;
import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.PlayerDataManager;
import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;

import javax.sql.rowset.CachedRowSet;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;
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
    private final String insertPlayerSQL = sqlFromFile("insertPlayer");
    private final String insertHighscoreSQL = sqlFromFile("insertHighscore");
    private final String createViewPlayedSQL = sqlFromFile("createViewPlayed");
    private final String createViewRankSQL = sqlFromFile("createViewRank");
    private final String getTablePlayerSQL = sqlFromFile("getTablePlayer");
    private final String getTableHighscoreSQL= sqlFromFile("getTableHighscore");
    private final String getPlayedSQL=sqlFromFile("getPlayed");

    /**
     * Stellt eine Verbindung zur Datenbank her
     */
    public SqLiteManager() {
        boolean isNew = !(new File("plugins/JumpLeagueServer/database.db").exists());

        connection=null;
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
        try {
            this.connection = DriverManager.getConnection("jdbc:sqlite:plugins/JumpLeagueServer/database.db");
            Bukkit.getLogger().log(Level.INFO,"Connected to database");
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
        createTables();
        createViews();
        if(isNew) {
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
            //stmt.executeUpdate("CREATE TABLE IF NOT EXISTS messages (UUID VARCHAR(100),MODULE INT(100),TIME INT(100),PRIMARY KEY (UUID,MODULE))");
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
    }

    /**
     * Erstellt die Tabellen der Datenbank
     */
    private void createViews() {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createViewPlayedSQL);
            stmt.executeUpdate(createViewRankSQL);
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
    }

    /**
     * Fuegt einen Spieler-Datensatz in die player-Tabelle ein oder aktualisiert ihn.
     * @param uuid des Spielers
     * @param name des Spielers
     */
    public void insertPlayer(String uuid, String name) {
        try (PreparedStatement ps = connection.prepareStatement(insertPlayerSQL)) {
            ps.setString(1,uuid);
            ps.setString(2,name);
            ps.executeUpdate();
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
    }

    /**
     * Fuegt einen Highscore-Datensatz in die highscore-Tabelle ein oder aktualisiert ihn.
     * @param uuid des Spielers der den Highscore aufgestellt hat
     * @param modulId des Moduls bei dem der Highscore aufgestellt wurde
     * @param highscore Zeit in ms
     */
    public void insertHighscore(String uuid, int modulId, int highscore) {
        try (PreparedStatement ps = connection.prepareStatement(insertHighscoreSQL)) {
            ps.setString(1,uuid);
            ps.setInt(2,modulId);
            ps.setInt(3,highscore);
            ps.executeUpdate();
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
    }

    public CachedRowSet loadPlayerDataFromDB() throws SQLException {
        CachedRowSet crs= new CachedRowSetImpl();
        try (Statement stmt = connection.createStatement()) {
            ResultSet resultSet= stmt.executeQuery(getTablePlayerSQL);
            crs.populate(resultSet);

        }
        return crs;
    }

    public CachedRowSet loadHighscoreDataFromDB() throws SQLException {
        CachedRowSet crs= new CachedRowSetImpl();
        try (Statement stmt = connection.createStatement()) {
            ResultSet resultSet= stmt.executeQuery(getTableHighscoreSQL);
            crs.populate(resultSet);

        }
        return crs;
    }

    public CachedRowSet getTop10Highscores(String playerId,int modulId) throws SQLException {
        CachedRowSet crs= new CachedRowSetImpl();
        try (Statement stmt = connection.createStatement()) {
            ResultSet resultSet= stmt.executeQuery(getTablePlayerSQL);
            crs.populate(resultSet);
        }
        return crs;
    }

    public int getPlayed(String playerId) {
        int played;
        try (PreparedStatement ps = connection.prepareStatement(getPlayedSQL)) {
            ps.setString(1,playerId);
            ResultSet resultSet= ps.executeQuery();
            resultSet.next();
            played= resultSet.getInt("PLAYED");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return played;
    }

    private String sqlFromFile(String fileName) {
        try {
            return IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResourceAsStream("sql/" + fileName + ".sql")), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
            return null;
        }
    }

    /**
     * Initialisiert die Datenbank mit den Werten des PlayerDataManagers
     */
    private void insertDefaultData(){
        Bukkit.getLogger().log(Level.INFO,"Datenbank wird initialisiert...");

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sqlFromFile("defaultInsertPlayer"));
            stmt.executeUpdate(sqlFromFile("defaultInsertHighscore"));
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
        Bukkit.getLogger().log(Level.INFO,"Datenbank wurde initialisiert");
    }
}
