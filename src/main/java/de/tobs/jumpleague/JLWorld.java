package de.tobs.jumpleague;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import de.tobs.jumpleague.data.enums.Modul;
import de.tobs.jumpleague.fawe.FaweUtil;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.ChestLoot;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import net.minecraft.server.v1_8_R3.EntityArmorStand;
import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityLiving;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.apache.commons.io.FileUtils;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.logging.Level;

/**
 * Verwaltet die Serverwelt
 */
public final class JLWorld {
    public static final Modul[] SHORTEST_MODULES = new Modul[]{
            Modul.EASY97,
            Modul.EASY40,
            Modul.EASY64,
            Modul.MEDIUM268,
            Modul.MEDIUM181,
            Modul.MEDIUM396,
            Modul.HARD79,
            Modul.HARD57,
            Modul.HARD58,
            Modul.ULTRA42};
    public static final int shortestModulesX = 74400;

    private static World serverWorld;

    private JLWorld() {
    }

    /**
     * Generiert eine neue Basis-Version der JumpLeagueWorld im Welten Ordner, falls diese geloescht wurde
     */
    public static void saveWorld() {
        try {
            FileUtils.copyDirectory(new File(Bukkit.getWorldContainer(), "VoidWelt"), Bukkit.getWorldContainer());
            World voidWorld = new WorldCreator("Void").createWorld();
            erstelleServerWelt(voidWorld);
            Bukkit.unloadWorld(voidWorld, true);
            FileUtils.moveDirectory(
                    new File(Bukkit.getWorldContainer(), "Void"),
                    new File(Bukkit.getWorldContainer(), "Welten/JumpLeagueWorld"));
            FileUtils.deleteDirectory(new File(Bukkit.getWorldContainer(), "Void"));
        } catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }
    }

    /**
     * Resettet die JumpLeagueWorld und laedt diese. Ausserdem wird die Standardwelt entladen.
     */
    public static void loadWelt() {
        World preGenWorld = Bukkit.getWorlds().get(0);
        try {
            FileUtils.deleteDirectory(new File(Bukkit.getWorldContainer(), "JumpLeagueWorld"));
            FileUtils.copyDirectory(new File(Bukkit.getWorldContainer(), "Welten"), Bukkit.getWorldContainer());
        } catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE,e.toString());
        }

        World voidWorld = new WorldCreator("JumpLeagueWorld").createWorld();
        preGenWorld.setAutoSave(false);
        Bukkit.unloadWorld(preGenWorld, false);
        voidWorld.setAutoSave(false);
        serverWorld = voidWorld;
    }

    public static boolean istWeltGespeichert() {
        return new File(Bukkit.getWorldContainer(), "Welten/JumpLeagueWorld").exists();
    }

    private static void erstelleServerWelt(World world) {
        world.setSpawnLocation(0, 50, 0);
        world.setDifficulty(Difficulty.PEACEFUL);
        world.setGameRuleValue("keepInventory","true");
        world.setGameRuleValue("doMobSpawning","false");
        world.setGameRuleValue("doFireTick","false");
        world.setGameRuleValue("randomTickSpeed","0");

        boolean modules = true;
        if(modules) {
            //Module für Modulserver und ziel Array
            generateAllModulesInOrder(world.getSpawnLocation(), 100);
            generateShortestModules(new Location(world, shortestModulesX,50,0));
        } else {
            //MainLobby, WarteLobby und DM Lobby
            FaweUtil.loadAndPaste("Map/MainLobby.schematic",world.getSpawnLocation().add(1000000,0,0));
            for (int i = 0; i < 50; i++) {
                System.out.println(i);
                FaweUtil.loadAndPaste("Map/WarteLobby.schematic",world.getSpawnLocation().add(1100000,0,10000*i));
                FaweUtil.loadAndPaste("Map/Dust2.schematic",world.getSpawnLocation().add(1200000,0,10000*i));
                FaweUtil.loadAndPaste("Map/Mystic.schematic",world.getSpawnLocation().add(1300000,0,10000*i));
                FaweUtil.loadAndPaste("Map/Raid.schematic",world.getSpawnLocation().add(1400000,0,10000*i));
            }
        }
    }

    private static void generateAllModulesInOrder(Location pasteLocation, int xOffset) {
        for (Modul modul : Modul.VALUES) {
            FaweUtil.loadAndPaste(modul.getPath(), pasteLocation);
            FaweUtil.setBlock(Material.WOOD_PLATE,pasteLocation);
            FaweUtil.setBlock(Material.GOLD_BLOCK,pasteLocation.subtract(0, 1, 0));
            pasteLocation.add(xOffset, 1, 0);
        }
    }


        /*
        int easy= lobby.getEasy();
        int medium = lobby.getMedium();
        int hard= lobby.getHard();
        int ultra= lobby.getUltra();
        int spielerAnzahl= lobby.getSpielerAnzahl();
        Integer[] easyModulNummern = rdmNummern(Modul.easyAnzahl);
        Integer[] mediumModulNummern = rdmNummern(Modul.mediumAnzahl);
        Integer[] hardModulNummern = rdmNummern(Modul.hardAnzahl);
        Integer[] ultraModulNummern = rdmNummern(Modul.ultraAnzahl);
        Location originLocation=JumpLeagueServer.getInstance().getWorld().getSpawnLocation();
        originLocation.add(10000000 + 1600 * lobby.getJnrId(), 0, 0);
        int maxX = 0;
        float prozent=0;
        JumpLeagueServer.sendActionBarMessage(player,ChatColor.YELLOW + "Generiere Module ");
        Collection<? extends Player> players = lobby.getAllPlayers();
        int[][][] blocks = new int[3][easy+medium+hard+ultra+1][spielerAnzahl];
        int[] fall=new int[easy+medium+hard+ultra];
        for(int j = 0; j < spielerAnzahl; j++) {
            Location pasteLocation= originLocation.clone();
            pasteLocation.setX((maxX +19)*j + pasteLocation.getBlockX());
            blocks[0][0][j] = pasteLocation.getBlockX();
            blocks[1][0][j] = pasteLocation.getBlockY();
            blocks[2][0][j]= pasteLocation.getBlockZ();
            float  prozentTeil = 100f / spielerAnzahl / (easy + medium + hard + ultra);
            for (int i = 0; i < easy; i++) {
                Clipboard clipboard = FaweUtil.loadAndPaste("Easy/" + easyModulNummern[i] + ".schematic", pasteLocation).getClipboard();
                assert clipboard != null;
                maxX = Math.max(maxX, clipboard.getDimensions().getBlockX());
                fall[i] = clipboard.getMinimumPoint().subtract(clipboard.getOrigin()).getBlockY() + pasteLocation.getBlockY() - 2;
                hologram(ChatColor.GREEN + "Modul #" + (i + 1), pasteLocation, 0.2, players);
                hologram("§7Schwierigkeit: §aEINFACH", pasteLocation, 0.5, players);
                if(i==0) {
                    FaweUtil.setBlock(Material.WOOD_PLATE,pasteLocation);
                    FaweUtil.setBlock(Material.GOLD_BLOCK,pasteLocation.clone().add(0,-1,0));
                }
                pasteLocation.add(ziel[easyModulNummern[i] - 1][0], ziel[easyModulNummern[i] - 1][1], ziel[easyModulNummern[i] - 1][2]);
                blocks[0][i+1][j] = pasteLocation.getBlockX();
                blocks[1][i+1][j] = pasteLocation.getBlockY();
                blocks[2][i+1][j] = pasteLocation.getBlockZ();
                prozent+= prozentTeil;
            }
            JumpLeagueServer.sendActionBarMessage(player,ChatColor.YELLOW + "Generiere Module .");
            for (int i = easy; i < easy + medium; i++) {
                Clipboard clipboard = FaweUtil.loadAndPaste("Medium/" + mediumModulNummern[i - easy] + ".schematic", pasteLocation).getClipboard();
                assert clipboard != null;
                maxX = Math.max(maxX, clipboard.getDimensions().getBlockX());
                fall[i] = clipboard.getMinimumPoint().subtract(clipboard.getOrigin()).getBlockY() + pasteLocation.getBlockY() - 2;
                hologram(ChatColor.GREEN + "Modul #" + (i + 1), pasteLocation, 0.2, players);
                hologram("§7Schwierigkeit: §eMITTEL", pasteLocation, 0.5, players);
                pasteLocation.add(ziel[mediumModulNummern[i - easy] - 1 + easyAnzahl][0], ziel[mediumModulNummern[i - easy] - 1 + easyAnzahl][1], ziel[mediumModulNummern[i - easy] - 1 + easyAnzahl][2]);
                blocks[0][i+1][j] = pasteLocation.getBlockX();
                blocks[1][i+1][j] = pasteLocation.getBlockY();
                blocks[2][i+1][j] = pasteLocation.getBlockZ();
                prozent+= prozentTeil;
            }
            JumpLeagueServer.sendActionBarMessage(player,ChatColor.YELLOW + "Generiere Module . .");
            for (int i = easy + medium; i < easy + medium + hard; i++) {
                Clipboard clipboard = FaweUtil.loadAndPaste("Hard/" + hardModulNummern[i - easy - medium] + ".schematic", pasteLocation).getClipboard();
                assert clipboard != null;
                maxX = Math.max(maxX, clipboard.getDimensions().getBlockX());
                fall[i] = clipboard.getMinimumPoint().subtract(clipboard.getOrigin()).getBlockY() + pasteLocation.getBlockY() - 2;
                hologram(ChatColor.GREEN + "Modul #" + (i + 1), pasteLocation, 0.2, players);
                hologram("§7Schwierigkeit: §cSCHWER", pasteLocation, 0.5, players);
                pasteLocation.add(ziel[hardModulNummern[i - easy - medium] - 1 + easyAnzahl + mediumAnzahl][0], ziel[hardModulNummern[i - easy - medium] - 1 + easyAnzahl + mediumAnzahl][1], ziel[hardModulNummern[i - easy - medium] - 1 + easyAnzahl + mediumAnzahl][2]);
                blocks[0][i+1][j] = pasteLocation.getBlockX();
                blocks[1][i+1][j] = pasteLocation.getBlockY();
                blocks[2][i+1][j] = pasteLocation.getBlockZ();
                prozent+= prozentTeil;
            }
            JumpLeagueServer.sendActionBarMessage(player,ChatColor.YELLOW + "Generiere Module . . .");
            for (int i = easy + medium + hard; i < easy + medium + hard + ultra; i++) {
                Clipboard clipboard = FaweUtil.loadAndPaste("Ultra/" + ultraModulNummern[i - easy - medium - hard] + ".schematic", pasteLocation).getClipboard();
                assert clipboard != null;
                maxX = Math.max(maxX, clipboard.getDimensions().getBlockX());
                fall[i] = clipboard.getMinimumPoint().subtract(clipboard.getOrigin()).getBlockY() + pasteLocation.getBlockY() - 2;
                hologram(ChatColor.GREEN + "Modul #" + (i + 1), pasteLocation, 0.2, players);
                hologram("§7Schwierigkeit: §5ULTRA", pasteLocation, 0.5, players);
                pasteLocation.add(ziel[ultraModulNummern[i - easy - medium - hard] - 1 + easyAnzahl + mediumAnzahl + hardAnzahl][0], ziel[ultraModulNummern[i - easy - medium - hard] - 1 + easyAnzahl + mediumAnzahl + hardAnzahl][1], ziel[ultraModulNummern[i - easy - medium - hard] - 1 + easyAnzahl + mediumAnzahl + hardAnzahl][2]);
                blocks[0][i+1][j] = pasteLocation.getBlockX();
                blocks[1][i+1][j] = pasteLocation.getBlockY();
                blocks[2][i+1][j] = pasteLocation.getBlockZ();
                prozent+= prozentTeil;
            }
        }
        lobby.setBlocks(blocks);
        lobby.setFall(fall);
        lobby.setLootChests(ChestLoot.getChests(easy,medium,hard,ultra,spielerAnzahl));
        JumpLeagueServer.sendActionBarMessage(player,ChatColor.GREEN + "Module generiert");

         */


    public static void hologram(String text, Location pasteLocation, double ver, Collection<? extends Player> players) {
        // ArmorStand
        WorldServer s=((CraftWorld) pasteLocation.getWorld()).getHandle();
        EntityArmorStand as = new EntityArmorStand(s);
        as.setLocation(pasteLocation.getBlockX()+0.5d,pasteLocation.getBlockY()+1-ver,pasteLocation.getBlockZ()+3.5d,pasteLocation.getYaw(),pasteLocation.getPitch());
        as.setSmall(true);
        as.setGravity(false); // Make sure it doesn't fall
        as.setInvisible(true);
        as.setCustomName(text); // Set this to the text you want
        as.setCustomNameVisible(true); // This makes the text appear no matter if your looking at the entity or not
        PacketPlayOutSpawnEntityLiving packet = new PacketPlayOutSpawnEntityLiving(as);
        for (Player player : players) {
            ((CraftPlayer)player).getHandle().playerConnection.sendPacket(packet);
        }
    }

    public static void generateShortestModules(Location pasteLocation) {

        for (Modul modul : SHORTEST_MODULES) {
            FaweUtil.loadAndPaste(modul.getPath(), pasteLocation);
            FaweUtil.setBlock(Material.WOOD_PLATE,pasteLocation);
            FaweUtil.setBlock(Material.GOLD_BLOCK,pasteLocation.subtract(0, 1, 0));
            pasteLocation.add(0, 1, 0);
            pasteLocation.add(modul.getOffset());
        }
    }

    public static void generateModules(JumpLeagueLobby lobby,Location originLocation,Player host) {
        Modul[] module=Modul.randomModule(lobby.getEasy(),lobby.getMedium(),lobby.getHard(),lobby.getUltra());
        int maxX = 0;
        float prozent=0;
        JumpLeagueServer.sendActionBarMessage(host,ChatColor.YELLOW + "Generiere Module ");
        Collection<? extends Player> players = lobby.getAllPlayers();
        int[][][] blocks = new int[3][lobby.getEasy()+lobby.getMedium()+lobby.getHard()+lobby.getUltra()+1][lobby.getSpielerAnzahl()];
        int[] fall=new int[lobby.getEasy()+lobby.getMedium()+lobby.getHard()+lobby.getUltra()];
        for(int i = 0; i < lobby.getSpielerAnzahl(); i++) {
            Location pasteLocation= originLocation.clone();
            pasteLocation.setX((maxX +19)*i + pasteLocation.getBlockX());
            blocks[0][0][i] = pasteLocation.getBlockX();
            blocks[1][0][i] = pasteLocation.getBlockY();
            blocks[2][0][i]= pasteLocation.getBlockZ();
            float  prozentTeil = 100f / lobby.getSpielerAnzahl() / (lobby.getEasy()+lobby.getMedium()+lobby.getHard()+lobby.getUltra());
            int j=0;
            for (Modul modul : module) {
                Clipboard clipboard = FaweUtil.loadAndPaste(modul.getPath(), pasteLocation).getClipboard();
                assert clipboard != null;
                maxX = Math.max(maxX, clipboard.getDimensions().getBlockX());
                fall[j] = clipboard.getMinimumPoint().subtract(clipboard.getOrigin()).getBlockY() + pasteLocation.getBlockY() - 2;
                hologram(ChatColor.GREEN + "Modul #" + (j + 1), pasteLocation, 0.2, players);
                switch (modul.getDifficulty()) {
                    case EASY: hologram("§7Schwierigkeit: §aEINFACH", pasteLocation, 0.5, players);
                    break;
                    case MEDIUM: hologram("§7Schwierigkeit: §eMITTEL", pasteLocation, 0.5, players);
                        JumpLeagueServer.sendActionBarMessage(host,ChatColor.YELLOW + "Generiere Module .");
                    break;
                    case HARD: hologram("§7Schwierigkeit: §cSCHWER", pasteLocation, 0.5, players);
                        JumpLeagueServer.sendActionBarMessage(host,ChatColor.YELLOW + "Generiere Module . .");
                    break;
                    case ULTRA: hologram("§7Schwierigkeit: §5ULTRA", pasteLocation, 0.5, players);
                        JumpLeagueServer.sendActionBarMessage(host,ChatColor.YELLOW + "Generiere Module . . .");
                    break;
                }
                FaweUtil.setBlock(Material.WOOD_PLATE, pasteLocation);
                FaweUtil.setBlock(Material.GOLD_BLOCK, pasteLocation.subtract(0, 1, 0));
                pasteLocation.add(0, 1, 0);
                pasteLocation.add(modul.getOffset());
                blocks[0][j+1][i] = pasteLocation.getBlockX();
                blocks[1][j+1][i] = pasteLocation.getBlockY();
                blocks[2][j+1][i] = pasteLocation.getBlockZ();
                prozent+= prozentTeil;
                j++;
            }
        }

        lobby.setBlocks(blocks);
        lobby.setFall(fall);
        lobby.setLootChests(ChestLoot.getChests(lobby.getEasy(),lobby.getMedium(),lobby.getHard(),lobby.getUltra(),lobby.getSpielerAnzahl()));
        JumpLeagueServer.sendActionBarMessage(host,ChatColor.GREEN + "Module generiert");
    }

    public static World getWorld() {
        return serverWorld;
    }
}
