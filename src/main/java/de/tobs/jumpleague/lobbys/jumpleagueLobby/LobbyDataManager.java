package de.tobs.jumpleague.lobbys.jumpleagueLobby;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class LobbyDataManager {

    private Map<String, Integer[]> playersInfo;

    public LobbyDataManager() {
        playersInfo = new HashMap<>();
    }

    public void addPlayer(Player player, int modulRow) {
        playersInfo.put(player.getUniqueId().toString(), new Integer[]{modulRow, 0, 0, 0, 3});
    }

    public void removePlayer(Player player) {
        playersInfo.remove(player.getUniqueId().toString());
    }

    public boolean isPlayer(Player player) {
        return playersInfo.containsKey(player.getUniqueId().toString());
    }

    public void setModulRow(Player player, int ModulRow) {
        playersInfo.get(player.getUniqueId().toString())[0] = ModulRow;
    }

    public int getModulRow(Player player) {
        return playersInfo.get(player.getUniqueId().toString())[0];
    }

    public void setModul(Player player, int Modul) {
        playersInfo.get(player.getUniqueId().toString())[1] = Modul;
    }

    public int getModul(Player player) {
        return playersInfo.get(player.getUniqueId().toString())[1];
    }

    public void setFails(Player player, int Fails) {
        playersInfo.get(player.getUniqueId().toString())[2] = Fails;
    }

    public int getFails(Player player) {
        return playersInfo.get(player.getUniqueId().toString())[2];
    }

    public void setKills(Player player, int Kills) {
        playersInfo.get(player.getUniqueId().toString())[3] = Kills;
    }

    public int getKills(Player player) {
        return playersInfo.get(player.getUniqueId().toString())[3];
    }

    public void setLives(Player player, int Lives) {
        playersInfo.get(player.getUniqueId().toString())[4] = Lives;
    }

    public int getLives(Player player) {
        return playersInfo.get(player.getUniqueId().toString())[4];
    }

    public int getLives(String id) {
        return playersInfo.get(id)[4];
    }

    public void printInfo(Player player) {
        System.out.println(Arrays.toString(playersInfo.get(player.getUniqueId().toString())));
    }

    public void setAllPlayerModules(int modul) {
        for (Map.Entry<String, Integer[]> entry : playersInfo.entrySet()) {
            entry.getValue()[1] = modul;
            System.out.println(Arrays.toString(entry.getValue()));
        }
    }

    public boolean isWinnable() {
        Set<String> s = playersInfo.keySet();
        s.removeIf(id -> Bukkit.getPlayer(UUID.fromString(id)) == null);
        return s.size() == 1;
    }

    public int size() {
        return playersInfo.size();
    }

    public Set<String> getIDs() {
        return playersInfo.keySet();
    }

    public void reset() {
        playersInfo = new HashMap<>();
    }
}
