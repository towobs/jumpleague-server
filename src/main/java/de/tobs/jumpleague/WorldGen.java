package de.tobs.jumpleague;

import de.tobs.jumpleague.fawe.FaweManager;
import org.apache.commons.io.FileUtils;
import org.bukkit.*;

import java.io.File;
import java.io.IOException;

public final class WorldGen {
    private WorldGen() {
    }

    public static void saveWorld() {
        try {
            FileUtils.copyDirectory(new File(Bukkit.getWorldContainer(), "VoidWelt"), Bukkit.getWorldContainer());
        } catch (IOException e) {
            e.printStackTrace();
        }
        World voidWorld = new WorldCreator("Void").createWorld();
        erstelleServerWelt(voidWorld,true);
        Bukkit.unloadWorld(voidWorld, true);
        try {
            FileUtils.moveDirectory(new File(Bukkit.getWorldContainer(), "Void"),
                    new File(Bukkit.getWorldContainer(), "Welten/JumpLeagueWorld"));
            FileUtils.deleteDirectory(new File(Bukkit.getWorldContainer(), "Void"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static World loadWelt(boolean test) {
        World preGenWorld = Bukkit.getWorlds().get(0);
        try {
            FileUtils.deleteDirectory(new File(Bukkit.getWorldContainer(), "JumpLeagueWorld"));
            FileUtils.copyDirectory(new File(Bukkit.getWorldContainer(), "Welten"), Bukkit.getWorldContainer());
            if (!test) {
                FileUtils.deleteDirectory(new File(Bukkit.getWorldContainer(), "Welten/JumpLeagueWorld"));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        World voidWorld = new WorldCreator("JumpLeagueWorld").createWorld();
        preGenWorld.setAutoSave(false);
        Bukkit.unloadWorld(preGenWorld, false);
        voidWorld.setAutoSave(false);
        return voidWorld;
    }

    public static boolean weltIstGespeichert() {
        return new File(Bukkit.getWorldContainer(), "Welten/JumpLeagueWorld").exists();
    }

    private static void erstelleServerWelt(World world,boolean modules) {
        world.setSpawnLocation(0, 50, 0);
        world.setDifficulty(Difficulty.PEACEFUL);
        world.setGameRuleValue("keepInventory","true");
        world.setGameRuleValue("doMobSpawning","false");
        world.setGameRuleValue("doFireTick","false");
        world.setGameRuleValue("randomTickSpeed","0");

        if(modules) {
            //Module für Modulserver und ziel Array
            JumpLeagueModule.generateAllModulesInOrder(world.getSpawnLocation(), 100);

            JumpLeagueModule.generateShortestModules(new Location(world,74400,50,0),3,3,3,1);
        } else {
            //MainLobby, WarteLobby und DM Lobby
            File mainLobbyDatei = new File(JumpLeagueModule.modulSaveFile, "Map/MainLobby.schematic");
            FaweManager.loadAndPaste(mainLobbyDatei,world.getSpawnLocation().add(1000000,0,0));
            for (int i = 0; i < 50; i++) {
                System.out.println(i);
                File warteLobbyDatei = new File(JumpLeagueModule.modulSaveFile, "Map/WarteLobby.schematic");
                FaweManager.loadAndPaste(warteLobbyDatei,world.getSpawnLocation().add(1100000,0,10000*i));
                File dmMap1Datei = new File(JumpLeagueModule.modulSaveFile, "Map/Dust2.schematic");
                FaweManager.loadAndPaste(dmMap1Datei,world.getSpawnLocation().add(1200000,0,10000*i));
                File dmMap2Datei = new File(JumpLeagueModule.modulSaveFile, "Map/Mystic.schematic");
                FaweManager.loadAndPaste(dmMap2Datei,world.getSpawnLocation().add(1300000,0,10000*i));
                File dmMap3Datei = new File(JumpLeagueModule.modulSaveFile, "Map/Raid.schematic");
                FaweManager.loadAndPaste(dmMap3Datei,world.getSpawnLocation().add(1400000,0,10000*i));
            }
        }
    }

}
