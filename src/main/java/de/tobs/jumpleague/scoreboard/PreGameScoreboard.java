package de.tobs.jumpleague.scoreboard;

import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class PreGameScoreboard extends ScoreboardBuilder {
    private final int lobbyId;

    public PreGameScoreboard(Player player, int lobbyId) {
        super(player);
        this.lobbyId = lobbyId;
        if (((JumpLeagueLobby) LobbyManager.getInstance().getLobby(lobbyId)).isJoiningAllowed()) {
            setDisplayName("§bJumpLeague #" + (lobbyId - 9));
        } else {
            setDisplayName(ChatColor.GOLD + "JumpLeague #" + (lobbyId - 9));
        }
    }

    @Override
    public void createScoreboard() {
    }

    @Override
    public void update() {
        if (((JumpLeagueLobby) LobbyManager.getInstance().getLobby(lobbyId)).isJoiningAllowed()) {
            setDisplayName("§bJumpLeague #" + (lobbyId - 9));
        } else {
            setDisplayName(ChatColor.GOLD + "JumpLeague #" + (lobbyId - 9));
        }
        setScorePre(ChatColor.YELLOW + "", 14);
        setScorePre(ChatColor.YELLOW + "Map: ", 13);
        setScorePre(ChatColor.WHITE + ((JumpLeagueLobby) LobbyManager.getInstance().getLobby(lobbyId)).getPvpArena().name(), 12);
        setScorePre(ChatColor.YELLOW + "", 11);
        setScorePre(ChatColor.YELLOW + "Spieler: ", 10);
        int i = 0;
        for (Player players : LobbyManager.getInstance().getLobby(lobbyId).getAllPlayers()) {
            setScorePre(ChatColor.GREEN + players.getName().substring(0, 2), 9 - i);
            setScore(ChatColor.GREEN + players.getName().substring(2), 9 - i);
            if (i == 9) return;
            i++;
        }
    }

    public void resetScores() {
        for (int i = 0; i < 15; i++) {
            removeScore(i);
        }
    }
}

