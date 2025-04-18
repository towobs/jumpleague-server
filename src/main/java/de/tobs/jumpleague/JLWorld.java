package de.tobs.jumpleague;

import de.tobs.jumpleague.fawe.FaweUtil;
import org.apache.commons.io.FileUtils;
import org.bukkit.*;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

/**
 * Verwaltet die Serverwelt
 */
public final class JLWorld {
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
            JumpLeagueModule.generateAllModulesInOrder(world.getSpawnLocation(), 100);

            //JumpLeagueModule.generateShortestModules(new Location(world,74400,50,0),3,3,3,1);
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

    public static World getWorld() {
        return serverWorld;
    }
}
