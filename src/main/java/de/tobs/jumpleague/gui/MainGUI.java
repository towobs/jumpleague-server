package de.tobs.jumpleague.gui;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.DataManager;
import de.tobs.jumpleague.lobbys.AnfragenManager;
import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JnrPhase;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.PreGamePhase;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.PvPPhase;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class MainGUI extends GUI{
    private static MainGUI instance;

    private MainGUI() {
        super(54, "Server auswählen");
        Bukkit.getPluginManager().registerEvents(this, JumpLeagueServer.getInstance());
    }

    public static MainGUI getInstance() {
        if(instance == null) {
            instance = new MainGUI();
        }
        return instance;
    }

    @Override
    protected void guiAction(Player player, int slot, ItemStack currentItem) {
        switch (slot) {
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
                if(currentItem==null) return;
                if(currentItem.getType()!= Material.IRON_BOOTS) return;
                player.closeInventory();
                int newlobbyId = Integer.parseInt(currentItem.getItemMeta().getDisplayName().substring(5))+9;
                if(LobbyManager.getInstance().isPlayerInLobby(player,newlobbyId)) {
                    player.sendMessage(ChatColor.RED + "Du bist bereits in dieser Lobby");
                    return;
                }
                JumpLeagueLobby jlLobby =(JumpLeagueLobby) LobbyManager.getInstance().getLobby(newlobbyId);
                Player host = Bukkit.getPlayer(UUID.fromString(jlLobby.getHostId()));
                Player mod=null;
                if(jlLobby.getModId()!=null){
                    mod =Bukkit.getPlayer(UUID.fromString(jlLobby.getModId()));
                }
                if(AnfragenManager.getInstance().hasAnfrageCooldown(player)) {
                    player.sendMessage(ChatColor.RED +"Warte bis du eine neue Anfrage stellen kannst (10s Cooldown)");
                    return;
                }
                AnfragenManager.getInstance().anfrageCooldown(player);
                TextComponent[] textComponents=new TextComponent[2];
                textComponents[0]=new TextComponent(ChatColor.GREEN+"Beitrittsanfrage von " + player.getName());
                textComponents[1]=new TextComponent(ChatColor.YELLOW +" [akzeptieren]");
                BaseComponent[] hoverText= new BaseComponent[1];
                hoverText[0]=new TextComponent(ChatColor.AQUA + "Klicke zum Akzeptieren");
                textComponents[1].setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,hoverText));
                textComponents[1].setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,"/huoi852985ujihu1 " + player.getName() + " "+ newlobbyId+ " " + AnfragenManager.getInstance().createAnfrage()));
                if(host!=null){
                    host.spigot().sendMessage(textComponents);
                }
                if(mod!=null){
                    mod.spigot().sendMessage(textComponents);
                }
                break;
        }
    }

    @Override
    public Inventory getInventory(Player player) {
        int lobbyId= DataManager.getInstance().getLobbyId(player.getUniqueId().toString());
        background();

        ItemStack item=getGUIItem(Material.DIAMOND_BOOTS,"§r"+ChatColor.AQUA  +"Deine JL-Runde",getJlLobbyLore(player.getUniqueId().toString(),false),false);
        inventory.setItem(28,item);

        List<String> lobbyLore = new ArrayList<>();
        lobbyLore.add(ChatColor.RED +"Aktuell gibt es noch keine Lobby");
        if(lobbyId ==0) {
            lobbyLore.add("Du befindest dich hier");
            inventory.setItem(11, getGUIItem(Material.INK_SACK, "§r" + ChatColor.GREEN +"Lobby", lobbyLore, (short) 10, true));
            inventory.setItem(15,getGUIItem(Material.GOLD_BOOTS,"§r"+ ChatColor.YELLOW +"Modul Training",new ArrayList<>(),false));
        } else if(lobbyId ==1){
            inventory.setItem(11, getGUIItem(Material.INK_SACK, "§r" + ChatColor.GREEN +"Lobby", lobbyLore, (short) 10, false));
            List<String> modulLore= new ArrayList<>();
            modulLore.add("Du befindest dich hier");
            inventory.setItem(15,getGUIItem(Material.GOLD_BOOTS,"§r"+ ChatColor.YELLOW +"Modul Training",modulLore,true));
        } else {
            inventory.setItem(11, getGUIItem(Material.INK_SACK, "§r" + ChatColor.GREEN +"Lobby", lobbyLore, (short) 10, false));
            inventory.setItem(15,getGUIItem(Material.GOLD_BOOTS,"§r"+ ChatColor.YELLOW +"Modul Training",new ArrayList<>(),false));
            if(LobbyManager.getInstance().getJLLobby(player.getUniqueId().toString()).getLobbyId()== lobbyId) {
                inventory.setItem(28, getGUIItem(Material.DIAMOND_BOOTS, "§r" + ChatColor.AQUA + "Deine JL-Runde", getJlLobbyLore(player.getUniqueId().toString(),true), true));
            }
        }

        int slot;
        List<JumpLeagueLobby> jlLobbys = LobbyManager.getInstance().getAllJLLobbys();
        if(lobbyId >=10 && LobbyManager.getInstance().getJLLobby(player.getUniqueId().toString()).getLobbyId()!= lobbyId) {
            slot=30;
            JumpLeagueLobby jlLobby =(JumpLeagueLobby)LobbyManager.getInstance().getLobby(lobbyId);
            inventory.setItem(29, getGUIItem(Material.IRON_BOOTS,
                    ChatColor.GRAY + "JL " + (jlLobby.getLobbyId() - 9),
                    getJlLobbyLore(jlLobby.getHostId(), true), true));
            jlLobbys.remove(jlLobby);
        } else {
            slot=29;
        }
        for (JumpLeagueLobby jlLobby : jlLobbys) {
            if(!jlLobby.getAllPlayers().isEmpty() && jlLobby.isJoiningAllowed() && !Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                inventory.setItem(slot, getGUIItem(Material.IRON_BOOTS,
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
        //createUpdateRunner(player);
        return inventory;
    }

    private void background() {
        ItemStack blackGlassPane = getGlassPane(15, "§r");
        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, blackGlassPane);
        }

        for (int i = 44; i < 54; i++) {
            inventory.setItem(i, blackGlassPane);
        }
        for (int i = 18; i < 28; i++) {
            inventory.setItem(i, blackGlassPane);
        }

        inventory.setItem(9, blackGlassPane);
        inventory.setItem(10, blackGlassPane);
        inventory.setItem(13, blackGlassPane);
        inventory.setItem(12, blackGlassPane);
        inventory.setItem(14, blackGlassPane);
        inventory.setItem(16, blackGlassPane);
        inventory.setItem(17, blackGlassPane);
        inventory.setItem(35, blackGlassPane);
        inventory.setItem(36, blackGlassPane);
    }

    private void createUpdateRunner(Player player) {
        int lobbyId= DataManager.getInstance().getLobbyId(player.getUniqueId().toString());
        new BukkitRunnable() {
            @Override
            public void run() {
                if(!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId) || !Objects.equals(player.getOpenInventory().getTitle(), "Server auswählen")) {
                    cancel();
                    return;
                }
                for (int i = 29; i < 44; i++) {
                    inventory.clear(i);
                    if(i==34) {
                        i+=2;
                    }
                }
                int slot;
                List<JumpLeagueLobby> jlLobbys = LobbyManager.getInstance().getAllJLLobbys();
                if(lobbyId >=10 && LobbyManager.getInstance().getJLLobby(player.getUniqueId().toString()).getLobbyId()!= lobbyId) {
                    slot=30;
                    JumpLeagueLobby jlLobby =(JumpLeagueLobby)LobbyManager.getInstance().getLobby(lobbyId);
                    inventory.setItem(29, getGUIItem(Material.IRON_BOOTS,
                            ChatColor.GRAY + "JL " + (jlLobby.getLobbyId() - 9),
                            getJlLobbyLore(jlLobby.getHostId(), true), true));
                    jlLobbys.remove(jlLobby);
                } else {
                    slot=29;
                }
                for (JumpLeagueLobby jlLobby : jlLobbys) {
                    if(!jlLobby.getAllPlayers().isEmpty() && jlLobby.isJoiningAllowed() && !Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                        inventory.setItem(slot, getGUIItem(Material.IRON_BOOTS,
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
    }

    private List<String> getJlLobbyLore(String playerId, boolean isInLobby){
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

}
