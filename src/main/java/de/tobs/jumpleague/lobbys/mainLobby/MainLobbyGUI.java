package de.tobs.jumpleague.lobbys.mainLobby;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.*;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class MainLobbyGUI implements Listener {
    private final int lobbyId;

    public MainLobbyGUI(int lobbyId){
        this.lobbyId = lobbyId;
    }

    @EventHandler
    public void InteractItems(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
        switch (event.getAction()) {
            case RIGHT_CLICK_BLOCK:
            case RIGHT_CLICK_AIR: {
                ItemStack item = event.getItem();
                if (item == null) return;
                switch (item.getItemMeta().getDisplayName()) {
                    case "§7Navigator":
                        player.openInventory(createGUIInventory(player,lobbyId));
                        break;
                }
            }
        }
    }

    @EventHandler
    public void disableInventoryClickingANDInventoryMenu(InventoryClickEvent event) {
        if (event.getWhoClicked().getType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getWhoClicked();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
        if (event.getClickedInventory() == null)
            return;
        switch (event.getView().getTitle()) {
            case "Server auswählen":
               guiInventoryAction(event);
                break;
        }
    }


    public static Inventory createGUIInventory(Player player,int lobbyId) {
        Inventory inv = Bukkit.createInventory(null, 54, "Server auswählen");
        for (int i = 0; i < 9; i++) {
            inv.setItem(i,getGlassPane(15,"§r"));
        }

        for (int i = 44; i < 54; i++) {
            inv.setItem(i,getGlassPane(15,"§r"));
        }
        for (int i = 18; i < 28; i++) {
            inv.setItem(i,getGlassPane(15,"§r"));
        }

        inv.setItem(9,getGlassPane(15,"§r"));
        inv.setItem(10,getGlassPane(15,"§r"));
        inv.setItem(13,getGlassPane(15,"§r"));
        inv.setItem(12,getGlassPane(15,"§r"));
        inv.setItem(14,getGlassPane(15,"§r"));
        inv.setItem(16,getGlassPane(15,"§r"));
        inv.setItem(17,getGlassPane(15,"§r"));
        inv.setItem(35,getGlassPane(15,"§r"));
        inv.setItem(36,getGlassPane(15,"§r"));

        ItemStack item=getGUIItem(Material.DIAMOND_BOOTS,"§r"+ChatColor.AQUA  +"Deine JL-Runde",getJlLobbyLore(player.getUniqueId().toString(),false),false);
        inv.setItem(28,item);

        List<String> lobbyLore = new ArrayList<>();
        lobbyLore.add(ChatColor.RED +"Aktuell gibt es noch keine Lobby");
        if(lobbyId==0) {
            lobbyLore.add("Du befindest dich hier");
            inv.setItem(11, getGUIItem(Material.INK_SACK, "§r" + ChatColor.GREEN +"Lobby", lobbyLore, (short) 10, true));
            inv.setItem(15,getGUIItem(Material.GOLD_BOOTS,"§r"+ ChatColor.YELLOW +"Modul Training",new ArrayList<>(),false));
        } else if(lobbyId==1){
            inv.setItem(11, getGUIItem(Material.INK_SACK, "§r" + ChatColor.GREEN +"Lobby", lobbyLore, (short) 10, false));
            List<String> modulLore= new ArrayList<>();
            modulLore.add("Du befindest dich hier");
            inv.setItem(15,getGUIItem(Material.GOLD_BOOTS,"§r"+ ChatColor.YELLOW +"Modul Training",modulLore,true));
        } else {
            inv.setItem(11, getGUIItem(Material.INK_SACK, "§r" + ChatColor.GREEN +"Lobby", lobbyLore, (short) 10, false));
            inv.setItem(15,getGUIItem(Material.GOLD_BOOTS,"§r"+ ChatColor.YELLOW +"Modul Training",new ArrayList<>(),false));
            if(JumpLeagueServer.getInstance().getLobbyManager().getJLLobby(player.getUniqueId().toString()).getLobbyId()==lobbyId) {
                inv.setItem(28, getGUIItem(Material.DIAMOND_BOOTS, "§r" + ChatColor.AQUA + "Deine JL-Runde", getJlLobbyLore(player.getUniqueId().toString(),true), true));
            }
        }

        int slot;
        List<JumpLeagueLobby> jlLobbys = JumpLeagueServer.getInstance().getLobbyManager().getAllJLLobbys();
        if(lobbyId>=10 && JumpLeagueServer.getInstance().getLobbyManager().getJLLobby(player.getUniqueId().toString()).getLobbyId()!=lobbyId) {
            slot=30;
            JumpLeagueLobby jlLobby =(JumpLeagueLobby)JumpLeagueServer.getInstance().getLobbyManager().getLobby(lobbyId);
            inv.setItem(29, getGUIItem(Material.IRON_BOOTS,
                    ChatColor.GRAY + "JL " + (jlLobby.getLobbyId() - 9),
                    getJlLobbyLore(jlLobby.getHostId(), true), true));
            jlLobbys.remove(jlLobby);
        } else {
            slot=29;
        }
        for (JumpLeagueLobby jlLobby : jlLobbys) {
            if(!jlLobby.getAllPlayers().isEmpty() && jlLobby.isJoiningAllowed() && !Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                inv.setItem(slot, getGUIItem(Material.IRON_BOOTS,
                        ChatColor.GRAY + "JL " + (jlLobby.getLobbyId() - 9),
                        getJlLobbyLore(jlLobby.getHostId(), false), false));
                slot++;
            }
            if(slot==34) {
                slot++;
                slot++;
            }
            if(slot==43) break;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                if(!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId) || !Objects.equals(player.getOpenInventory().getTitle(), "Server auswählen")) {
                    cancel();
                    return;
                }
                for (int i = 29; i < 44; i++) {
                    inv.clear(i);
                    if(i==34) {
                        i+=2;
                    }
                }
                int slot;
                List<JumpLeagueLobby> jlLobbys = JumpLeagueServer.getInstance().getLobbyManager().getAllJLLobbys();
                if(lobbyId>=10 && JumpLeagueServer.getInstance().getLobbyManager().getJLLobby(player.getUniqueId().toString()).getLobbyId()!=lobbyId) {
                    slot=30;
                    JumpLeagueLobby jlLobby =(JumpLeagueLobby)JumpLeagueServer.getInstance().getLobbyManager().getLobby(lobbyId);
                    inv.setItem(29, getGUIItem(Material.IRON_BOOTS,
                            ChatColor.GRAY + "JL " + (jlLobby.getLobbyId() - 9),
                            getJlLobbyLore(jlLobby.getHostId(), true), true));
                    jlLobbys.remove(jlLobby);
                } else {
                    slot=29;
                }
                for (JumpLeagueLobby jlLobby : jlLobbys) {
                    if(!jlLobby.getAllPlayers().isEmpty() && jlLobby.isJoiningAllowed() && !Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                        inv.setItem(slot, getGUIItem(Material.IRON_BOOTS,
                                ChatColor.GRAY + "JL " + (jlLobby.getLobbyId() - 9),
                                getJlLobbyLore(jlLobby.getHostId(), false), false));
                        slot++;
                    }
                    if(slot==34) {
                        slot++;
                        slot++;
                    }
                    if(slot==43) break;
                }
            }
        }.runTaskTimer(JumpLeagueServer.getInstance(), 10L, 10L);
        return inv;
    }

    private static List<String> getJlLobbyLore(String playerId, boolean isInLobby){
        List<String> lore= new ArrayList<>();
        if (isInLobby) lore.add("Du befindest dich hier");
        lore.add("§r");
        JumpLeagueLobby jlLobby = JumpLeagueServer.getInstance().getLobbyManager().getJLLobby(playerId);
        if (jlLobby.isInPhase(PreGamePhase.class)) {
            lore.add("§r" + ChatColor.GREEN +"Phase: §rLobby");
        } else if (jlLobby.isInPhase(JnrPhase.class)) {
            lore.add("§r" + ChatColor.GREEN +"Phase: §rJnR");
        } else if (jlLobby.isInPhase(PvPPhase.class)) {
            lore.add("§r" + ChatColor.GREEN +"Phase: §rPvP");
        }
        lore.add("§r");
        lore.add("§r" + ChatColor.YELLOW +"Spieler:");
        for (Player player : jlLobby.getAllPlayers()) {
            lore.add("§r" + ChatColor.GREEN + player.getName());
        }
        return lore;
    }

    public static void guiInventoryAction(InventoryClickEvent event) {
        if (event.getWhoClicked().getType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getWhoClicked();
        switch (event.getSlot()) {
            case 28: {
                JumpLeagueLobby jlLobby = JumpLeagueServer.getInstance().getLobbyManager().getJLLobby(player.getUniqueId().toString());
                if (jlLobby != null) {
                    JumpLeagueServer.getInstance().getLobbyManager().changeLobby(player, jlLobby.getLobbyId());
                } else {
                    player.sendMessage(ChatColor.RED + "Du hast aktuell noch keinen Server.");
                }
                break;
            }
            case 11:
                //JumpLeagueServer.getInstance().getLobbyManager().changeLobby(player, 0);
                player.sendMessage(ChatColor.RED + "Aktuell gibt es noch keine Lobby");
                player.closeInventory();
                break;
            case 15:
                JumpLeagueServer.getInstance().getLobbyManager().changeLobby(player, 1);
                break;
            default:
                if(event.getCurrentItem()==null) return;
                if(event.getCurrentItem().getType()!=Material.IRON_BOOTS) return;
                player.closeInventory();
                int newlobbyId = Integer.parseInt(event.getCurrentItem().getItemMeta().getDisplayName().substring(5))+9;
                if(JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player,newlobbyId)) {
                    player.sendMessage(ChatColor.RED + "Du bist bereits in dieser Lobby");
                    return;
                }
                JumpLeagueLobby jlLobby =(JumpLeagueLobby) JumpLeagueServer.getInstance().getLobbyManager().getLobby(newlobbyId);
                Player host =Bukkit.getPlayer(UUID.fromString(jlLobby.getHostId()));
                Player mod=null;
                if(jlLobby.getModId()!=null){
                    mod =Bukkit.getPlayer(UUID.fromString(jlLobby.getModId()));
                }
                if(JumpLeagueServer.getInstance().getLobbyManager().hasAnfrageCooldown(player)) {
                    player.sendMessage(ChatColor.RED +"Warte bis du eine neue Anfrage stellen kannst (10s Cooldown)");
                    return;
                }
                JumpLeagueServer.getInstance().getLobbyManager().anfrageCooldown(player);
                TextComponent[] textComponents=new TextComponent[2];
                textComponents[0]=new TextComponent(ChatColor.GREEN+"Beitrittsanfrage von " + player.getName());
                textComponents[1]=new TextComponent(ChatColor.YELLOW +" [akzeptieren]");
                BaseComponent[] hoverText= new BaseComponent[1];
                hoverText[0]=new TextComponent(ChatColor.AQUA + "Klicke zum Akzeptieren");
                textComponents[1].setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,hoverText));
                textComponents[1].setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,"/huoi852985ujihu1 " + player.getName() + " "+ newlobbyId+ " " + JumpLeagueServer.getInstance().getLobbyManager().createAnfrage()));
                if(host!=null){
                    host.spigot().sendMessage(textComponents);
                }
                if(mod!=null){
                    mod.spigot().sendMessage(textComponents);
                }
                break;
        }
    }

    private static ItemStack getGlassPane(int color, String name) {
        ItemStack item = new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) color);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack getGUIItem(Material material, String name, List<String> lore, short color, boolean enchantment) {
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

    private static ItemStack getGUIItem(Material material, String name, List<String> lore, boolean enchantment) {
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
