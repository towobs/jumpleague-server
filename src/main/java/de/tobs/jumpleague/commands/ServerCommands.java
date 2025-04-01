package de.tobs.jumpleague.commands;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.lobbys.Lobby;
import de.tobs.jumpleague.lobbys.LobbyType;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JnrPhase;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.JumpLeagueLobby;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.PreGamePhase;
import de.tobs.jumpleague.lobbys.jumpleagueLobby.PvPPhase;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.UUID;

public class ServerCommands implements CommandExecutor {

    /**
     * Definition der Commands
     *
     * @param sender Sender des Commands
     * @param cmd    ka
     * @param label  ka
     * @param args   Argumente
     * @return ob erfolgreich
     */
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Commands nur fuer Spieler
        if (!(sender instanceof Player))
            return false;
        Player player = (Player) sender;
        // jl Command
        if (cmd.getName().equalsIgnoreCase("hub") || cmd.getName().equalsIgnoreCase("l") || cmd.getName().equalsIgnoreCase("lobby")) {
            JumpLeagueServer.getInstance().getLobbyManager().changeLobby(player, JumpLeagueServer.START_LOBBY_ID);
            return true;
        }  else if(cmd.getName().equalsIgnoreCase("spec")){
            Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                    .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
            if(lobby.getLobbyType() != LobbyType.JL) {
                player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du in einer JumpLeague-Runde sein");
                return true;
            }
            JumpLeagueLobby jlLobby = (JumpLeagueLobby) lobby;

            if (jlLobby.isInPhase(JnrPhase.class) ||jlLobby.isInPhase(PvPPhase.class)) {
                //join und leave ohne rechte zu verlieren
                jlLobby.getCurrentPhase().leaveLobby(player);
                player.setGameMode(GameMode.ADVENTURE);
                player.getInventory().clear();
                player.getInventory().setHelmet(null);
                player.getInventory().setChestplate(null);
                player.getInventory().setLeggings(null);
                player.getInventory().setBoots(null);
                player.setExp(0);
                player.setLevel(0);
                player.setHealth(20);
                player.setFoodLevel(20);
                player.setSaturation(5);
                player.setAllowFlight(false);
                player.setFlying(false);
                player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));
                JumpLeagueServer.sendActionBarMessage(player, "");
                player.sendTitle("", null);
                player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
                jlLobby.getCurrentPhase().joinLobby(player);
            } else {
                player.sendMessage(ChatColor.RED + "Du kannst nur in der JnR- oder der PvP-Phase in den Spec-Mode gehen");
            }
            return true;
        }else if(cmd.getName().equalsIgnoreCase("close") || cmd.getName().equalsIgnoreCase("c")){
            Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                    .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
            if(lobby.getLobbyType() != LobbyType.JL) {
                player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du in einer JumpLeague-Runde sein");
                return true;
            }
            JumpLeagueLobby jlLobby = (JumpLeagueLobby) lobby;

            if(Objects.equals(player.getUniqueId().toString(), jlLobby.getModId())||Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                jlLobby.setJoiningAllowed(false);
            } else {
                player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du Teil der Rundenleitung sein");
            }
            return true;
        }else if(cmd.getName().equalsIgnoreCase("open") || cmd.getName().equalsIgnoreCase("o")){
            Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                    .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
            if(lobby.getLobbyType() != LobbyType.JL) {
                player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du in einer JumpLeague-Runde sein");
                return true;
            }
            JumpLeagueLobby jlLobby = (JumpLeagueLobby) lobby;

            if(Objects.equals(player.getUniqueId().toString(), jlLobby.getModId())||Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                jlLobby.setJoiningAllowed(true);
            } else {
                player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du Teil der Rundenleitung sein");
            }
            return true;
        }else if(cmd.getName().equalsIgnoreCase("ping")) {
            player.sendMessage(ChatColor.GREEN +"Dein Ping beträgt "+ ChatColor.YELLOW + ((CraftPlayer) player).getHandle().ping +" ms");
            return true;
        } else if(cmd.getName().equalsIgnoreCase("start")){
                Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                        .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
                if(lobby.getLobbyType() != LobbyType.JL) {
                    player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du in einer JumpLeague-Runde sein");
                    return true;
                }
                JumpLeagueLobby jlLobby = (JumpLeagueLobby) lobby;

                if(Objects.equals(player.getUniqueId().toString(), jlLobby.getModId())||Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                    if (jlLobby.isInPhase(PreGamePhase.class)) {
                        ((PreGamePhase)jlLobby.getCurrentPhase()).start(player);
                    } else {
                        player.sendMessage(ChatColor.RED + "Die Runde wurde bereits gestartet");
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du Teil der Rundenleitung sein");
                }
                return true;
            }else if(cmd.getName().equalsIgnoreCase("stop")){
                Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                        .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
                if(lobby.getLobbyType() != LobbyType.JL) {
                    player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du in einer JumpLeague-Runde sein");
                    return true;
                }
                JumpLeagueLobby jlLobby = (JumpLeagueLobby) lobby;

                if(Objects.equals(player.getUniqueId().toString(), jlLobby.getModId())||Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                    if (jlLobby.isInPhase(JnrPhase.class)) {
                        ((JnrPhase) jlLobby.getCurrentPhase()).setPvp(false);
                        jlLobby.nextPhase();
                    }else if(jlLobby.isInPhase(PvPPhase.class)){
                        jlLobby.nextPhase();
                    } else {
                        player.sendMessage(ChatColor.RED + "Die Runde wurde bereits gestoppt");
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du Teil der Rundenleitung sein");
                }
                return true;
            }else if(cmd.getName().equalsIgnoreCase("kick")){
                Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                        .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
                if(lobby.getLobbyType() != LobbyType.JL) {
                    player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du in einer JumpLeague-Runde sein");
                    return true;
                }
                if(args.length==1) {
                    if(Bukkit.getPlayer(args[0])==null ) {
                        player.sendMessage(ChatColor.RED +"Dieser Spieler ist nicht auf dem Server");
                        return true;
                    }
                    JumpLeagueLobby jlLobby = (JumpLeagueLobby) lobby;
                    if(!JumpLeagueServer.getInstance().getLobbyManager()
                            .playerIsInLobby(Bukkit.getPlayer(args[0]), jlLobby.getLobbyId())) {
                        player.sendMessage(ChatColor.RED +"Dieser Spieler ist nicht in dieser Lobby");
                        return true;
                    }

                    if(Objects.equals(player.getUniqueId().toString(), Bukkit.getPlayer(args[0]).getUniqueId().toString())) {
                        player.sendMessage(ChatColor.RED +"Du kannst dich nicht selbst kicken");
                        return true;
                    }

                    if(Objects.equals(jlLobby.getHostId(), Bukkit.getPlayer(args[0]).getUniqueId().toString())) {
                        player.sendMessage(ChatColor.RED +"Du kannst den Eigentümer der Runde nicht kicken");
                        return true;
                    }

                    if (Objects.equals(player.getUniqueId().toString(), jlLobby.getModId())||Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                        JumpLeagueServer.getInstance().getLobbyManager().changeLobby(Bukkit.getPlayer(args[0]),JumpLeagueServer.START_LOBBY_ID);
                        Bukkit.getPlayer(args[0]).sendMessage(ChatColor.RED +"Du wurdest von "+ player.getName() +" gekickt");
                    } else {
                        player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du Teil der Rundenleitung sein");
                    }
                    return true;
                } else {
                    return false;
                }
            }else if(cmd.getName().equalsIgnoreCase("kickall")){
                Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                        .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
                if(lobby.getLobbyType() != LobbyType.JL) {
                    player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du in einer JumpLeague-Runde sein");
                    return true;
                }
                JumpLeagueLobby jlLobby = (JumpLeagueLobby) lobby;

                if(Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                    for (Player players : jlLobby.getAllPlayers()) {
                        if(!Objects.equals(players.getUniqueId().toString(), jlLobby.getHostId())) {
                            JumpLeagueServer.getInstance().getLobbyManager().changeLobby(players,JumpLeagueServer.START_LOBBY_ID);
                            players.sendMessage(ChatColor.RED +"Du wurdest von "+ player.getName() +" gekickt");
                        }
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du in deiner eigenen Runde sein");
                }
                return true;
            }else if(cmd.getName().equalsIgnoreCase("promote")){
                Lobby lobby = JumpLeagueServer.getInstance().getLobbyManager()
                        .getLobby(JumpLeagueServer.getInstance().getPlayerDataManager().getLobbyId(player));
                if(lobby.getLobbyType() != LobbyType.JL) {
                    player.sendMessage(ChatColor.RED + "Für diesen Befehl musst du in einer JumpLeague-Runde sein");
                    return true;
                }
                if(args.length==1) {
                    if(Bukkit.getPlayer(args[0])==null ) {
                        player.sendMessage(ChatColor.RED +"Dieser Spieler ist nicht auf dem Server");
                        return true;
                    }
                    JumpLeagueLobby jlLobby = (JumpLeagueLobby) lobby;
                    if(!JumpLeagueServer.getInstance().getLobbyManager()
                            .playerIsInLobby(Bukkit.getPlayer(args[0]), jlLobby.getLobbyId())) {
                        player.sendMessage(ChatColor.RED +"Dieser Spieler ist nicht in dieser Lobby");
                        return true;
                    }

                    if(Objects.equals(player.getUniqueId().toString(), Bukkit.getPlayer(args[0]).getUniqueId().toString())) {
                        player.sendMessage(ChatColor.RED +"Du bist bereits Teil der Rundenleitung");
                        return true;
                    }

                    if(Objects.equals(Bukkit.getPlayer(args[0]).getUniqueId().toString(), jlLobby.getHostId()) || Objects.equals(Bukkit.getPlayer(args[0]).getUniqueId().toString(), jlLobby.getModId())) {
                        player.sendMessage(ChatColor.RED +Bukkit.getPlayer(args[0]).getName() +" ist schon Teil der Runden-Leitung");
                        return true;
                    }

                    if (Objects.equals(player.getUniqueId().toString(), jlLobby.getModId())||Objects.equals(player.getUniqueId().toString(), jlLobby.getHostId())) {
                        if(jlLobby.getModId()!=null) {
                            Bukkit.getPlayer(UUID.fromString(jlLobby.getModId())).sendMessage(ChatColor.YELLOW + "Du" + ChatColor.GREEN + " bist jetzt kein Teil der Runden-Leitung mehr");
                        }
                        jlLobby.setModId(Bukkit.getPlayer(args[0]).getUniqueId().toString());
                    }
                    return true;
                } else {
                    return false;
                }
            }return false;
    }
}
