package de.tobs.jumpleague;

import de.tobs.jumpleague.commands.JLCommand;
import de.tobs.jumpleague.commands.ServerCommands;
import de.tobs.jumpleague.commands.TestCommand;
import de.tobs.jumpleague.data.DataManager;
import de.tobs.jumpleague.lobbys.AnfragenManager;
import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.lobbys.mainLobby.MainLobby;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobby;
import net.minecraft.server.v1_8_R3.ChatComponentText;
import net.minecraft.server.v1_8_R3.PacketPlayOutChat;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Iterator;

public final class JumpLeagueServer extends JavaPlugin {
    private static JumpLeagueServer instance;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        // Config save
        JumpLeagueServer.getInstance().saveDefaultConfig();
        // Commands
        addCommands();
        // Rezepte
        addCustomRezepte();
        // Generate World and stop Server if not exists
        if (!JLWorld.istWeltGespeichert()) {
            JLWorld.saveWorld();
            Bukkit.shutdown();
            return;
        }
        //Listener
        Bukkit.getPluginManager().registerEvents(new GlobalListener(), this);
        Bukkit.getPluginManager().registerEvents(AnfragenManager.getInstance(), this);

        JLWorld.loadWelt();

        DataManager.getInstance();

        //Lobbymanager
        LobbyManager lobbyManager = LobbyManager.getInstance();
        lobbyManager.createLobby(new MainLobby(0));
        lobbyManager.createLobby(new ModulLobby(1));
        printRam();
    }

    private void addCommands() {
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
        getCommand("test").setExecutor(new TestCommand());
    }

    private void addCustomRezepte() {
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

    @Override
    public void onDisable() {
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
}
