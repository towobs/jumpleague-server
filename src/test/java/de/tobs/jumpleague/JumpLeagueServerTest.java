/*package de.tobs.jumpleague;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import de.tobs.jumpleague.commands.JLCommand;
import de.tobs.jumpleague.lobbys.LobbyType;
import de.tobs.jumpleague.lobbys.mainLobby.MainLobby;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobby;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class JumpLeagueServerTest {
    private ServerMock server;
    private JumpLeagueServer plugin;
    private final String worldName = "world";

    @Before
    public void setUp() {
        server = MockBukkit.mock();
        server.addSimpleWorld(worldName);
        plugin = MockBukkit.load(JumpLeagueServer.class);
    }

    @Test
    public void testLoadPlugin() {
        assertThat(plugin).isInstanceOf(JumpLeagueServer.class);
    }

    @Test
    public void testOnLoadSetInstance() {
        assertThat(JumpLeagueServer.getInstance()).isEqualTo(plugin);
    }

    @Test
    public void testOnEnableSetConfigName() {
        assertThat(plugin.getConfig().contains("name")).isTrue();
        assertThat(plugin.getConfig().getConfigurationSection("name").contains("6c1d5c02-2200-492e-91d1-8e68ea54b5a2"))
                .isTrue();
        assertThat(plugin.getConfig().getConfigurationSection("name").getKeys(false))
                .contains("6c1d5c02-2200-492e-91d1-8e68ea54b5a2");
        assertThat(plugin.getConfig().getConfigurationSection("name").get("6c1d5c02-2200-492e-91d1-8e68ea54b5a2"))
                .isEqualTo("Toebs");
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testOnEnableSetConfigData() {
        assertThat(plugin.getConfig().contains("data")).isTrue();

        assertThat(plugin.getConfig().getConfigurationSection("data").contains("6c1d5c02-2200-492e-91d1-8e68ea54b5a2"))
                .isTrue();
        assertThat(plugin.getConfig().getConfigurationSection("data").getKeys(false))
                .contains("6c1d5c02-2200-492e-91d1-8e68ea54b5a2");
        ArrayList<Integer> testDatalist = new ArrayList<>();
        for (int i = 0; i < 744; i++) {
            testDatalist.add(0);
        }
        assertThat(
                (List<Integer>) plugin.getConfig().getConfigurationSection("data")
                        .get("6c1d5c02-2200-492e-91d1-8e68ea54b5a2"))
                .isEqualTo(testDatalist);
    }

    @Test
    public void testOnEnableSetJLCommand() {
        assertThat(plugin.getCommand("jl")).isNotNull();
        assertThat(plugin.getCommand("jl").getExecutor()).isInstanceOf(JLCommand.class);
    }

    @Test
    public void testOnEnableSetPlayerDataManager() {
        assertThat(plugin.getPlayerDataManager()).isNotNull();
        assertThat(plugin.getPlayerDataManager().getIds()).contains("6c1d5c02-2200-492e-91d1-8e68ea54b5a2");
    }

    @Test
    public void testOnEnableSetLobbyManager() {
        assertThat(plugin.getLobbyManager()).isNotNull();
    }

    @Test
    public void testOnEnableSetWorld() {
        assertThat(plugin.getWorld()).isNotNull();
        assertThat(plugin.getWorld().getName()).isEqualTo(worldName);
        assertThat(plugin.getWorld()).isEqualTo(Bukkit.getWorld(worldName));
        assertThat(plugin.getWorld()).isEqualTo(Bukkit.getWorlds().get(0));

    }

    @Test
    public void testOnEnableCreateMainLobby() {
        assertThat(plugin.getLobbyManager().getLobby(0)).isInstanceOf(MainLobby.class);
        assertThat(plugin.getLobbyManager().getLobby(0).getLobbyType()).isEqualTo(LobbyType.MAIN);
        assertThat(plugin.getLobbyManager().getLobby(0).getLobbyId()).isEqualTo(0);
    }

    @Test
    public void testOnEnableCreateModulLobby() {
        assertThat(plugin.getLobbyManager().getLobby(1)).isInstanceOf(ModulLobby.class);
        assertThat(plugin.getLobbyManager().getLobby(1).getLobbyType()).isEqualTo(LobbyType.MODUL);
        assertThat(plugin.getLobbyManager().getLobby(1).getLobbyId()).isEqualTo(1);
        assertThat(((ModulLobby) plugin.getLobbyManager().getLobby(1)).getSessions()).isEmpty();
    }

    @Test
    public void testOnEnableRecipes() {
        ItemStack item1 = new ItemStack(Material.FLINT_AND_STEEL);
        item1.setDurability((short) 61);
        ItemStack item2 = new ItemStack(Material.IRON_SWORD);
        ItemMeta itemMeta = item2.getItemMeta();
        itemMeta.spigot().setUnbreakable(true);
        item2.setItemMeta(itemMeta);
        ItemStack item3 = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta itemMeta2 = item3.getItemMeta();
        itemMeta2.spigot().setUnbreakable(true);
        item3.setItemMeta(itemMeta2);
        ItemStack item4 = new ItemStack(Material.FLINT_AND_STEEL);
        assertThat(server.getRecipesFor(item1)).isNotEmpty();
        assertThat(server.getRecipesFor(item1).size()).isEqualTo(1);
        assertThat(server.getRecipesFor(item2)).isNotEmpty();
        assertThat(server.getRecipesFor(item2).size()).isEqualTo(1);
        assertThat(server.getRecipesFor(item3)).isNotEmpty();
        assertThat(server.getRecipesFor(item3).size()).isEqualTo(1);
        assertThat(server.getRecipesFor(item4)).isEmpty();

    }

    @After
    public void tearDown() {
        MockBukkit.unload();
    }
}

 */