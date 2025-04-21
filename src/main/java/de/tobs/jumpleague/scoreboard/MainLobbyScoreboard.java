package de.tobs.jumpleague.scoreboard;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class MainLobbyScoreboard extends ScoreboardBuilder {

    public MainLobbyScoreboard(Player player) {
        super(player);
        setDisplayName("§b1.8 JumpLeague Server");
        createScoreboard();
    }

    @Override
    public void createScoreboard() {
        setScorePre(ChatColor.YELLOW + "Online: " + Bukkit.getOnlinePlayers().size(), 14);
    }

    @Override
    public void update() {
        setScorePre(ChatColor.YELLOW + "Online: " + Bukkit.getOnlinePlayers().size(), 14);
    }
}
