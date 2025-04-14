package de.tobs.jumpleague.sql;

import de.tobs.jumpleague.JumpLeagueServer;
import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;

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
        if(isNew) {
            Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(),this::initialize);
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
    private void insertPlayer(String uuid, String name) {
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
    private void insertHighscore(String uuid, int modulId, int highscore) {
        try (PreparedStatement ps = connection.prepareStatement(insertHighscoreSQL)) {
            ps.setString(1,uuid);
            ps.setInt(2,modulId);
            ps.setInt(3,highscore);
            ps.executeUpdate();
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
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
    private void initialize(){
        Bukkit.getLogger().log(Level.INFO,"Datenbank wird initialisiert...");
        createTables();
        createViews();

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sqlFromFile("defaultInsertPlayer"));
            stmt.executeUpdate(sqlFromFile("defaultInsertHighscore"));
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
        Bukkit.getLogger().log(Level.INFO,"Datenbank wurde initialisiert");
    }
}
