package de.tobs.jumpleague.lobbys.modulLobby;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.JLWorld;
import de.tobs.jumpleague.lobbys.Lobby;
import de.tobs.jumpleague.lobbys.LobbyType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class ModulLobby extends Lobby {

    private final Location modulLobbySpawn = JLWorld.getWorld().getSpawnLocation().add(0.5, 0,
            0.5);
    private final List<ModulLobbyPlayerSession> sessions;

    public ModulLobby(int lobbyId) {
        super(lobbyId, LobbyType.MODUL);
        sessions = new LinkedList<>();
    }

    @Override
    public void joinLobby(Player player) {
        super.joinLobby(player);
        giveNavigator(player);
        giveHideItem(player);
        giveResetItem(player);
        givePracItem(player);
        player.setSaturation(Float.MAX_VALUE);
        player.teleport(modulLobbySpawn);
        //modulLobbySpawn.getChunk().load();
        ModulLobbyPlayerSession session = new ModulLobbyPlayerSession(player, 0, this);
        Bukkit.getPluginManager().registerEvents(session, JumpLeagueServer.getInstance());
        sessions.add(session);
    }

    @Override
    public void leaveLobby(Player player) {
        super.leaveLobby(player);
        for (ModulLobbyPlayerSession session : sessions) {
            if (Objects.equals(session.getPlayerId(), player.getUniqueId().toString())) {
                HandlerList.unregisterAll(session);
                sessions.remove(session);
                return;
            }
        }
    }

    @Override
    public void closeLobby() {

    }

    private void giveResetItem(Player player) {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 1);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§cZurücksetzen");
        item.setItemMeta(meta);
        player.getInventory().setItem(0, item);

    }

    private void giveNavigator(Player player) {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§7Modulauswahl");
        item.setItemMeta(meta);
        player.getInventory().setItem(8, item);
    }

    private void giveHideItem(Player player) {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 10);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§aSpieler sind sichtbar");
        item.setItemMeta(meta);
        player.getInventory().setItem(4, item);
    }

    private void givePracItem(Player player) {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 8);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§7Prac Mode deaktiviert");
        item.setItemMeta(meta);
        player.getInventory().setItem(2, item);
    }

    public List<ModulLobbyPlayerSession> getSessions() {
        return sessions;
    }
}
