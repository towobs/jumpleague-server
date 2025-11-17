package de.tobs.jumpleague.data;

import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.HashMap;
import java.util.Map;

public class PlayerData {
    private final String playerId;
    private String username;
    private int lobbyId;
    private int lastModulId;
    private final Map<Integer, Integer> highscores;
    private final ItemStack head;
    private ModulLobbyData modulLobbyData;

    public PlayerData(String playerId, String username) {
        this.playerId = playerId;
        this.username = username;
        this.lobbyId = 1;
        this.lastModulId = 0;
        this.highscores = new HashMap<>();
        modulLobbyData = new ModulLobbyData(new int[5], 0, new HashMap<>(), 0, new int[5], new int[5]);
        this.head = new ItemStack(Material.SKULL_ITEM, 1, (byte) SkullType.PLAYER.ordinal());
        refreshHead();
    }

    public void setLobbyId(int lobbyId) {
        this.lobbyId = lobbyId;
    }

    public void setLastModulId(int lastModulId) {
        this.lastModulId = lastModulId;
    }

    public void setHighscore(int modul, int highscore) {
        this.highscores.put(modul, highscore);
    }

    private void refreshHead() {
        SkullMeta meta = (SkullMeta) this.head.getItemMeta();
        assert meta != null;
        meta.setOwner(this.username);
        this.head.setItemMeta(meta);
    }

    public void updateUsernameAndHead(String username) {
        this.username = username;
        refreshHead();
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getUsername() {
        return username;
    }

    public int getLobbyId() {
        return lobbyId;
    }

    public int getLastModulId() {
        return lastModulId;
    }

    public int getHighscore(int modul) {
        return highscores.getOrDefault(modul, 0);
    }

    public ItemStack getHead() {
        return head;
    }

    public int getPlayed() {
        return modulLobbyData.played;
    }

    public int getRank(int modul) {
        return modulLobbyData.ranks.getOrDefault(modul, 0);
    }

    public int getPunkte() {
        return modulLobbyData.punkte;
    }

    public int[] getTimes() {
        return modulLobbyData.times;
    }

    public int[] getRecords() {
        return modulLobbyData.records;
    }

    public int[] getRecordsSingle() {
        return modulLobbyData.recordsSingle;
    }

    public void setModulLobbyData(int[] times, int played, Map<Integer, Integer> ranks, int punkte, int[] records, int[] recordsSingle) {
        this.modulLobbyData = new ModulLobbyData(times, played, ranks, punkte, records, recordsSingle);
    }

    private static class ModulLobbyData {
        int[] times;
        int played;
        Map<Integer, Integer> ranks;
        int punkte;
        int[] records;
        int[] recordsSingle;

        private ModulLobbyData(int[] times, int played, Map<Integer, Integer> ranks, int punkte, int[] records, int[] recordsSingle) {
            this.times = times;
            this.played = played;
            this.ranks = ranks;
            this.punkte = punkte;
            this.records = records;
            this.recordsSingle = recordsSingle;
        }
    }
}
