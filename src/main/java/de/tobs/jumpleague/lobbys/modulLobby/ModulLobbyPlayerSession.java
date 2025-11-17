package de.tobs.jumpleague.lobbys.modulLobby;

import de.tobs.jumpleague.JLWorld;
import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.DataManager;
import de.tobs.jumpleague.data.enums.Modul;
import de.tobs.jumpleague.gui.MainGUI;
import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.scoreboard.ModulScoreboard;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.BlockVector;

import javax.net.ssl.HttpsURLConnection;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public class ModulLobbyPlayerSession implements Listener {
    // Infos zum Listener
    private final ModulLobby modulLobby;
    private final String playerId;
    private int modul;

    // Abgeleitete Infos
    private Location startLocation;
    private Location zielLocation;
    // Timer
    private boolean running;
    private boolean finished;
    private int ticks;
    // AntiLag/Cheat
    private Location LastLoc;
    // Practice Mode
    private boolean practice;
    private Location pracLoc;
    //Hide
    private boolean hide;
    // Scoreboard und Tablist
    private ModulScoreboard scoreboard;
    //shortestmodules
    private Location[] checkpoints = new Location[9];
    private final int[] cpHighscores = new int[9];
    private int currentCp;
    private int cpCooldown = 0;


    public ModulLobbyPlayerSession(Player player, int modul, ModulLobby modulLobby) {
        this.playerId = player.getUniqueId().toString();
        this.modulLobby = modulLobby;
        scoreboard = new ModulScoreboard(player, modul);
        player.setScoreboard(scoreboard.getScoreboard());
        changeModul(player, modul);
    }

    private void changeModul(Player player, int modul) {
        DataManager.getInstance().setLatestModul(player, modul);
        scoreboard.setModulId(modul);
        scoreboard.update();
        this.modul = modul;
        if (modul == ModulLobby.extraId) {
            currentCp = 0;
            this.startLocation = new Location(JLWorld.getWorld(), JLWorld.shortestModulesX + 0.5, 50, 0.5);
            BlockVector vector = new BlockVector(-0.5, 0, -0.5);
            int i = 0;
            for (Modul module : JLWorld.SHORTEST_MODULES) {
                vector.add(module.getOffset());
                if (i < checkpoints.length) {
                    checkpoints[i] = startLocation.clone().add(vector);
                }
                i++;
            }
            this.zielLocation = startLocation.clone().add(vector);
        } else {
            this.startLocation = JLWorld.getWorld().getSpawnLocation().add(0.5 + modul * 100, 0,
                    0.5);
            BlockVector offset = Modul.getModul(modul).getOffset();
            this.zielLocation = new Location(JLWorld.getWorld(),
                    startLocation.getBlockX() + offset.getBlockX(),
                    startLocation.getBlockY() + offset.getBlockY(),
                    startLocation.getBlockZ() + offset.getBlockZ());
        }
        startLocation.getChunk().load(true);
        disablePracticeItem(player);
        resetItem(player);
    }

    @EventHandler
    public void noBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!player.getUniqueId().toString().equals(playerId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void disableHunger(FoodLevelChangeEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!player.getUniqueId().toString().equals(playerId))
            return;
        player.setSaturation(Float.MAX_VALUE);
        player.setFoodLevel(20);
        event.setCancelled(true);
    }

    @EventHandler
    public void disableDamage(EntityDamageEvent event) {
        if (event.getEntityType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getEntity();
        if (!player.getUniqueId().toString().equals(playerId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void disableItemDropping(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (!player.getUniqueId().toString().equals(playerId))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void disableInteractANDInteractItems(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!player.getUniqueId().toString().equals(playerId))
            return;
        event.setCancelled(true);
        switch (event.getAction()) {
            case RIGHT_CLICK_BLOCK:
            case RIGHT_CLICK_AIR: {
                ItemStack item = event.getItem();
                if (item == null) {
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
                            event.setCancelled(false);
                            break;
                        default:
                            break;
                    }
                    return;
                }
                switch (item.getItemMeta().getDisplayName()) {
                    case "§cZurücksetzen":
                        resetItem(player);
                        break;
                    case "§7Modulauswahl":
                        menuItem(player);
                        break;
                    case "§7Prac Mode deaktiviert":
                        enablePracticeItem(player);
                        break;
                    case "§aPrac Mode aktiviert":
                        if (player.isSneaking()) {
                            if (practice)
                                pracLoc = player.getLocation();
                            JumpLeagueServer.sendActionBarMessage(player, "§eDie Reset-Position wurde geändert");
                            for (int i = 1; i < 10; i++) {
                                Bukkit.getScheduler()
                                        .scheduleSyncDelayedTask(JumpLeagueServer.getInstance(), () -> JumpLeagueServer
                                                        .sendActionBarMessage(player, "§eDie Reset-Position wurde geändert"),
                                                i);
                            }
                        } else
                            disablePracticeItem(player);
                        break;
                    case "§aSpieler sind sichtbar":
                        disableHideItem(player);
                        hide = true;
                        break;
                    case "§7Spieler sind versteckt":
                        enableHideItem(player);
                        hide = false;
                        break;
                }
                break;
            }
            default:
                break;
        }
    }

    public void resetItem(Player player) {
        if (practice) {
            player.teleport(pracLoc);
        } else {
            player.teleport(startLocation);
        }
        JumpLeagueServer.sendActionBarMessage(player, "");
        ticks = 0;
        running = false;
        finished = false;
        cpCooldown = 0;
        if (modul == ModulLobby.extraId) {
            currentCp = 0;
        }
    }

    private void menuItem(Player player) {
        Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(), () -> {
            player.openInventory(createMenuInventory(player));
        });
    }

    private void enablePracticeItem(Player player) {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 10);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§aPrac Mode aktiviert");
        item.setItemMeta(meta);
        player.getInventory().setItem(2, item);
        practice = true;
        finished = true;
        pracLoc = startLocation;
        Bukkit.getScheduler().scheduleSyncDelayedTask(JumpLeagueServer.getInstance(), () -> {
            if (practice)
                JumpLeagueServer.sendActionBarMessage(player, "§eResetpunkt: SHIFT + Rechtsklick Prac-Item");
        }, 0);
        Bukkit.getScheduler().scheduleSyncDelayedTask(JumpLeagueServer.getInstance(), () -> {
            if (practice)
                JumpLeagueServer.sendActionBarMessage(player, "§eResetpunkt: SHIFT + Rechtsklick Prac-Item");
        }, 20);
    }

    private void disablePracticeItem(Player player) {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 8);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§7Prac Mode deaktiviert");
        item.setItemMeta(meta);
        player.getInventory().setItem(2, item);
        practice = false;
        finished = true;
    }

    private void enableHideItem(Player player) {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 10);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§aSpieler sind sichtbar");
        item.setItemMeta(meta);
        player.getInventory().setItem(4, item);
        for (Player players : LobbyManager.getInstance().getLobby(1).getAllPlayers()) {
            player.showPlayer(players);
        }
    }

    private void disableHideItem(Player player) {
        ItemStack item = new ItemStack(Material.INK_SACK, 1, (short) 8);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName("§7Spieler sind versteckt");
        item.setItemMeta(meta);
        player.getInventory().setItem(4, item);
        for (Player players : LobbyManager.getInstance().getLobby(1).getAllPlayers()) {
            player.hidePlayer(players);
        }
    }

    @EventHandler
    public void disableInventoryClickingANDInventoryMenu(InventoryClickEvent event) {
        if (event.getWhoClicked().getType() != EntityType.PLAYER)
            return;
        Player player = (Player) event.getWhoClicked();
        if (!player.getUniqueId().toString().equals(playerId))
            return;
        event.setCancelled(true);
        if (event.getClickedInventory() == null)
            return;
        int slot = event.getSlot();
        Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(), () -> {
            switch (event.getView().getTitle()) {
                case "Modul Training":
                    switch (slot) {
                        case 0: {
                            Inventory inv = MainGUI.getInstance().getInventory(player);
                            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> player.openInventory(inv));
                            break;
                        }
                        case 2: {
                            Inventory inv = createDifficultyInventory(player, 0, 0);
                            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> player.openInventory(inv));
                            break;
                        }
                        case 3: {
                            Inventory inv = createDifficultyInventory(player, 1, 0);
                            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> player.openInventory(inv));
                            break;
                        }
                        case 4: {
                            Inventory inv = createDifficultyInventory(player, 2, 0);
                            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> player.openInventory(inv));
                            break;
                        }
                        case 5: {
                            Inventory inv = createDifficultyInventory(player, 3, 0);
                            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> player.openInventory(inv));
                            break;
                        }
                        case 6: {
                            Inventory inv = createExtraInventory(player);
                            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> player.openInventory(inv));
                            break;
                        }
                        case 7: {
                            ItemStack item;
                            if (event.getCurrentItem().getItemMeta().getDisplayName().equals("§r§bRekorde Ranking")) {
                                item = getNetherStar("§r§bAlleinige Rekorde Ranking", getSingleRecordLore(player));
                            } else {
                                item = rekordeRanking(player);
                            }
                            event.getClickedInventory().setItem(7, item);
                            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> {
                                player.openInventory(event.getClickedInventory());
                            });
                            break;
                        }
                        case 8: {
                            ItemStack item;
                            if (event.getCurrentItem().getItemMeta().getDisplayName().equals("§r§bPunkte Ranking")) {
                                item = getNetherStar("§r§bGesamt-Zeit unter 3h", getGesamtZeitLore(player));
                            } else {
                                item = punkteRanking(player);
                            }
                            event.getClickedInventory().setItem(8, item);
                            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> {
                                player.openInventory(event.getClickedInventory());
                            });

                            break;
                        }
                    }
                    break;
                case "Modul auswählen             EASY":
                    modulMenuAction(player, 0, 0, slot, event.getCurrentItem());
                    break;
                case "Modul auswählen           MEDIUM":
                    modulMenuAction(player, Modul.easyAnzahl, 1, slot, event.getCurrentItem());
                    break;
                case "Modul auswählen             HARD":
                    modulMenuAction(player, Modul.easyAnzahl
                            + Modul.mediumAnzahl, 2, slot, event.getCurrentItem());
                    break;
                case "Modul auswählen            ULTRA":
                    modulMenuAction(player, Modul.easyAnzahl
                            + Modul.mediumAnzahl
                            + Modul.hardAnzahl, 3, slot, event.getCurrentItem());
                    break;
                case "JnR auswählen              EXTRA":
                    switch (slot) {
                        case 0:
                            Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> changeModul(player, ModulLobby.extraId));
                            break;

                    }
                    break;
            }
        });
    }

    private void modulMenuAction(Player player, int offset, int difficulty, int slot, ItemStack currentItem) {
        switch (currentItem.getType()) {
            case WOOL:
            case STAINED_CLAY:
                Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> changeModul(player, offset + Integer.parseInt(currentItem.getItemMeta().getDisplayName().substring(4)) - 1));
                break;
            case STAINED_GLASS_PANE:
                if (currentItem.getDurability() == 15) {
                    Bukkit.getScheduler().runTask(JumpLeagueServer.getInstance(), () -> player.openInventory(createDifficultyInventory(player, difficulty, slot % 9)));
                }
                break;
        }
    }

    private Inventory createExtraInventory(Player player) {
        Inventory inv = Bukkit.createInventory(null, 9, "JnR auswählen              EXTRA");
        ArrayList<String> lore = new ArrayList<>();
        DataManager manager = DataManager.getInstance();
        DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
        lore.add("§r§7Persönliche Bestzeit:");
        int latestmoduleHiscore = 0;
        for (int i = 1; i < 10; i++) {
            ChatColor color = ChatColor.GRAY;
            switch (i) {
                case 1:
                case 2:
                case 3:
                    color = ChatColor.GREEN;
                    break;
                case 4:
                case 5:
                case 6:
                    color = ChatColor.YELLOW;
                    break;
                case 7:
                case 8:
                case 9:
                    color = ChatColor.RED;
                    break;
            }
            if (manager.getHighscore(player, ModulLobby.extraId + i) == 0) {
                lore.add("§r" + color + "Modul " + i + "§7: §r§c---");
            } else {
                lore.add("§r" + color + "§7Modul " + i + "§7: §r§7[§6" + manager.getRank(playerId, ModulLobby.extraId + i) + ".§7] §6"
                        + format.format((manager.getHighscore(player, ModulLobby.extraId + i) - latestmoduleHiscore) / 1000d));
            }
            latestmoduleHiscore = manager.getHighscore(player, ModulLobby.extraId + i);
        }
        if (manager.getHighscore(player, ModulLobby.extraId) == 0) {
            lore.add("§r" + ChatColor.AQUA + "Finish  " + "§7: §r§c---");
        } else {
            lore.add("§r" + ChatColor.AQUA + "Finish  " + "§7: §r§7[§6" + manager.getRank(playerId, ModulLobby.extraId) + ".§7] §6"
                    + format.format(manager.getHighscore(player, ModulLobby.extraId) / 1000d));
        }
        lore.add("");
        lore.add("§r§7Bestzeit:");
        if (manager.getRankedIds(player.getUniqueId().toString(), ModulLobby.extraId).isEmpty()) {
            lore.add("§r§c---");
        } else {
            lore.add("§r§6" + format
                    .format(manager.getHighscore(manager.getRankedIds(player.getUniqueId().toString(), ModulLobby.extraId).get(0), ModulLobby.extraId) / 1000d));
            lore.add("§r§7Von:");
            List<String> firsts = manager.getRankedIds(player.getUniqueId().toString(), ModulLobby.extraId);
            firsts.removeIf(id -> manager.getRank(id, ModulLobby.extraId) != 1);
            if (!Objects.equals(playerId, firsts.get(0))) {
                Collections.shuffle(firsts);
                for (int j = 0; j < firsts.size(); j++) {
                    lore.add("§r§6" + manager.getUsername(firsts.get(j)));
                    if (j == 9)
                        break;
                }
            } else {
                lore.add("§r§6" + manager.getUsername(firsts.get(0)));
                firsts.remove(0);
                Collections.shuffle(firsts);
                for (int j = 0; j < firsts.size(); j++) {
                    lore.add("§r§6" + manager.getUsername(firsts.get(j)));
                    if (j == 8)
                        break;
                }
                firsts.add("");
            }

            if ((firsts.size() - 10) > 0) {
                if (firsts.size() - 10 == 1) {
                    lore.add("§r§7und §6" + (firsts.size() - 10) + "§7 weiterer");
                } else
                    lore.add("§r§7und §6" + (firsts.size() - 10) + "§7 weiteren");
            }

        }
        int color = 0;
        String name = ChatColor.WHITE + "Kürzeste Runde";
        if (DataManager.getInstance().getHighscore(player, ModulLobby.extraId) != 0) {
            if (DataManager.getInstance()
                    .getRank(playerId, ModulLobby.extraId) == 1) {
                inv.setItem(0, getWool(color, name, lore, true));
            } else {
                inv.setItem(0, getWool(color, name, lore, false));
            }
        } else {
            inv.setItem(0, getClay(color, name, lore));
        }
        for (int i = 1; i < 9; i++) {
            inv.setItem(i, getGlassPane(1, "§r"));
        }
        return inv;
    }

    private Inventory createMenuInventory(Player player) {
        Inventory inv = Bukkit.createInventory(null, 9, "Modul Training");
        inv.setItem(0, getNavigator("§r§7Navigation", new ArrayList<>()));
        inv.setItem(2, getWool(5, "§r§aEASY", getDifficultyLore(player, 0), false));
        inv.setItem(3, getWool(4, "§r§eMEDIUM", getDifficultyLore(player, 1), false));
        inv.setItem(4, getWool(14, "§r§cHARD", getDifficultyLore(player, 2), false));
        inv.setItem(5, getWool(10, "§r§5ULTRA", getDifficultyLore(player, 3), false));
        ArrayList<String> lore = new ArrayList<>();
        DataManager manager = DataManager.getInstance();
        DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
        lore.add("§r§7Kürzeste Runde:");
        if (manager.getRankedIds(player.getUniqueId().toString(), ModulLobby.extraId).isEmpty()) {
            lore.add("§r§c---");
        } else {
            lore.add("§r§6" + format
                    .format(manager.getHighscore(manager.getRankedIds(player.getUniqueId().toString(), ModulLobby.extraId).get(0), ModulLobby.extraId) / 1000d));
            lore.add("§r§7Von:");
            List<String> firsts = manager.getRankedIds(player.getUniqueId().toString(), ModulLobby.extraId);
            firsts.removeIf(id -> manager.getRank(id, ModulLobby.extraId) != 1);
            if (!Objects.equals(playerId, firsts.get(0))) {
                Collections.shuffle(firsts);
                for (int j = 0; j < firsts.size(); j++) {
                    lore.add("§r" + ChatColor.WHITE + manager.getUsername(firsts.get(j)));
                    if (j == 9)
                        break;
                }
            } else {
                lore.add("§r" + ChatColor.WHITE + manager.getUsername(firsts.get(0)));
                firsts.remove(0);
                Collections.shuffle(firsts);
                for (int j = 0; j < firsts.size(); j++) {
                    lore.add("§r" + ChatColor.WHITE + manager.getUsername(firsts.get(j)));
                    if (j == 8)
                        break;
                }
                firsts.add("");
            }

            if ((firsts.size() - 10) > 0) {
                if (firsts.size() - 10 == 1) {
                    lore.add("§r§7und §6" + (firsts.size() - 10) + "§7 weiterer");
                } else
                    lore.add("§r§7und §6" + (firsts.size() - 10) + "§7 weiteren");
            }

        }
        inv.setItem(6, getWool(0, "§r" + ChatColor.WHITE + "EXTRA", lore, false));
        inv.setItem(7, rekordeRanking(player));
        inv.setItem(8, punkteRanking(player));
        return inv;
    }

    private ItemStack getNetherStar(String name, List<String> lore) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;

    }

    private ItemStack rekordeRanking(Player player) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§r§bRekorde Ranking");
        List<String> lore = new ArrayList<>();
        DataManager manager = DataManager.getInstance();
        List<String> ids = manager.getIds();
        Collections.swap(ids, 0, ids.indexOf(player.getUniqueId().toString()));
        for (String id : ids.stream().sorted(Comparator.comparingInt(manager::getRecordsAll))
                .collect(Collectors.toList())) {
            lore.add("§r§6" + manager.getRecordsAll(id) + " " + ChatColor.WHITE
                    + manager.getUsername(id));
        }

        Collections.reverse(lore);
        if (lore.size() > 10) {
            lore.subList(10, lore.size()).clear();
        }
        lore.add("");
        lore.add(ChatColor.GRAY + "Deine Rekorde: " + ChatColor.GOLD + manager.getRecordsAll(playerId));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack punkteRanking(Player player) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§r§bPunkte Ranking");
        List<String> lore = new ArrayList<>();
        DataManager manager = DataManager.getInstance();
        List<String> ids = manager.getIds();
        Collections.swap(ids, 0, ids.indexOf(player.getUniqueId().toString()));
        for (String id : ids.stream().sorted(Comparator.comparingInt(id -> manager.getPunkte(id)))
                .collect(Collectors.toList())) {
            int playerpoints = manager.getPunkte(id);
            String color = "  ";
            if (playerpoints < 2000) {
                color = "§a";
            } else if (playerpoints < 4000) {
                color = "§e";
            } else if (playerpoints < 6000) {
                color = "§c";
            } else if (playerpoints < 8000) {
                color = "§5";
            } else if (playerpoints < 10000) {
                color = "§6";
            } else {
                color = "§b";
            }
            lore.add("§r" + color + playerpoints + " " + ChatColor.WHITE + manager.getUsername(id));
        }
        Collections.reverse(lore);
        if (lore.size() > 10) {
            lore.subList(10, lore.size()).clear();
        }
        lore.add("");
        lore.add(ChatColor.GRAY + "Deine Punkte: " + ChatColor.GOLD + manager.getPunkte(playerId));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private List<String> getSingleRecordLore(Player player) {
        List<String> lore = new ArrayList<>();
        int[] gesamtsingles = new int[5];
        DataManager manager = DataManager.getInstance();
        List<String> ids = manager.getIds();
        ids.removeIf(id -> manager.getRecordsSingleAll(id) == 0);
        Collections.swap(ids, 0, ids.indexOf(player.getUniqueId().toString()));
        for (String id : ids.stream()
                .sorted(Comparator.comparingInt(manager::getRecordsSingleAll))
                .collect(Collectors.toList())) {
            lore.add("§r" + "§6" + manager.getRecordsSingleAll(id) + " §7[§a"
                    + manager.getRecordsSingleEasy(id) + "§7|§e"
                    + manager.getRecordsSingleMedium(id) + "§7|§c"
                    + manager.getRecordsSingleHard(id) + "§7|§5"
                    + manager.getRecordsSingleUltra(id) + "§7] " + ChatColor.WHITE
                    + manager.getUsername(id));

            gesamtsingles[0] += manager.getRecordsSingleEasy(id);
            gesamtsingles[1] += manager.getRecordsSingleMedium(id);
            gesamtsingles[2] += manager.getRecordsSingleHard(id);
            gesamtsingles[3] += manager.getRecordsSingleUltra(id);
            gesamtsingles[4] += manager.getRecordsSingleAll(id);
        }

        Collections.reverse(lore);
        lore.add(" ");
        lore.add("§r§7Insgesamt:");
        lore.add("§r" + "§6" + gesamtsingles[4] + " §7[§a" + gesamtsingles[0] + "§7|§e" + gesamtsingles[1] + "§7|§c"
                + gesamtsingles[2] + "§7|§5" + gesamtsingles[3] + "§7]");
        return lore;
    }

    private List<String> getGesamtZeitLore(Player player) {
        List<String> lore = new ArrayList<>();
        DataManager manager = DataManager.getInstance();
        List<String> ids = manager.getIds();
        Collections.swap(ids, 0, ids.indexOf(player.getUniqueId().toString()));
        ids.removeIf(id -> manager.getTimesAll(id) == 0);
        ids.removeIf(id -> manager.getTimesAll(id) >= 10800000);
        for (String id : ids.stream().sorted(Comparator.comparingInt(id -> manager.getTimesAll(id)))
                .collect(Collectors.toList())) {
            DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
            String timeString = format.format(manager.getTimesAll(id) / 1000d);
            String bestzeit = "";
            if (Integer.parseInt(timeString.split("\\.")[0]) / 3600 != 0) {
                bestzeit += Integer.parseInt(timeString.split("\\.")[0]) / 3600 + ":";
                if ((Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 < 10)
                    bestzeit += "0";
            }
            bestzeit += (Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 + ":";
            if (Integer.parseInt(timeString.split("\\.")[0]) % 60 < 10)
                bestzeit += "0";
            bestzeit += Integer.parseInt(timeString.split("\\.")[0]) % 60 + ".";
            bestzeit += timeString.split("\\.")[1];
            lore.add("§r§6" + bestzeit + " " + ChatColor.WHITE + manager.getUsername(id));
        }

        if (lore.size() > 10) {
            lore.subList(10, lore.size()).clear();
        }
        lore.add("");
        ids = manager.getIds();
        List<String> timelist = ids.stream()
                .sorted(Comparator.comparingInt(id -> manager.getTimesAll(id)))
                .collect(Collectors.toList());
        timelist.removeIf(id -> manager.getTimesAll(id) == 0);

        int time = manager.getTimesAll(playerId);

        int tbesttime = 0;
        for (int i = 0; i < Modul.modulAnzahl; i++) {
            if (manager.getRankedIds(player.getUniqueId().toString(), i).isEmpty()) {
                tbesttime = 0;
                break;
            }
            String id = manager.getRankedIds(player.getUniqueId().toString(), i).get(0);
            tbesttime += manager.getHighscore(id, i);
        }

        if (tbesttime == 0) {
            lore.add(ChatColor.GRAY + "Möglich: §c---");
        } else {
            DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
            String timeString = format.format(tbesttime / 1000d);
            String bestzeit = ChatColor.GRAY + "Möglich: " + ChatColor.GOLD;
            if (Integer.parseInt(timeString.split("\\.")[0]) / 3600 != 0) {
                bestzeit += Integer.parseInt(timeString.split("\\.")[0]) / 3600 + ":";
                if ((Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 < 10)
                    bestzeit += "0";
            }
            bestzeit += (Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 + ":";
            if (Integer.parseInt(timeString.split("\\.")[0]) % 60 < 10)
                bestzeit += "0";
            bestzeit += Integer.parseInt(timeString.split("\\.")[0]) % 60 + ".";
            bestzeit += timeString.split("\\.")[1];
            lore.add(bestzeit);
        }

        lore.add("");

        if (time == 0) {
            lore.add(ChatColor.GRAY + "Deine Bestzeit: §c---");
        } else {
            DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
            String timeString = format.format(time / 1000d);
            String bestzeit = ChatColor.GRAY + "Deine Bestzeit: " + ChatColor.GOLD;
            if (Integer.parseInt(timeString.split("\\.")[0]) / 3600 != 0) {
                bestzeit += Integer.parseInt(timeString.split("\\.")[0]) / 3600 + ":";
                if ((Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 < 10)
                    bestzeit += "0";
            }
            bestzeit += (Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 + ":";
            if (Integer.parseInt(timeString.split("\\.")[0]) % 60 < 10)
                bestzeit += "0";
            bestzeit += Integer.parseInt(timeString.split("\\.")[0]) % 60 + ".";
            bestzeit += timeString.split("\\.")[1];
            lore.add(bestzeit);
        }
        return lore;
    }

    private List<String> getDifficultyLore(Player player, int d) {
        List<String> lore = new ArrayList<>();
        DataManager manager = DataManager.getInstance();
        List<String> ids = manager.getIds();
        Collections.swap(ids, 0, ids.indexOf(player.getUniqueId().toString()));
        for (String id : ids.stream().sorted(Comparator.comparingInt(id -> manager.getRecords(id, d)))
                .collect(Collectors.toList())) {
            lore.add("§r§6" + manager.getRecords(id, d) + " " + ChatColor.WHITE
                    + manager.getUsername(id));
        }

        Collections.reverse(lore);
        if (lore.size() > 3) {
            lore.subList(3, lore.size()).clear();
        }
        lore.add("");

        List<String> timelist = ids.stream()
                .sorted(Comparator.comparingInt(id -> manager.getTimes(id, d)))
                .collect(Collectors.toList());
        timelist.removeIf(id -> manager.getTimes(id, d) == 0);
        int besttime = 0;

        if (!timelist.isEmpty()) {
            besttime = manager.getTimes(timelist.get(0), d);
        }
        int time = manager.getTimes(playerId, d);

        int tbesttime = 0;
        int begin = 0;
        int end = 0;
        switch (d) {
            case 0:
                begin = 0;
                end = Modul.easyAnzahl;
                break;
            case 1:
                begin = Modul.easyAnzahl;
                end = Modul.easyAnzahl + Modul.mediumAnzahl;
                break;
            case 2:
                begin = Modul.easyAnzahl + Modul.mediumAnzahl;
                end = Modul.easyAnzahl + Modul.mediumAnzahl + Modul.hardAnzahl;
                break;
            case 3:
                begin = Modul.easyAnzahl + Modul.mediumAnzahl + Modul.hardAnzahl;
                end = Modul.modulAnzahl;
                break;
        }
        for (int i = begin; i < end; i++) {
            if (manager.getRankedIds(player.getUniqueId().toString(), i).isEmpty()) {
                tbesttime = 0;
                break;
            }
            String id = manager.getRankedIds(player.getUniqueId().toString(), i).get(0);
            tbesttime += manager.getHighscore(id, i);
        }

        if (tbesttime == 0) {
            lore.add(ChatColor.GRAY + "Möglich: §c---");
        } else {
            DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
            String timeString = format.format(tbesttime / 1000d);
            String bestzeit = ChatColor.GRAY + "Möglich: " + ChatColor.GOLD;
            if (Integer.parseInt(timeString.split("\\.")[0]) / 3600 != 0) {
                bestzeit += Integer.parseInt(timeString.split("\\.")[0]) / 3600 + ":";
                if ((Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 < 10)
                    bestzeit += "0";
            }
            bestzeit += (Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 + ":";
            if (Integer.parseInt(timeString.split("\\.")[0]) % 60 < 10)
                bestzeit += "0";
            bestzeit += Integer.parseInt(timeString.split("\\.")[0]) % 60 + ".";
            bestzeit += timeString.split("\\.")[1];
            lore.add(bestzeit);
        }

        if (besttime == 0) {
            lore.add(ChatColor.GRAY + "Bestzeit: §c---");
        } else {
            DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
            String timeString = format.format(besttime / 1000d);
            String bestzeit = ChatColor.GRAY + "Bestzeit: " + ChatColor.GOLD;
            if (Integer.parseInt(timeString.split("\\.")[0]) / 3600 != 0) {
                bestzeit += Integer.parseInt(timeString.split("\\.")[0]) / 3600 + ":";
                if ((Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 < 10)
                    bestzeit += "0";
            }
            bestzeit += (Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 + ":";
            if (Integer.parseInt(timeString.split("\\.")[0]) % 60 < 10)
                bestzeit += "0";
            bestzeit += Integer.parseInt(timeString.split("\\.")[0]) % 60 + ".";
            bestzeit += timeString.split("\\.")[1];
            lore.add(bestzeit);
        }
        if (!timelist.isEmpty()) {
            lore.add(ChatColor.GRAY + "Von: " + ChatColor.WHITE + manager.getUsername(timelist.get(0)));
        }
        lore.add("");

        if (time == 0) {
            lore.add(ChatColor.GRAY + "Deine Bestzeit: §c---");
        } else {
            DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
            String timeString = format.format(time / 1000d);
            String bestzeit = ChatColor.GRAY + "Deine Bestzeit: " + ChatColor.GOLD;
            if (Integer.parseInt(timeString.split("\\.")[0]) / 3600 != 0) {
                bestzeit += Integer.parseInt(timeString.split("\\.")[0]) / 3600 + ":";
                if ((Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 < 10)
                    bestzeit += "0";
            }
            bestzeit += (Integer.parseInt(timeString.split("\\.")[0]) % 3600) / 60 + ":";
            if (Integer.parseInt(timeString.split("\\.")[0]) % 60 < 10)
                bestzeit += "0";
            bestzeit += Integer.parseInt(timeString.split("\\.")[0]) % 60 + ".";
            bestzeit += timeString.split("\\.")[1];
            lore.add(bestzeit);
        }
        lore.add(ChatColor.GRAY + "Deine Rekorde: " + ChatColor.GOLD + manager.getRecords(playerId, d));

        return lore;
    }

    private Inventory createDifficultyInventory(Player player, int difficulty, int page) {
        int color;
        String difficultyName;
        String title;
        int gesamtAnzahl;
        int anzahl = 45;
        int seiten;
        int ver;
        switch (difficulty) {
            case 0:
                color = 5;
                difficultyName = "§aEASY";
                title = "             " + difficultyName.substring(2);
                gesamtAnzahl = Modul.easyAnzahl;
                ver = 0;
                break;
            case 1:
                color = 4;
                difficultyName = "§eMEDIUM";
                title = "           " + difficultyName.substring(2);
                gesamtAnzahl = Modul.mediumAnzahl;
                ver = Modul.easyAnzahl;
                break;
            case 2:
                color = 14;
                difficultyName = "§cHARD";
                title = "             " + difficultyName.substring(2);
                gesamtAnzahl = Modul.hardAnzahl;
                ver = Modul.easyAnzahl + Modul.mediumAnzahl;
                break;
            case 3:
                color = 10;
                difficultyName = "§5ULTRA";
                title = "            " + difficultyName.substring(2);
                gesamtAnzahl = Modul.ultraAnzahl;
                ver = Modul.easyAnzahl + Modul.mediumAnzahl + Modul.hardAnzahl;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + difficulty);
        }
        // noinspection ConstantConditions
        if (gesamtAnzahl / 45 == page)
            anzahl = gesamtAnzahl % 45;
        // noinspection ConstantConditions
        seiten = (gesamtAnzahl / 45);
        // noinspection ConstantConditions
        if (gesamtAnzahl % 45 != 0)
            seiten++;

        Inventory inv = Bukkit.createInventory(null, 54, "Modul auswählen" + title);
        DataManager manager = DataManager.getInstance();
        for (int i = 0; i < anzahl; i++) {
            int modulNr = i + ver + 45 * page;
            DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
            String name = "§r" + difficultyName.substring(0, 2) + (i + 1 + 45 * page);
            List<String> lore = new ArrayList<>();
            lore.add("§r§7Persönliche Bestzeit:");
            if (manager.getHighscore(player, modulNr) == 0) {
                lore.add("§r§c---");
            } else {
                lore.add("§r§7[§6" + manager.getRank(playerId, modulNr) + ".§7] §6"
                        + format.format(manager.getHighscore(player, modulNr) / 1000d));
            }
            lore.add("");
            lore.add("§r§7Bestzeit:");
            if (manager.getRankedIds(player.getUniqueId().toString(), modulNr).isEmpty()) {
                lore.add("§r§c---");
            } else {
                lore.add("§r§6" + format
                        .format(manager.getHighscore(manager.getRankedIds(player.getUniqueId().toString(), modulNr).get(0), modulNr) / 1000d));
                lore.add("§r§7Von:");
                List<String> firsts = manager.getRankedIds(player.getUniqueId().toString(), modulNr);
                firsts.removeIf(id -> manager.getRank(id, modulNr) != 1);
                if (!Objects.equals(playerId, firsts.get(0))) {
                    Collections.shuffle(firsts);
                    for (int j = 0; j < firsts.size(); j++) {
                        lore.add("§r§6" + manager.getUsername(firsts.get(j)));
                        if (j == 9)
                            break;
                    }
                } else {
                    lore.add("§r§6" + manager.getUsername(firsts.get(0)));
                    firsts.remove(0);
                    Collections.shuffle(firsts);
                    for (int j = 0; j < firsts.size(); j++) {
                        lore.add("§r§6" + manager.getUsername(firsts.get(j)));
                        if (j == 8)
                            break;
                    }
                    firsts.add("");
                }

                if ((firsts.size() - 10) > 0) {
                    if (firsts.size() - 10 == 1) {
                        lore.add("§r§7und §6" + (firsts.size() - 10) + "§7 weiterer");
                    } else
                        lore.add("§r§7und §6" + (firsts.size() - 10) + "§7 weiteren");
                }

            }

            if (DataManager.getInstance().getHighscore(player, modulNr) != 0) {
                if (DataManager.getInstance()
                        .getRank(playerId, modulNr) == 1) {
                    inv.setItem(i, getWool(color, name, lore, true));
                } else {
                    inv.setItem(i, getWool(color, name, lore, false));
                }
            } else {
                inv.setItem(i, getClay(color, name, lore));
            }
        }

        for (int i = anzahl; i < 54; i++) {
            inv.setItem(i, getGlassPane(color, "§r"));
        }

        for (int i = 0; i < seiten; i++) {
            int pageColor = 15;
            if (page == i)
                pageColor = 0;
            inv.setItem(i + 45, getGlassPane(pageColor, "§r§7Seite " + (i + 1)));
        }

        return inv;
    }

    private ItemStack getWool(int color, String name, List<String> lore, boolean enchantment) {
        ItemStack item = new ItemStack(Material.WOOL, 1, (short) color);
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

    private ItemStack getClay(int color, String name, List<String> lore) {
        ItemStack item = new ItemStack(Material.STAINED_CLAY, 1, (short) color);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName(name);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack getGlassPane(int color, String name) {
        ItemStack item = new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) color);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack getNavigator(String name, List<String> lore) {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();
        assert meta != null;
        meta.setDisplayName(name);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onMovementTick(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!player.getUniqueId().toString().equals(playerId))
            return;
        if (finished || practice)
            return;
        if (!running) {
            if (event.getFrom().distance(event.getTo()) != 0) {
                running = true;
            } else
                return;
        }

        ticks++;
    /*
        switch (ticks) {
            case 1:
            case 2:
            case 3: player.sendMessage(event.getFrom().getX() + " " + event.getFrom().getY() + " " + event.getFrom().getZ());
                player.sendMessage(event.getTo().getX() + " " + event.getTo().getY() + " " + event.getTo().getZ());
                break;
        }

     */

        if (ticks == 1) {
            player.playSound(player.getLocation(), Sound.NOTE_PLING, 1000, 1);
        }
        String time = getTime(ticks - 1);
        if (cpCooldown == 0) {
            JumpLeagueServer.sendActionBarMessage(player, time);
        }

        // Paket Loss Check
        if (ticks > 1) {
            if (LastLoc.distance(event.getFrom()) != 0) {
                finished = true;
                resetItem(player);
            }
        }
        LastLoc = event.getTo();

        if (modul == ModulLobby.extraId) {
            if (cpCooldown > 0) cpCooldown--;

            if (currentCp < 9) {
                if (Math.abs(event.getTo().getX() - checkpoints[currentCp].getX() - 0.5) <= 0.675
                        && Math.abs(event.getTo().getY() - checkpoints[currentCp].getY()) <= 0.25
                        && Math.abs(event.getTo().getZ() - checkpoints[currentCp].getZ() - 0.5) <= 0.675) {
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1000, 1);
                    cpHighscores[currentCp] = (ticks - 1) * 50;
                    int oldHighscore = DataManager.getInstance().getHighscore(player, modul + currentCp + 1);
                    if (oldHighscore != 0) {
                        cpCooldown = 20;
                        if (cpHighscores[currentCp] > oldHighscore) {
                            JumpLeagueServer.sendActionBarMessage(player, getTime(ChatColor.RED + "+", String.valueOf(cpHighscores[currentCp] - oldHighscore)));
                        } else if (cpHighscores[currentCp] == oldHighscore) {
                            JumpLeagueServer.sendActionBarMessage(player, ChatColor.GRAY + "0.000");
                        } else if (cpHighscores[currentCp] < oldHighscore) {
                            JumpLeagueServer.sendActionBarMessage(player, getTime(ChatColor.GREEN + "-", String.valueOf(oldHighscore - cpHighscores[currentCp])));
                        }
                    }
                    currentCp++;
                }
                return;
            }
        }
        //Checkpoint
        if (Math.abs(event.getTo().getX() - zielLocation.getX() - 0.5) <= 0.675
                && Math.abs(event.getTo().getY() - zielLocation.getY()) <= 0.25
                && Math.abs(event.getTo().getZ() - zielLocation.getZ() - 0.5) <= 0.675) {

            reachedCheckpoint(player, time);

        }
    }

    private void reachedCheckpoint(Player player, String time) {
        if (modul == ModulLobby.extraId) {
            player.sendMessage("§aDu hast die Runde in " + time + " Sekunden §ageschafft");
        } else {
            player.sendMessage("§aDu hast das Modul in " + time + " Sekunden §ageschafft");
        }
        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1000, 1);
        running = false;
        finished = true;
        int highscore = (ticks - 1) * 50;
        int lastHighscore = DataManager.getInstance().getHighscore(player, modul);
        if (lastHighscore == 0 || highscore < lastHighscore) {
            Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(), () -> {
                newHighscore(player, highscore);
            });
        }
    }

    private void newHighscore(Player player, int highscore) {
        DataManager.getInstance().setHighscore(player, modul, highscore);
        if (modul == ModulLobby.extraId) {
            for (int i = 0; i < cpHighscores.length; i++) {
                DataManager.getInstance().setHighscore(player, modul + 1 + i, cpHighscores[i]);
            }
        }
        DataManager.getInstance().updateRankedIds();
        for (ModulLobbyPlayerSession session : modulLobby.getSessions()) {
            session.getScoreboard().update();
        }
        player.sendMessage("§aDu hast einen neuen §eHighscore §aaufgestellt!");
        player.playSound(player.getLocation(), Sound.FIREWORK_BLAST, 1000, 1);
        // Wenn 1.
        if (highscore < DataManager.getInstance().getSecondBestHighscore(modul)) {
            newHighscoreFirst(player);
        }
        DataManager.getInstance().updateModulLobbyData();
    }

    private void newHighscoreFirst(Player player) {
        DataManager dataManager = DataManager.getInstance();
        String diff;
        int ver = 0;
        ChatColor color;
        if (modul < Modul.easyAnzahl) {
            diff = "§aEASY ";
            color = ChatColor.GREEN;
        } else if (modul < Modul.easyAnzahl + Modul.mediumAnzahl) {
            diff = "§eMEDIUM ";
            ver = Modul.easyAnzahl;
            color = ChatColor.YELLOW;
        } else if (modul < Modul.easyAnzahl + Modul.mediumAnzahl
                + Modul.hardAnzahl) {
            diff = "§cHARD ";
            ver = Modul.easyAnzahl + Modul.mediumAnzahl;
            color = ChatColor.RED;
        } else {
            diff = "§5ULTRA ";
            ver = Modul.easyAnzahl + Modul.mediumAnzahl + Modul.hardAnzahl;
            color = ChatColor.DARK_PURPLE;
        }
        DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
        String beatennames = "";
        String discordbeatenNames = "";
        List<String> beatenIdList = new ArrayList<>();
        for (String id : dataManager.getRankedIds(player.getUniqueId().toString(), modul)) {
            if (dataManager.getHighscore(id, modul) == dataManager.getSecondBestHighscore(modul)) {
                beatenIdList.add(id);
            }
        }
        for (int i = 0; i < beatenIdList.size(); i++) {
            if (i > 0) {
                if (i != beatenIdList.size() - 1) {
                    beatennames += "§a, ";
                    discordbeatenNames += "**,** ";
                } else {
                    beatennames += " §aund ";
                    discordbeatenNames += " **und** ";
                }
            }
            beatennames += "§b" + dataManager.getUsername(beatenIdList.get(i));
            discordbeatenNames += dataManager.getUsername(beatenIdList.get(i));
        }
        String modulName;
        String title;
        if (modul == ModulLobby.extraId) {
            modulName = "der " + ChatColor.GOLD + "kürzesten Runde";
            color = ChatColor.WHITE;
            title = "KÜRZESTE RUNDE";
        } else {
            modulName = diff + (modul + 1 - ver);
            title = modulName.substring(2);
        }
        String breakMessage;
        String discordMessage;
        if (beatenIdList.isEmpty()) {
            breakMessage = "§b" + dataManager.getUsername(player) +
                    " §ahat bei "
                    + modulName +
                    " §aeine Zeit von §e"
                    + format.format(
                    (dataManager.getHighscore(player, modul)) / 1000d)
                    + " §aaufgestellt";
            discordMessage = "**" + dataManager.getUsername(player) +
                    "** hat eine Zeit von **"
                    + format.format(
                    (dataManager.getHighscore(player, modul)) / 1000d)
                    + "** aufgestellt";
        } else {
            breakMessage = "§b" + dataManager.getUsername(player) +
                    " §ahat den Rekord bei "
                    + modulName +
                    " §avon " + ChatColor.AQUA + beatennames + " §aum §e"
                    + format.format(
                    (dataManager.getSecondBestHighscore(modul)
                            - dataManager.getHighscore(player, modul)) / 1000d)
                    + " §ageschlagen";
            discordMessage = "**" + dataManager.getUsername(player) +
                    "** hat den Rekord von **" + discordbeatenNames + "** um **"
                    + format.format(
                    (dataManager.getSecondBestHighscore(modul)
                            - dataManager.getHighscore(player, modul)) / 1000d)
                    + "** geschlagen";
        }
        for (Player players : LobbyManager.getInstance().getLobby(1).getAllPlayers()) {
            players.sendMessage(breakMessage);
            players.playSound(players.getLocation(), Sound.FIREWORK_LARGE_BLAST2, 1000, 1);
        }
        discordWebhook(discordMessage, title, color);
        for (String id : beatenIdList) {
            Player players = Bukkit.getPlayer(UUID.fromString(id));
            String breakmsg = "§b" + dataManager.getUsername(player) +
                    " §chat deinen Rekord bei "
                    + modulName +
                    " §cum §e"
                    + format.format(
                    (dataManager.getHighscore(id, modul)
                            - dataManager.getHighscore(player, modul)) / 1000d)
                    + " §cgeschlagen";
            if (players != null) {
                players.sendMessage(breakmsg);
            } else {
                DataManager.getInstance().setBreakMessage(id, breakmsg);
            }
        }
    }


    private String getTime(int ticks) {
        String time = String.valueOf((ticks) * 50);
        if (time.length() == 1)
            time = "000" + time;
        if (time.length() == 2)
            time = "00" + time;
        if (time.length() == 3)
            time = "0" + time;
        time = ChatColor.YELLOW + time.substring(0, time.length() - 3) + "." + time.substring(time.length() - 3);
        return time;
    }

    private String getTime(String color, String time) {
        if (time.length() == 1)
            time = "000" + time;
        if (time.length() == 2)
            time = "00" + time;
        if (time.length() == 3)
            time = "0" + time;
        time = color + time.substring(0, time.length() - 3) + "." + time.substring(time.length() - 3);
        return time;
    }

    private void discordWebhook(String message, String title, ChatColor chatColor) {
        int color;
        switch (chatColor) {
            case GREEN:
                color = Integer.parseInt("55FF55", 16);
                break;
            case YELLOW:
                color = Integer.parseInt("FFFF55", 16);
                break;
            case RED:
                color = Integer.parseInt("FF5555", 16);
                break;
            case DARK_PURPLE:
                color = Integer.parseInt("AA00AA", 16);
                break;
            case WHITE:
                color = Integer.parseInt("FFFFFF", 16);
                break;
            default:
                color = Integer.parseInt("000000", 16);
                break;
        }
        try {
            HttpsURLConnection connection = (HttpsURLConnection) new URL("https://discord.com/api/webhooks/1370467885427851349/FxfJ-X4BjLH6FHaOdt0tbhOnFzZAXrtsM-PncytAM1LvwWGBykiIZGLP0c83BqnX_VzX").openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (X11; U; Linux i686) Gecko/20071127 Firefox/2.0.0.11");
            connection.setDoOutput(true);
            try (final OutputStream outputStream = connection.getOutputStream()) {
                // Handle backslashes.
                String preparedCommand = message.replaceAll("\\\\", "");
                if (preparedCommand.endsWith(" *"))
                    preparedCommand = preparedCommand.substring(0, preparedCommand.length() - 2) + "*";

                outputStream.write(("{\n" +
                        "  \"embeds\": [\n" +
                        "    {\n" +
                        "      \"title\": \"" + title + "\",\n" +
                        "      \"description\": \"" + preparedCommand + "  :tada:" + "\",\n" +
                        "      \"color\": " + color + "\n" +
                        "    }\n" +
                        "  ]\n" +
                        "}").getBytes(StandardCharsets.UTF_8));
            }
            connection.getInputStream();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean getHide() {
        return hide;
    }

    public String getPlayerId() {
        return playerId;
    }

    public ModulScoreboard getScoreboard() {
        return scoreboard;
    }

    public int getModul() {
        return modul;
    }
}
