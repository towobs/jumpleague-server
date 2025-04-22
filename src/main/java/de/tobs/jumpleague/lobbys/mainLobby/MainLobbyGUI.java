package de.tobs.jumpleague.lobbys.mainLobby;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.gui.GUI;
import de.tobs.jumpleague.lobbys.AnfragenManager;
import de.tobs.jumpleague.lobbys.LobbyManager;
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
    private static GUI mainGui;

    public MainLobbyGUI(int lobbyId){
        this.lobbyId = lobbyId;
    }

    @EventHandler
    public void InteractItems(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
        switch (event.getAction()) {
            case RIGHT_CLICK_BLOCK:
            case RIGHT_CLICK_AIR: {
                ItemStack item = event.getItem();
                if (item == null) return;
                switch (item.getItemMeta().getDisplayName()) {
                    case "§7Navigator":
                        player.openInventory(createGUIInventory(player,lobbyId).getInventory());
                        break;
                }
            }
        }
    }

    public static GUI createGUIInventory(Player player, int lobbyId) {
        if(mainGui == null) {
            mainGui=getGui(player, lobbyId);
            Bukkit.getPluginManager().registerEvents(mainGui,JumpLeagueServer.getInstance());
            return mainGui;
        } else {
            mainGui = getGui(player, lobbyId);
            return mainGui;
        }
    }

    private static GUI getGui(Player player, int lobbyId) {
        GUI gui= new GUI(54,"Server auswählen");
        ItemStack blackGlassPane = GUI.getGlassPane(15, "§r");
        for (int i = 0; i < 9; i++) {
            gui.setGUISlot(i, blackGlassPane);
        }

        for (int i = 44; i < 54; i++) {
            gui.setGUISlot(i, blackGlassPane);
        }
        for (int i = 18; i < 28; i++) {
            gui.setGUISlot(i, blackGlassPane);
        }

        gui.setGUISlot(9, blackGlassPane);
        gui.setGUISlot(10, blackGlassPane);
        gui.setGUISlot(13, blackGlassPane);
        gui.setGUISlot(12, blackGlassPane);
        gui.setGUISlot(14, blackGlassPane);
        gui.setGUISlot(16, blackGlassPane);
        gui.setGUISlot(17, blackGlassPane);
        gui.setGUISlot(35, blackGlassPane);
        gui.setGUISlot(36, blackGlassPane);

        ItemStack item=GUI.getGUIItem(Material.DIAMOND_BOOTS,"§r"+ChatColor.AQUA  +"Deine JL-Runde",getJlLobbyLore(player.getUniqueId().toString(),false),false);
        gui.setGUISlot(28,item);

        List<String> lobbyLore = new ArrayList<>();
        lobbyLore.add(ChatColor.RED +"Aktuell gibt es noch keine Lobby");
        if(lobbyId ==0) {
            lobbyLore.add("Du befindest dich hier");
            gui.setGUISlot(11, GUI.getGUIItem(Material.INK_SACK, "§r" + ChatColor.GREEN +"Lobby", lobbyLore, (short) 10, true));
            gui.setGUISlot(15,GUI.getGUIItem(Material.GOLD_BOOTS,"§r"+ ChatColor.YELLOW +"Modul Training",new ArrayList<>(),false));
        } else if(lobbyId ==1){
            gui.setGUISlot(11, GUI.getGUIItem(Material.INK_SACK, "§r" + ChatColor.GREEN +"Lobby", lobbyLore, (short) 10, false));
            List<String> modulLore= new ArrayList<>();
            modulLore.add("Du befindest dich hier");
            gui.setGUISlot(15,GUI.getGUIItem(Material.GOLD_BOOTS,"§r"+ ChatColor.YELLOW +"Modul Training",modulLore,true));
        } else {
            gui.setGUISlot(11, GUI.getGUIItem(Material.INK_SACK, "§r" + ChatColor.GREEN +"Lobby", lobbyLore, (short) 10, false));
            gui.setGUISlot(15,GUI.getGUIItem(Material.GOLD_BOOTS,"§r"+ ChatColor.YELLOW +"Modul Training",new ArrayList<>(),false));
            if(LobbyManager.getInstance().getJLLobby(player.getUniqueId().toString()).getLobbyId()== lobbyId) {
                gui.setGUISlot(28, GUI.getGUIItem(Material.DIAMOND_BOOTS, "§r" + ChatColor.AQUA + "Deine JL-Runde", getJlLobbyLore(player.getUniqueId().toString(),true), true));
            }
        }

        int slot;
        List<JumpLeagueLobby> jlLobbys = LobbyManager.getInstance().getAllJLLobbys();
        if(lobbyId >=10 && LobbyManager.getInstance().getJLLobby(player.getUniqueId().toString()).getLobbyId()!= lobbyId) {
            slot=30;
            JumpLeagueLobby jlLobby =(JumpLeagueLobby)LobbyManager.getInstance().getLobby(lobbyId);
            gui.setGUISlot(29, GUI.getGUIItem(Material.IRON_BOOTS,
                    ChatColor.GRAY + "JL " + (jlLobby.getLobbyId() - 9),
                    getJlLobbyLore(jlLobby.getHostId(), true), true));
            jlLobbys.remove(jlLobby);
        } else {
            slot=29;
        }
        for (JumpLeagueLobby jlLobby : jlLobbys) {
            if(!jlLobby.getAllPlayers().isEmpty() && jlLobby.isJoiningAllowed() && !Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                gui.setGUISlot(slot, GUI.getGUIItem(Material.IRON_BOOTS,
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
                if(!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId) || !Objects.equals(player.getOpenInventory().getTitle(), "Server auswählen")) {
                    cancel();
                    return;
                }
                for (int i = 29; i < 44; i++) {
                    gui.clearSlot(i);
                    if(i==34) {
                        i+=2;
                    }
                }
                int slot;
                List<JumpLeagueLobby> jlLobbys = LobbyManager.getInstance().getAllJLLobbys();
                if(lobbyId >=10 && LobbyManager.getInstance().getJLLobby(player.getUniqueId().toString()).getLobbyId()!= lobbyId) {
                    slot=30;
                    JumpLeagueLobby jlLobby =(JumpLeagueLobby)LobbyManager.getInstance().getLobby(lobbyId);
                    gui.setGUISlot(29, GUI.getGUIItem(Material.IRON_BOOTS,
                            ChatColor.GRAY + "JL " + (jlLobby.getLobbyId() - 9),
                            getJlLobbyLore(jlLobby.getHostId(), true), true));
                    jlLobbys.remove(jlLobby);
                } else {
                    slot=29;
                }
                for (JumpLeagueLobby jlLobby : jlLobbys) {
                    if(!jlLobby.getAllPlayers().isEmpty() && jlLobby.isJoiningAllowed() && !Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                        gui.setGUISlot(slot, GUI.getGUIItem(Material.IRON_BOOTS,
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

        addGUIActions(gui);
        return gui;
    }

    private static void addGUIActions(GUI gui) {
        gui.addGUIAction(28, p -> {
            JumpLeagueLobby jlLobby = LobbyManager.getInstance().getJLLobby(p.getUniqueId().toString());
            if (jlLobby != null) {
                LobbyManager.getInstance().changeLobby(p, jlLobby.getLobbyId());
            } else {
                p.sendMessage(ChatColor.RED + "Du hast aktuell noch keinen Server.");
            }
        });
        gui.addGUIAction(11, p -> {
            //LobbyManager.getInstance().changeLobby(player, 0);
            p.sendMessage(ChatColor.RED + "Aktuell gibt es noch keine Lobby");
        });
        gui.addGUIAction(15, p -> {
            LobbyManager.getInstance().changeLobby(p, 1);
        });
    }

    private static List<String> getJlLobbyLore(String playerId, boolean isInLobby){
        List<String> lore= new ArrayList<>();
        if (isInLobby) lore.add("Du befindest dich hier");
        lore.add("§r");
        JumpLeagueLobby jlLobby = LobbyManager.getInstance().getJLLobby(playerId);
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
                JumpLeagueLobby jlLobby = LobbyManager.getInstance().getJLLobby(player.getUniqueId().toString());
                if (jlLobby != null) {
                    LobbyManager.getInstance().changeLobby(player, jlLobby.getLobbyId());
                } else {
                    player.sendMessage(ChatColor.RED + "Du hast aktuell noch keinen Server.");
                }
                break;
            }
            case 11:
                //LobbyManager.getInstance().changeLobby(player, 0);
                player.sendMessage(ChatColor.RED + "Aktuell gibt es noch keine Lobby");
                player.closeInventory();
                break;
            case 15:
                LobbyManager.getInstance().changeLobby(player, 1);
                break;
            default:
                if(event.getCurrentItem()==null) return;
                if(event.getCurrentItem().getType()!=Material.IRON_BOOTS) return;
                player.closeInventory();
                int newlobbyId = Integer.parseInt(event.getCurrentItem().getItemMeta().getDisplayName().substring(5))+9;
                if(LobbyManager.getInstance().isPlayerInLobby(player,newlobbyId)) {
                    player.sendMessage(ChatColor.RED + "Du bist bereits in dieser Lobby");
                    return;
                }
                JumpLeagueLobby jlLobby =(JumpLeagueLobby) LobbyManager.getInstance().getLobby(newlobbyId);
                Player host =Bukkit.getPlayer(UUID.fromString(jlLobby.getHostId()));
                Player mod=null;
                if(jlLobby.getModId()!=null){
                    mod =Bukkit.getPlayer(UUID.fromString(jlLobby.getModId()));
                }
                if(AnfragenManager.getInstance().hasAnfrageCooldown(player)) {
                    player.sendMessage(ChatColor.RED +"Warte bis du eine neue Anfrage stellen kannst (10s Cooldown)");
                    return;
                }
                AnfragenManager.getInstance().anfrageCooldown(player);
                TextComponent[] anfrageMessage = AnfragenManager.getInstance().getAnfrageMessage(player, newlobbyId);
                if(host!=null){
                    host.spigot().sendMessage(anfrageMessage);
                }
                if(mod!=null){
                    mod.spigot().sendMessage(anfrageMessage);
                }
                player.sendMessage(ChatColor.GREEN +"Du hast eine Beitrittsanfrage geschickt");
                break;
        }
    }
}
