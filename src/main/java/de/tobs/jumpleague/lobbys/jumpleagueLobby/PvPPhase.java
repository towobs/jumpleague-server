package de.tobs.jumpleague.lobbys.jumpleagueLobby;

import de.tobs.jumpleague.JLWorld;
import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.gui.MainGUI;
import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.scoreboard.PvPScoreboard;
import de.tobs.jumpleague.timer.Countdown;
import de.tobs.jumpleague.timer.Timer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.NameTagVisibility;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

public class PvPPhase extends Phase {
    private final LobbyDataManager dataManager;
    private final Location specSpawn;
    private final List<Location> spawns;

    private final List<String> nopvp = new ArrayList<>();
    private final Map<Location, Inventory> enderchests = new HashMap<>();
    private final Map<Inventory, Integer> removedItems = new HashMap<>();
    private boolean pvp = false;
    private PvPScoreboard scoreboard = null;
    private final Timer timer = null;
    private Countdown countdown;

    private final List<Block> blockToRemove;

    protected PvPPhase(JumpLeagueLobby lobby) {
        super(lobby);
        specSpawn = lobby.getPvpArena().getSpecSpawn().toLocation(JLWorld.getWorld()).add(0, 0, 10000 * (lobbyId - 10));
        spawns = new ArrayList<>();
        blockToRemove = new ArrayList<>();
        List<Vector> vectors = Arrays.asList(lobby.getPvpArena().getSpawns());
        Collections.shuffle(vectors);
        for (Vector vector : vectors) {
            spawns.add(vector.toLocation(JLWorld.getWorld()).add(0, 0, 10000 * (lobbyId - 10)));
        }
        dataManager = lobby.getDataManager();
    }

    @Override
    public void onEnable() {
        int i = 0;
        for (Player player : lobby.getAllPlayers()) {
            if (i == 0) {
                scoreboard = new PvPScoreboard(player, lobbyId);
                scoreboard.resetScores();
                scoreboard.update();
                Team specTeam = scoreboard.getScoreboard().registerNewTeam("SpectatorPvP");
                specTeam.setPrefix(ChatColor.ITALIC + "" + ChatColor.GRAY);
                specTeam.setNameTagVisibility(NameTagVisibility.NEVER); //vielleicht anders
                specTeam.setCanSeeFriendlyInvisibles(true);
            }
            player.setScoreboard(scoreboard.getScoreboard());

            int finalI = i;
            Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), () -> {
                Location pvpSpawn = spawns.get(finalI);
                pvpSpawn.getChunk().load(true);
                if (dataManager.isPlayer(player)) {
                    player.setHealth(20);
                    player.setFoodLevel(20);
                    player.setSaturation(5);
                    player.setGameMode(GameMode.SURVIVAL);
                    player.teleport(pvpSpawn);
                    for (Player players : lobby.getAllPlayers()) {
                        player.hidePlayer(players);
                    }
                    Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), () -> {
                        for (Player players : lobby.getAllPlayers()) {
                            player.showPlayer(players);
                        }
                    }, (finalI + 12));
                } else {
                    lobby.joinLobby(player);
                    player.teleport(specSpawn);
                }
            }, i);
            i++;
        }
        countdown = new Countdown(5, i, "§bDas Deathmatch startet in §e", " §bSekunden", "§bDas Deathmatch beginnt!", lobbyId) {
            @Override
            public void countdownAction() {
                pvp = true;
            }
        };

    }

    @Override
    public void onDisable() {
        if (countdown != null) {
            countdown.stop();
        }
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        for (Player players : lobby.getAllPlayers()) {
            players.getOpenInventory().close();
        }

        int i = 1;
        for (Block block : blockToRemove) {
            Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), () -> {
                block.setType(Material.AIR);
            }, i);
            i++;
        }
    }

    @Override
    public void joinLobby(Player player) {
        player.getInventory().clear();
        player.getInventory().setHelmet(null);
        player.getInventory().setChestplate(null);
        player.getInventory().setLeggings(null);
        player.getInventory().setBoots(null);
        giveNavigator(player);
        giveSpecItem(player);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
        Team specTeam = scoreboard.getScoreboard().getTeam("SpectatorPvP");
        specTeam.addPlayer(player);
        for (Player players : lobby.getAllPlayers()) {
            if (dataManager.isPlayer(players)) {
                players.hidePlayer(player);
            }
        }
        specSpawn.getChunk().load(true);
        player.teleport(specSpawn);
        player.setGameMode(GameMode.ADVENTURE);
        player.setSaturation(Float.MAX_VALUE);
        player.setFoodLevel(20);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setScoreboard(scoreboard.getScoreboard());
    }

    @Override
    public void leaveLobby(Player player) {
        if (!dataManager.isPlayer(player)) return;
        dataManager.removePlayer(player);
        scoreboard.resetScores();
        scoreboard.update();
        //Runde bei einem Spieler stoppen

        for (Player players : lobby.getAllPlayers()) {
            players.sendMessage("§e" + player.getName() + "§b ist ausgeschieden.");
        }

        if (dataManager.size() == 1) {
            for (String winId : dataManager.getIDs()) {
                String winner = Bukkit.getPlayer(UUID.fromString(winId)).getName();
                for (Player players : lobby.getAllPlayers()) {
                    if (Objects.equals(players.getUniqueId().toString(), winId)) {
                        players.sendMessage(ChatColor.YELLOW + "Du hast die Runde gewonnen");
                        players.sendTitle(ChatColor.YELLOW + "Du hast die Runde gewonnen", null);
                    } else {
                        players.sendMessage(ChatColor.YELLOW + Bukkit.getPlayer(UUID.fromString(winId)).getName() + " hat die Runde gewonnen");
                        players.sendTitle(ChatColor.YELLOW + Bukkit.getPlayer(UUID.fromString(winId)).getName() + " hat die Runde gewonnen", null);
                    }
                }
            }
            Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), lobby::nextPhase, 5 * 20L);
        } else {
            for (Player players : lobby.getAllPlayers()) {
                players.sendMessage("§e" + dataManager.size() + "§b verbleibende Spieler.");
            }
        }

    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
        if (dataManager.isPlayer(player)) {
            //Player
            if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                switch (event.getClickedBlock().getType()) {
                    case ENDER_CHEST:
                        if (enderchests.get(event.getClickedBlock().getLocation()) != null) {
                            player.openInventory(enderchests.get(event.getClickedBlock().getLocation()));
                        }
                        break;
                    case IRON_DOOR:
                    case TRAP_DOOR:
                    case WOOD_DOOR:
                    case BIRCH_DOOR:
                    case ACACIA_DOOR:
                    case JUNGLE_DOOR:
                    case SPRUCE_DOOR:
                    case WOODEN_DOOR:
                    case BIRCH_DOOR_ITEM:
                    case IRON_DOOR_BLOCK:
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
                    case CAKE_BLOCK:
                        event.setCancelled(false);
                        break;
                    case WOOD_BUTTON:
                    case STONE_BUTTON:
                    case LEVER:
                    case BED_BLOCK:
                    case WORKBENCH:
                    case ENCHANTMENT_TABLE:
                    case FURNACE:
                    case DROPPER:
                    case DISPENSER:
                    case BREWING_STAND:
                    case CHEST:
                    case HOPPER:
                        event.setCancelled(true);
                        break;
                    default:
                        ItemStack item = event.getItem();
                        if (item == null) return;
                        switch (item.getType()) {
                            case CAKE:
                            case WEB:
                            case EXP_BOTTLE:
                            case POTION:
                            case SNOW_BALL:
                            case APPLE:
                            case GOLDEN_APPLE:
                            case COOKED_BEEF:
                            case BOW:
                            case MUSHROOM_SOUP:
                            case WOOD_SWORD:
                            case GOLD_SWORD:
                            case IRON_SWORD:
                            case STONE_SWORD:
                            case DIAMOND_SWORD:
                                event.setCancelled(false);
                                break;
                            case FLINT_AND_STEEL:
                            case FIREBALL:
                                if (event.getBlockFace() == BlockFace.UP) {
                                    if (event.getClickedBlock().getType() != Material.CAKE_BLOCK && event.getClickedBlock().getType() != Material.WEB) {
                                        event.setCancelled(false);
                                    }
                                }
                                break;
                            case TNT:
                                TNTPrimed tnt = (TNTPrimed) event.getClickedBlock().getLocation().add(0, 1.5, 0).getWorld().spawnEntity(event.getClickedBlock().getLocation().add(0, 1, 0), EntityType.PRIMED_TNT);
                                tnt.setFuseTicks(40);
                                if (event.getPlayer().getItemInHand().getAmount() == 1) {
                                    event.getPlayer().setItemInHand(null);
                                } else {
                                    event.getPlayer().getItemInHand().setAmount(event.getPlayer().getItemInHand().getAmount() - 1);
                                }
                                break;
                        }
                        break;
                }
            }

            if (event.getAction() == Action.RIGHT_CLICK_AIR) {
                ItemStack item = event.getItem();
                if (item == null) return;
                switch (item.getType()) {
                    case EXP_BOTTLE:
                    case POTION:
                    case SNOW_BALL:
                    case APPLE:
                    case GOLDEN_APPLE:
                    case COOKED_BEEF:
                    case BOW:
                    case WOOD_SWORD:
                    case GOLD_SWORD:
                    case IRON_SWORD:
                    case STONE_SWORD:
                    case DIAMOND_SWORD:
                        event.setCancelled(false);
                }
            }

            if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
                event.setCancelled(false);
            }

        } else {
            //Spectator
            switch (event.getAction()) {
                case RIGHT_CLICK_BLOCK:
                case RIGHT_CLICK_AIR: {
                    ItemStack item = event.getItem();
                    if (item == null) return;
                    if (item.getItemMeta() == null) return;
                    if (item.getItemMeta().getDisplayName() == null) return;
                    switch (item.getItemMeta().getDisplayName()) {
                        case "§7Navigator":
                            player.openInventory(MainGUI.getInstance().getInventory(player));
                            break;
                        case "§dTeleport":
                            Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(), () -> {
                                Inventory inv = createSpecInventory();
                                Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> player.openInventory(inv));
                            });
                            break;
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (!dataManager.isPlayer(player)) return;
        if (event.getBlockPlaced().getType() == Material.WORKBENCH) {
            player.setItemInHand(new ItemStack(Material.WORKBENCH, 1));
        }
        if (event.getBlockPlaced().getType() == Material.ENCHANTMENT_TABLE) {
            player.setItemInHand(new ItemStack(Material.ENCHANTMENT_TABLE, 1));
        }
        //Player
        blockToRemove.add(event.getBlockPlaced());

    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
        if (event.getBlock() == null) return;

        switch (event.getBlock().getType()) {
            case WEB:
                event.getBlock().setType(Material.AIR);
                break;
            case CAKE_BLOCK:
                event.setCancelled(false);
                break;
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (!dataManager.isPlayer(player)) return;

        event.setDeathMessage(null);
        nopvp.add(player.getUniqueId().toString());
        Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), () -> nopvp.remove(player.getUniqueId().toString()), 100);
        player.setVelocity(new Vector(0, 0, 0));
        Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), () -> player.spigot().respawn(), 20);

        if (player.getKiller() != null && dataManager.isPlayer(player.getKiller())) {
            player.getKiller().addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 120, 3, true, true), true);
            int kills = dataManager.getKills(player.getKiller());
            dataManager.setKills(player.getKiller(), kills + 1);
            dataManager.printInfo(player.getKiller());
            for (Player players : lobby.getAllPlayers()) {
                if (Objects.equals(players.getUniqueId().toString(), player.getUniqueId().toString())) {
                    players.sendMessage("§aDu wurdest von §e" + player.getKiller().getName() + "§a getötet. Er hatte noch §c" + getKillerHealth(player.getKiller().getHealth()) + "❤§a Herzen");
                } else {
                    players.sendMessage("§e" + player.getName() + "§a wurde von §e" + player.getKiller().getName() + "§a getötet.");
                }
            }
        } else {
            for (Player players : lobby.getAllPlayers()) {
                if (Objects.equals(players.getUniqueId().toString(), player.getUniqueId().toString())) {
                    players.sendMessage("§aDu bist gestorben.");
                } else {
                    players.sendMessage("§e" + player.getName() + "§a ist gestorben.");
                }
            }
        }
        int lives = dataManager.getLives(player);
        dataManager.setLives(player, lives - 1);
        dataManager.printInfo(player);

        if (dataManager.getLives(player) == 0) {
            //EnderChest
            player.getLocation().getBlock().setType(Material.ENDER_CHEST);
            blockToRemove.add(player.getLocation().getBlock());
            Inventory inv = Bukkit.createInventory(null, 54, "Items von " + player.getName());
            for (ItemStack itemStack : player.getInventory()) {
                if (itemStack != null) inv.addItem(itemStack);
            }
            for (ItemStack itemStack : player.getInventory().getArmorContents()) {
                if (itemStack != null) inv.addItem(itemStack);
            }
            enderchests.put(player.getLocation().getBlock().getLocation(), inv);
            removedItems.put(inv, 0);

            dataManager.removePlayer(player);
            scoreboard.resetScores();
            joinLobby(player);
            for (Player players : lobby.getAllPlayers()) {
                players.sendMessage("§e" + player.getName() + "§b ist ausgeschieden.");
            }

            if (dataManager.size() == 1) {
                for (String winId : dataManager.getIDs()) {
                    String winner = Bukkit.getPlayer(UUID.fromString(winId)).getName();
                    for (Player players : lobby.getAllPlayers()) {
                        if (Objects.equals(players.getUniqueId().toString(), winId)) {
                            players.sendMessage(ChatColor.YELLOW + "Du hast die Runde gewonnen");
                            players.sendTitle(ChatColor.YELLOW + "Du hast die Runde gewonnen", null);
                        } else {
                            players.sendMessage(ChatColor.YELLOW + Bukkit.getPlayer(UUID.fromString(winId)).getName() + " hat die Runde gewonnen");
                            players.sendTitle(ChatColor.YELLOW + Bukkit.getPlayer(UUID.fromString(winId)).getName() + " hat die Runde gewonnen", null);
                        }
                    }
                }
                Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), lobby::nextPhase, 5 * 20L);
            } else {
                for (Player players : lobby.getAllPlayers()) {
                    players.sendMessage("§e" + dataManager.size() + "§b verbleibende Spieler.");
                }
            }
        }

        scoreboard.update();
    }

    private double getKillerHealth(double health) {
        int ihealth = (int) health;
        double dhealth = ihealth;
        return dhealth / 2;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (!dataManager.isPlayer(player)) {
            event.setRespawnLocation(specSpawn);
        } else {
            event.setRespawnLocation(spawns.get(new Random().nextInt(spawns.size())));
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getWhoClicked().getType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getWhoClicked();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (dataManager.isPlayer(player)) {
            //Player
            Inventory inv = event.getClickedInventory();
            if (event.getView() != null) {
                if (event.getView().getType() == InventoryType.CHEST) {
                    if (event.getClick() == ClickType.DOUBLE_CLICK) {
                        event.setCancelled(true);
                    }
                }
            }
            if (!removedItems.containsKey(inv)) return;
            if (event.getCurrentItem().getType() == Material.AIR) return;
            removedItems.replace(inv, removedItems.get(inv) + 1);
            if (removedItems.get(inv) == 3) {
                removedItems.remove(inv);
                Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), inv::clear);
                for (Map.Entry<Location, Inventory> entry : enderchests.entrySet()) {
                    if (entry.getValue().equals(inv)) {
                        entry.getKey().getBlock().setType(Material.AIR);
                        enderchests.remove(entry.getKey());
                        break;
                    }
                }
                Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), () ->
                {
                    for (int i = 0; i < event.getViewers().size(); i++) {
                        event.getViewers().get(0).closeInventory();
                    }
                }, 10);
            }
        } else {
            //Spectator
            event.setCancelled(true);
            if (event.getClickedInventory() == null)
                return;
            switch (event.getView().getTitle()) {
                case "Spieler auswählen":
                    if (event.getCurrentItem() == null) return;
                    if (event.getCurrentItem().getType() != Material.SKULL_ITEM) return;
                    Player targetPlayer = Bukkit.getPlayer(event.getCurrentItem().getItemMeta().getDisplayName().substring(2));
                    if (targetPlayer == null) {
                        player.sendMessage(ChatColor.RED + "Der Spieler ist nicht mehr in der Runde");
                    } else {
                        player.teleport(targetPlayer);
                    }
                    break;
            }
        }
    }

    @EventHandler
    public void onDamageEn(EntityDamageEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (dataManager.isPlayer(player)) {
            if (!pvp || nopvp.contains(player.getUniqueId().toString())) event.setCancelled(true);
        } else {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onDamageEn(EntityDamageByEntityEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (event.getDamager().getType() != EntityType.PLAYER)
            return;
        Player damager = (Player) event.getDamager();
        if (!LobbyManager.getInstance().isPlayerInLobby(damager, lobbyId))
            return;


        if (nopvp.contains(player.getUniqueId().toString()) || nopvp.contains(damager.getUniqueId().toString())) {
            event.setCancelled(true);
        }
        //Spec links Click
        if (dataManager.isPlayer(player) && !dataManager.isPlayer(damager)) {
            event.setCancelled(true);
            damager.setGameMode(GameMode.SPECTATOR);
            damager.setSpectatorTarget(player);
        }
    }

    @EventHandler
    public void onSpecCollectItem(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (dataManager.isPlayer(player)) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onSpecDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (dataManager.isPlayer(player)) return;
        event.setCancelled(true);
    }


    private Inventory createSpecInventory() {
        Inventory inv = Bukkit.createInventory(null, 18, "Spieler auswählen");
        int slot = 0;
        for (Player player : lobby.getAllPlayers()) {
            if (dataManager.isPlayer(player)) {
                ItemStack skull = getSkull(player.getName());
                inv.setItem(slot, skull);
                slot++;
            }
        }
        return inv;
    }

    private ItemStack getSkull(String owner) {
        ItemStack item = new ItemStack(Material.SKULL_ITEM, 1, (byte) SkullType.PLAYER.ordinal());
        SkullMeta meta = (SkullMeta) item.getItemMeta();
        assert meta != null;
        meta.setOwner(owner);
        meta.setDisplayName(ChatColor.GREEN + owner);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void SpecOnClickPlayer(PlayerInteractAtEntityEvent event) {
        Player spec = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(spec, lobbyId))
            return;
        if (dataManager.isPlayer(spec)) return;
        event.setCancelled(true);

        if (event.getRightClicked() instanceof Player) {
            if (dataManager.isPlayer((Player) event.getRightClicked())) {
                spec.setGameMode(GameMode.SPECTATOR);
                spec.setSpectatorTarget(event.getRightClicked());
                return;
            }
        }

        if (event.getPlayer().getItemInHand().getType() == Material.COMPASS) {
            spec.openInventory(MainGUI.getInstance().getInventory(spec));
        } else if (event.getPlayer().getItemInHand().getType() == Material.EYE_OF_ENDER) {
            Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(), () -> {
                Inventory inv = createSpecInventory();
                Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> spec.openInventory(inv));
            });
        }
    }

    @EventHandler
    public void SpecExitPlayerView(PlayerToggleSneakEvent event) {
        Player spec = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(spec, lobbyId))
            return;
        if (dataManager.isPlayer(spec)) return;
        if (spec.getGameMode() == GameMode.SPECTATOR) {
            spec.setGameMode(GameMode.ADVENTURE);
            spec.setAllowFlight(true);
            spec.setFlying(true);
        }
    }

    @EventHandler
    public void noHunger(FoodLevelChangeEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (dataManager.isPlayer(player)) return;
        player.setSaturation(Float.MAX_VALUE);
        player.setFoodLevel(20);
        event.setCancelled(true);
    }


    private void giveNavigator(Player player) {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§7Navigator");
        item.setItemMeta(meta);
        player.getInventory().setItem(8, item);
    }

    private void giveSpecItem(Player player) {
        ItemStack item = new ItemStack(Material.EYE_OF_ENDER);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§dTeleport");
        item.setItemMeta(meta);
        player.getInventory().setItem(6, item);
    }

    @Override
    public Phase getNextPhase() {
        return new PreGamePhase(lobby);
    }
}
