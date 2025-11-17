package de.tobs.jumpleague.lobbys;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class AnfragenManager implements Listener {
    private static AnfragenManager instance;

    private final AtomicInteger anfrageId;
    private final List<Integer> valideAnfragen;
    private final List<String> openAnfragePlayers;

    private AnfragenManager() {
        anfrageId = new AtomicInteger();
        anfrageId.set(0);
        valideAnfragen = new LinkedList<>();
        openAnfragePlayers = new LinkedList<>();
    }

    public static AnfragenManager getInstance() {
        if (instance == null) {
            instance = new AnfragenManager();
        }
        return instance;
    }

    @EventHandler
    public void onCmd(PlayerCommandPreprocessEvent event) {
        if (event.getMessage().contains("/huoi852985ujihu1 ")) {
            int lobbyId = Integer.parseInt(event.getMessage().split(" ")[2]);
            Integer anfrageId = Integer.parseInt(event.getMessage().split(" ")[3]);
            Player player = Bukkit.getPlayer(event.getMessage().split(" ")[1]);
            event.setCancelled(true);
            if (!isAnfrageValid(anfrageId)) {
                event.getPlayer().sendMessage(ChatColor.RED + "Die Anfrage ist abgelaufen");
                return;
            }
            valideAnfragen.remove(anfrageId);
            if (player == null) {
                event.getPlayer().sendMessage(ChatColor.RED + event.getMessage().split(" ")[1] + " ist nicht mehr online");
                return;
            }
            if (player.isOnline()) {
                TextComponent[] textComponents = new TextComponent[2];
                textComponents[0] = new TextComponent(ChatColor.GREEN + event.getPlayer().getName() + " hat deine Anfrage akzeptiert");
                textComponents[1] = new TextComponent(ChatColor.YELLOW + " [beitreten]");
                BaseComponent[] hoverText = new BaseComponent[1];
                hoverText[0] = new TextComponent(ChatColor.AQUA + "Klicke zum Beitreten");
                textComponents[1].setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverText));
                textComponents[1].setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/huoi852985ujihu " + lobbyId + " " + createAnfrage()));
                player.spigot().sendMessage(textComponents);
            } else {
                event.getPlayer().sendMessage(ChatColor.RED + player.getName() + " ist nicht mehr online");
            }
        }

        if (event.getMessage().contains("/huoi852985ujihu ")) {
            int lobbyId = Integer.parseInt(event.getMessage().split(" ")[1]);
            Integer anfrageId = Integer.parseInt(event.getMessage().split(" ")[2]);
            event.setCancelled(true);
            if (!isAnfrageValid(anfrageId)) {
                event.getPlayer().sendMessage(ChatColor.RED + "Die Anfrage ist abgelaufen");
                return;
            }
            valideAnfragen.remove(anfrageId);
            JumpLeagueLobby jlLobby = (JumpLeagueLobby) LobbyManager.getInstance().getLobby(lobbyId);
            if (jlLobby.isJoiningAllowed()) {
                if (!jlLobby.getAllPlayers().isEmpty()) {
                    LobbyManager.getInstance().changeLobby(event.getPlayer(), lobbyId);
                } else {
                    event.getPlayer().sendMessage(ChatColor.RED + "In dieser Runde befinden sich keine Spieler mehr");
                }
            } else {
                event.getPlayer().sendMessage(ChatColor.RED + "Die Runde ist nicht mehr offen");
            }
        }
    }

    public int createAnfrage() {
        Integer aktuelleanfrId = anfrageId.get();
        valideAnfragen.add(aktuelleanfrId);
        Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), () -> valideAnfragen.remove(aktuelleanfrId), 30 * 20L);
        return anfrageId.getAndIncrement();
    }

    public TextComponent[] getAnfrageMessage(Player player, int newlobbyId) {
        TextComponent[] textComponents = new TextComponent[2];
        textComponents[0] = new TextComponent(ChatColor.GREEN + "Beitrittsanfrage von " + player.getName());
        textComponents[1] = new TextComponent(ChatColor.YELLOW + " [akzeptieren]");
        BaseComponent[] hoverText = new BaseComponent[1];
        hoverText[0] = new TextComponent(ChatColor.AQUA + "Klicke zum Akzeptieren");
        textComponents[1].setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverText));
        textComponents[1].setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/huoi852985ujihu1 " + player.getName() + " " + newlobbyId + " " + AnfragenManager.getInstance().createAnfrage()));
        return textComponents;
    }

    public boolean isAnfrageValid(int anfrageId) {
        return valideAnfragen.contains(anfrageId);
    }

    public void anfrageCooldown(Player player) {
        openAnfragePlayers.add(player.getUniqueId().toString());
        Bukkit.getScheduler().runTaskLater(JumpLeagueServer.getInstance(), () -> openAnfragePlayers.remove(player.getUniqueId().toString()), 10 * 20L);
    }

    public boolean hasAnfrageCooldown(Player player) {
        return openAnfragePlayers.contains(player.getUniqueId().toString());
    }
}
