package de.tobs.jumpleague.data.enums;

import org.bukkit.ChatColor;

/**
 * Schwierigkeitsgrad eines Moduls
 */
public enum ModulDifficulty {
    EASY(ChatColor.GREEN),
    MEDIUM(ChatColor.YELLOW),
    HARD(ChatColor.RED),
    ULTRA(ChatColor.DARK_PURPLE);
    private final ChatColor color;

    ModulDifficulty(ChatColor color) {
        this.color = color;
    }

    public ChatColor getColor() {
        return color;
    }
}
