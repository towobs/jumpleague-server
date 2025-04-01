package de.tobs.jumpleague.lobbys.jumpleagueLobby;

import de.tobs.jumpleague.JumpLeagueModule;
import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.PvPArena;
import de.tobs.jumpleague.lobbys.mainLobby.MainLobbyGUI;
import de.tobs.jumpleague.scoreboard.PreGameScoreboard;
import de.tobs.jumpleague.timer.Countdown;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PreGamePhase extends Phase {

    private final Location preGameSpawn = JumpLeagueServer.getInstance().getWorld().getSpawnLocation().add(1100000,0,0);
    private PreGameScoreboard scoreboard=null;
    private boolean starting=false;

    protected PreGamePhase(JumpLeagueLobby lobby) {
        super(lobby);
        preGameSpawn.setYaw(-180);
    }

    @Override
    public void onEnable() {
        JumpLeagueLobby lobby = (JumpLeagueLobby) JumpLeagueServer.getInstance().getLobbyManager().getLobby(lobbyId);
        if(lobby != null){
            /*
            if(lobby.getPvpId()!=-1) {
                switch (lobby.getPvpArena()) {
                    case Dust2:
                        JumpLeagueServer.getInstance().getChunkManager().unloadChunkRegionInstant(74986,75013,-15+(625*lobby.getPvpId()),13+(625*lobby.getPvpId()));
                        break;
                    case Raid:
                        //JumpLeagueServer.getInstance().getChunkManager().loadChunkRegion(625000-13+(100* lobby.getJnrId()),625000+12+(4*spielerAnzahl)+(100* lobby.getJnrId()),-12,45);
                        break;
                    case Mystic:
                        //JumpLeagueServer.getInstance().getChunkManager().loadChunkRegion(625000-13+(100* lobby.getJnrId()),625000+12+(4*spielerAnzahl)+(100* lobby.getJnrId()),-12,45);
                        break;
                }
                lobby.freePvpId();
                //unload DM Arena
            }
            JumpLeagueServer.getInstance().getChunkManager().unloadChunkRegionInstant(625000-13+(100* lobby.getJnrId()),625000+12+(4*lobby.getSpielerAnzahl())+(100* lobby.getJnrId()),-12,45);
             */
            lobby.getDataManager().reset();
            for (Player player : lobby.getAllPlayers()) {
                //Reset
                player.setGameMode(GameMode.ADVENTURE);
                player.getInventory().clear();
                player.getInventory().setHelmet(null);
                player.getInventory().setChestplate(null);
                player.getInventory().setLeggings(null);
                player.getInventory().setBoots(null);
                player.setExp(0);
                player.setLevel(0);
                player.setHealth(20);
                player.setFoodLevel(20);
                player.setSaturation(5);
                player.setAllowFlight(false);
                player.setFlying(false);
                player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));
                JumpLeagueServer.sendActionBarMessage(player, "");
                player.sendTitle("", null);
                player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
                //Pregame Phase
                player.setSaturation(Float.MAX_VALUE);
                player.teleport(preGameSpawn);
                giveNavigator(player);
                giveConfigItems(player);
                if(scoreboard==null) this.scoreboard=new PreGameScoreboard(player,lobbyId);
                player.setScoreboard(scoreboard.getScoreboard());
                scoreboard.update();
                for (Player hidePlayers : lobby.getAllPlayers()) {
                    player.showPlayer(hidePlayers);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        for (Player players : lobby.getAllPlayers()) {
            players.getOpenInventory().close();
        }
    }

    @Override
    public void joinLobby(Player player) {
        player.setSaturation(Float.MAX_VALUE);
        preGameSpawn.getChunk().load();
        player.teleport(preGameSpawn);
        giveNavigator(player);
        giveConfigItems(player);
        if(scoreboard==null) this.scoreboard=new PreGameScoreboard(player,lobbyId);
        player.setScoreboard(scoreboard.getScoreboard());
        scoreboard.update();
    }

    private void giveMapSelect(Player player) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§fMap auswählen");
        item.setItemMeta(meta);
        player.getInventory().setItem(4, item);
    }

    private void giveStartItem(Player player) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§bRunde starten");
        item.setItemMeta(meta);
        player.getInventory().setItem(0, item);
    }

    @Override
    public void leaveLobby(Player player) {
        Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(),()->{
            scoreboard.resetScores();
            scoreboard.update();
        },5L);
    }

    public void start(Player player) {
        if(starting) {
            player.sendMessage(ChatColor.RED +"Die Runde wurde bereits gestartet");
            return;
        }
        starting=true;
        for (Player allPlayer : lobby.getAllPlayers()) {
            allPlayer.getInventory().clear(0);
            allPlayer.getInventory().clear(4);
            allPlayer.getOpenInventory().close();
        }
        int i = 0;
        for (Player players : lobby.getAllPlayers()) {
            lobby.getDataManager().addPlayer(players, i);
            i++;
        }

        lobby.setSpielerAnzahl(i);
        lobby.newJnrId();
        Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(),() ->{
            Instant start = Instant.now();
            /*
            JumpLeagueServer.getInstance().getChunkManager().loadChunkRegion(625000-13+(100* lobby.getJnrId()),625000+12+(4*lobby.getSpielerAnzahl())+(100* lobby.getJnrId()),-12,45);
            switch (lobby.getPvpArena()) {
                case Dust2:
                    System.out.println("1 "+lobby.getPvpId());
                    JumpLeagueServer.getInstance().getChunkManager().loadChunkRegion(74986,75013,-15+(625*lobby.getPvpId()),13+(625*lobby.getPvpId()));
                    break;
                case Raid:
                    //JumpLeagueServer.getInstance().getChunkManager().loadChunkRegion(625000-13+(100* lobby.getJnrId()),625000+12+(4*spielerAnzahl)+(100* lobby.getJnrId()),-12,45);
                    break;
                case Mystic:
                    //JumpLeagueServer.getInstance().getChunkManager().loadChunkRegion(625000-13+(100* lobby.getJnrId()),625000+12+(4*spielerAnzahl)+(100* lobby.getJnrId()),-12,45);
                    break;
            }

             */
            JumpLeagueModule.buildModules(lobby,player);
            //JumpLeagueModule.buildModules(JumpLeagueServer.getInstance().getWorld().getSpawnLocation(), 3,3,3,1, spielerAnzahl,lobby.getJnrId(),player);
            Instant end = Instant.now();
            System.out.println(Duration.between(start, end));
            new Countdown(5,0L, "§bDie Runde startet in §e", " §bSekunden", "§bDie Runde beginnt!", lobbyId) {
                @Override
                public void countdownAction() {
                    if(!lobby.getAllPlayers().isEmpty()) {
                        lobby.nextPhase();
                    } else {
                        starting=false;
                        lobby.getDataManager().reset();
                    }
                }
            };
        });
    }

    @Override
    public Phase getNextPhase() {
        return new JnrPhase(lobby);
    }

    private void giveNavigator(Player player) {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§7Navigator");
        item.setItemMeta(meta);
        player.getInventory().setItem(8, item);
    }

    @EventHandler
    public void noBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onHunger(FoodLevelChangeEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        player.setSaturation(Float.MAX_VALUE);
        player.setFoodLevel(20);
        event.setCancelled(true);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
        switch (event.getAction()) {
            case RIGHT_CLICK_BLOCK:
            case RIGHT_CLICK_AIR: {
                ItemStack item = event.getItem();
                if (item == null) return;
                if ("§7Navigator".equals(item.getItemMeta().getDisplayName())) {
                    player.openInventory(MainLobbyGUI.createGUIInventory(player, lobbyId));
                    return;
                }
                if ("§fMap auswählen".equals(item.getItemMeta().getDisplayName())) {
                    player.openInventory(createMapInventory());
                    return;
                }
                if ("§bRunde starten".equals(item.getItemMeta().getDisplayName())) {
                    start(player);
                    return;
                }
            }
        }
    }

    private Inventory createMapInventory() {
        Inventory inv = Bukkit.createInventory(null, 9, "Map auswählen");
        List<String> dust2Lore=new ArrayList<>();
        List<String> mysticLore=new ArrayList<>();
        List<String> raidLore=new ArrayList<>();
        switch(lobby.getPvpArena()){
            case Dust2:
                dust2Lore.add("ausgewählt");
                break;
            case Mystic:
                mysticLore.add("ausgewählt");
                break;
            case Raid:
                raidLore.add("ausgewählt");
                break;
        }
        inv.setItem(2, getGUIItem(Material.SANDSTONE, ChatColor.RESET.toString()+ChatColor.GRAY +"Dust 2",dust2Lore,(short) 1,lobby.getPvpArena()==PvPArena.Dust2));
        inv.setItem(4, getGUIItem(Material.SMOOTH_BRICK, ChatColor.RESET.toString()+ChatColor.GRAY+"Mystic",mysticLore,lobby.getPvpArena()==PvPArena.Mystic));
        inv.setItem(6, getGUIItem(Material.WOOL, ChatColor.RESET.toString()+ChatColor.GRAY+"Raid",raidLore, (short) 7,lobby.getPvpArena()==PvPArena.Raid));
        return inv;
    }

    @EventHandler
    public void OnClick(InventoryClickEvent event) {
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
                MainLobbyGUI.guiInventoryAction(event);
                break;
            case "Map auswählen":
                switch (event.getSlot()) {
                    case 2:
                        if(lobby.getPvpArena()!=PvPArena.Dust2){
                            lobby.setPvpArena(PvPArena.Dust2);
                            scoreboard.update();
                        } else {
                           player.sendMessage(ChatColor.RED +"Diese Map ist bereits ausgewählt");
                        }
                        player.closeInventory();
                        break;
                    case 4:
                        if(lobby.getPvpArena()!=PvPArena.Mystic){
                        lobby.setPvpArena(PvPArena.Mystic);
                        scoreboard.update();
                        } else {
                            player.sendMessage(ChatColor.RED +"Diese Map ist bereits ausgewählt");
                        }
                        player.closeInventory();
                        break;
                    case 6:
                        if(lobby.getPvpArena()!=PvPArena.Raid){
                        lobby.setPvpArena(PvPArena.Raid);
                        scoreboard.update();
                        } else {
                            player.sendMessage(ChatColor.RED +"Diese Map ist bereits ausgewählt");
                        }
                        player.closeInventory();
                        break;
                }
                break;
        }
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (!JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }

    public void giveConfigItems(Player player){
        if(Objects.equals(player.getUniqueId().toString(), lobby.getHostId()) || Objects.equals(player.getUniqueId().toString(), lobby.getModId())) {
            giveMapSelect(player);
            giveStartItem(player);
        } else {
            player.getInventory().clear(0);
            player.getInventory().clear(4);
        }

    }


    private ItemStack getGUIItem(Material material, String name, List<String> lore, boolean enchantment) {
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

    private ItemStack getGUIItem(Material material, String name, List<String> lore, short color, boolean enchantment) {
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

    public PreGameScoreboard getScoreboard() {
        return scoreboard;
    }

    public boolean isStarting() {
        return starting;
    }
}
