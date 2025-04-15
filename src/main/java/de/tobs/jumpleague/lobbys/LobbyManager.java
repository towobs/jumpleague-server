package de.tobs.jumpleague.lobbys;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.PlayerData;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JnrPhase;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.PreGamePhase;
import de.tobs.jumpleague.lobbys.mainLobby.MainLobby;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobby;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobbyPlayerSession;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class LobbyManager implements Listener {

    private final List<Lobby> lobbys;
    private int jlLobbyId;
    private AtomicInteger anfrageId;
    private final List<Integer> valideAnfragen;
    private final List<String> openAnfragePlayers;


    public LobbyManager() {
        lobbys = new LinkedList<>();
        jlLobbyId=10;
        anfrageId = new AtomicInteger();
        anfrageId.set(0);
        valideAnfragen= new LinkedList<>();
        openAnfragePlayers= new LinkedList<>();
    }

    public void createLobby(int lobbyId) {
        if(getLobby(lobbyId)!=null) return;
        switch (lobbyId) {
            case 0:
                lobbys.add(new MainLobby(lobbyId));
                return;
            case 1:
                lobbys.add(new ModulLobby(lobbyId));

        }

    }

    public void createLobby(int lobbyId,String hostId) {
        if(getLobby(lobbyId)!=null) return;
        lobbys.add(new JumpLeagueLobby(lobbyId, hostId));
    }

    public void closeLobby(int lobbyId) {
        for (Lobby lobby : lobbys) {
            if (lobby.getLobbyId() == lobbyId) {
                lobby.getAllPlayers().forEach(player -> changeLobby(player, JumpLeagueServer.START_LOBBY_ID));
                lobby.closeLobby();
                this.lobbys.remove(lobby);
            }
        }
    }

    private void leavePreviousLobby(Player player) {
        int lobbyId = JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player);
        for (Lobby lobby : lobbys) {
            if (lobby.getLobbyId() == lobbyId) {
                lobby.leaveLobby(player);
            }
        }
    }

    private boolean joinNewLobby(Player player, int lobbyId) {
        for (Lobby lobby : lobbys) {
            if (lobby.getLobbyId() == lobbyId) {
                JumpLeagueServer.getInstance().getPlayerDataManager().setLobby(player, lobbyId);
                lobby.joinLobby(player);
                return true;
            }
        }
        return false;
    }

    public void changeLobby(Player player, int lobbyId) {
        if(playerIsInLobby(player,lobbyId)) {
            player.sendMessage(ChatColor.RED + "Du bist bereits in dieser Lobby");
            return;
        }
        leavePreviousLobby(player);
        boolean newLobbyExists = joinNewLobby(player, lobbyId);
        if(!newLobbyExists){
            joinNewLobby(player, JumpLeagueServer.START_LOBBY_ID);
        }
    }

    public boolean playerIsInLobby(Player player, int lobbyId) {
        return JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player) == lobbyId;

    }

    public Lobby getLobby(int lobbyId) {
        for (Lobby lobby : lobbys) {
            if (lobby.getLobbyId() == lobbyId) {
                return lobby;
            }
        }
        return null;
    }

    public JumpLeagueLobby getJLLobby(String hostId) {
        for (Lobby lobby : lobbys) {
            if (lobby.getLobbyType() == LobbyType.JL) {
                if(Objects.equals(((JumpLeagueLobby) lobby).getHostId(), hostId)){
                    return (JumpLeagueLobby) lobby;
                }
            }
        }
        return null;
    }

    public List<JumpLeagueLobby> getAllJLLobbys() {
        List<Lobby> uncastjlLobbys = new LinkedList<>(lobbys);
        uncastjlLobbys.removeIf(lobby -> lobby.getLobbyType() != LobbyType.JL);
        List<JumpLeagueLobby> jlLobbys = uncastjlLobbys
                .stream()
                .map(e -> (JumpLeagueLobby) e)
                .collect(Collectors.toList());
        return jlLobbys;
    }

    public void printInfo() {
        System.out.println(lobbys);
        System.out.println(lobbys.stream().map(Lobby::getLobbyId));
        System.out.println(lobbys.stream().map(Lobby::getLobbyType));
        System.out.println(lobbys.stream().map(Lobby::getAllPlayers));
        for (Lobby lobby : lobbys) {
            switch (lobby.getLobbyType()) {
                case MODUL:
                    System.out.println(((ModulLobby) lobby).getSessions().stream().map(ModulLobbyPlayerSession::getModul));
                    return;
                case JL:
                    System.out.println(((JumpLeagueLobby) lobby).getCurrentPhase().getClass());
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        JumpLeagueServer.getInstance().getPlayerDataManager().addNewPlayer(player.getUniqueId().toString(),player.getName());
        if(getJLLobby(player.getUniqueId().toString()) ==null) {
            JumpLeagueServer.getInstance().getLobbyManager().createLobby(jlLobbyId++, player.getUniqueId().toString());
        }
        joinNewLobby(player, JumpLeagueServer.START_LOBBY_ID);
        event.setJoinMessage("");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        leavePreviousLobby(player);
        event.setQuitMessage("");
    }

    @EventHandler
    public void onCmd(PlayerCommandPreprocessEvent event) {
        if(event.getMessage().contains( "/huoi852985ujihu1 ")) {
            int lobbyId = Integer.parseInt(event.getMessage().split(" ")[2]);
            Integer anfrageId = Integer.parseInt(event.getMessage().split(" ")[3]);
            Player player = Bukkit.getPlayer(event.getMessage().split(" ")[1]);
            event.setCancelled(true);
            if(!isAnfrageValid(anfrageId)) {
                event.getPlayer().sendMessage(ChatColor.RED +"Die Anfrage ist abgelaufen");
                return;
            }
            valideAnfragen.remove(anfrageId);
            if(player ==null) {
                event.getPlayer().sendMessage(ChatColor.RED + event.getMessage().split(" ")[1] +" ist nicht mehr online");
                return;
            }
            if(player.isOnline()) {
                TextComponent[] textComponents=new TextComponent[2];
                textComponents[0]=new TextComponent(ChatColor.GREEN+ event.getPlayer().getName() +" hat deine Anfrage akzeptiert");
                textComponents[1]=new TextComponent(ChatColor.YELLOW +" [beitreten]");
                BaseComponent[] hoverText= new BaseComponent[1];
                hoverText[0]=new TextComponent(ChatColor.AQUA + "Klicke zum Beitreten");
                textComponents[1].setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,hoverText));
                textComponents[1].setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,"/huoi852985ujihu " + lobbyId + " " + createAnfrage()));
                player.spigot().sendMessage(textComponents);
            } else {
                event.getPlayer().sendMessage(ChatColor.RED + player.getName() +" ist nicht mehr online");
            }
        }

        if(event.getMessage().contains( "/huoi852985ujihu ")) {
            int lobbyId = Integer.parseInt(event.getMessage().split(" ")[1]);
            Integer anfrageId = Integer.parseInt(event.getMessage().split(" ")[2]);
            event.setCancelled(true);
            if(!isAnfrageValid(anfrageId)) {
                event.getPlayer().sendMessage(ChatColor.RED +"Die Anfrage ist abgelaufen");
                return;
            }
            valideAnfragen.remove(anfrageId);
            JumpLeagueLobby jlLobby= (JumpLeagueLobby) JumpLeagueServer.getInstance().getLobbyManager().getLobby(lobbyId);
            if(jlLobby.isJoiningAllowed()) {
                if(!jlLobby.getAllPlayers().isEmpty()) {
                    JumpLeagueServer.getInstance().getLobbyManager().changeLobby(event.getPlayer(), lobbyId);
                } else {
                    event.getPlayer().sendMessage(ChatColor.RED +"In dieser Runde befinden sich keine Spieler mehr");
                }
            } else {
                event.getPlayer().sendMessage(ChatColor.RED +"Die Runde ist nicht mehr offen");
            }
        }

    }

    public int createAnfrage(){
        Integer aktuelleanfrId= anfrageId.get();
        valideAnfragen.add(aktuelleanfrId);
        Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(),() -> valideAnfragen.remove(aktuelleanfrId),30*20L);
        return anfrageId.getAndIncrement();
    }

    public boolean isAnfrageValid(int anfrageId){
        return valideAnfragen.contains(anfrageId);
    }

    public void anfrageCooldown(Player player) {
        openAnfragePlayers.add(player.getUniqueId().toString());
        Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(),() -> openAnfragePlayers.remove(player.getUniqueId().toString()),10*20L);
    }

    public boolean hasAnfrageCooldown(Player player) {
        return openAnfragePlayers.contains(player.getUniqueId().toString());
    }

    @EventHandler
    public void onPhy(BlockPhysicsEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onPhy(EntityBlockFormEvent event) {
       event.setCancelled(true);
    }

    @EventHandler
    public void onPhy(BlockGrowEvent event) {
       event.setCancelled(true);
    }

    @EventHandler
    public void onPhy(BlockFormEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onPhy(BlockFadeEvent event) {
       event.setCancelled(true);
    }

    @EventHandler
    public void onPhy(EntityChangeBlockEvent event){
        event.setCancelled(true);
        event.getBlock().getState().update(false, false);
    }

    @EventHandler
    public void onRain(WeatherChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (event.getRecipe().getResult().getType() == Material.FLINT_AND_STEEL
                && !event.getInventory().contains(Material.IRON_INGOT)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void OnExplode(EntityExplodeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void OnInteractAtEntity(PlayerInteractAtEntityEvent event) {
        event.setCancelled(true);
            if(event.getPlayer().getItemInHand()==null) return;
            switch (event.getPlayer().getItemInHand().getType()){
                case LEATHER_HELMET:
                case GOLD_HELMET:
                case CHAINMAIL_HELMET:
                case IRON_HELMET:
                case DIAMOND_HELMET:
                    event.setCancelled(true);
                    ItemStack wornHelmet =event.getPlayer().getInventory().getHelmet();
                    ItemStack newHelmet =event.getPlayer().getItemInHand();
                    event.getPlayer().getInventory().setHelmet(newHelmet);
                    event.getPlayer().setItemInHand(wornHelmet);
                    break;
                case LEATHER_CHESTPLATE:
                case GOLD_CHESTPLATE:
                case CHAINMAIL_CHESTPLATE:
                case IRON_CHESTPLATE:
                case DIAMOND_CHESTPLATE:
                    event.setCancelled(true);
                    ItemStack wornChestplate =event.getPlayer().getInventory().getChestplate();
                    ItemStack newChestplate =event.getPlayer().getItemInHand();
                    event.getPlayer().getInventory().setChestplate(newChestplate);
                    event.getPlayer().setItemInHand(wornChestplate);
                    break;
                case LEATHER_LEGGINGS:
                case GOLD_LEGGINGS:
                case CHAINMAIL_LEGGINGS:
                case IRON_LEGGINGS:
                case DIAMOND_LEGGINGS:
                    event.setCancelled(true);
                    ItemStack wornLeggings =event.getPlayer().getInventory().getLeggings();
                    ItemStack newLeggings =event.getPlayer().getItemInHand();
                    event.getPlayer().getInventory().setLeggings(newLeggings);
                    event.getPlayer().setItemInHand(wornLeggings);
                    break;
                case LEATHER_BOOTS:
                case GOLD_BOOTS:
                case CHAINMAIL_BOOTS:
                case IRON_BOOTS:
                case DIAMOND_BOOTS:
                    event.setCancelled(true);
                    ItemStack wornBoots =event.getPlayer().getInventory().getBoots();
                    ItemStack newBoots =event.getPlayer().getItemInHand();
                    event.getPlayer().getInventory().setBoots(newBoots);
                    event.getPlayer().setItemInHand(wornBoots);
                    break;

            }
    }

    @EventHandler
    public void hotSwap(PlayerInteractEvent event) {
        if(event.getAction()==Action.RIGHT_CLICK_AIR ||event.getAction()==Action.RIGHT_CLICK_BLOCK){
            if(event.getClickedBlock()!=null) {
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
            if(event.getItem()==null) return;
            switch (event.getItem().getType()){
                case LEATHER_HELMET:
                case GOLD_HELMET:
                case CHAINMAIL_HELMET:
                case IRON_HELMET:
                case DIAMOND_HELMET:
                    event.setCancelled(true);
                    ItemStack wornHelmet =event.getPlayer().getInventory().getHelmet();
                    ItemStack newHelmet =event.getItem();
                    event.getPlayer().getInventory().setHelmet(newHelmet);
                    event.getPlayer().setItemInHand(wornHelmet);
                    break;
                case LEATHER_CHESTPLATE:
                case GOLD_CHESTPLATE:
                case CHAINMAIL_CHESTPLATE:
                case IRON_CHESTPLATE:
                case DIAMOND_CHESTPLATE:
                    event.setCancelled(true);
                    ItemStack wornChestplate =event.getPlayer().getInventory().getChestplate();
                    ItemStack newChestplate =event.getItem();
                    event.getPlayer().getInventory().setChestplate(newChestplate);
                    event.getPlayer().setItemInHand(wornChestplate);
                    break;
                case LEATHER_LEGGINGS:
                case GOLD_LEGGINGS:
                case CHAINMAIL_LEGGINGS:
                case IRON_LEGGINGS:
                case DIAMOND_LEGGINGS:
                    event.setCancelled(true);
                    ItemStack wornLeggings =event.getPlayer().getInventory().getLeggings();
                    ItemStack newLeggings =event.getItem();
                    event.getPlayer().getInventory().setLeggings(newLeggings);
                    event.getPlayer().setItemInHand(wornLeggings);
                    break;
                case LEATHER_BOOTS:
                case GOLD_BOOTS:
                case CHAINMAIL_BOOTS:
                case IRON_BOOTS:
                case DIAMOND_BOOTS:
                    event.setCancelled(true);
                    ItemStack wornBoots =event.getPlayer().getInventory().getBoots();
                    ItemStack newBoots =event.getItem();
                    event.getPlayer().getInventory().setBoots(newBoots);
                    event.getPlayer().setItemInHand(wornBoots);
                    break;

            }
        }
    }
}
