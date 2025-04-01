package de.tobs.jumpleague;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import de.tobs.jumpleague.fawe.FaweManager;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import net.minecraft.server.v1_8_R3.EntityArmorStand;
import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityLiving;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.io.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class JumpLeagueModule {

    private JumpLeagueModule() {
    }

    public final static int easyAnzahl = 114;
    public final static int mediumAnzahl = 400;
    public final static int hardAnzahl = 187;
    public final static int ultraAnzahl = 43;
    public final static int extraAnzahl=1;
    public final static int modulAnzahl = easyAnzahl + mediumAnzahl + hardAnzahl + ultraAnzahl;
    public static int[][] ziel = new int[modulAnzahl][3];
    public final static File modulSaveFile = new File(Bukkit.getWorldContainer(), "plugins/WorldEdit/schematics");

    public static void generateAllModulesInOrder(Location pasteLocation, int xOffset) {
        for (int i = 0; i < modulAnzahl; i++) {
            String diffFile;
            if (i < easyAnzahl) {
                diffFile = "Easy/" + (i + 1);
            } else if (i < easyAnzahl + mediumAnzahl) {
                diffFile = "Medium/" + (i + 1 - easyAnzahl);
            } else if (i < easyAnzahl + mediumAnzahl + hardAnzahl) {
                diffFile = "Hard/" + (i + 1 - easyAnzahl - mediumAnzahl);
            } else {
                diffFile = "Ultra/" + (i + 1 - easyAnzahl - mediumAnzahl - hardAnzahl);
            }
            Clipboard modulClipboard = FaweManager.loadAndPasteFawe(new File(modulSaveFile, diffFile + ".schematic"),
                    pasteLocation.add(xOffset * i, 0, 0));
            assert modulClipboard != null;
            ziel[i] = bestimmeZiel(modulClipboard, pasteLocation);
            pasteLocation.getBlock().setType(Material.WOOD_PLATE);
            pasteLocation.subtract(0, 1, 0).getBlock().setType(Material.GOLD_BLOCK);
            pasteLocation.add(-xOffset * i, 1, 0);
        }
    }

    public static void saveZielArray() {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(JumpLeagueModule.modulSaveFile + "/ziel.ser"))) {
            out.writeObject(ziel);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void loadZielArray() {
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(JumpLeagueModule.modulSaveFile + "/ziel.ser"))) {
            ziel = (int[][]) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static int[] bestimmeZiel(Clipboard clipboard, Location pasteLocation) {
        assert clipboard != null;

        int z = clipboard.getDimensions().getBlockZ();
        com.sk89q.worldedit.Vector end = clipboard.getMinimumPoint().subtract(clipboard.getOrigin()).setZ(z)
                .add(pasteLocation.getBlockX(), pasteLocation.getBlockY(), pasteLocation.getBlockZ());
        for (int x = end.getBlockX(); x < end.getBlockX() + clipboard.getDimensions().getBlockX(); x++) {
            for (int y = end.getBlockY(); y < end.getBlockY() + clipboard.getDimensions().getBlockY(); y++) {

                if (pasteLocation.getWorld().getBlockAt(x, y, z).getType() == Material.GOLD_BLOCK
                        || pasteLocation.getWorld().getBlockAt(x, y, z).getType() == Material.EMERALD_BLOCK) {
                    return new int[] { x - pasteLocation.getBlockX(), y + 1 - pasteLocation.getBlockY(),
                            z - pasteLocation.getBlockZ() };
                }
            }
        }
        return null;
    }

    public static void generateAllModulesInRow(Location pasteLocation) {
        for (int i = 0; i < modulAnzahl; i++) {
            String diffFile;
            if (i < easyAnzahl) {
                diffFile = "Easy/" + (i + 1);
            } else if (i < easyAnzahl + mediumAnzahl) {
                diffFile = "Medium/" + (i + 1 - easyAnzahl);
            } else if (i < easyAnzahl + mediumAnzahl + hardAnzahl) {
                diffFile = "Hard/" + (i + 1 - easyAnzahl - mediumAnzahl);
            } else {
                diffFile = "Ultra/" + (i + 1 - easyAnzahl - mediumAnzahl - hardAnzahl);
            }

            FaweManager.loadAndPaste(new File(modulSaveFile, diffFile + ".schematic"),
                    pasteLocation);
            pasteLocation.getBlock().setType(Material.WOOD_PLATE);
            pasteLocation.subtract(0, 1, 0).getBlock().setType(Material.GOLD_BLOCK);
            pasteLocation.add(0, 1, 0);
            pasteLocation.add(ziel[i][0], ziel[i][1], ziel[i][2]);
        }
    }

    public static void buildModules(JumpLeagueLobby lobby,Player player) {
        int easy= lobby.getEasy();
        int medium = lobby.getMedium();
        int hard= lobby.getHard();
        int ultra= lobby.getUltra();
        int spielerAnzahl= lobby.getSpielerAnzahl();
        Integer[] easyModulNummern = rdmNummern(easyAnzahl);
        Integer[] mediumModulNummern = rdmNummern(mediumAnzahl);
        Integer[] hardModulNummern = rdmNummern(hardAnzahl);
        Integer[] ultraModulNummern = rdmNummern(ultraAnzahl);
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
                File modulDatei = new File(modulSaveFile, "Easy/" + easyModulNummern[i] + ".schematic");
                Clipboard clipboard = FaweManager.loadAndPasteFawe(modulDatei, pasteLocation);
                assert clipboard != null;
                maxX = Math.max(maxX, clipboard.getDimensions().getBlockX());
                fall[i] = clipboard.getMinimumPoint().subtract(clipboard.getOrigin()).getBlockY() + pasteLocation.getBlockY() - 2;
                hologram(ChatColor.GREEN + "Modul #" + (i + 1), pasteLocation, 0.2, players);
                hologram("§7Schwierigkeit: §aEINFACH", pasteLocation, 0.5, players);
                if(i==0) {
                    FaweManager.setBlock(Material.WOOD_PLATE,pasteLocation);
                    FaweManager.setBlock(Material.GOLD_BLOCK,pasteLocation.clone().add(0,-1,0));
                }
                pasteLocation.add(ziel[easyModulNummern[i] - 1][0], ziel[easyModulNummern[i] - 1][1], ziel[easyModulNummern[i] - 1][2]);
                blocks[0][i+1][j] = pasteLocation.getBlockX();
                blocks[1][i+1][j] = pasteLocation.getBlockY();
                blocks[2][i+1][j] = pasteLocation.getBlockZ();
                prozent+= prozentTeil;
            }
            JumpLeagueServer.sendActionBarMessage(player,ChatColor.YELLOW + "Generiere Module .");
            for (int i = easy; i < easy + medium; i++) {
                File modulDatei = new File(modulSaveFile, "Medium/" + mediumModulNummern[i - easy] + ".schematic");
                Clipboard clipboard = FaweManager.loadAndPasteFawe(modulDatei, pasteLocation);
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
                File modulDatei = new File(modulSaveFile, "Hard/" + hardModulNummern[i - easy - medium] + ".schematic");
                Clipboard clipboard = FaweManager.loadAndPasteFawe(modulDatei, pasteLocation);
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
                File modulDatei = new File(modulSaveFile, "Ultra/" + ultraModulNummern[i - easy - medium - hard] + ".schematic");
                Clipboard clipboard = FaweManager.loadAndPasteFawe(modulDatei, pasteLocation);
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
    }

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

    private static Integer[] rdmNummern(int anzahl) {
        Integer[] nummern = new Integer[anzahl];
        Arrays.setAll(nummern, i -> i + 1);
        mixArray(nummern);
        return nummern;
    }

    private static void mixArray(Integer[] intArray) {
        List<Integer> intList = Arrays.asList(intArray);
        Collections.shuffle(intList);
    }

    public static void generateShortestModules(Location pasteLocation,int easy,int normal,int hard,int ultra) {
        int[] easyModulNummern = new int[]{97,40,64};
        int[] mediumModulNummern = new int[]{268,181,396};
        int[] hardModulNummern = new int[]{79,57,58};
        int[] ultraModulNummern = new int[]{42};
            for (int i = 0; i < easy; i++) {
                File modulDatei = new File(modulSaveFile, "Easy/" + easyModulNummern[i] + ".schematic");
                Clipboard clipboard = FaweManager.loadAndPaste(modulDatei, pasteLocation);
                pasteLocation.getBlock().setType(Material.WOOD_PLATE);
                pasteLocation.subtract(0, 1, 0).getBlock().setType(Material.GOLD_BLOCK);
                pasteLocation.add(0, 1, 0);
                pasteLocation.add(ziel[easyModulNummern[i] - 1][0], ziel[easyModulNummern[i] - 1][1], ziel[easyModulNummern[i] - 1][2]);
            }
            for (int i = easy; i < easy + normal; i++) {
                File modulDatei = new File(modulSaveFile, "Medium/" + mediumModulNummern[i - easy] + ".schematic");
                Clipboard clipboard = FaweManager.loadAndPaste(modulDatei, pasteLocation);
                pasteLocation.getBlock().setType(Material.WOOD_PLATE);
                pasteLocation.subtract(0, 1, 0).getBlock().setType(Material.GOLD_BLOCK);
                pasteLocation.add(0, 1, 0);
                pasteLocation.add(ziel[mediumModulNummern[i - easy] - 1 + easyAnzahl][0], ziel[mediumModulNummern[i - easy] - 1 + easyAnzahl][1], ziel[mediumModulNummern[i - easy] - 1 + easyAnzahl][2]);
            }
            for (int i = easy + normal; i < easy + normal + hard; i++) {
                File modulDatei = new File(modulSaveFile, "Hard/" + hardModulNummern[i - easy - normal] + ".schematic");
                Clipboard clipboard = FaweManager.loadAndPaste(modulDatei, pasteLocation);
                pasteLocation.getBlock().setType(Material.WOOD_PLATE);
                pasteLocation.subtract(0, 1, 0).getBlock().setType(Material.GOLD_BLOCK);
                pasteLocation.add(0, 1, 0);
                pasteLocation.add(ziel[hardModulNummern[i - easy - normal] - 1 + easyAnzahl + mediumAnzahl][0], ziel[hardModulNummern[i - easy - normal] - 1 + easyAnzahl + mediumAnzahl][1], ziel[hardModulNummern[i - easy - normal] - 1 + easyAnzahl + mediumAnzahl][2]);
            }
            for (int i = easy + normal + hard; i < easy + normal + hard + ultra; i++) {
                File modulDatei = new File(modulSaveFile, "Ultra/" + ultraModulNummern[i - easy - normal - hard] + ".schematic");
                Clipboard clipboard = FaweManager.loadAndPaste(modulDatei, pasteLocation);
                pasteLocation.getBlock().setType(Material.WOOD_PLATE);
                pasteLocation.subtract(0, 1, 0).getBlock().setType(Material.GOLD_BLOCK);
                pasteLocation.add(0, 1, 0);
                pasteLocation.add(ziel[ultraModulNummern[i - easy - normal - hard] - 1 + easyAnzahl + mediumAnzahl + hardAnzahl][0], ziel[ultraModulNummern[i - easy - normal - hard] - 1 + easyAnzahl + mediumAnzahl + hardAnzahl][1], ziel[ultraModulNummern[i - easy - normal - hard] - 1 + easyAnzahl + mediumAnzahl + hardAnzahl][2]);
            }
    }
}
