package de.tobs.jumpleague.data;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.enums.Modul;
import de.tobs.jumpleague.data.sql.SqLiteManager;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.util.MojangNameLookup;
import org.bukkit.entity.Player;

import javax.sql.rowset.CachedRowSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;

/**
 * Diese Klasse beinhaltet alle Spielerdaten, die der Server gespeichert hat.
 * <p>
 * Er synchronisiert sich bei Erstellung mit den Daten in der DB und haelt die Daten auch bei Aenderungen synchron mit der DB.
 * Ausserdem stellt er Methoden zu abrufen und aendern von Daten zur Verfuegung.
 */
public class DataManager {
    private static DataManager instance;
    private final SqLiteManager sqLiteManager;
    private final Map<String, PlayerData> playerDataMap;
    private final AtomicInteger jnrId;
    private List<String>[] rankedIdLists;


    /**
     * Er synchronisiert sich bei Erstellung mit den Daten in der DB und erstellt einen Scheduler der regelmaessig die Usernames updatet.
     */
    @SuppressWarnings("unchecked")
    private DataManager() {
        this.sqLiteManager = new SqLiteManager();
        this.playerDataMap = new HashMap<>();
        this.rankedIdLists = new List[Modul.modulAnzahl];
        this.jnrId = new AtomicInteger();
        this.jnrId.set(0);

        addPlayersFromDB();
        //add latest modules
        addHighscoresFromDB();
        createUsernameRefreshScheduler();
        updateModulLobbyData();
    }

    public static DataManager getInstance() {
        if(instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    /**
     * Fuege die Highscores der Spieler aus der DB in den PlayerDataManager ein
     */
    private void addPlayersFromDB() {
        try (CachedRowSet cachedRowSet=sqLiteManager.loadPlayerDataFromDB()){
            while (cachedRowSet.next()) {
                String playerId=cachedRowSet.getString("UUID");
                String username=cachedRowSet.getString("NAME");
                int modul=cachedRowSet.getInt(3);
                PlayerData playerData = new PlayerData(playerId, username);
                playerDataMap.put(playerId, playerData);
                playerData.setLastModulId(modul);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Fuege die Spielerids und Usernames aus der DB in den PlayerDataManager ein
     */
    private void addHighscoresFromDB() {
        try (CachedRowSet cachedRowSet=sqLiteManager.loadHighscoreDataFromDB()){
            while (cachedRowSet.next()) {
                String playerId=cachedRowSet.getString("UUID");
                int modul=cachedRowSet.getInt("MODULE");
                int highscore=cachedRowSet.getInt("TIME");
                playerDataMap.get(playerId).setHighscore(modul, highscore);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Erstelle einen Scheduler, der die Usernames und Koepfe der Spieler einmal pro Stunde asynchron updatet
     */
    private void createUsernameRefreshScheduler() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(JumpLeagueServer.getInstance(),() -> {
            for (Map.Entry<String, PlayerData> entry : playerDataMap.entrySet()) {
                PlayerData playerData = entry.getValue();
                String newName = MojangNameLookup.lookupName(UUID.fromString(playerData.getPlayerId()));
                if(newName!=null) {
                    playerData.updateUsernameAndHead(newName);
                } else {
                    Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(),() -> Bukkit.getLogger().log(Level.INFO, "Player " + playerData.getPlayerId() + ": Name is null"));
                }
                sqLiteManager.insertPlayer(playerData.getPlayerId(), playerData.getUsername(),playerData.getLastModulId());
            }
            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(),() -> Bukkit.getLogger().log(Level.INFO, "Updated Usernames at: " + LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME)));
        },0L,60L*60L*20L);
    }

    /**
     * Update alle Daten die in der ModulLobby benoetigt werden
     */
    private void updateModulLobbyData() {
        Map<String,int[]> times =sqLiteManager.getTimes();
        Map<String,Integer> played = sqLiteManager.getPlayed();
        Map<String,Map<Integer,Integer>> ranks = sqLiteManager.getRanks();
        Map<String,Integer> punkte = sqLiteManager.getPunkte();
        Map<String,int[]> records = sqLiteManager.getRecords();
        Map<String,int[]> recordsSingle = sqLiteManager.getRecordsSingle();
        rankedIdLists = sqLiteManager.getRankedIds();

        for (Map.Entry<String, PlayerData> dataEntry : playerDataMap.entrySet()) {
            PlayerData playerData = dataEntry.getValue();
            String playerId = dataEntry.getKey();
            if(!times.containsKey(playerId)) continue;
            playerData.setModulLobbyData(
                    times.get(playerId),
                    played.get(playerId),
                    ranks.get(playerId),
                    punkte.get(playerId),
                    records.get(playerId),
                    recordsSingle.get(playerId));
        }
    }

    /**
     * Fuegt einen Spieler dem PlayerDataManager hinzu, zu dem Daten erfasst werden sollen.
     * @param player Der Spieler der hinzugefuegt wird
     */
    public void addPlayerIfNew(Player player) {
        String playerId=player.getUniqueId().toString();
        String username=player.getName();
        if (!playerDataMap.containsKey(playerId)) {
            PlayerData playerData = new PlayerData(playerId, username);
            playerDataMap.put(playerId, playerData);
            Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(),() -> sqLiteManager.insertPlayer(playerId,username,0));
            Bukkit.getLogger().log(Level.INFO,"Player " + playerId + " " + username + " has been added");
        } else {
            for (String breakMessage : sqLiteManager.getBreakMessages(playerId)) {
                player.sendMessage(breakMessage);
            }
            PlayerData playerData=playerDataMap.get(playerId);
            if(!username.equals(playerData.getUsername())) {
                playerData.updateUsernameAndHead(username);
                Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(),() -> sqLiteManager.insertPlayer(playerId,username,playerData.getLastModulId()));
                Bukkit.getLogger().log(Level.INFO,"Player " + playerId + " " + username + " has been updated");
            }
        }
    }

    public void setLobby(Player player, int lobby) {
        PlayerData playerData = playerDataMap.get(player.getUniqueId().toString());
        playerData.setLobbyId(lobby);
    }

    public void setHighscore(Player player,int modul, int highscore) {
        setHighscore(player.getUniqueId().toString(),modul,highscore);
    }

    public void setHighscore(String playerId, int modul, int highscore) {
        PlayerData playerData = playerDataMap.get(playerId);
        playerData.setHighscore(modul, highscore);
        sqLiteManager.insertHighscore(playerId,modul,highscore);
        updateModulLobbyData();

        Bukkit.getLogger().log(Level.INFO,"Spieler: "+playerId+" Modul: "+ modul + " Highscore: " + highscore + " added");
    }

    public String getUsername(Player player) {
        return getUsername(player.getUniqueId().toString());
    }

    public String getUsername(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getUsername();
    }

    public int getLobbyId(Player player) {
        return getLobbyId(player.getUniqueId().toString());
    }
    public int getLobbyId(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getLobbyId();
    }

    public int getHighscore(Player player, int modul) {
        return getHighscore(player.getUniqueId().toString(),modul);
    }
    public int getHighscore(String playerId, int modul) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getHighscore(modul);
    }

    public int getTimesEasy(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getTimes()[0];
    }

    public int getTimesMedium(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getTimes()[1];
    }

    public int getTimesHard(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getTimes()[2];
    }

    public int getTimesUltra(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getTimes()[3];
    }

    public int getTimesAll(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getTimes()[4];
    }

    public int getPlayed(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getPlayed();
    }

    public int getRank(String playerId,int modul) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRank(modul);
    }

    public int getRecordsEasy(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecords()[0];
    }

    public int getRecordsMedium(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecords()[1];
    }

    public int getRecordsHard(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecords()[2];
    }

    public int getRecordsUltra(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecords()[3];
    }

    public int getRecordsAll(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecords()[4];
    }

    public int getPunkte(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getPunkte();
    }

    public int getRecordsSingleEasy(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecordsSingle()[0];
    }

    public int getRecordsSingleMedium(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecordsSingle()[1];
    }

    public int getRecordsSingleHard(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecordsSingle()[2];
    }

    public int getRecordsSingleUltra(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecordsSingle()[3];
    }

    public int getRecordsSingleAll(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecordsSingle()[4];
    }

    public int getRecords(String playerId, int difficulty) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getRecords()[difficulty];
    }

    public int getTimes(String playerId, int difficulty) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getTimes()[difficulty];
    }

    public List<String> getIds() {
        return new ArrayList<>(playerDataMap.keySet());
    }

    public int getSecondBestHighscore(int modul) {
        if (rankedIdLists[modul].size() > 1) {
            PlayerData playerData = playerDataMap.get(rankedIdLists[modul].get(1));
            return playerData.getHighscore(modul);
        } else
            return Integer.MAX_VALUE;
    }

    public List<String> getRankedIds(String playerId, int modul) {
        List<String> rankedIdList = new ArrayList<>(rankedIdLists[modul]);
        int playerHighscore =playerDataMap.get(playerId).getHighscore(modul);
        if(rankedIdList.contains(playerId)) {
            int index=rankedIdList.indexOf(playerId);
            while(index > 0 && playerDataMap.get(rankedIdList.get(index-1)).getHighscore(modul) == playerHighscore) {
                Collections.swap(rankedIdList, index, index - 1);
                index--;
            }
        }
        return rankedIdList;
    }

    public int getJnrId() {
        return jnrId.getAndIncrement();
    }

    public int getLatestModul(Player player) {
        PlayerData playerData = playerDataMap.get(player.getUniqueId().toString());
        return playerData.getLastModulId();
    }

    public void setLatestModul(Player player,int modulId) {
        PlayerData playerData = playerDataMap.get(player.getUniqueId().toString());
        playerData.setLastModulId(modulId);
        Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(),() -> {
            sqLiteManager.insertPlayer(player.getUniqueId().toString(),player.getName(),modulId);
        });
    }

    public void setBreakMessage(String playerId,String message) {
        sqLiteManager.insertBreakMessage(playerId,message);
    }
}
