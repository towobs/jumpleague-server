package de.tobs.jumpleague.gui;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.LobbyManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GUI implements Listener {
    private final Inventory inventory;
    private final Map<Integer, Consumer<Player>> actions = new HashMap<>();
    private Consumer<Player> defaultAction=p -> {};
    public GUI(int size,String name) {
        inventory = Bukkit.createInventory(null, size, name);
    }

    public void setGUISlot(int slot, ItemStack item) {
        inventory.setItem(slot, item);
    }

    @EventHandler
    public void guiInventoryAction(InventoryClickEvent event) {
        if (event.getWhoClicked().getType() != EntityType.PLAYER) return;
        Player player = (Player) event.getWhoClicked();
        if (event.getClickedInventory() == null) return;
        if(!event.getClickedInventory().getTitle().equals(inventory.getTitle())) return;
        event.setCancelled(true);
        Consumer<Player> slotAction = actions.getOrDefault(event.getSlot(), defaultAction);
        slotAction.accept(player);
    }

    public void addGUIAction(int slot, Consumer<Player> action) {
        actions.put(slot, action);
    }

    public void addGUIAction(Consumer<Player> action) {
        defaultAction=action;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public static ItemStack getGlassPane(int color, String name) {
        ItemStack item = new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) color);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack getGUIItem(Material material, String name, List<String> lore, short color, boolean enchantment) {
        ItemStack item = new ItemStack(material, 1,color);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName(name);
        meta.setLore(lore);
        if (enchantment) {
            meta.addEnchant(Enchantment.ARROW_DAMAGE, 0, false);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack getGUIItem(Material material, String name, List<String> lore, boolean enchantment) {
        ItemStack item = new ItemStack(material, 1);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName(name);
        meta.setLore(lore);
        if (enchantment) {
            meta.addEnchant(Enchantment.ARROW_DAMAGE, 0, false);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        item.setItemMeta(meta);
        return item;
    }

    public void clearSlot(int i) {
        inventory.clear(i);
    }
}
