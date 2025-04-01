package de.tobs.jumpleague;

import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import de.tobs.jumpleague.commands.JLCommand;
import de.tobs.jumpleague.commands.ServerCommands;
import de.tobs.jumpleague.data.PlayerDataManager;
import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.sql.SQLManager;
import net.minecraft.server.v1_8_R3.ChatComponentText;
import net.minecraft.server.v1_8_R3.PacketPlayOutChat;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.util.MojangNameLookup;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.java.JavaPluginLoader;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class JumpLeagueServer extends JavaPlugin {
    private final boolean test;
    private static JumpLeagueServer instance;
    private LobbyManager lobbyManager;
    private PlayerDataManager playerDataManager;
    private World serverWorld;
    private SQLManager sqlManager;
    public final static int START_LOBBY_ID = 1;
    public final static int Spielanzahl_pro_Runde = 12;
    public final static int Anzahl_Runden = 100;
    private AtomicInteger jnrId;
    private ChunkManager chunkManager;

    public JumpLeagueServer() {
        super();
        this.test = false;
    }

    protected JumpLeagueServer(JavaPluginLoader loader, PluginDescriptionFile description, File dataFolder, File file) {
        super(loader, description, dataFolder, file);
        this.test = true;
    }

    @Override
    public void onLoad() {
        printRam();
        instance = this;
    }

    @Override
    public void onEnable() {
        jnrId = new AtomicInteger();
        jnrId.set(0);
        // Config save
        JumpLeagueServer.getInstance().saveDefaultConfig();
        // Commands
        getCommand("jl").setExecutor(new JLCommand());
        getCommand("ping").setExecutor(new ServerCommands());
        getCommand("hub").setExecutor(new ServerCommands());
        getCommand("spec").setExecutor(new ServerCommands());
        getCommand("close").setExecutor(new ServerCommands());
        getCommand("open").setExecutor(new ServerCommands());
        getCommand("start").setExecutor(new ServerCommands());
        getCommand("stop").setExecutor(new ServerCommands());
        getCommand("kick").setExecutor(new ServerCommands());
        getCommand("kickall").setExecutor(new ServerCommands());
        getCommand("promote").setExecutor(new ServerCommands());
        // Rezepte
        customRezepte();
        printRam();
        enable();
    }

    private void enable() {
        if (!test) {
            this.sqlManager = new SQLManager();
            //Bukkit.getScheduler().runTaskAsynchronously(this, sqlManager::createTables);
            // Init mainWorld
            if (WorldGen.weltIstGespeichert()) {
                this.serverWorld = WorldGen.loadWelt(true);

                JumpLeagueModule.loadZielArray();
            } else {
                WorldGen.saveWorld();
                JumpLeagueModule.saveZielArray();

                if (getConfig().contains("name")) {
                    getConfig().getConfigurationSection("name").getKeys(false)
                            .forEach(key -> {
                                String name = MojangNameLookup.lookupName(UUID.fromString(key));
                                if (name != null) {
                                    getConfig().set("name." + key, name);
                                }
                            });
                }

                saveConfig();
                Bukkit.shutdown();
                return;
            }
        } else {
            this.serverWorld = Bukkit.getWorlds().get(0);
        }

        this.lobbyManager = new LobbyManager();
        Bukkit.getPluginManager().registerEvents(lobbyManager, JumpLeagueServer.getInstance());
        this.chunkManager=new ChunkManager();
        Bukkit.getPluginManager().registerEvents(chunkManager, JumpLeagueServer.getInstance());
        printRam();
        // Werte laden
        this.playerDataManager = new PlayerDataManager();
        printRam();

        this.lobbyManager.createLobby(0);
        this.lobbyManager.createLobby(1);
    }

    @Override
    public void onDisable() {
        if (test)
            return;
        // Config save
        JumpLeagueServer.getInstance().saveConfig();
    }

    private void customRezepte() {
        ItemStack item = new ItemStack(Material.FLINT_AND_STEEL);
        item.setDurability((short) 61);
        ShapelessRecipe recipe1 = new ShapelessRecipe(item);
        recipe1.addIngredient(Material.FLINT);
        recipe1.addIngredient(Material.IRON_INGOT);

        ItemStack item2 = new ItemStack(Material.IRON_SWORD);
        ItemMeta itemMeta = item2.getItemMeta();
        itemMeta.spigot().setUnbreakable(true);
        item2.setItemMeta(itemMeta);
        ShapedRecipe recipe2 = new ShapedRecipe(item2);
        recipe2.shape(" E ", " E ", " S ");
        recipe2.setIngredient('E', Material.IRON_INGOT);
        recipe2.setIngredient('S', Material.STICK);

        ItemStack item3 = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta itemMeta2 = item3.getItemMeta();
        itemMeta2.spigot().setUnbreakable(true);
        item3.setItemMeta(itemMeta2);
        ShapedRecipe recipe3 = new ShapedRecipe(item3);
        recipe3.shape(" E ", " E ", " S ");
        recipe3.setIngredient('E', Material.DIAMOND);
        recipe3.setIngredient('S', Material.STICK);

        ItemStack item4 = new ItemStack(Material.GOLD_SWORD);
        ItemMeta itemMeta3 = item4.getItemMeta();
        itemMeta3.spigot().setUnbreakable(true);
        item4.setItemMeta(itemMeta3);
        ShapedRecipe recipe4 = new ShapedRecipe(item4);
        recipe4.shape(" E ", " E ", " S ");
        recipe4.setIngredient('E', Material.GOLD_INGOT);
        recipe4.setIngredient('S', Material.STICK);

        Iterator<Recipe> recipes = Bukkit.recipeIterator();
        while (recipes.hasNext()) {
            if (recipes.next().getResult().getType().equals(Material.FLINT_AND_STEEL)) {
                recipes.remove();
            }
        }
        Bukkit.addRecipe(recipe1);
        Bukkit.addRecipe(recipe2);
        Bukkit.addRecipe(recipe3);
        Bukkit.addRecipe(recipe4);
    }

    public void setServerWorld(World serverWorld) {
        this.serverWorld = serverWorld;
    }

    public void setLobbyManager(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    public void setPlayerDataManager(PlayerDataManager playerDataManager) {
        this.playerDataManager = playerDataManager;
    }

    public World getWorld() {
        return serverWorld;
    }

    public LobbyManager getLobbyManager() {
        return lobbyManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public static JumpLeagueServer getInstance() {
        return instance;
    }

    public static void printRam() {
        Runtime r = Runtime.getRuntime();
        long memUsed = (r.totalMemory() - r.freeMemory()) / 1048576;
        long memTotal = (r.totalMemory()) / 1048576;
        System.out.println("|" + memUsed + " MB /" + memTotal + " MB|");
    }

    public static void sendActionBarMessage(Player player, String message) {
        PacketPlayOutChat packet = new PacketPlayOutChat(new ChatComponentText(message), (byte) 2);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    public int getJnrId() {
        return jnrId.getAndIncrement();
    }

    public ChunkManager getChunkManager() {
        return chunkManager;
    }
}
