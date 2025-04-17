package de.tobs.jumpleague.scoreboard;

import de.tobs.jumpleague.JumpLeagueServer;
import de.tobs.jumpleague.data.enums.Modul;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;

/**
 * JLData
 */
public class ModulScoreboard extends ScoreboardBuilder {
    private int modul;

    public ModulScoreboard(Player player, int modul) {
        super(player);
        this.modul = modul;
    }

    @Override
    public void createScoreboard() {
        setScorepre(ChatColor.GRAY + "Deine ", 14);
        setScore(ChatColor.GRAY + "Bestzeit:", 14);
        setScorepre(ChatColor.GRAY + "----------", 0);
        setScore(ChatColor.GRAY + "----------", 0);

        setScorepre("", 12);
        setScorepre(ChatColor.GRAY + "------ " + ChatColor.AQUA + "Top", 11);
        setScore(ChatColor.AQUA + " 10 §7------", 11);
    }

    @Override
    public void update() {
        String diff;
        int ver = 0;
        if (modul < Modul.easyAnzahl) {
            diff = "§aEASY ";
        } else if (modul < Modul.easyAnzahl + Modul.mediumAnzahl) {
            diff = "§eMEDIUM ";
            ver = Modul.easyAnzahl;
        } else if (modul < Modul.easyAnzahl + Modul.mediumAnzahl + Modul.hardAnzahl) {
            diff = "§cHARD ";
            ver = Modul.easyAnzahl + Modul.mediumAnzahl;
        } else {
            diff = "§5ULTRA ";
            ver = Modul.easyAnzahl + Modul.mediumAnzahl + Modul.hardAnzahl;
        }
        setDisplayName(diff + (modul + 1 - ver));

        int highscore = JumpLeagueServer.getInstance().getPlayerDataManager().getHighscore(player, modul);
        DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
        if (highscore == 0) {
            setScorepre("§c---", 13);
        } else {
            setScorepre("§6" + format.format(highscore / 1000d), 13);
        }
        int i = 10;
        for (String id : JumpLeagueServer.getInstance().getPlayerDataManager().getRankedIds(player.getUniqueId().toString(), modul)) {
            String zeit = format
                    .format(JumpLeagueServer.getInstance().getPlayerDataManager().getHighscore(id, modul) / 1000d);
            setScorepre("§6" + zeit + " ", i);
            setScore(JumpLeagueServer.getInstance().getPlayerDataManager().getUsername(id), i);
            i--;
            if (i == 0)
                break;
        }
    }

    public void setModul(int modul) {
        this.modul = modul;
    }
}
