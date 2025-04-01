package de.tobs.jumpleague.lobbys;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobby;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobbyPlayerSession;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public abstract class Lobby {

    protected final int lobbyId;
    protected final LobbyType lobbyType;

    public Lobby(int lobbyId, LobbyType lobbyType) {
        this.lobbyId = lobbyId;
        this.lobbyType = lobbyType;
    }

    public void joinLobby(Player player) {
        player.setGameMode(GameMode.ADVENTURE);
        player.getInventory().clear();
        player.getInventory().setHelmet(null);
        player.getInventory().setChestplate(null);
        player.getInventory().setLeggings(null);
        player.getInventory().setBoots(null);
        player.setExp(0);
        player.setLevel(0);
        player.setHealth(20);
        player.setFoodLevel(20);
        player.setSaturation(5);
        player.setAllowFlight(false);
        player.setFlying(false);
        player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));
        JumpLeagueServer.sendActionBarMessage(player, "");
        player.sendTitle("", null);
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        // Tablist
            for (Player players : Bukkit.getOnlinePlayers()) {
                if(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(players)==lobbyId){
                    //Zeige den Spieler allen in der Lobby
                    if(lobbyId!=1) {
                        players.showPlayer(player);
                        player.showPlayer(players);
                    }
                } else {
                    //Verstecke den Spieler für alle anderen
                    players.hidePlayer(player);
                    player.hidePlayer(players);
                }
            }
            //Verstecke den Spieler für Spieler die das Hide-Item aktiviert haben
            if(lobbyId==1) {
                ModulLobby lobby =((ModulLobby) this);
                for (ModulLobbyPlayerSession session : lobby.getSessions()) {
                    Player modulPlayer =Bukkit.getPlayer(UUID.fromString(session.getPlayerId()));
                    if(modulPlayer==null) continue;
                    if(session.getHide()) {
                        modulPlayer.hidePlayer(player);
                    } else {
                        modulPlayer.showPlayer(player);
                    }
                }
            }
    }

    public void leaveLobby(Player player) {
        player.setGameMode(GameMode.ADVENTURE);
        player.getInventory().clear();
        player.getInventory().setHelmet(null);
        player.getInventory().setChestplate(null);
        player.getInventory().setLeggings(null);
        player.getInventory().setBoots(null);
        player.setExp(0);
        player.setLevel(0);
        player.setHealth(20);
        player.setFoodLevel(20);
        player.setSaturation(5);
        player.setAllowFlight(false);
        player.setFlying(false);
        player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));
        JumpLeagueServer.sendActionBarMessage(player, "");
        player.sendTitle("", null);
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public abstract void closeLobby();

    public Collection<? extends Player> getAllPlayers() {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        players.removeIf(player -> JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player) != lobbyId);
        return players;
    }

    public int getLobbyId() {
        return lobbyId;
    }

    public LobbyType getLobbyType() {
        return lobbyType;
    }
}
