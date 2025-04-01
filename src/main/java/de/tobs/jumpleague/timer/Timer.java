package de.tobs.jumpleague.timer;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.LobbyManager;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collection;

public abstract class Timer {
    private final int lobbyId;

    private BukkitTask bukkitTask;
    private int sec;

    public Timer(int min, int sec, int lobbyId) {
        this.lobbyId = lobbyId;
        this.sec = sec + 60 * min;
    }

    public boolean isRunning() {
        return bukkitTask!=null;
    }

    public void run() {
        countdownTitle();
        bukkitTask = new BukkitRunnable() {
            @Override
            public void run() {

                sec--;

                countdownTitle();

                if (sec == 0) {
                    this.cancel();
                    timerAction();
                }
            }
        }.runTaskTimer(JumpLeagueServer.getInstance(), 20L, 20L);
    }

    @SuppressWarnings("deprecation")
    private void countdownTitle() {
        LobbyManager lobbyManager = JumpLeagueServer.getInstance().getLobbyManager();
        Collection<? extends Player> allPlayers = lobbyManager.getLobby(lobbyId).getAllPlayers();
        switch (sec) {
            case 10:
            case 5:
                for (Player players : allPlayers) {
                    players.sendTitle("§4" + sec, null);
                    players.playSound(players.getLocation(), Sound.NOTE_BASS, 1000, 1);
                }
                break;
            case 4:
                for (Player players : allPlayers) {
                    players.sendTitle("§c4", null);
                    players.playSound(players.getLocation(), Sound.NOTE_BASS, 1000, 1);
                }
                break;
            case 3:
                for (Player players : allPlayers) {
                    players.sendTitle("§63", null);
                    players.playSound(players.getLocation(), Sound.NOTE_BASS, 1000, 1);
                }
                break;
            case 2:
                for (Player players : allPlayers) {
                    players.sendTitle("§e2", null);
                    players.playSound(players.getLocation(), Sound.NOTE_BASS, 1000, 1);
                }
                break;
            case 1:
                for (Player players : allPlayers) {
                    players.sendTitle("§a1", null);
                    players.playSound(players.getLocation(), Sound.NOTE_BASS, 1000, 1);
                }
                break;
            case 0:
                for (Player players : allPlayers) {
                    players.sendTitle("", null);
                    players.playSound(players.getLocation(), Sound.NOTE_PLING, 1000, 1);
                }
                break;
        }
    }

    public void stop() {
        bukkitTask.cancel();
    }

    public void setTime(int min, int sec) {
        stop();
        this.sec = sec + 60 * min;
        run();
    }

    public int getSec() {
        return sec;
    }

    public String getTimeString() {
        String time = ChatColor.GRAY + "Zeit: " + ChatColor.YELLOW;
        int min1 = sec / 60;
        int sec1 = sec % 60;

        if (min1 < 10) {
            time += "0" + min1;
        } else {
            time += min1;
        }

        if (sec1 < 10) {
            time += ":0" + sec1;
        } else {
            time += ":" + sec1;
        }

        return time;
    }

    public abstract void timerAction();

}
