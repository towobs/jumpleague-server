package de.tobs.jumpleague.data;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.sql.SqLiteManager;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.util.MojangNameLookup;
import org.bukkit.entity.Player;

import javax.sql.rowset.CachedRowSet;
import java.sql.SQLException;
import java.util.*;
import java.util.logging.Level;

public class PlayerDataManager {
    private final SqLiteManager sqLiteManager;
    private final Map<String, PlayerData> playerDataMap;
    // Sortierte Ids nach Zeit pro Modul
    private final List<String>[] rankedIdLists;


    @SuppressWarnings("unchecked")
    public PlayerDataManager() {
        this.sqLiteManager = new SqLiteManager();
        this.playerDataMap = new HashMap<>();
        this.rankedIdLists = new List[Modul.modulAnzahl];

        try (CachedRowSet cachedRowSet=sqLiteManager.loadPlayerDataFromDB()){
            while (cachedRowSet.next()) {
                addNewPlayer(cachedRowSet.getString("UUID"),cachedRowSet.getString("NAME"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try (CachedRowSet cachedRowSet=sqLiteManager.loadHighscoreDataFromDB()){
            while (cachedRowSet.next()) {
                setHighscore(cachedRowSet.getString("UUID"),cachedRowSet.getInt("MODULE"),cachedRowSet.getInt("TIME"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        createRefreshScheduler();
        update();
    }
    private void update() {
        for (Map.Entry<String, PlayerData> dataEntry : playerDataMap.entrySet()) {
            PlayerData playerData = dataEntry.getValue();
            String playerId = dataEntry.getKey();
            playerData.setModulLobbyData(newTimes(),sqLiteManager.getPlayed(playerId), newRanks(), newPunkte(), newRecords(), newRecordsSingle());
        }
    }

    private int[] newRecordsSingle() {
        int[] recordsSingle=new int[5];
        return recordsSingle;
    }

    private int[] newRecords() {
        int[] records=new int[5];
        return records;
    }

    private int newPunkte() {
        int punkte= 0;
        return punkte;
    }

    private Map<Integer, Integer> newRanks() {
        Map<Integer,Integer> ranks=new HashMap<>();
        return ranks;
    }

    private int[] newTimes() {
        int[] times=new int[5];
        return times;
    }

    public void addNewPlayer(String playerId, String username) {
        if (!playerDataMap.containsKey(playerId)) {
            PlayerData playerData = new PlayerData(playerId, username);
            playerDataMap.put(playerId, playerData);
            Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(),() -> sqLiteManager.insertPlayer(playerId,username));
            Bukkit.getLogger().log(Level.INFO,"Player " + username + " has been added");
        } else {
            PlayerData playerData=playerDataMap.get(playerId);
            playerData.updateUsernameAndHead(username);
        }
    }

    private void createRefreshScheduler() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(JumpLeagueServer.getInstance(),() -> {
            for (Map.Entry<String, PlayerData> entry : playerDataMap.entrySet()) {
                PlayerData playerData = entry.getValue();
                String newName = MojangNameLookup.lookupName(UUID.fromString(playerData.getPlayerId()));
                if(newName!=null) {
                    playerData.updateUsernameAndHead(newName);
                } else {
                        Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(),() -> Bukkit.getLogger().log(Level.INFO, "Player " + playerData.getPlayerId() + ": Name is null"));
                }
                sqLiteManager.insertPlayer(playerData.getPlayerId(), playerData.getUsername());
                Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(),() -> Bukkit.getLogger().log(Level.INFO, "Player " + playerData.getPlayerId() + " has updated head"));
            }
        },0L,60L*60L*20L);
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
        Bukkit.getLogger().log(Level.INFO,"Spieler: "+playerId+" Modul: "+ modul + " Highscore: " + highscore);
    }

    /*
    public void updateModulLobbyData(String playerid, int modul) {
        PlayerData playerData = playerDataMap.get(playerid);
        updateRankedIdLists(modul);
        updateTimes(playerData);
        int play = 0;
        for (int i = 0; i < Modul.modulAnzahl; i++) {
            if (playerData.getHighscore(i) != 0)
                play++;
        }
        playerData.getModulLobbyData().played = play;
        updatePointsRecordsRanks(playerid, playerData);
        int punkt = 0;
        for (int sum : playerData.getModulLobbyData().points) {
            punkt += sum;
        }
        playerData.getModulLobbyData().punkte = punkt;
    }

    public void updateModulLobbyData(String playerid) {
        PlayerData playerData = playerDataMap.get(playerid);
        for (int i = 0; i < Modul.modulAnzahl; i++) {
            updateRankedIdLists(i);
        }
        updateTimes(playerData);
        int play = 0;
        for (int i = 0; i < Modul.modulAnzahl; i++) {
            if (playerData.getHighscore(i) != 0)
                play++;
        }
        playerData.getModulLobbyData().played = play;
        updatePointsRecordsRanks(playerid, playerData);
        int punkt = 0;
        for (int sum : playerData.getModulLobbyData().points) {
            punkt += sum;
        }
        playerData.getModulLobbyData().punkte = punkt;
    }

    private void updateRankedIdLists(int modul) {
        List<String> rankedIdList = new ArrayList<>(playerDataMap.keySet());
        rankedIdList.removeIf(id -> playerDataMap.get(id).getHighscore(modul) == 0);
        rankedIdList.sort(Comparator.comparingInt(id -> playerDataMap.get(id).getHighscore(modul)));
        this.rankedIdLists[modul] = rankedIdList;
    }

    public void updateExtraRankedIdLists(int extraNr) {
        List<String> rankedExtraIdList = new ArrayList<>(playerDataMap.keySet());
        rankedExtraIdList.removeIf(id -> playerDataMap.get(id).getExtraHighscore(extraNr) == 0);
        rankedExtraIdList.sort(Comparator.comparingInt(id -> playerDataMap.get(id).getExtraHighscore(extraNr)));
        this.rankedExtraIdLists[extraNr] = rankedExtraIdList;
    }

    private void updateTimes(PlayerData playerData) {
        boolean allemodule = true;
        int easytime = 0;
        int[] easytimes = new int[Modul.easyAnzahl];
        for (int i = 0; i < Modul.easyAnzahl; i++) {
            easytimes[i] = playerData.getHighscore(i);
        }
        for (int sum : easytimes) {
            easytime += sum;
            if (sum == 0) {
                easytime = 0;
                allemodule = false;
                break;
            }
        }
        playerData.getModulLobbyData().times[0] = easytime;

        int mediumtime = 0;
        int[] mediumtimes = new int[Modul.mediumAnzahl];
        for (int i = 0; i < Modul.mediumAnzahl; i++) {
            mediumtimes[i] = playerData.getHighscore(Modul.easyAnzahl + i);
        }
        for (int sum : mediumtimes) {
            mediumtime += sum;
            if (sum == 0) {
                mediumtime = 0;
                allemodule = false;
                break;
            }
        }
        playerData.getModulLobbyData().times[1] = mediumtime;

        int hardtime = 0;
        int[] hardtimes = new int[Modul.hardAnzahl];
        for (int i = 0; i < Modul.hardAnzahl; i++) {
            hardtimes[i] = playerData.getHighscore(Modul.easyAnzahl + Modul.mediumAnzahl + i);
        }
        for (int sum : hardtimes) {
            hardtime += sum;
            if (sum == 0) {
                hardtime = 0;
                allemodule = false;
                break;
            }
        }
        playerData.getModulLobbyData().times[2] = hardtime;

        int ultratime = 0;
        int[] ultratimes = new int[Modul.ultraAnzahl];
        for (int i = 0; i < Modul.ultraAnzahl; i++) {
            ultratimes[i] = playerData.getHighscore(
                    Modul.easyAnzahl + Modul.mediumAnzahl + Modul.hardAnzahl + i);
        }
        for (int sum : ultratimes) {
            ultratime += sum;
            if (sum == 0) {
                ultratime = 0;
                allemodule = false;
                break;
            }
        }
        playerData.getModulLobbyData().times[3] = ultratime;

        if (allemodule) {
            playerData.getModulLobbyData().times[4] = easytime + mediumtime + hardtime + ultratime;
        } else
            playerData.getModulLobbyData().times[4] = 0;

    }

    private void updatePointsRecordsRanks(String playerid, PlayerData playerData) {
        int rekord = 0;
        int rekordsingle = 0;
        int i = 0;
        for (List<String> ids : this.rankedIdLists) {
            if (ids.isEmpty()) {
                i++;
                if (i == Modul.easyAnzahl) {
                    playerData.getModulLobbyData().records[0] = rekord;
                }
                if (i == Modul.easyAnzahl + Modul.mediumAnzahl) {
                    playerData.getModulLobbyData().records[1] = rekord - playerData.getModulLobbyData().records[0];
                }
                if (i == Modul.easyAnzahl + Modul.mediumAnzahl + Modul.hardAnzahl)
                    playerData.getModulLobbyData().records[2] = rekord - playerData.getModulLobbyData().records[1]
                            - playerData.getModulLobbyData().records[0];
                if (i == Modul.modulAnzahl) {
                    playerData.getModulLobbyData().records[3] = rekord - playerData.getModulLobbyData().records[2]
                            - playerData.getModulLobbyData().records[1] - playerData.getModulLobbyData().records[0];
                    playerData.getModulLobbyData().records[4] = rekord;
                }
                continue;
            }

            int point = 0;
            int rank = 0;

            if (playerData.getHighscore(i) != 0) {
                for (int j = 0; j < ids.size(); j++) {
                    if (playerData.getHighscore(i) == playerDataMap.get(ids.get(j)).getHighscore(i)) {
                        rank = j + 1;
                        if (rank == 1)
                            rekord++;
                        if (ids.indexOf(playerid) == 0
                                && playerData.getHighscore(i) < playerDataMap.get(ids.get(1)).getHighscore(i)) {
                            rekordsingle++;
                        }
                        break;
                    }
                }
                switch(rank){
                    case 1: point=15;
                        break;
                    case 2: point=12;
                        break;
                    case 3: point=10;
                        break;
                    case 4: point=8;
                        break;
                    case 5: point=6;
                        break;
                    case 6: point=5;
                        break;
                    case 7: point=4;
                        break;
                    case 8: point=3;
                        break;
                    case 9: point=2;
                        break;
                    case 10: point=1;
                        break;
                }
            }
            playerData.getModulLobbyData().points[i] = point;
            playerData.getModulLobbyData().ranks[i] = rank;
            i++;
            if (i == Modul.easyAnzahl) {
                playerData.getModulLobbyData().records[0] = rekord;
                playerData.getModulLobbyData().recordsSingle[0] = rekordsingle;
            }
            if (i == Modul.easyAnzahl + Modul.mediumAnzahl) {
                playerData.getModulLobbyData().records[1] = rekord - playerData.getModulLobbyData().records[0];
                playerData.getModulLobbyData().recordsSingle[1] = rekordsingle
                        - playerData.getModulLobbyData().recordsSingle[0];
            }
            if (i == Modul.easyAnzahl + Modul.mediumAnzahl + Modul.hardAnzahl) {
                playerData.getModulLobbyData().records[2] = rekord - playerData.getModulLobbyData().records[1]
                        - playerData.getModulLobbyData().records[0];
                playerData.getModulLobbyData().recordsSingle[2] = rekordsingle
                        - playerData.getModulLobbyData().recordsSingle[1]
                        - playerData.getModulLobbyData().recordsSingle[0];
            }
            if (i == Modul.modulAnzahl) {
                playerData.getModulLobbyData().records[3] = rekord - playerData.getModulLobbyData().records[2]
                        - playerData.getModulLobbyData().records[1] - playerData.getModulLobbyData().records[0];
                playerData.getModulLobbyData().records[4] = rekord;
                playerData.getModulLobbyData().recordsSingle[3] = rekordsingle
                        - playerData.getModulLobbyData().recordsSingle[2]
                        - playerData.getModulLobbyData().recordsSingle[1]
                        - playerData.getModulLobbyData().recordsSingle[0];
                playerData.getModulLobbyData().recordsSingle[4] = rekordsingle;
            }
        }
    }

    public List<String> getRankedIds(Player player, int modul) {
        List<String> rankedIdList = new ArrayList<>(playerDataMap.keySet());
        Collections.swap(rankedIdList, 0, rankedIdList.indexOf(player.getUniqueId().toString()));
        rankedIdList.removeIf(id -> playerDataMap.get(id).getHighscore(modul) == 0);
        rankedIdList.sort(Comparator.comparingInt(id -> playerDataMap.get(id).getHighscore(modul)));
        return rankedIdList;
    }

     */

    public List<String> getIds() {
        return new ArrayList<>(playerDataMap.keySet());
    }

    public void printPlayersData(String playerId) {
        System.out.println("ID: " + playerId);
        PlayerData playerData = playerDataMap.get(playerId);
        System.out.println("    Username: " + playerData.getUsername());
        System.out.println("    Lobby: " + playerData.getLobbyId());
        System.out.println("    Highscores: ");
        // Hishscores fehlen noch
        System.out.println("    Gespielt: ");
        System.out.println(playerData.getPlayed());
        System.out.println("    Punkte: ");
        System.out.println(playerData.getPunkte());
        System.out.println("    Platz pro Modul: ");
        System.out.println("    Rekorde[E,M,H,U,Insg]: ");
        System.out.println(Arrays.toString(playerData.getRecords()));
        System.out.println("    Bestzeit[E,M,H,U,Insg]: ");
        System.out.println(Arrays.toString(playerData.getTimes()));

    }

    public int getSecondBestHighscore(int modul) {
        if (rankedIdLists[modul].size() > 1) {
            PlayerData playerData = playerDataMap.get(rankedIdLists[modul].get(1));
            return playerData.getHighscore(modul);
        } else
            return Integer.MAX_VALUE;
    }

    public List<String> getRankedIds(Player player, int modul) {
        List<String> rankedIdList = new ArrayList<>(playerDataMap.keySet());
        Collections.swap(rankedIdList, 0, rankedIdList.indexOf(player.getUniqueId().toString()));
        rankedIdList.removeIf(id -> playerDataMap.get(id).getHighscore(modul) == 0);
        rankedIdList.sort(Comparator.comparingInt(id -> playerDataMap.get(id).getHighscore(modul)));
        return rankedIdList;
    }
}
