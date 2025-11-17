package de.tobs.jumpleague.data.sql;

import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.logging.Level;

public class PostGreSQLManager {
    private Connection connection;
    private final String insertTimeSQL = sqlFromFile("insertTime");

    public PostGreSQLManager() {
        this.connection = null;
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
        try {
            this.connection = DriverManager.getConnection("jdbc:postgresql://aws-0-us-east-2.pooler.supabase.com:6543/postgres?user=postgres.ciqwskfxsrsyymbxeqbq&password=pzh@cph!ZPG3tcg5ucj");
            Bukkit.getLogger().log(Level.INFO, "Connected to rebux database");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Fuegt einen Highscore-Datensatz in die highscore-Tabelle ein oder aktualisiert ihn.
     *
     * @param uuid    des Spielers der den Highscore aufgestellt hat
     * @param modulId des Moduls bei dem der Highscore aufgestellt wurde
     * @param ticks   Anzahl Ticks
     */
    public void insertTime(String uuid, int modulId, int ticks) {
        try (PreparedStatement ps = connection.prepareStatement(insertTimeSQL)) {
            ps.setString(1, uuid);
            ps.setInt(2, modulId);
            ps.setInt(3, ticks);
            ps.executeUpdate();
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
    }

    public void sendSQL(String sql) {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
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
}


