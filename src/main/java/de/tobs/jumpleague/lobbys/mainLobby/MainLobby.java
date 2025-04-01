package de.tobs.jumpleague.lobbys.mainLobby;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.Lobby;
import de.tobs.jumpleague.lobbys.LobbyType;
import de.tobs.jumpleague.scoreboard.MainLobbyScoreboard;
import de.tobs.jumpleague.scoreboard.PreGameScoreboard;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MainLobby extends Lobby {

    private final Location mainLobbySpawn = JumpLeagueServer.getInstance().getWorld().getSpawnLocation().add(0.5, 0,
            0.5);
    public MainLobby(int lobbyId) {
        super(lobbyId, LobbyType.MAIN);
        Bukkit.getPluginManager().registerEvents(new MainLobbyListener(lobbyId), JumpLeagueServer.getInstance());
        Bukkit.getPluginManager().registerEvents(new MainLobbyGUI(lobbyId), JumpLeagueServer.getInstance());
    }

    @Override
    public void joinLobby(Player player) {
        super.joinLobby(player);
        player.setSaturation(Float.MAX_VALUE);
        player.teleport(mainLobbySpawn);
        giveNavigator(player);
        player.setScoreboard(new MainLobbyScoreboard(player).getScoreboard());
    }

    @Override
    public void leaveLobby(Player player) {
        super.leaveLobby(player);
    }

    @Override
    public void closeLobby() {

    }

    private void giveNavigator(Player player) {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§7Navigator");
        item.setItemMeta(meta);
        player.getInventory().setItem(8, item);
    }
}
