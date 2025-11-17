package de.tobs.jumpleague;

import de.tobs.jumpleague.data.DataManager;
import de.tobs.jumpleague.lobbys.LobbyManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.inventory.ItemStack;

public class GlobalListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        DataManager.getInstance().addPlayerIfNew(player);
        LobbyManager.getInstance().joinServer(player);
        /*
        for (ChatColor value : ChatColor.values()) {
            player.sendMessage(value +"Test");
        }
           */
        event.setJoinMessage("");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        LobbyManager.getInstance().quitServer(event.getPlayer());
        event.setQuitMessage("");
    }

    @EventHandler
    public void noPhysics(BlockPhysicsEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void noPhysics(EntityBlockFormEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void noPhysics(BlockGrowEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void noPhysics(BlockFormEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void noPhysics(BlockFadeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void noPhysics(EntityChangeBlockEvent event) {
        event.setCancelled(true);
        event.getBlock().getState().update(false, false);
    }

    @EventHandler
    public void noRain(WeatherChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void noFnsRepair(CraftItemEvent event) {
        if (event.getRecipe().getResult().getType() == Material.FLINT_AND_STEEL
                && !event.getInventory().contains(Material.IRON_INGOT)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void noExplode(EntityExplodeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void hotSwap(PlayerInteractAtEntityEvent event) {
        event.setCancelled(true);
        if (event.getPlayer().getItemInHand() == null) return;
        switch (event.getPlayer().getItemInHand().getType()) {
            case LEATHER_HELMET:
            case GOLD_HELMET:
            case CHAINMAIL_HELMET:
            case IRON_HELMET:
            case DIAMOND_HELMET:
                event.setCancelled(true);
                ItemStack wornHelmet = event.getPlayer().getInventory().getHelmet();
                ItemStack newHelmet = event.getPlayer().getItemInHand();
                event.getPlayer().getInventory().setHelmet(newHelmet);
                event.getPlayer().setItemInHand(wornHelmet);
                break;
            case LEATHER_CHESTPLATE:
            case GOLD_CHESTPLATE:
            case CHAINMAIL_CHESTPLATE:
            case IRON_CHESTPLATE:
            case DIAMOND_CHESTPLATE:
                event.setCancelled(true);
                ItemStack wornChestplate = event.getPlayer().getInventory().getChestplate();
                ItemStack newChestplate = event.getPlayer().getItemInHand();
                event.getPlayer().getInventory().setChestplate(newChestplate);
                event.getPlayer().setItemInHand(wornChestplate);
                break;
            case LEATHER_LEGGINGS:
            case GOLD_LEGGINGS:
            case CHAINMAIL_LEGGINGS:
            case IRON_LEGGINGS:
            case DIAMOND_LEGGINGS:
                event.setCancelled(true);
                ItemStack wornLeggings = event.getPlayer().getInventory().getLeggings();
                ItemStack newLeggings = event.getPlayer().getItemInHand();
                event.getPlayer().getInventory().setLeggings(newLeggings);
                event.getPlayer().setItemInHand(wornLeggings);
                break;
            case LEATHER_BOOTS:
            case GOLD_BOOTS:
            case CHAINMAIL_BOOTS:
            case IRON_BOOTS:
            case DIAMOND_BOOTS:
                event.setCancelled(true);
                ItemStack wornBoots = event.getPlayer().getInventory().getBoots();
                ItemStack newBoots = event.getPlayer().getItemInHand();
                event.getPlayer().getInventory().setBoots(newBoots);
                event.getPlayer().setItemInHand(wornBoots);
                break;

        }
    }

    @EventHandler
    public void hotSwap(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (event.getClickedBlock() != null) {
                switch (event.getClickedBlock().getType()) {
                    case TRAP_DOOR:
                    case WOOD_DOOR:
                    case BIRCH_DOOR:
                    case ACACIA_DOOR:
                    case JUNGLE_DOOR:
                    case SPRUCE_DOOR:
                    case WOODEN_DOOR:
                    case BIRCH_DOOR_ITEM:
                    case DARK_OAK_DOOR:
                    case ACACIA_DOOR_ITEM:
                    case JUNGLE_DOOR_ITEM:
                    case SPRUCE_DOOR_ITEM:
                    case DARK_OAK_DOOR_ITEM:
                    case FENCE_GATE:
                    case ACACIA_FENCE_GATE:
                    case BIRCH_FENCE_GATE:
                    case DARK_OAK_FENCE_GATE:
                    case JUNGLE_FENCE_GATE:
                    case SPRUCE_FENCE_GATE:
                    case ENDER_CHEST:
                        return;
                }
            }
            if (event.getItem() == null) return;
            switch (event.getItem().getType()) {
                case LEATHER_HELMET:
                case GOLD_HELMET:
                case CHAINMAIL_HELMET:
                case IRON_HELMET:
                case DIAMOND_HELMET:
                    event.setCancelled(true);
                    ItemStack wornHelmet = event.getPlayer().getInventory().getHelmet();
                    ItemStack newHelmet = event.getItem();
                    event.getPlayer().getInventory().setHelmet(newHelmet);
                    event.getPlayer().setItemInHand(wornHelmet);
                    break;
                case LEATHER_CHESTPLATE:
                case GOLD_CHESTPLATE:
                case CHAINMAIL_CHESTPLATE:
                case IRON_CHESTPLATE:
                case DIAMOND_CHESTPLATE:
                    event.setCancelled(true);
                    ItemStack wornChestplate = event.getPlayer().getInventory().getChestplate();
                    ItemStack newChestplate = event.getItem();
                    event.getPlayer().getInventory().setChestplate(newChestplate);
                    event.getPlayer().setItemInHand(wornChestplate);
                    break;
                case LEATHER_LEGGINGS:
                case GOLD_LEGGINGS:
                case CHAINMAIL_LEGGINGS:
                case IRON_LEGGINGS:
                case DIAMOND_LEGGINGS:
                    event.setCancelled(true);
                    ItemStack wornLeggings = event.getPlayer().getInventory().getLeggings();
                    ItemStack newLeggings = event.getItem();
                    event.getPlayer().getInventory().setLeggings(newLeggings);
                    event.getPlayer().setItemInHand(wornLeggings);
                    break;
                case LEATHER_BOOTS:
                case GOLD_BOOTS:
                case CHAINMAIL_BOOTS:
                case IRON_BOOTS:
                case DIAMOND_BOOTS:
                    event.setCancelled(true);
                    ItemStack wornBoots = event.getPlayer().getInventory().getBoots();
                    ItemStack newBoots = event.getItem();
                    event.getPlayer().getInventory().setBoots(newBoots);
                    event.getPlayer().setItemInHand(wornBoots);
                    break;

            }
        }
    }
}
