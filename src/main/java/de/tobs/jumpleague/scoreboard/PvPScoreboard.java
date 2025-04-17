package de.tobs.jumpleague.scoreboard;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PvPScoreboard extends ScoreboardBuilder {
    private final int lobbyId;

    public PvPScoreboard(Player player,int lobbyId) {
        super(player);
        this.lobbyId=lobbyId;
    }

    @Override
    public void createScoreboard() {
    }

    @Override
    public void update() {
        JumpLeagueLobby lobby = (JumpLeagueLobby) LobbyManager.getInstance().getLobby(this.lobbyId);
        if(lobby.isJoiningAllowed()) {
            setDisplayName("§r§bJumpLeague");
        } else {
            setDisplayName("§r" +ChatColor.GOLD +"JumpLeague");
        }
        setScorepre("", 14);
        setScore("", 14);
        int i=13;
        for (String ids : lobby.getDataManager().getIDs()) {
            String name =Bukkit.getPlayer(UUID.fromString(ids)).getName();
            setScorepre(ChatColor.GREEN + name.substring(0,name.length()-2), i);
            setScore( ChatColor.GREEN +name.substring(name.length()-2) +" " + heartMsg(lobby.getDataManager().getLives(ids)) +" ", i);
            i--;
        }
        setScorepre("", i);
        setScore("", i);
    }

    private String heartMsg(int hearts){

        switch (hearts) {
            case 1:
                return "§4❤§7❤❤";
            case 2:
                return "§4❤❤§7❤";
            case 3:
                return "§4❤❤❤";
            default:
                return "";
        }

    }

    public void resetScores() {
        for (int i = 0; i < 15; i++) {
            removeScore(i);
        }
    }

}
