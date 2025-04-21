package de.tobs.jumpleague.commands;

import com.boydti.fawe.object.schematic.Schematic;
import com.sk89q.jnbt.CompoundTag;
import com.sk89q.jnbt.StringTag;
import com.sk89q.worldedit.Vector;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import de.tobs.jumpleague.data.DataManager;
import de.tobs.jumpleague.data.enums.Modul;
import de.tobs.jumpleague.fawe.FaweUtil;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * Die Klasse {@code FaweUtil} implementiert das {@code CommandExecutor} Interface,
 * um das Verhalten des "test"-Befehls festzulegen.
 *<p>
 * Dieser Befehl dient dazu, bestimmte Teile des Codes zur Laufzeit zu testen.
 */
public class TestCommand implements CommandExecutor {

    /**
     * Führt den "test"-Befehl aus.
     * Diese Methode verarbeitet Spieler-Befehle basierend auf dem Schlüsselwort "test" und optionalen Argumenten.
     * Wenn der Befehl nicht von einem Spieler ausgeführt wird, gibt er {@code false} zurück.
     *
     * @param sender  Der Sender des Befehls (z. B. Spieler oder Konsole).
     * @param command Der auszuführende Befehl.
     * @param label   Das verwendete Alias des Befehls.
     * @param args    Zusätzliche Argumente, die mit dem Befehl übergeben wurden.
     * @return {@code true}, wenn der Befehl erfolgreich ausgeführt wurde; {@code false} andernfalls.
     */
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Befehle nur für Spieler
        if (!(sender instanceof Player))
            return false;
        Player player = (Player) sender;
        // test Befehl
        if (!command.getName().equalsIgnoreCase("test"))
            return false;
        // Unterscheidung nach Befehlslänge
        switch (args.length) {
            case 1:
                switch (args[0]) {
                    case "help": {
                        player.sendMessage("/test paste");
                        return true;
                    }
                    case "paste": {
                        testLoadAndPasteSchematic(player);
                        return true;
                    }
                    case "loadandsave": {
                        testLoadAndSaveSchematic(player);
                        return true;
                    }
                    case "db": {
                        for (int i = 1; i < 100; i++) {
                            DataManager.getInstance().setHighscore(player,0,50*i);
                        }
                        return true;
                    }
                    default:   return false;
                }
            case 2:
            case 3:
            default:
                player.sendMessage("/test help");
                return true;
        }
    }

    private void testLoadAndSaveSchematic(Player player) {
        for (Modul modul : Modul.values()) {
            Schematic load = FaweUtil.loadSchematic(modul.getPath());
            assert load != null;
            assert load.getClipboard() != null;
            System.out.println(modul.getDifficulty() + " "+(modul.getDiffId()+1));
            printSign(load.getClipboard());
            FaweUtil.saveClipboard(load.getClipboard(), modul.getPath(), player.getWorld());
        }
    }

    @SuppressWarnings("deprecation")
    private void printSign(Clipboard clipboard) {
        for (int i = clipboard.getMinimumPoint().getBlockX(); i <= clipboard.getMaximumPoint().getBlockX(); i++) {
            for (int j = clipboard.getMinimumPoint().getBlockY(); j <= clipboard.getMaximumPoint().getBlockY(); j++) {
                for (int k = clipboard.getMinimumPoint().getBlockZ(); k <= clipboard.getMaximumPoint().getBlockZ(); k++) {
                    if (clipboard.getBlock(new Vector(i, j, k)).getType() == Material.SIGN_POST.getId()) {
                        CompoundTag data = clipboard.getBlock(new Vector(i, j, k)).getNbtData();
                        assert data != null;
                        for (int l = 1; l < 5; l++) {
                            if(data.getString("Text"+l) != null && !data.getString("Text"+l).contains("extra")) {
                                data.getValue().replace("Text"+l,new StringTag("\"\""));
                            }
                            System.out.println(data.getString("Text"+l));
                        }
                        clipboard.getBlock(new Vector(i, j, k)).setNbtData(new CompoundTag(data.getValue()));
                        CompoundTag data2 = clipboard.getBlock(new Vector(i, j, k)).getNbtData();
                        for (int l = 1; l < 5; l++) {
                            assert data2 != null;
                            System.out.println(data2.getString("Text"+l));
                        }
                    }
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private void testLoadAndPasteSchematic (Player player){
            Schematic load = FaweUtil.loadAndPaste("Easy/88.schematic", player.getLocation());
            Clipboard clipboard = load.getClipboard();
            assert clipboard != null;

            for (int i = 0; i <= clipboard.getMaximumPoint().getBlockX() - clipboard.getMinimumPoint().getBlockX(); i++) {
                for (int j = 0; j <= clipboard.getMaximumPoint().getBlockY() - clipboard.getMinimumPoint().getBlockY(); j++) {
                    for (int k = 0; k <= clipboard.getMaximumPoint().getBlockZ() - clipboard.getMinimumPoint().getBlockZ(); k++) {
                        if (new Vector(i, j, k).equals(new Vector(0, 0, 28)) ||
                                new Vector(i, j, k).equals(new Vector(0, 2, 5)) ||
                                new Vector(i, j, k).equals(new Vector(0, 2, 8)) ||
                                new Vector(i, j, k).equals(new Vector(0, 2, 12)) ||
                                new Vector(i, j, k).equals(new Vector(0, 2, 19)) ||
                                new Vector(i, j, k).equals(new Vector(0, 2, 23)) ||
                                new Vector(i, j, k).equals(new Vector(1, 3, 15))) {
                            if (clipboard.getBlock(new Vector(i, j, k).add(clipboard.getMinimumPoint())).getType() != Material.STAINED_GLASS.getId()) {
                                player.sendMessage("Fehler bei " + i + "," + j + "," + k);
                                return;
                            }
                        } else if (new Vector(i, j, k).equals(new Vector(0, 2, 2))) {
                            if (clipboard.getBlock(new Vector(i, j, k).add(clipboard.getMinimumPoint())).getType() != Material.SMOOTH_BRICK.getId()) {
                                player.sendMessage("Fehler bei " + i + "," + j + "," + k);
                                return;
                            }
                        } else if (new Vector(i, j, k).equals(new Vector(0, 0, 31))) {
                            if (clipboard.getBlock(new Vector(i, j, k).add(clipboard.getMinimumPoint())).getType() != Material.GOLD_BLOCK.getId()) {
                                player.sendMessage("Fehler bei " + i + "," + j + "," + k);
                                return;
                            }
                        } else if (new Vector(i, j, k).equals(new Vector(0, 1, 31))) {
                            if (clipboard.getBlock(new Vector(i, j, k).add(clipboard.getMinimumPoint())).getType() != Material.WOOD_PLATE.getId()) {
                                player.sendMessage("Fehler bei " + i + "," + j + "," + k);
                                return;
                            }
                        } else if (new Vector(i, j, k).equals(new Vector(1, 2, 15))) {
                            if (clipboard.getBlock(new Vector(i, j, k).add(clipboard.getMinimumPoint())).getType() != Material.ENDER_CHEST.getId()) {
                                player.sendMessage("Fehler bei " + i + "," + j + "," + k);
                                return;
                            }
                        } else {
                            if (clipboard.getBlock(new Vector(i, j, k).add(clipboard.getMinimumPoint())).getType() != Material.AIR.getId()) {
                                player.sendMessage("Fehler bei " + i + "," + j + "," + k);
                                return;
                            }
                        }
                    }
                }
            }
            player.sendMessage("Schematic erfolgreich geladen!");
    }
}
