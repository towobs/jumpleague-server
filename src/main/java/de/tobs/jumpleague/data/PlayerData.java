package de.tobs.jumpleague.data;

import de.tobs.jumpleague.JumpLeagueModule;
import de.tobs.jumpleague.JumpLeagueServer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.logging.Level;

public class PlayerData {
    private final String playerId;
    private String username;
    private int lobbyId;
    private final int[] highscores;
    private final int[] extraHighscores;
    private ItemStack head;

    private final ModulLobbyData modulLobbyData;

    public PlayerData(String playerId, String username, int[] highscores,int[] extraHighscores) {
        this.playerId = playerId;
        this.username = username;
        this.lobbyId = JumpLeagueServer.START_LOBBY_ID;
        this.highscores = highscores;
        this.extraHighscores=extraHighscores;
        modulLobbyData = new ModulLobbyData();
        this.head=new ItemStack(Material.SKULL_ITEM, 1,(byte) SkullType.PLAYER.ordinal());
        refreshHead();
    }

    public PlayerData(Player player) {
        this.playerId = player.getUniqueId().toString();
        this.username = player.getName();
        JumpLeagueServer.getInstance().getConfig().set("name." + playerId, username);
        this.lobbyId = JumpLeagueServer.START_LOBBY_ID;
        this.highscores = new int[JumpLeagueModule.modulAnzahl];
        JumpLeagueServer.getInstance().getConfig().set("data." + playerId, highscores);
        this.extraHighscores = new int[JumpLeagueModule.extraAnzahl];
        JumpLeagueServer.getInstance().getConfig().set("extra." + playerId, extraHighscores);
        modulLobbyData = new ModulLobbyData();
        this.head=new ItemStack(Material.SKULL_ITEM, 1,(byte) SkullType.PLAYER.ordinal());
        refreshHead();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
        JumpLeagueServer.getInstance().getConfig().set("name." + playerId, username);
    }

    public int getLobbyId() {
        return lobbyId;
    }

    public void setLobbyId(int lobbyId) {
        this.lobbyId = lobbyId;
    }

    public int getHighscore(int modul) {
        return highscores[modul];
    }

    public void setHighscore(int highscore, int modul) {
        this.highscores[modul] = highscore;
        JumpLeagueServer.getInstance().getConfig().set("data." + playerId, highscores);

    }

    public int getExtraHighscore(int extraNr) {
        return extraHighscores[extraNr];
    }

    public void setExtraHighscore(int highscore, int extraNr) {
        this.extraHighscores[extraNr] = highscore;
        JumpLeagueServer.getInstance().getConfig().set("extra." + playerId, extraHighscores);

    }

    public ModulLobbyData getModulLobbyData() {
        return modulLobbyData;
    }

    public ItemStack getHead() {
        return head;
    }

    public void refreshHead() {
        Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(),() -> {
            ItemStack item = new ItemStack(Material.SKULL_ITEM, 1,(byte) SkullType.PLAYER.ordinal());
            SkullMeta meta = (SkullMeta) item.getItemMeta();
            assert meta != null;
            meta.setOwner(this.username);
            item.setItemMeta(meta);
            this.head = item;
        });
    }
}
