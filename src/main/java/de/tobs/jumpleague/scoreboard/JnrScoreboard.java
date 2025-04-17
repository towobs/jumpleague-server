package de.tobs.jumpleague.scoreboard;

import de.tobs.jumpleague.JumpLeagueModule;
import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JnrPhase;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class JnrScoreboard extends ScoreboardBuilder {
    private boolean running;
    private final int lobbyId;

    public JnrScoreboard(Player player,int lobbyId) {
        super(player);
        this.lobbyId=lobbyId;
        running=true;
        createScoreboard();
    }

    @Override
    public void createScoreboard() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if(!running) {
                    cancel();
                    return;
                }
                if(!((JumpLeagueLobby) LobbyManager.getInstance().getLobby(lobbyId)).isInPhase(JnrPhase.class)) {
                    System.out.println("Hä???");
                    cancel();
                    return;
                }
                update();
            }
        }.runTaskTimer(JumpLeagueServer.getInstance(), 0L, 5L);
    }

    @Override
    public void update() {
        JumpLeagueLobby lobby = (JumpLeagueLobby) LobbyManager.getInstance().getLobby(lobbyId);
        if(lobby.isJoiningAllowed()) {
            setDisplayName("§bJumpLeague");
        } else {
            setDisplayName(ChatColor.GOLD +"JumpLeague");
        }
        List<Player> playerList = Bukkit.getOnlinePlayers().stream().filter(player1 -> lobby.getDataManager().isPlayer(player1)).sorted(Comparator.comparingDouble(playerA -> playerA.getLocation().getZ() * (-1))).collect(Collectors.toList());



                setScore("",14);
                setScorepre("",14);

                String zeit = ((JnrPhase)lobby.getCurrentPhase()).getTimer().getTimeString();
                setScore(zeit.substring(7), 13);
                setScorepre(zeit.substring(0,7), 13);

                setScore("",12);
                setScorepre("",12);




        int r =1;
        for (Player players : playerList) {
            if(!players.isOnline()){
                continue;
            }
            int length= lobby.getCpBlock(10,0)[2]-lobby.getCpBlock(0,0)[2];
            int prozent = (int) ((players.getLocation().getZ() - 0.5) / (length - 0.8) * 100);
            if (prozent <= 0) {
                prozent = 0;
            } else if (prozent >= 100) {
                prozent = 100;
            }
            String proz = String.valueOf(prozent);

            if(r<=12){
                String name = players.getDisplayName();
                setScore("§a" + name.substring(name.length() * 7 / 8) + " §7(" + proz + "%)", 12 - r);
                setScorepre("§a" + name.substring(0, name.length() * 7 / 8), 12 - r);
            }
            r++;
        }

    }

    public void resetScores() {
        for (int i = 0; i < 15; i++) {
            removeScore(i);
        }
    }

    public void stop() {
        if (running) {
            this.running = false;
        }
    }
}
