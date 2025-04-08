package de.tobs.jumpleague.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.pool.HikariPool;
import de.tobs.jumpleague.JumpLeagueModule;
import de.tobs.jumpleague.JumpLeagueServer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.logging.Level;

/**

 */
public class MySQLManager {
    private final DataSource dataSource;

    public MySQLManager() {
        this.dataSource = createDataSource();
    }


    private DataSource createDataSource() {
        FileConfiguration config = JumpLeagueServer.getInstance().getConfig();
        Properties props = new Properties();
        props.setProperty("dataSourceClassName", "com.mysql.cj.jdbc.MysqlDataSource");
        props.setProperty("dataSource.serverName", (String) config.get("database.host"));
        props.setProperty("dataSource.portNumber", String.valueOf(config.get("database.port")));
        props.setProperty("dataSource.user", (String) config.get("database.user"));
        props.setProperty("dataSource.password", (String) config.get("database.password"));
        props.setProperty("dataSource.databaseName", (String) config.get("database.database"));

        HikariConfig hconfig = new HikariConfig(props);
        hconfig.setMaximumPoolSize((Integer) config.get("database.connections"));
        try {
            DataSource dataSource = new HikariDataSource(hconfig);
            testDataSource(dataSource);
        } catch (SQLException | HikariPool.PoolInitializationException e) {
            JumpLeagueServer.getInstance().getLogger().log(Level.WARNING,"Could not connect to Database");
        }
        return dataSource;
    }

    private void testDataSource(DataSource dataSource) throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            if (!conn.isValid(1)) {
                throw new SQLException("Could not establish database connection.");
            }
        }
    }

    public void createTables() {
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS players (" +
                    "UUID CHAR(36)," +
                    "NAME VARCHAR(16) NOT NULL," +
                    "PRIMARY KEY (UUID))");
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS highscores (" +
                    "UUID VARCHAR(36)," +
                    "MODULE INT(1)," +
                    "TIME INT(1) NOT NULL," +
                    "PRIMARY KEY (UUID,MODULE)," +
                    "FOREIGN KEY (UUID) REFERENCES players(UUID))");
            //stmt.executeUpdate("CREATE TABLE IF NOT EXISTS messages (UUID VARCHAR(100),MODULE INT(100),TIME INT(100),PRIMARY KEY (UUID,MODULE))");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void insertPlayer(String uuid, String name) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO players (UUID,NAME) " +
                             "VALUES (?,?) ON DUPLICATE KEY UPDATE name = ?")) {
            ps.setString(1,uuid);
            ps.setString(2,name);
            ps.setString(3,name);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void insertHighscore(String uuid, int modulNr, int highscore) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO highscores (UUID,MODULE,TIME) " +
                             "VALUES (?,?,?) ON DUPLICATE KEY UPDATE time = ?")) {
            ps.setString(1,uuid);
            ps.setInt(2,modulNr);
            ps.setInt(3,highscore);
            ps.setInt(4,highscore);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insertAllTimes(){
        Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(), () -> {
            for (String id: JumpLeagueServer.getInstance().getPlayerDataManager().getIds()) {
                insertPlayer(id, JumpLeagueServer.getInstance().getPlayerDataManager().getUsername(id));
                for (int i = 0; i < JumpLeagueModule.modulAnzahl; i++) {
                    insertHighscore(id, i, JumpLeagueServer.getInstance().getPlayerDataManager().getHighscore(id,i));
                }

            }
        });
    }
/*
    public static void createTime(String uuid,int module,int time) {
        try {
            PreparedStatement ps = JumpLeague.SQL.getConnection().prepareStatement("INSERT IGNORE INTO moduletimes (UUID,MODULE,TIME) VALUES (?,?,?)");
            ps.setString(1,uuid);
            ps.setInt(2,module);
            ps.setInt(3,time);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    */

}