package de.tobs.jumpleague.timer;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.LobbyManager;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collection;

public abstract class Countdown {

    private int sec;
    private boolean running;

    public Countdown(int startSec,long delay, String beforeSec, String afterSec, String finaltext, int lobbyId) {
        this.sec = startSec;
        running =true;
        LobbyManager lobbyManager = JumpLeagueServer.getInstance().getLobbyManager();
        new BukkitRunnable() {
            @SuppressWarnings("deprecation")
            @Override
            public void run() {
                if(!running) {
                    cancel();
                    return;
                }
                Collection<? extends Player> players = lobbyManager.getLobby(lobbyId).getAllPlayers();
                switch (sec) {
                    case 120:
                    case 60:
                    case 30:
                    case 20:
                    case 10:
                    case 5:
                        for (Player player : players) {
                            player.sendTitle("§4" + sec, null);
                            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1000, 1);
                            if(!(beforeSec + afterSec).equals("")) {
                                player.sendMessage(beforeSec + sec + afterSec);
                            }
                        }
                        break;
                    case 4:
                        for (Player player : players) {
                            player.sendTitle("§c4", null);
                            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1000, 1);
                            if(!(beforeSec + afterSec).equals("")) {
                                player.sendMessage(beforeSec + sec + afterSec);
                            }
                        }
                        break;
                    case 3:
                        for (Player player : players) {
                            player.sendTitle("§63", null);
                            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1000, 1);
                            if(!(beforeSec + afterSec).equals("")) {
                                player.sendMessage(beforeSec + sec + afterSec);
                            }
                        }
                        break;
                    case 2:
                        for (Player player : players) {
                            player.sendTitle("§e2", null);
                            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1000, 1);
                            if(!(beforeSec + afterSec).equals("")) {
                                player.sendMessage(beforeSec + sec + afterSec);
                            }
                        }
                        break;
                    case 1:
                        for (Player player : players) {
                            player.sendTitle("§a1", null);
                            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1000, 1);
                            if(!(beforeSec + afterSec).equals("")) {
                                player.sendMessage(beforeSec + sec + afterSec);
                            }
                        }
                        break;
                    case 0:
                        for (Player player : players) {
                            player.sendTitle("", null);
                            player.playSound(player.getLocation(), Sound.NOTE_PLING, 1000, 1);
                            if(!(finaltext).equals("")) {
                                player.sendMessage(finaltext);
                            }
                        }
                        break;
                }

                sec--;
                if (sec < 0) {
                    this.cancel();
                    countdownAction();
                }
            }
        }.runTaskTimer(JumpLeagueServer.getInstance(), delay, 20L);
    }

    public void stop() {
        if (running) {
            this.running = false;
        }
    }

    public abstract void countdownAction();
}
