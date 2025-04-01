package de.tobs.jumpleague.lobbys.mainLobby;

import de.tobs.jumpleague.JumpLeagueServer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class MainLobbyListener implements Listener {
    private final int lobbyId;

    public MainLobbyListener(int lobbyId) {
        this.lobbyId = lobbyId;
    }

    @EventHandler
    public void onHunger(FoodLevelChangeEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        player.setSaturation(Float.MAX_VALUE);
        player.setFoodLevel(20);
        event.setCancelled(true);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void OnClick(InventoryClickEvent event) {
        if (event.getWhoClicked().getType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getWhoClicked();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void noBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }
}
