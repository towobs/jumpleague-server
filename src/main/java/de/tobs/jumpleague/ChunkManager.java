package de.tobs.jumpleague;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class ChunkManager implements Listener {
    private List<Integer[]> chunksToLoad;
    public ChunkManager() {
        chunksToLoad = new ArrayList<>();
        /*
        new BukkitRunnable() {
                    @Override
                    public void run() {
                        Iterator<Integer[]> iterator = chunksToLoad.iterator();
                        for (int i = 0; i < 1; i++) {
                                if(iterator.hasNext()) {
                                    Integer[] coords = iterator.next();
                                    iterator.remove();
                                    Instant start = Instant.now();
                                    JumpLeagueServer.getInstance().getWorld().loadChunk(coords[0], coords[1]);
                                    Instant end = Instant.now();
                                    System.out.println(Duration.between(start, end));
                                } else break;
                        }
                    }
        }.runTaskTimer(JumpLeagueServer.getInstance(),1L,1L);

         */


    }

    public void loadChunkRegion(int minX,int maxX,int minZ, int maxZ){
        /*
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                chunksToLoad.add(new Integer[]{x,z});
            }
        }

         */
    }

    public void loadChunkRegionInstant(int minX,int maxX,int minZ, int maxZ){
        /*
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                JumpLeagueServer.getInstance().getWorld().loadChunk(x, z);
            }
        }

         */
    }

    public void unloadChunkRegionInstant(int minX,int maxX,int minZ, int maxZ){
        /*
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                JumpLeagueServer.getInstance().getWorld().unloadChunk(x, z);
            }
        }

         */
    }

    @EventHandler
    public void onUnload(ChunkUnloadEvent event) {
        /*
        if(event.getChunk().getWorld()==JumpLeagueServer.getInstance().getWorld()) {
            if(event.getChunk().getX() < 70000) {
                event.setCancelled(true);
            }
        }

         */

    }

    @EventHandler
    public void onLoad(ChunkLoadEvent event) {
        //System.out.println("Chunk load "+ event.getChunk().getX() + " " + event.getChunk().getZ());
    }
}
