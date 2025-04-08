package de.tobs.jumpleague.sql;

import de.tobs.jumpleague.JumpLeagueModule;
import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.Modul;
import org.bukkit.Bukkit;

import java.sql.*;
import java.util.logging.Level;
/**
 * Die Klasse {@code SqLiteManager} ist für die Verwaltung der SQLite-Datenbankverbindung
 * sowie die Durchführung von Datenbankoperationen verantwortlich.
 * <p>
 * Sie wird verwendet, um spielbezogene Daten persistent zu speichern.
*/
public class SqLiteManager {
    private Connection connection;

    /**
     * Stellt eine Verbindung zur Datenbank her
     */
    public SqLiteManager() {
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
    }

    /**
     * Erstellt die Tabellen der Datenbank
     */
    private void createTables() {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS player (" +
                    "UUID CHAR(36)," +
                    "NAME VARCHAR(16) NOT NULL," +
                    "PRIMARY KEY (UUID))");
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS highscore (" +
                    "UUID VARCHAR(36)," +
                    "MODULE INT(1)," +
                    "TIME INT(1) NOT NULL," +
                    "PRIMARY KEY (UUID,MODULE)," +
                    "FOREIGN KEY (UUID) REFERENCES player(UUID))");
            //stmt.executeUpdate("CREATE TABLE IF NOT EXISTS messages (UUID VARCHAR(100),MODULE INT(100),TIME INT(100),PRIMARY KEY (UUID,MODULE))");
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
        try (PreparedStatement ps = connection.prepareStatement(
                     "REPLACE INTO player (UUID,NAME) " +
                             "VALUES (?,?)")) {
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
        try (PreparedStatement ps = connection.prepareStatement(
                     "REPLACE INTO highscore (UUID,MODULE,TIME) " +
                             "VALUES (?,?,?)")) {
            ps.setString(1,uuid);
            ps.setInt(2,modulId);
            ps.setInt(3,highscore);
            ps.executeUpdate();
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
    }

    /**
     * Initialisiert die Datenbank mit den Werten des PlayerDataManagers
     */
    public void initialize(){
        createTables();
        for (String id: JumpLeagueServer.getInstance().getPlayerDataManager().getIds()) {
            insertPlayer(id, JumpLeagueServer.getInstance().getPlayerDataManager().getUsername(id));
            for (int i = 0; i < Modul.modulAnzahl; i++) {
                if(JumpLeagueServer.getInstance().getPlayerDataManager().getHighscore(id,i)!=0) {
                    insertHighscore(id, i, JumpLeagueServer.getInstance().getPlayerDataManager().getHighscore(id,i));
                }
            }
        }
        Bukkit.getLogger().log(Level.INFO,"Database initialized with player data");
    }
}
