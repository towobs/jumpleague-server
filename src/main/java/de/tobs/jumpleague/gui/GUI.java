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

public abstract class GUI implements Listener {
    protected final Inventory inventory;

    public GUI(int size,String name) {
        inventory = Bukkit.createInventory(null, size, name);
    }

    @EventHandler
    public void guiInventoryAction(InventoryClickEvent event) {
        if (event.getWhoClicked().getType() != EntityType.PLAYER) return;
        Player player = (Player) event.getWhoClicked();
        if (event.getClickedInventory() == null) return;
        if(!event.getClickedInventory().getTitle().equals(inventory.getTitle())) return;
        event.setCancelled(true);
        guiAction(player, event.getSlot(), event.getCurrentItem());
    }

    protected abstract void guiAction(Player player, int slot, ItemStack currentItem);

    public abstract Inventory getInventory(Player player);

    protected ItemStack getGlassPane(int color, String name) {
        ItemStack item = new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) color);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    protected ItemStack getGUIItem(Material material, String name, List<String> lore, short color, boolean enchantment) {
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

    protected ItemStack getGUIItem(Material material, String name, List<String> lore, boolean enchantment) {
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
}
