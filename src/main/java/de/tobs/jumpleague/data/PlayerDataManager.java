package de.tobs.jumpleague.data;

import de.tobs.jumpleague.JumpLeagueModule;
import de.tobs.jumpleague.JumpLeagueServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.logging.Level;

public class PlayerDataManager {
    private final Map<String, PlayerData> playerDataMap;
    // Sortierte Ids nach Zeit pro Modul
    private final List<String>[] rankedIdLists;
    private final List<String>[] rankedExtraIdLists;


    @SuppressWarnings("unchecked")
    public PlayerDataManager() {
        playerDataMap = new HashMap<>();
        rankedIdLists = new List[JumpLeagueModule.modulAnzahl];
        rankedExtraIdLists = new List[JumpLeagueModule.extraAnzahl];
        // Fill Map with saved data
        if (JumpLeagueServer.getInstance().getConfig().contains("name")) {
            JumpLeagueServer.getInstance().getConfig().getConfigurationSection("name").getKeys(false).forEach(key -> {
                String username = (String) JumpLeagueServer.getInstance().getConfig().get("name." + key);
                List<Integer> highscoresList = ((List<Integer>) (JumpLeagueServer.getInstance().getConfig()
                        .get("data." + key)));
                int[] highscores = highscoresList.stream().mapToInt(Integer::intValue).toArray();
                List<Integer> extraHighscoresList = ((List<Integer>) (JumpLeagueServer.getInstance().getConfig()
                        .get("extra." + key)));
                int[] extraHighscores=new int[JumpLeagueModule.extraAnzahl];
                if(extraHighscoresList!=null){
                    int i=0;
                    for (Integer extraHighscore : extraHighscoresList) {
                        if (extraHighscore != null) {
                            extraHighscores[i] = extraHighscore;
                        } else {
                            extraHighscores[i] = 0;
                        }
                        i++;
                    }
                }
                playerDataMap.put(key, new PlayerData(key, username, highscores,extraHighscores));
            });
        }

        for (String playerid : playerDataMap.keySet()) {
            updateModulLobbyData(playerid);
        }
        updateExtraRankedIdLists(0);
    }

    public void addNewPlayer(Player player) {
        if (!playerDataMap.containsKey(player.getUniqueId().toString())) {
            playerDataMap.put(player.getUniqueId().toString(), new PlayerData(player));
            updateExtraRankedIdLists(0);
            updateModulLobbyData(player.getUniqueId().toString());
        }
    }

    public String getUsername(Player player) {
        return getUsername(player.getUniqueId().toString());
    }

    public String getUsername(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getUsername();
    }

    public void setUsername(Player player, String username) {
        PlayerData playerData = playerDataMap.get(player.getUniqueId().toString());
        playerData.setUsername(username);
    }

    public int getLobbyId(Player player) {
        PlayerData playerData = playerDataMap.get(player.getUniqueId().toString());
        return playerData.getLobbyId();
    }

    public void setLobby(Player player, int lobby) {
        PlayerData playerData = playerDataMap.get(player.getUniqueId().toString());
        playerData.setLobbyId(lobby);
    }

    public void setHighscore(Player player, int modul, int highscore) {
        PlayerData playerData = playerDataMap.get(player.getUniqueId().toString());
        playerData.setHighscore(highscore, modul);
        Bukkit.getLogger().log(Level.INFO,"Spieler: "+player.getName()+" Modul: "+ modul + " Highscore: " + highscore);
    }

    public void setHighscore(String playerId, int modul, int highscore) {
        PlayerData playerData = playerDataMap.get(playerId);
        playerData.setHighscore(highscore, modul);
        Bukkit.getLogger().log(Level.INFO,"Spieler: "+playerId+" Modul: "+ modul + " Highscore: " + highscore);
    }

    public int getHighscore(Player player, int modul) {
        return getHighscore(player.getUniqueId().toString(), modul);
    }

    public int getHighscore(String playerId, int modul) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getHighscore(modul);
    }

    public void updateModulLobbyData(String playerid, int modul) {
        PlayerData playerData = playerDataMap.get(playerid);
        updateRankedIdLists(modul);
        updateTimes(playerData);
        int play = 0;
        for (int i = 0; i < JumpLeagueModule.modulAnzahl; i++) {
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
        for (int i = 0; i < JumpLeagueModule.modulAnzahl; i++) {
            updateRankedIdLists(i);
        }
        updateTimes(playerData);
        int play = 0;
        for (int i = 0; i < JumpLeagueModule.modulAnzahl; i++) {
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
        int[] easytimes = new int[JumpLeagueModule.easyAnzahl];
        for (int i = 0; i < JumpLeagueModule.easyAnzahl; i++) {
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
        int[] mediumtimes = new int[JumpLeagueModule.mediumAnzahl];
        for (int i = 0; i < JumpLeagueModule.mediumAnzahl; i++) {
            mediumtimes[i] = playerData.getHighscore(JumpLeagueModule.easyAnzahl + i);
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
        int[] hardtimes = new int[JumpLeagueModule.hardAnzahl];
        for (int i = 0; i < JumpLeagueModule.hardAnzahl; i++) {
            hardtimes[i] = playerData.getHighscore(JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl + i);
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
        int[] ultratimes = new int[JumpLeagueModule.ultraAnzahl];
        for (int i = 0; i < JumpLeagueModule.ultraAnzahl; i++) {
            ultratimes[i] = playerData.getHighscore(
                    JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl + JumpLeagueModule.hardAnzahl + i);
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
                if (i == JumpLeagueModule.easyAnzahl) {
                    playerData.getModulLobbyData().records[0] = rekord;
                }
                if (i == JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl) {
                    playerData.getModulLobbyData().records[1] = rekord - playerData.getModulLobbyData().records[0];
                }
                if (i == JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl + JumpLeagueModule.hardAnzahl)
                    playerData.getModulLobbyData().records[2] = rekord - playerData.getModulLobbyData().records[1]
                            - playerData.getModulLobbyData().records[0];
                if (i == JumpLeagueModule.modulAnzahl) {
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
            if (i == JumpLeagueModule.easyAnzahl) {
                playerData.getModulLobbyData().records[0] = rekord;
                playerData.getModulLobbyData().recordsSingle[0] = rekordsingle;
            }
            if (i == JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl) {
                playerData.getModulLobbyData().records[1] = rekord - playerData.getModulLobbyData().records[0];
                playerData.getModulLobbyData().recordsSingle[1] = rekordsingle
                        - playerData.getModulLobbyData().recordsSingle[0];
            }
            if (i == JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl + JumpLeagueModule.hardAnzahl) {
                playerData.getModulLobbyData().records[2] = rekord - playerData.getModulLobbyData().records[1]
                        - playerData.getModulLobbyData().records[0];
                playerData.getModulLobbyData().recordsSingle[2] = rekordsingle
                        - playerData.getModulLobbyData().recordsSingle[1]
                        - playerData.getModulLobbyData().recordsSingle[0];
            }
            if (i == JumpLeagueModule.modulAnzahl) {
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

    public List<String> getIds() {
        return new ArrayList<>(playerDataMap.keySet());
    }

    public ModulLobbyData getModulLobbyData(String playerId) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getModulLobbyData();
    }

    public void printPlayersData(String playerId) {
        System.out.println("ID: " + playerId);
        PlayerData playerData = playerDataMap.get(playerId);
        System.out.println("    Username: " + playerData.getUsername());
        System.out.println("    Lobby: " + playerData.getLobbyId());
        System.out.println("    Highscores: ");
        // Hishscores fehlen noch
        System.out.println("    Gespielt: ");
        System.out.println(playerData.getModulLobbyData().played);
        System.out.println("    Punkte pro Modul: ");
        System.out.println(Arrays.toString(playerData.getModulLobbyData().points));
        System.out.println("    Punkte: ");
        System.out.println(playerData.getModulLobbyData().punkte);
        System.out.println("    Platz pro Modul: ");
        System.out.println(Arrays.toString(playerData.getModulLobbyData().ranks));
        System.out.println("    Rekorde[E,M,H,U,Insg]: ");
        System.out.println(Arrays.toString(playerData.getModulLobbyData().records));
        System.out.println("    Bestzeit[E,M,H,U,Insg]: ");
        System.out.println(Arrays.toString(playerData.getModulLobbyData().times));

    }

    public int getSecondBestHighscore(int modul) {
        if (rankedIdLists[modul].size() > 1) {
            PlayerData playerData = playerDataMap.get(rankedIdLists[modul].get(1));
            return playerData.getHighscore(modul);
        } else
            return Integer.MAX_VALUE;
    }

    public int getExtraHighscore(Player player, int extraNr) {
        return getExtraHighscore(player.getUniqueId().toString(), extraNr);
    }

    public int getExtraHighscore(String playerId, int extraNr) {
        PlayerData playerData = playerDataMap.get(playerId);
        return playerData.getExtraHighscore(extraNr);
    }

    public void setExtraHighscore(Player player, int extraNr, int highscore) {
        PlayerData playerData = playerDataMap.get(player.getUniqueId().toString());
        playerData.setExtraHighscore(highscore, extraNr);
        Bukkit.getLogger().log(Level.INFO,"Spieler: "+player.getName()+" ExtraNr: "+ extraNr + " Highscore: " + highscore);
    }

    public int getSecondBestExtraHighscore(int extraNr) {
        if (rankedExtraIdLists[extraNr].size() > 1) {
            PlayerData playerData = playerDataMap.get(rankedIdLists[extraNr].get(1));
            return playerData.getHighscore(extraNr);
        } else
            return Integer.MAX_VALUE;
    }

    public List<String> getRankedExtraIds(Player player, int extraNr) {
        List<String> rankedExtraIdList = new ArrayList<>(playerDataMap.keySet());
        Collections.swap(rankedExtraIdList, 0, rankedExtraIdList.indexOf(player.getUniqueId().toString()));
        rankedExtraIdList.removeIf(id -> playerDataMap.get(id).getExtraHighscore(extraNr) == 0);
        rankedExtraIdList.sort(Comparator.comparingInt(id -> playerDataMap.get(id).getExtraHighscore(extraNr)));
        return rankedExtraIdList;
    }
}
