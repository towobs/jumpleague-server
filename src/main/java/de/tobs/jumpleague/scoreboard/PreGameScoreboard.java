package de.tobs.jumpleague.scoreboard;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class PreGameScoreboard extends ScoreboardBuilder {
    private final int lobbyId;

    public PreGameScoreboard(Player player, int lobbyId) {
        super(player);
        this.lobbyId=lobbyId;
        if(((JumpLeagueLobby)JumpLeagueServer.getInstance().getLobbyManager().getLobby(lobbyId)).isJoiningAllowed()) {
            setDisplayName("§bJumpLeague #"+(lobbyId-9));
        } else {
            setDisplayName(ChatColor.GOLD + "JumpLeague #"+(lobbyId-9));
        }
    }

    @Override
    public void createScoreboard() {
    }

    @Override
    public void update() {
        if(((JumpLeagueLobby)JumpLeagueServer.getInstance().getLobbyManager().getLobby(lobbyId)).isJoiningAllowed()) {
            setDisplayName("§bJumpLeague #"+(lobbyId-9));
        } else {
            setDisplayName(ChatColor.GOLD + "JumpLeague #"+(lobbyId-9));
        }
        setScorepre(ChatColor.YELLOW + "", 14);
        setScorepre(ChatColor.YELLOW + "Map: ", 13);
        setScorepre(ChatColor.WHITE+ ((JumpLeagueLobby) JumpLeagueServer.getInstance().getLobbyManager().getLobby(lobbyId)).getPvpArena().name(), 12);
        setScorepre(ChatColor.YELLOW + "", 11);
        setScorepre(ChatColor.YELLOW + "Spieler: ", 10);
        int i= 0;
        for (Player players : JumpLeagueServer.getInstance().getLobbyManager().getLobby(lobbyId).getAllPlayers()) {
            setScorepre(ChatColor.GREEN + players.getName().substring(0,2), 9-i);
            setScore(ChatColor.GREEN + players.getName().substring(2), 9-i);
            if(i==9) return;
            i++;
        }
    }

    public void resetScores() {
        for (int i = 0; i < 15; i++) {
            removeScore(i);
        }
    }
}

