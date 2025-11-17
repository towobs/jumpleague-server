package de.tobs.jumpleague.lobbys.modulLobby;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.DataManager;
import de.tobs.jumpleague.lobbys.Lobby;
import de.tobs.jumpleague.lobbys.LobbyType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public class ModulLobby extends Lobby {
    private final List<ModulLobbyPlayerSession> sessions;

    public final static int extraId = 10000;

    public ModulLobby(int lobbyId) {
        super(lobbyId, LobbyType.MODUL);
        sessions = new LinkedList<>();
    }

    @Override
    public void joinLobby(Player player) {
        super.joinLobby(player);
        Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> {
            player.getInventory().setItem(0, getResetItem());
            player.getInventory().setItem(2, getPracItem());
            player.getInventory().setItem(4, getHideItem());
            player.getInventory().setItem(8, getNavigator());
        });
        player.setSaturation(Float.MAX_VALUE);
        ModulLobbyPlayerSession session = new ModulLobbyPlayerSession(player, DataManager.getInstance().getLatestModul(player), this);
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

    private ItemStack getResetItem() {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 1);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§cZurücksetzen");
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack getNavigator() {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§7Modulauswahl");
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack getHideItem() {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 10);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§aSpieler sind sichtbar");
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack getPracItem() {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 8);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§7Prac Mode deaktiviert");
        item.setItemMeta(meta);
        return item;
    }

    public List<ModulLobbyPlayerSession> getSessions() {
        return sessions;
    }
}
