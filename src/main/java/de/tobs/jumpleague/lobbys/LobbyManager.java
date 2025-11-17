package de.tobs.jumpleague.lobbys;

import de.tobs.jumpleague.data.DataManager;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobby;
import de.tobs.jumpleague.lobbys.modulLobby.ModulLobbyPlayerSession;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class LobbyManager {
    private static LobbyManager instance;
    private final List<Lobby> lobbys;
    private final AtomicInteger jlLobbyId;
    private final AnfragenManager anfragenManager;

    public static final int defaultLobbyId = 1;
    public static final int initJLLobbyId = 10;


    private LobbyManager() {
        lobbys = new LinkedList<>();
        jlLobbyId = new AtomicInteger(initJLLobbyId);
        anfragenManager = AnfragenManager.getInstance();
    }

    public static LobbyManager getInstance() {
        if (instance == null) {
            instance = new LobbyManager();
        }
        return instance;
    }

    public void createLobby(Lobby lobby) {
        if (getLobby(lobby.getLobbyId()) != null) {
            throw new IllegalArgumentException("LobbyId schon vorhanden");
        }
        lobbys.add(lobby);
    }

    public void closeLobby(int lobbyId) {
        Lobby lobby = getLobby(lobbyId);
        if (lobby == null) return;
        lobby.getAllPlayers().forEach(player -> changeLobby(player, defaultLobbyId));
        lobby.closeLobby();
        this.lobbys.remove(lobby);
    }

    public void changeLobby(Player player, int lobbyId) {
        if (isPlayerInLobby(player, lobbyId)) {
            player.sendMessage(ChatColor.RED + "Du bist bereits in dieser Lobby");
            return;
        }
        leavePreviousLobby(player);
        boolean newLobbyExists = joinNewLobby(player, lobbyId);
        if (!newLobbyExists) {
            joinNewLobby(player, defaultLobbyId);
        }
    }

    private void leavePreviousLobby(Player player) {
        int lobbyId = DataManager.getInstance().getLobbyId(player);
        Lobby lobby = getLobby(lobbyId);
        if (lobby == null) return;
        lobby.leaveLobby(player);
    }

    private boolean joinNewLobby(Player player, int lobbyId) {
        Lobby lobby = getLobby(lobbyId);
        if (lobby == null) return false;

        DataManager.getInstance().setLobby(player, lobbyId);
        lobby.joinLobby(player);
        return true;
    }

    public boolean isPlayerInLobby(Player player, int lobbyId) {
        return DataManager.getInstance().getLobbyId(player) == lobbyId;

    }

    public Lobby getLobby(int lobbyId) {
        for (Lobby lobby : lobbys) {
            if (lobby.getLobbyId() == lobbyId) {
                return lobby;
            }
        }
        return null;
    }

    public JumpLeagueLobby getJLLobby(String hostId) {
        for (Lobby lobby : lobbys) {
            if (lobby.getLobbyType() == LobbyType.JL) {
                if (Objects.equals(((JumpLeagueLobby) lobby).getHostId(), hostId)) {
                    return (JumpLeagueLobby) lobby;
                }
            }
        }
        return null;
    }

    public List<JumpLeagueLobby> getAllJLLobbys() {
        List<Lobby> uncastjlLobbys = new LinkedList<>(lobbys);
        uncastjlLobbys.removeIf(lobby -> lobby.getLobbyType() != LobbyType.JL);
        List<JumpLeagueLobby> jlLobbys = uncastjlLobbys
                .stream()
                .map(e -> (JumpLeagueLobby) e)
                .collect(Collectors.toList());
        return jlLobbys;
    }

    public void printInfo() {
        System.out.println(lobbys);
        System.out.println(lobbys.stream().map(Lobby::getLobbyId));
        System.out.println(lobbys.stream().map(Lobby::getLobbyType));
        System.out.println(lobbys.stream().map(Lobby::getAllPlayers));
        for (Lobby lobby : lobbys) {
            switch (lobby.getLobbyType()) {
                case MODUL:
                    System.out.println(((ModulLobby) lobby).getSessions().stream().map(ModulLobbyPlayerSession::getModul));
                    return;
                case JL:
                    System.out.println(((JumpLeagueLobby) lobby).getCurrentPhase().getClass());
            }
        }
    }

    public void joinServer(Player player) {
        if (getJLLobby(player.getUniqueId().toString()) == null) {
            LobbyManager.getInstance().createLobby(new JumpLeagueLobby(jlLobbyId.getAndIncrement(), player.getUniqueId().toString()));
        }
        joinNewLobby(player, defaultLobbyId);
    }

    public void quitServer(Player player) {
        leavePreviousLobby(player);
    }
}
