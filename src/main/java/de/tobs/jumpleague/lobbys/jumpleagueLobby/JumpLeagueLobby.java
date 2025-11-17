package de.tobs.jumpleague.lobbys.jumpleagueLobby;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.DataManager;
import de.tobs.jumpleague.data.enums.PvPArena;
import de.tobs.jumpleague.lobbys.Lobby;
import de.tobs.jumpleague.lobbys.LobbyManager;
import de.tobs.jumpleague.lobbys.LobbyType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.Inventory;

import java.util.Collection;
import java.util.Objects;
import java.util.UUID;

public class JumpLeagueLobby extends Lobby {
    private Phase currentPhase;
    private final LobbyDataManager dataManager;
    private boolean allowJoining;
    private PvPArena pvpArena;
    private int jnrId;
    private final String hostId;
    private String modId;
    private int[][][] blocks;
    private int[] fall;
    private Inventory[][] lootChests;
    private int easy;
    private int medium;
    private int hard;
    private int ultra;
    private int spielerAnzahl;

    public JumpLeagueLobby(int lobbyId, String hostId) {
        super(lobbyId, LobbyType.JL);
        this.hostId = hostId;
        this.allowJoining = true;
        dataManager = new LobbyDataManager();
        modId = null;
        pvpArena = PvPArena.Dust2;
        jnrId = -1;
        easy = 3;
        medium = 3;
        hard = 3;
        ultra = 1;
        spielerAnzahl = 0;
        setPhase(new PreGamePhase(this));
    }

    @Override
    public void joinLobby(Player player) {
        super.joinLobby(player);
        currentPhase.joinLobby(player);
        LobbyManager.getInstance().getLobby(lobbyId).getAllPlayers()
                .forEach(p -> p.sendMessage("§7» §b" + player.getName() + " §7hat die Runde betreten"));
    }

    @Override
    public void leaveLobby(Player player) {
        super.leaveLobby(player);
        currentPhase.leaveLobby(player);
        if (Objects.equals(player.getUniqueId().toString(), modId) || (modId == null && Objects.equals(player.getUniqueId().toString(), hostId))) {
            for (Player players : getAllPlayers()) {
                if (!Objects.equals(players.getUniqueId().toString(), modId) && !Objects.equals(players.getUniqueId().toString(), hostId)) {
                    setModId(players.getUniqueId().toString());
                    return;
                }
            }
            modId = null;
        }
        LobbyManager.getInstance().getLobby(lobbyId).getAllPlayers().stream().filter(p -> !Objects.equals(p.getUniqueId().toString(), player.getUniqueId().toString()))
                .forEach(p -> p.sendMessage("§7« §b" + player.getName() + " §7hat die Runde verlassen"));
    }

    @Override
    public void closeLobby() {
        if (currentPhase != null) {
            currentPhase.onDisable();
            HandlerList.unregisterAll(currentPhase);
        }
    }

    public boolean isInPhase(Class<? extends Phase> phaseClass) {
        return currentPhase.getClass().equals(phaseClass);
    }

    public void nextPhase() {
        setPhase(currentPhase.getNextPhase());
    }

    private void setPhase(Phase phase) {
        if (currentPhase != null) {
            currentPhase.onDisable();
            HandlerList.unregisterAll(currentPhase);
        }
        currentPhase = phase;
        Bukkit.getPluginManager().registerEvents(currentPhase, JumpLeagueServer.getInstance());
        currentPhase.onEnable();
    }

    public Phase getCurrentPhase() {
        return currentPhase;
    }

    public LobbyDataManager getDataManager() {
        return dataManager;
    }

    public boolean isJoiningAllowed() {
        return this.allowJoining;
    }

    public void setJoiningAllowed(boolean allowJoining) {
        this.allowJoining = allowJoining;
        for (Player player : getAllPlayers()) {
            if (isJoiningAllowed()) {
                JumpLeagueServer.sendActionBarMessage(player, ChatColor.GREEN + "open");
            } else {
                JumpLeagueServer.sendActionBarMessage(player, ChatColor.RED + "closed");
            }
        }
        if (isInPhase(PreGamePhase.class)) {
            ((PreGamePhase) getCurrentPhase()).getScoreboard().update();
        }
    }

    public String getHostId() {
        return hostId;
    }

    public String getModId() {
        return modId;
    }

    public PvPArena getPvpArena() {
        return pvpArena;
    }

    public void setPvpArena(PvPArena pvpArena) {
        this.pvpArena = pvpArena;
        for (Player players : getAllPlayers()) {
            players.sendMessage(ChatColor.GREEN + "Die Deathmatch-Map ist nun " + ChatColor.YELLOW + pvpArena.name());
        }
    }

    public void setModId(String modId) {
        Collection<? extends Player> players = getAllPlayers();
        players.removeIf(player -> Objects.equals(player.getUniqueId().toString(), this.modId));
        this.modId = modId;
        for (Player player : players) {
            if (Objects.equals(player.getUniqueId().toString(), modId)) {
                player.sendMessage(ChatColor.YELLOW + "Du" + ChatColor.GREEN + " bist jetzt Teil der Rundenleitung");
            } else {
                player.sendMessage(ChatColor.YELLOW + Bukkit.getPlayer(UUID.fromString(modId)).getName() + ChatColor.GREEN + " ist jetzt Teil der Rundenleitung");
            }
            if (isInPhase(PreGamePhase.class)) {
                PreGamePhase phase = (PreGamePhase) getCurrentPhase();
                phase.giveConfigItems(player);
            }
        }
    }

    public int getJnrId() {
        return jnrId;
    }

    public void newJnrId() {
        this.jnrId = DataManager.getInstance().getJnrId();
    }

    public int[] getCpBlock(int modul, int row) {
        int[] block = new int[3];
        block[0] = blocks[0][modul][row];
        block[1] = blocks[1][modul][row];
        block[2] = blocks[2][modul][row];
        return block;
    }

    public int getResetLevel(int modul) {
        if (modul == 10) {
            modul--;
        }
        return fall[modul];
    }

    public Inventory getLootChest(int modul, int row) {
        return lootChests[row][modul];
    }

    public void setBlocks(int[][][] blocks) {
        this.blocks = blocks;
    }

    public void setFall(int[] fall) {
        this.fall = fall;
    }

    public void setLootChests(Inventory[][] lootChests) {
        this.lootChests = lootChests;
    }

    public int getEasy() {
        return easy;
    }

    public void setEasy(int easy) {
        this.easy = easy;
    }

    public int getMedium() {
        return medium;
    }

    public void setMedium(int medium) {
        this.medium = medium;
    }

    public int getHard() {
        return hard;
    }

    public void setHard(int hard) {
        this.hard = hard;
    }

    public int getUltra() {
        return ultra;
    }

    public void setUltra(int ultra) {
        this.ultra = ultra;
    }

    public int getSpielerAnzahl() {
        return spielerAnzahl;
    }

    public void setSpielerAnzahl(int spielerAnzahl) {
        this.spielerAnzahl = spielerAnzahl;
    }
}
