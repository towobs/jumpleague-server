package de.tobs.jumpleague.fawe;

import com.boydti.fawe.FaweAPI;
import com.boydti.fawe.object.schematic.Schematic;
import com.sk89q.jnbt.CompoundTag;
import com.sk89q.jnbt.StringTag;
import com.sk89q.jnbt.Tag;
import com.sk89q.worldedit.*;
import com.sk89q.worldedit.blocks.BaseBlock;
import com.sk89q.worldedit.blocks.SignBlock;
import com.sk89q.worldedit.bukkit.BukkitWorld;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardWriter;
import com.sk89q.worldedit.function.operation.ForwardExtentCopy;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.World;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class FaweManager {
    private FaweManager() {
    }

    public static void paste(Clipboard clipboard, Location pasteLocation) {
        try {
            World bworld = new BukkitWorld(pasteLocation.getWorld());
            EditSession editSession = WorldEdit.getInstance().getEditSessionFactory().getEditSession(bworld, -1);
            editSession.setFastMode(true);
            editSession.enableQueue();

            Operation operation = new ClipboardHolder(clipboard, bworld.getWorldData())
                    .createPaste(editSession, bworld.getWorldData())
                    .to(BlockVector.toBlockPoint(pasteLocation.getBlockX(), pasteLocation.getBlockY(),
                            pasteLocation.getBlockZ()))
                    .ignoreAirBlocks(true)
                    // configure here
                    .build();
            Operations.complete(operation);
            editSession.flushQueue();
        } catch (WorldEditException e) {
            e.printStackTrace();
        }
    }

    public static Clipboard loadClipboard(File file, org.bukkit.World world) {
        Clipboard clipboard = null;
        ClipboardFormat format = ClipboardFormat.findByFile(file);
        try {
            assert format != null;
            ClipboardReader reader = format.getReader(new FileInputStream(file));
            clipboard = reader.read(new BukkitWorld(world).getWorldData());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return clipboard;
    }

    public static Clipboard loadAndPaste(File file, Location pasteLocation) {
        Clipboard clipboard = loadClipboard(file, pasteLocation.getWorld());
        paste(clipboard, pasteLocation);
        return clipboard;
    }

    public static Clipboard loadAndPasteFawe(File file, Location pasteLocation) {
        try {
            Schematic schematic = FaweAPI.load(file);
            schematic.paste(
                    new BukkitWorld(pasteLocation.getWorld()),
                    new Vector(pasteLocation.getBlockX(),
                               pasteLocation.getBlockY(),
                               pasteLocation.getBlockZ()),
                    false,
                    false,
                    null);
            return schematic.getClipboard();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
    public static Schematic loadFawe(File file) {
        try {
            return FaweAPI.load(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void setBlock(Material blocktype, Location pasteLocation){
        Vector pasteVector = new Vector(pasteLocation.getBlockX(), pasteLocation.getBlockY(), pasteLocation.getBlockZ());
        BlockArrayClipboard clipboard= new BlockArrayClipboard(new CuboidRegion(pasteVector,pasteVector));
        try {
            clipboard.setBlock(pasteVector,new BaseBlock(blocktype.getId()));
        } catch (WorldEditException e) {
            e.printStackTrace();
        }
        Schematic load = new Schematic(clipboard);
        load.paste(new BukkitWorld(pasteLocation.getWorld()), pasteVector,false,false,null);
    }

    public static Clipboard pasteFawe(Schematic schematic, Location pasteLocation) {
        schematic.paste(
                new BukkitWorld(pasteLocation.getWorld()),
                new Vector(pasteLocation.getBlockX(),
                        pasteLocation.getBlockY(),
                        pasteLocation.getBlockZ()),
                false,
                false,
                null);
        return schematic.getClipboard();
    }

    public static void saveSchem(BlockVector min, BlockVector max,File file, org.bukkit.World welt, BlockVector origin) {
        CuboidRegion region = new CuboidRegion(min,max);
        BlockArrayClipboard clipboard = new BlockArrayClipboard(region);
        EditSession editSession = WorldEdit.getInstance().getEditSessionFactory().getEditSession(new BukkitWorld(welt), -1);
        ForwardExtentCopy forwardExtentCopy = new ForwardExtentCopy(editSession, region, clipboard, region.getMinimumPoint());
        forwardExtentCopy.setRemovingEntities(true);
        try {
            Operations.complete(forwardExtentCopy);
        } catch (WorldEditException e) {
            e.printStackTrace();
        }
        clipboard.setOrigin(origin);

        try(FileOutputStream out = new FileOutputStream(file)) {

            ClipboardWriter writer = ClipboardFormat.SCHEMATIC.getWriter(out);
            for (int i = clipboard.getMinimumPoint().getBlockX(); i <= clipboard.getMaximumPoint().getBlockX(); i++) {
                for (int j = clipboard.getMinimumPoint().getBlockY(); j <= clipboard.getMaximumPoint().getBlockY(); j++) {
                    for (int k = clipboard.getMinimumPoint().getBlockZ(); k <= clipboard.getMaximumPoint().getBlockZ(); k++) {
                        if(clipboard.getBlock(new Vector(i,j,k)).getType()==68) {
                            CompoundTag data= clipboard.getBlock(new Vector(i, j, k)).getNbtData();
                            assert data != null;
                            System.out.println(data);
                            Map<String, Tag> values = new HashMap<>();
                            for (int t = 1; t < 5; t++) {
                                if (Objects.equals(data.getString("Text"+t), "{\"text\":\"\"}") || Objects.equals(data.getString("Text"+t), "\"\"")) {
                                    System.out.println("a");
                                    values.put("Text"+t, new StringTag(""));
                                } else values.put("Text"+t, new StringTag(data.getString("Text"+t)));
                            }
                            values.put("id",new StringTag("Sign"));
                            try {
                                SignBlock sign=new SignBlock(clipboard.getBlock(new Vector(i, j, k)).getType(),clipboard.getBlock(new Vector(i, j, k)).getData());
                                sign.setNbtData(new CompoundTag(values));
                                clipboard.setBlock(new Vector(i, j, k),sign);
                            } catch (WorldEditException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
            try {
                writer.write(clipboard, (new BukkitWorld(welt)).getWorldData());
                if (writer != null){
                    writer.close();
                }

            } catch (Throwable throwable) {
                if (writer != null)
                    try {
                        writer.close();

                    } catch (Throwable throwable1) {
                        throwable.addSuppressed(throwable1);
                    }
                throw throwable;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
