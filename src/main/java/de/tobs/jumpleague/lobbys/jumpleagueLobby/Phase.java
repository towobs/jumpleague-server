package de.tobs.jumpleague.lobbys.jumpleagueLobby;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.LobbyManager;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.ChatComponentText;
import net.minecraft.server.v1_8_R3.Container;
import net.minecraft.server.v1_8_R3.ContainerEnchantTable;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.PacketPlayOutOpenWindow;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.event.CraftEventFactory;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EnchantingInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.Dye;

public abstract class Phase implements Listener {
    protected final JumpLeagueLobby lobby;
    protected final int lobbyId;

    protected Phase(JumpLeagueLobby lobby) {
        this.lobby = lobby;
        this.lobbyId = lobby.getLobbyId();
    }

    public abstract void onEnable();

    public abstract void onDisable();

    public abstract void joinLobby(Player player);

    public abstract void leaveLobby(Player player);

    public abstract Phase getNextPhase();

    public int getLobbyId() {
        return lobbyId;
    }

    @EventHandler
    public void enchBookCrafterEnchanterInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        switch (event.getAction()) {
            case RIGHT_CLICK_BLOCK:
            case RIGHT_CLICK_AIR:
                ItemStack item = event.getItem();
                if (item != null) {
                    switch (item.getType()) {
                        case WORKBENCH:
                            player.openWorkbench(player.getLocation(), true);
                            event.setCancelled(true);
                            break;
                        case ENCHANTMENT_TABLE:
                            openEnchanter(player);
                            event.setCancelled(true);
                            break;
                        case ENCHANTED_BOOK:
                            player.giveExpLevels(1);
                            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1000, 1);
                            player.setItemInHand(null);
                            event.setCancelled(true);
                            break;
                        default:
                            break;
                    }
                }
                break;
            default:
                break;
        }
    }

    private void openEnchanter(Player player) {
        EntityPlayer enpl = ((CraftPlayer) player).getHandle();
        Container cont = CraftEventFactory.callInventoryOpenEvent(enpl,
                new ContainerEnchantTable(enpl.inventory, enpl.world, new BlockPosition(0, 0, 0)));
        int nextContainerID = enpl.nextContainerCounter();
        cont.windowId = nextContainerID;
        cont.addSlotListener(enpl);
        cont.checkReachable = false;
        enpl.activeContainer = cont;
        enpl.playerConnection.sendPacket(new PacketPlayOutOpenWindow(nextContainerID, "minecraft:enchanting_table",
                new ChatComponentText("Enchant")));
    }

    @EventHandler
    public void lapisImEnchanter(InventoryOpenEvent e) {
        if (e.getInventory() instanceof EnchantingInventory) {
            ItemStack lapis = new Dye(DyeColor.BLUE).toItemStack();
            lapis.setAmount(3);
            Bukkit.getScheduler().scheduleSyncDelayedTask(JumpLeagueServer.getInstance(),
                    () -> e.getInventory().setItem(1, lapis), 1);
        }
    }

    @EventHandler
    public void lapisEntfernenBeimSchliessen(InventoryCloseEvent e) {
        if (e.getInventory() instanceof EnchantingInventory) {
            e.getInventory().setItem(1, null);
        }
    }

    @EventHandler
    public void lapisNichtRausnehmbar(InventoryClickEvent e) {
        if (e.getClickedInventory() instanceof EnchantingInventory && e.getSlot() == 1)
            e.setCancelled(true);
    }

    @EventHandler
    public void sharpnessEnch(EnchantItemEvent e) {
        ItemStack lapis = new Dye(DyeColor.BLUE).toItemStack();
        lapis.setAmount(3);
        Bukkit.getScheduler().scheduleSyncDelayedTask(JumpLeagueServer.getInstance(),
                () -> e.getInventory().setItem(1, lapis), 1);

        if (e.getItem().getType() == Material.DIAMOND_SWORD || e.getItem().getType() == Material.IRON_SWORD
                || e.getItem().getType() == Material.GOLD_SWORD || e.getItem().getType() == Material.STONE_SWORD
                || e.getItem().getType() == Material.WOOD_SWORD) {
            e.getEnchantsToAdd().put(Enchantment.DAMAGE_ALL, 1);
        }
    }
}
