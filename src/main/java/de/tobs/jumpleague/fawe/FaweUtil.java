package de.tobs.jumpleague.fawe;

import com.boydti.fawe.FaweAPI;
import com.boydti.fawe.object.schematic.Schematic;
import com.sk89q.worldedit.Vector;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.blocks.BaseBlock;
import com.sk89q.worldedit.bukkit.BukkitWorld;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardWriter;
import com.sk89q.worldedit.regions.CuboidRegion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;

/**
 * Die Klasse {@code FaweUtil} bietet verschiedene Hilfsmethoden für die Arbeit mit FAWE (Fast Async WorldEdit).
 * Sie ermöglicht das Laden, Speichern und Platzieren von Schematics sowie das Setzen einzelner Blöcke in einer Welt.
 * <p>
 * Diese Klasse enthält ausschließlich statische Methoden und kann nicht instanziiert werden.
 */
public final class FaweUtil {
    /**
     * Das Standardverzeichnis, in dem Schematic-Dateien gespeichert werden.
     */
    public static final File schematicFile = new File(Bukkit.getWorldContainer(), "plugins/WorldEdit/schematics");

    private FaweUtil() {
        // Verhindert die Instanziierung der Klasse
    }

    /**
     * Speichert einen Clipboard-Inhalt in eine Schematic-Datei.
     *
     * @param clipboard Der Clipboard-Inhalt, der gespeichert werden soll.
     *                  Dieser enthält die Daten einer Welt im Bereich der kopierten Blöcke.
     * @param path      Der Dateipfad, in dem das Schematic gespeichert werden soll.
     *                  Der Pfad ist relativ zum Standardverzeichnis {@link #schematicFile}.
     * @param welt      Die Welt, zu der der Clipboard gehört. Diese wird benötigt, um Kontextinformationen bereitzustellen.
     */
    public static void saveClipboard(Clipboard clipboard, String path, World welt) {
        try (FileOutputStream out = new FileOutputStream(new File(schematicFile, path))) {
            ClipboardWriter writer = ClipboardFormat.SCHEMATIC.getWriter(out);
            writer.write(clipboard, new BukkitWorld(welt).getWorldData());
            writer.close();
        } catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
    }


    /**
     * Lädt ein Schematic aus einer Datei.
     *
     * @param path Der Pfad innerhalb des Standardverzeichnisses ({@link #schematicFile}), der das Schematic enthält.
     * @return Die geladene {@code Schematic}, oder {@code null}, wenn beim Laden eine {@code IOException} auftritt.
     */
    public static Schematic loadSchematic(String path) {
        try {
            return FaweAPI.load(new File(schematicFile, path));
        } catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
            return null;
        }
    }


    /**
     * Fügt ein Schematic an einer angegebenen Position ein.
     *
     * @param schematic     Das Schematic, das eingefügt werden soll.
     * @param pasteLocation Die Zielposition, an der das Schematic eingefügt wird.
     * @return Das {@code Schematic}, das die eingefügten Blöcke repräsentiert.
     */
    public static Schematic pasteSchematic(Schematic schematic, Location pasteLocation) {

        Objects.requireNonNull(schematic, "Schematic darf nicht null sein").paste(
                new BukkitWorld(pasteLocation.getWorld()),
                new Vector(pasteLocation.getBlockX(),
                        pasteLocation.getBlockY(),
                        pasteLocation.getBlockZ()),
                false,
                false,
                null);
        return schematic;
    }

    /**
     * Lädt ein Schematic aus einer Datei und fügt es in die Welt an der angegebenen Position ein.
     *
     * @param path          Der Pfad innerhalb des Standardverzeichnisses ({@link #schematicFile}), der das Schematic enthält.
     * @param pasteLocation Die Position, an der der Inhalt eingefügt wird.
     * @return Das {@code Schematic}, das die eingefügten Blöcke repräsentiert.
     */
    public static Schematic loadAndPaste(String path, Location pasteLocation) {
        Schematic schematic = loadSchematic(path);
        return pasteSchematic(schematic, pasteLocation);

    }

    /**
     * Setzt einen Block an einer angegebenen Position auf einen bestimmten Typ.
     *
     * @param material      Der Blocktyp, der gesetzt werden soll (z. B. {@code Material.STONE}).
     * @param pasteLocation Die Position, an der der Block platziert wird.
     */
    public static void setBlock(Material material, Location pasteLocation) {
        Schematic schematic = getOneBlockSchematic(material, pasteLocation);
        pasteSchematic(schematic, pasteLocation);
    }

    @SuppressWarnings("deprecation")
    private static Schematic getOneBlockSchematic(Material blocktype, Location pasteLocation) {
        Vector pasteVector = new Vector(pasteLocation.getBlockX(), pasteLocation.getBlockY(), pasteLocation.getBlockZ());
        BlockArrayClipboard clipboard = new BlockArrayClipboard(new CuboidRegion(pasteVector, pasteVector));
        try {
            clipboard.setBlock(pasteVector, new BaseBlock(blocktype.getId()));
        } catch (WorldEditException e) {
            Bukkit.getLogger().log(Level.SEVERE, e.toString());
        }
        return new Schematic(clipboard);
    }
}
