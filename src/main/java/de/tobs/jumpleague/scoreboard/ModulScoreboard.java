package de.tobs.jumpleague.scoreboard;

import de.tobs.jumpleague.data.DataManager;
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
    private int modulId;

    public ModulScoreboard(Player player, int modulId) {
        super(player);
        this.modulId = modulId;
    }

    @Override
    public void createScoreboard() {
        setScorePre(ChatColor.GRAY + "Deine ", 14);
        setScore(ChatColor.GRAY + "Bestzeit:", 14);
        setScorePre(ChatColor.GRAY + "----------", 0);
        setScore(ChatColor.GRAY + "----------", 0);

        setScorePre("", 12);
        setScorePre(ChatColor.GRAY + "------ " + ChatColor.AQUA + "Top", 11);
        setScore(ChatColor.AQUA + " 10 §7------", 11);
    }

    @Override
    public void update() {
        Modul modul =Modul.getModul(modulId);
        setDisplayName(modul.getDifficulty().getColor() + modul.getDifficulty().name() + " " + (modul.getDiffId()+1));

        int highscore = DataManager.getInstance().getHighscore(player, modulId);
        DecimalFormat format = new DecimalFormat("#0.000", new DecimalFormatSymbols(Locale.US));
        if (highscore == 0) {
            setScorePre("§c---", 13);
        } else {
            setScorePre("§6" + format.format(highscore / 1000d), 13);
        }
        int i = 10;
        for (String id : DataManager.getInstance().getRankedIds(player.getUniqueId().toString(), modulId)) {
            String zeit = format
                    .format(DataManager.getInstance().getHighscore(id, modulId) / 1000d);
            setScorePre("§6" + zeit + " ", i);
            setScore(DataManager.getInstance().getUsername(id), i);
            i--;
            if (i == 0)
                break;
        }
    }

    public void setModulId(int modulId) {
        this.modulId = modulId;
    }
}
