package de.tobs.jumpleague.lobbys.jumpleagueLobby;

import de.tobs.jumpleague.JLWorld;
import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.gui.MainGUI;
import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.scoreboard.JnrScoreboard;
import de.tobs.jumpleague.timer.Countdown;
import de.tobs.jumpleague.timer.Timer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.NameTagVisibility;
import org.bukkit.scoreboard.Team;

public class JnrPhase extends Phase {
    private final Location specSpawn;
    private final LobbyDataManager dataManager;
    private final Timer timer;
    private Countdown countdown;
    private JnrScoreboard scoreboard = null;
    private boolean finish = false;
    private boolean pvp;

    protected JnrPhase(JumpLeagueLobby lobby) {
        super(lobby);
        this.pvp = true;
        specSpawn = new Location(JLWorld.getWorld(),
                lobby.getCpBlock(0, 0)[0] + 0.5,
                lobby.getCpBlock(0, 0)[1],
                lobby.getCpBlock(0, 0)[2] + 0.5);
        dataManager = lobby.getDataManager();
        timer = new Timer(8, 0, lobbyId) {
            @Override
            public void timerAction() {
                if (dataManager.isWinnable()) {
                    setPvp(false);
                }
                lobby.nextPhase();
            }
        };
    }

    @Override
    public void onEnable() {
        int i = 0;
        for (Player player : lobby.getAllPlayers()) {
            if (i == 0) {
                scoreboard = new JnrScoreboard(player, lobbyId);
                Team specTeam = scoreboard.getScoreboard().registerNewTeam("Spectator");
                specTeam.setPrefix(ChatColor.ITALIC + "" + ChatColor.GRAY);
                specTeam.setNameTagVisibility(NameTagVisibility.NEVER); //vielleicht anders
                specTeam.setCanSeeFriendlyInvisibles(true);
            }
            if (dataManager.isPlayer(player)) {
                player.getInventory().clear();
                player.setSaturation(Float.MAX_VALUE);
                player.getInventory().setHelmet(unbr(Material.LEATHER_HELMET));
                player.getInventory().setChestplate(unbr(Material.LEATHER_CHESTPLATE));
                player.getInventory().setLeggings(unbr(Material.LEATHER_LEGGINGS));
                player.getInventory().setBoots(unbr(Material.LEATHER_BOOTS));
                player.getInventory().setItem(0, unbr(Material.WOOD_AXE));
                player.getInventory().setItem(1, new ItemStack(Material.COMPASS));
                player.setScoreboard(scoreboard.getScoreboard());
                int finalI = i;
                Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), () -> {
                    Location jnrSpawn = new Location(JLWorld.getWorld(),
                            lobby.getCpBlock(0, finalI)[0] + 0.5,
                            lobby.getCpBlock(0, finalI)[1],
                            lobby.getCpBlock(0, finalI)[2] + 0.5);
                    jnrSpawn.getChunk().load(true);
                    if (dataManager.isPlayer(player)) {
                        player.teleport(jnrSpawn);
                    }
                }, i + 1);
                i++;
            } else {
                setSpec(player);
            }
        }
        countdown = new Countdown(5, i, "", "", "", lobbyId) {
            @Override
            public void countdownAction() {
                dataManager.setAllPlayerModules(1);
                timer.run();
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
        if (scoreboard != null) {
            scoreboard.stop();
        }
        for (Player players : lobby.getAllPlayers()) {
            players.getOpenInventory().close();
        }
    }

    @Override
    public void joinLobby(Player player) {
        setSpec(player);
    }

    private void setSpec(Player player) {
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
        player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));
        JumpLeagueServer.sendActionBarMessage(player, "");
        player.sendTitle("", null);
        giveNavigator(player);
        giveSpecItem(player);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
        Team specTeam = scoreboard.getScoreboard().getTeam("Spectator");
        specTeam.addPlayer(player);
        for (Player players : lobby.getAllPlayers()) {
            if (dataManager.isPlayer(players)) {
                players.hidePlayer(player);
            }
        }
        specSpawn.getChunk().load(true);
        player.teleport(specSpawn);
        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setSaturation(Float.MAX_VALUE);
        player.setScoreboard(scoreboard.getScoreboard());
    }

    @Override
    public void leaveLobby(Player player) {
        if (!dataManager.isPlayer(player)) return;
        dataManager.removePlayer(player);
        scoreboard.resetScores();
        scoreboard.update();
        //Runde bei keinem Spieler stoppen
        if (dataManager.size() == 0) {
            pvp = false;
            lobby.nextPhase();
        }
    }

    @Override
    public Phase getNextPhase() {
        if (pvp) {
            return new PvPPhase(lobby);
        } else return new PreGamePhase(lobby);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        //Spec rausfiltern
        if (!dataManager.isPlayer(player)) return;

        int reihe = dataManager.getModulRow(player);
        int modul = dataManager.getModul(player);
        int fails = dataManager.getFails(player);
        //Kein Bewegen beim Countdown
        if (modul == 0) {
            int[] block = lobby.getCpBlock(modul, reihe);
            if (player.getLocation().getBlockZ() > block[2]) {
                event.setTo(event.getFrom().subtract(0, 0, 0.1));
            }
            if (player.getLocation().getBlockZ() < block[2]) {
                event.setTo(event.getFrom().add(0, 0, 0.1));
            }
            if (player.getLocation().getBlockX() > block[0]) {
                event.setTo(event.getFrom().subtract(0.1, 0, 0));
            }
            if (player.getLocation().getBlockX() < block[0]) {
                event.setTo(event.getFrom().add(0.1, 0, 0));
            }
        }

        //Reset bei Fail
        if (modul > 0 && player.getLocation().getY() <= lobby.getResetLevel(modul - 1)) {
            player.playSound(player.getLocation(), Sound.LAVA_POP, 1000, 1);
            if (modul < 11) {
                player.teleport(new Location(player.getWorld(), lobby.getCpBlock(modul - 1, reihe)[0] + 0.5, lobby.getCpBlock(modul - 1, reihe)[1], lobby.getCpBlock(modul - 1, reihe)[2] + 0.5));
                dataManager.setFails(player, fails + 1);
                dataManager.printInfo(player);
            } else {
                player.teleport(new Location(player.getWorld(), lobby.getCpBlock(modul - 2, reihe)[0] + 0.5, lobby.getCpBlock(modul - 2, reihe)[1], lobby.getCpBlock(modul - 2, reihe)[2] + 0.5));
            }
        }
        //Checkpoints
        if (modul != 0 && modul < 11 && (player.getLocation().add(0, -1, 0).getBlock().getType() == Material.EMERALD_BLOCK || player.getLocation().add(0, -1, 0).getBlock().getType() == Material.GOLD_BLOCK)) {
            if (player.getLocation().getBlockX() == lobby.getCpBlock(modul, reihe)[0] && player.getLocation().getBlockZ() == lobby.getCpBlock(modul, reihe)[2]) {
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 1000, 1);
                player.sendMessage("§aDu hast §eModul #" + modul + " §ageschafft");
                dataManager.setModul(player, modul + 1);
                dataManager.printInfo(player);
                if (modul == 10) {
                    player.getInventory().setBoots(unbr(Material.DIAMOND_BOOTS));
                    if (fails == 0) {
                        player.getInventory().setHelmet(unbr(Material.DIAMOND_HELMET));
                    }
                    for (Player players : lobby.getAllPlayers()) {
                        players.playSound(players.getLocation(), Sound.WITHER_DEATH, 1000, 1);
                        if (fails == 1) {
                            players.sendMessage("§b" + player.getDisplayName() + " §7hat das Ziel mit §b" + fails + " §7Fail erreicht");
                        } else {
                            players.sendMessage("§b" + player.getDisplayName() + " §7hat das Ziel mit §b" + fails + " §7Fails erreicht");
                        }
                    }
                    if (!finish) {
                        finish = true;
                        if (timer.getSec() > 10) {
                            timer.setTime(0, 10);
                        }
                    }
                    if (dataManager.isWinnable()) {
                        if (timer.getSec() > 5) {
                            timer.setTime(0, 5);
                        }
                    }
                } else {
                    if (player.getLocation().getY() >= lobby.getResetLevel(modul - 1) + 100) {
                        player.teleport(new Location(player.getWorld(), lobby.getCpBlock(modul, reihe)[0] + 0.5, lobby.getCpBlock(modul, reihe)[1], lobby.getCpBlock(modul, reihe)[2] + 0.5));
                        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1000, 1);
                    }
                }
            }
        }
    }

    @EventHandler
    public void noHunger(FoodLevelChangeEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        player.setSaturation(Float.MAX_VALUE);
        player.setFoodLevel(20);
        event.setCancelled(true);
    }

    @EventHandler
    public void noDamage(EntityDamageEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void noBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        event.setCancelled(true);
        if (!dataManager.isPlayer(player)) {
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
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            switch (event.getClickedBlock().getType()) {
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
                case FURNACE:
                case DROPPER:
                case DISPENSER:
                case BREWING_STAND:
                case CHEST:
                case HOPPER:
                    event.setCancelled(false);
                    break;
                case ENDER_CHEST:
                    player.openInventory(getLootInventory(event.getClickedBlock().getLocation().getBlockZ(), dataManager.getModulRow(player), dataManager.getModul(player)));
                    break;
                case WOOD_BUTTON:
                case STONE_BUTTON:
                case LEVER:
                case BED_BLOCK:
                case WORKBENCH:
                case ENCHANTMENT_TABLE:
                    event.setCancelled(true);
                    break;
                default:
                    ItemStack item = event.getItem();
                    if (item == null) return;
                    switch (item.getType()) {
                        case EXP_BOTTLE:
                        case POTION:
                        case SNOW_BALL:
                            event.setCancelled(false);
                    }
            }
        }

        if (event.getAction() == Action.RIGHT_CLICK_AIR) {
            ItemStack item = event.getItem();
            if (item == null) return;
            switch (item.getType()) {
                case EXP_BOTTLE:
                case POTION:
                case SNOW_BALL:
                    event.setCancelled(false);
            }
        }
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
    public void SpecOnInvClick(InventoryClickEvent event) {
        if (event.getWhoClicked().getType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getWhoClicked();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (dataManager.isPlayer(player)) return;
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

    private ItemStack unbr(Material material) {
        ItemStack item = new ItemStack(material, 1);
        ItemMeta itemMeta = item.getItemMeta();
        itemMeta.spigot().setUnbreakable(true);
        item.setItemMeta(itemMeta);
        return item;
    }

    private Inventory getLootInventory(int clickedZ, int reihe, int modul) {
        if (clickedZ <= lobby.getCpBlock(modul - 1, reihe)[2]) {
            return lobby.getLootChest(modul - 2, reihe);
        }
        if (clickedZ > lobby.getCpBlock(modul, reihe)[2]) {
            return lobby.getLootChest(modul, reihe);
        }
        if (clickedZ > lobby.getCpBlock(modul - 1, reihe)[2] && clickedZ <= lobby.getCpBlock(modul, reihe)[2]) {
            return lobby.getLootChest(modul - 1, reihe);
        }
        return null;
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
    public void onSpecDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (!LobbyManager.getInstance().isPlayerInLobby(player, lobbyId))
            return;
        if (dataManager.isPlayer(player)) return;
        event.setCancelled(true);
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
    public void onSpecLeftClickPlayer(EntityDamageByEntityEvent event) {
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
        if (!dataManager.isPlayer(player)) return;
        if (dataManager.isPlayer(damager)) return;
        event.setCancelled(true);
        damager.setGameMode(GameMode.SPECTATOR);
        damager.setSpectatorTarget(player);
    }

    public Timer getTimer() {
        return timer;
    }

    public void setPvp(boolean pvp) {
        this.pvp = pvp;
    }
}
