package de.tobs.jumpleague.scoreboard;

import org.bukkit.ChatColor;

/**
 * JLData
 */
public enum EntryName {

    ENTRY_0(0, ChatColor.DARK_PURPLE.toString() + "§f"),
    ENTRY_1(1, ChatColor.DARK_GRAY.toString() + "§f"),
    ENTRY_2(2, ChatColor.BOLD.toString() + "§f"),
    ENTRY_3(3, ChatColor.DARK_RED.toString() + "§f"),
    ENTRY_4(4, ChatColor.GRAY.toString() + "§f"),
    ENTRY_5(5, ChatColor.DARK_GREEN.toString() + "§f"),
    ENTRY_6(6, ChatColor.LIGHT_PURPLE.toString() + "§f"),
    ENTRY_7(7, ChatColor.UNDERLINE.toString() + "§f"),
    ENTRY_8(8, ChatColor.AQUA.toString() + "§f"),
    ENTRY_9(9, ChatColor.BLACK.toString() + "§f"),
    ENTRY_10(10, ChatColor.BLUE.toString() + "§f"),
    ENTRY_11(11, ChatColor.DARK_AQUA.toString() + "§f"),
    ENTRY_12(12, ChatColor.DARK_BLUE.toString() + "§f"),
    ENTRY_13(13, ChatColor.GOLD.toString() + "§f"),
    ENTRY_14(14, ChatColor.GREEN.toString() + "§f");

    private final int entry;
    private final String entryName;

    EntryName(int entry, String entryName) {
        this.entry = entry;
        this.entryName = entryName;
    }

    public int getEntry() {
        return entry;
    }

    public String getEntryName() {
        return entryName;
    }
}
