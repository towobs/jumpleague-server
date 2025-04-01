package de.tobs.jumpleague.commands;


import com.sk89q.worldedit.extent.clipboard.Clipboard;
import de.tobs.jumpleague.ChestLoot;
import de.tobs.jumpleague.JumpLeagueModule;
import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.PlayerDataManager;
import de.tobs.jumpleague.fawe.FaweManager;
import de.tobs.jumpleague.lobbys.Lobby;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JnrPhase;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.PreGamePhase;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobby;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobbyPlayerSession;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.DisplaySlot;

import java.io.File;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * Dev Commands mit /jl
 */
public class JLCommand implements CommandExecutor {

    /**
     * Definition der Commands
     *
     * @param sender Sender des Commands
     * @param cmd    ka
     * @param label  ka
     * @param args   Argumente
     * @return ob erfolgreich
     */
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Commands nur fuer Spieler
        if (!(sender instanceof Player))
            return false;
        Player player = (Player) sender;
        // jl Command
        if (!cmd.getName().equalsIgnoreCase("jl"))
            return false;
        // Unterscheidung nach Command Laenge
        switch (args.length) {
            case 1:
                if (Objects.equals(args[0], "hub")) {
                    JumpLeagueServer.getInstance().getLobbyManager().changeLobby(player, 0);
                } else if (Objects.equals(args[0], "chunk")) {
                    JumpLeagueServer.getInstance().getWorld().save();
                JumpLeagueServer.getInstance().getWorld().loadChunk(-100,-100);
            } else if (Objects.equals(args[0], "ram")) {
                JumpLeagueServer.printRam();
            } else if (Objects.equals(args[0], "tps")) {
                    StringBuilder sb = new StringBuilder( ChatColor.GOLD + "TPS from last 1m, 5m, 15m: " );
                    for ( double tps : MinecraftServer.getServer().recentTps )
                    {
                        sb.append( tps );
                        sb.append( ", " );
                    }
                    sender.sendMessage( sb.substring( 0, sb.length() - 2 ) );
            } else if (Objects.equals(args[0], "saveconfig")) {
                    player.sendMessage("Speichere Config...");
                    JumpLeagueServer.getInstance().saveConfig();
                    player.sendMessage("Config gespeichert!");
                } else if (Objects.equals(args[0], "test")) {
                    Bukkit.getScheduler().runTaskAsynchronously(JumpLeagueServer.getInstance(),() ->{
                        Instant start = Instant.now();
                        //JumpLeagueModule.buildModules(JumpLeagueServer.getInstance().getWorld().getSpawnLocation(), 3,3,3,1,1,200,player);
                        Instant end = Instant.now();
                        System.out.println(Duration.between(start, end));
                            });
                } else if (Objects.equals(args[0], "modul")) {
                    JumpLeagueServer.getInstance().getLobbyManager().changeLobby(player, 1);
                }else if (Objects.equals(args[0], "paste")) {
                    FaweManager.loadAndPaste(new File(JumpLeagueModule.modulSaveFile, "27.schematic"),player.getLocation());
                }  else if (Objects.equals(args[0], "jl")) {
                    JumpLeagueServer.getInstance().getLobbyManager().createLobby(2);
                    JumpLeagueServer.getInstance().getLobbyManager().changeLobby(player, 2);
                } else if (Objects.equals(args[0], "playerdata")) {
                    JumpLeagueServer.getInstance().getPlayerDataManager()
                            .printPlayersData(player.getUniqueId().toString());
                } else if (Objects.equals(args[0], "highscoresound")) {
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1000, 1);
                    player.playSound(player.getLocation(), Sound.FIREWORK_BLAST, 1000, 1);
                } else if (Objects.equals(args[0], "firstsound")) {
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1000, 1);
                    player.playSound(player.getLocation(), Sound.FIREWORK_LARGE_BLAST2, 1000, 1);
                } else if (Objects.equals(args[0], "start")) {
                    Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                            .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
                    switch (lobby.getLobbyType()) {
                        case MAIN:
                        case MODUL:
                            return true;
                        case JL:
                            JumpLeagueLobby jllobby = (JumpLeagueLobby) lobby;
                            if (jllobby.isInPhase(PreGamePhase.class)) {
                                jllobby.nextPhase();
                            }
                            return true;
                    }
                } else if (Objects.equals(args[0], "stop")) {
                    Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                            .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
                    switch (lobby.getLobbyType()) {
                        case MAIN:
                        case MODUL:
                            return true;
                        case JL:
                            JumpLeagueLobby jllobby = (JumpLeagueLobby) lobby;
                            if (jllobby.isInPhase(JnrPhase.class)) {
                                ((JnrPhase) jllobby.getCurrentPhase()).setPvp(false);
                                jllobby.nextPhase();
                            }
                            return true;
                    }
                }else if (Objects.equals(args[0], "schematicsave")){
                    for (int modulNummer = 0; modulNummer < JumpLeagueModule.modulAnzahl; modulNummer++) {
                        String diffFile;
                        if (modulNummer < JumpLeagueModule.easyAnzahl) {
                            diffFile = "Easy/" + (modulNummer+ 1);
                        } else if (modulNummer < JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl) {
                            diffFile = "Medium/" + (modulNummer + 1 - JumpLeagueModule.easyAnzahl);
                        } else if (modulNummer < JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl + JumpLeagueModule.hardAnzahl) {
                            diffFile = "Hard/" + (modulNummer + 1 - JumpLeagueModule.easyAnzahl - JumpLeagueModule.mediumAnzahl);
                        } else {
                            diffFile = "Ultra/" + (modulNummer + 1 - JumpLeagueModule.easyAnzahl - JumpLeagueModule.mediumAnzahl - JumpLeagueModule.hardAnzahl);
                        }

                        File modulFile = new File(Bukkit.getWorldContainer(), "plugins/JumpLeagueServer/schematics/" + diffFile + ".schematic");

                        Clipboard clipboard= FaweManager.loadClipboard(new File(JumpLeagueModule.modulSaveFile, diffFile + ".schematic"),JumpLeagueServer.getInstance().getWorld());

                        com.sk89q.worldedit.BlockVector origin = new com.sk89q.worldedit.BlockVector(JumpLeagueServer.getInstance().getWorld().getSpawnLocation().getBlockX()+100*modulNummer,
                                JumpLeagueServer.getInstance().getWorld().getSpawnLocation().getBlockY(),
                                JumpLeagueServer.getInstance().getWorld().getSpawnLocation().getBlockZ()).toBlockVector();

                        com.sk89q.worldedit.BlockVector offset =origin.subtract(clipboard.getOrigin()).toBlockVector();

                        com.sk89q.worldedit.BlockVector min = clipboard.getMinimumPoint().add(offset).toBlockVector();
                        com.sk89q.worldedit.BlockVector max = clipboard.getMaximumPoint().add(offset).toBlockVector();
                        FaweManager.saveSchem(min,max,modulFile,JumpLeagueServer.getInstance().getWorld(),origin);
                    }
                } else sender.sendMessage("/jl help");
                return true;
            case 2:
                if (Objects.equals(args[0], "loot")) {
                    Inventory[][] lootchests =ChestLoot.getChests(3,3,3,1,1);
                    Inventory inv = Bukkit.createInventory(null, 54, "Demo Loot");
                    for (int i = 0; i < 10; i++) {
                        for (ItemStack content : lootchests[0][i].getContents()) {
                            if(content!=null) inv.addItem(content);
                        }
                    }
                    player.openInventory(inv);
                    return true;
                }
            case 3:
                if (Objects.equals(args[0], "modulchange")) {
                    String spielerid = null;
                    String modulname = player.getScoreboard().getObjective(DisplaySlot.SIDEBAR).getDisplayName();
                    String diff = modulname.split(" ")[0].substring(2);
                    String nummer = modulname.split(" ")[1];
                    int modulnummer = 0;
                    switch (diff) {
                        case "EASY":
                            modulnummer = Integer.parseInt(nummer);
                            break;
                        case "MEDIUM":
                            modulnummer = Integer.parseInt(nummer) + JumpLeagueModule.easyAnzahl;
                            break;
                        case "HARD":
                            modulnummer = Integer.parseInt(nummer) + JumpLeagueModule.easyAnzahl
                                    + JumpLeagueModule.mediumAnzahl;
                            break;
                        case "ULTRA":
                            modulnummer = Integer.parseInt(nummer) + JumpLeagueModule.easyAnzahl
                                    + JumpLeagueModule.mediumAnzahl + JumpLeagueModule.hardAnzahl;
                            break;
                    }

                    modulnummer--;

                    for (String id : JumpLeagueServer.getInstance().getPlayerDataManager().getIds()) {
                        if (Objects.equals(JumpLeagueServer.getInstance().getPlayerDataManager().getUsername(id),
                                args[1])) {
                            spielerid = id;
                            break;
                        }
                    }
                    if (spielerid == null) {
                        player.sendMessage("§cSpieler nicht gefunden");
                        return false;
                    }
                    player.sendMessage("§b"
                            + JumpLeagueServer.getInstance().getPlayerDataManager().getHighscore(spielerid, modulnummer)
                            + " bei " + modulname + "§b von " + args[1] + " zu " + args[2] + " geändert");
                    int highscore = Integer.parseInt(args[2]);
                    JumpLeagueServer.getInstance().getPlayerDataManager().setHighscore(spielerid, modulnummer,
                            highscore);
                    for (String id : JumpLeagueServer.getInstance().getPlayerDataManager().getIds()) {
                        JumpLeagueServer.getInstance().getPlayerDataManager().updateModulLobbyData(id, modulnummer);
                    }
                    ModulLobby modulLobby = (ModulLobby) JumpLeagueServer.getInstance().getLobbyManager().getLobby(1);
                    for (ModulLobbyPlayerSession session : modulLobby.getSessions()) {
                        session.getScoreboard().update();
                    }
                    player.sendMessage("§aDu hast einen neuen §eHighscore §aaufgestellt!");
                    player.playSound(player.getLocation(), Sound.FIREWORK_BLAST, 1000, 1);
                    // Wenn 1.
                    if (highscore != 0 && highscore < JumpLeagueServer.getInstance().getPlayerDataManager()
                            .getSecondBestHighscore(modulnummer)) {
                        PlayerDataManager dataManager = JumpLeagueServer.getInstance().getPlayerDataManager();
                        String diff1;
                        int ver = 0;
                        if (modulnummer < JumpLeagueModule.easyAnzahl) {
                            diff1 = "§aEASY ";
                        } else if (modulnummer < JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl) {
                            diff1 = "§eMEDIUM ";
                            ver = JumpLeagueModule.easyAnzahl;
                        } else if (modulnummer < JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl
                                + JumpLeagueModule.hardAnzahl) {
                            diff1 = "§cHARD ";
                            ver = JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl;
                        } else {
                            diff1 = "§5ULTRA ";
                            ver = JumpLeagueModule.easyAnzahl + JumpLeagueModule.mediumAnzahl
                                    + JumpLeagueModule.hardAnzahl;
                        }
                        DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
                        String beatennames = "";
                        List<String> beatenIdList = new ArrayList<>();
                        int j = 0;
                        for (String id : dataManager.getRankedIds(player, modulnummer)) {
                            if (dataManager.getHighscore(id, modulnummer) == dataManager
                                    .getSecondBestHighscore(modulnummer)) {
                                if (j > 0) {
                                    beatennames += "§a,";
                                }

                                beatennames += "§b" + dataManager.getUsername(id);
                                beatenIdList.add(id);
                                j++;
                            }
                        }
                        for (Player players : JumpLeagueServer.getInstance().getLobbyManager().getLobby(1).getAllPlayers()) {
                            players.sendMessage("§b" + dataManager.getUsername(player) +
                                    " §ahat den Rekord bei "
                                    + diff1 + (modulnummer + 1 - ver) +
                                    " §avon " + ChatColor.AQUA + beatennames + " §aum §e"
                                    + format.format(
                                            (dataManager.getSecondBestHighscore(modulnummer)
                                                    - dataManager.getHighscore(player, modulnummer)) / 1000d)
                                    + " §ageschlagen");
                            player.playSound(player.getLocation(), Sound.FIREWORK_LARGE_BLAST2, 1000, 1);
                        }
                        for (String id : beatenIdList) {
                            Player players = Bukkit.getPlayer(UUID.fromString(id));
                            if (players != null) {
                                if (JumpLeagueServer.getInstance().getLobbyManager().playerIsInLobby(players, 1)) {
                                    String breakmsg = "§b" + dataManager.getUsername(player) +
                                            " §chat deinen Rekord bei "
                                            + diff + (modulnummer + 1 - ver) +
                                            " §cum §e"
                                            + format.format(
                                                    (dataManager.getSecondBestHighscore(modulnummer)
                                                            - dataManager.getHighscore(player, modulnummer)) / 1000d)
                                            + " §cgeschlagen";
                                    players.sendMessage(breakmsg);
                                }
                            }
                        }
                    }
                } else
                    sender.sendMessage("/jl help");
                return true;
            default:
                sender.sendMessage("/jl help");
                return true;
        }
    }
}
