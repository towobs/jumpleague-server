package de.tobs.jumpleague.scoreboard;

import org.bukkit.ChatColor;

/**
 * JLData
 */
public enum EntryName {

    ENTRY_0(0, ChatColor.DARK_PURPLE + "§f"),
    ENTRY_1(1, ChatColor.DARK_GRAY + "§f"),
    ENTRY_2(2, ChatColor.BOLD + "§f"),
    ENTRY_3(3, ChatColor.DARK_RED + "§f"),
    ENTRY_4(4, ChatColor.GRAY + "§f"),
    ENTRY_5(5, ChatColor.DARK_GREEN + "§f"),
    ENTRY_6(6, ChatColor.LIGHT_PURPLE + "§f"),
    ENTRY_7(7, ChatColor.UNDERLINE + "§f"),
    ENTRY_8(8, ChatColor.AQUA + "§f"),
    ENTRY_9(9, ChatColor.BLACK + "§f"),
    ENTRY_10(10, ChatColor.BLUE + "§f"),
    ENTRY_11(11, ChatColor.DARK_AQUA + "§f"),
    ENTRY_12(12, ChatColor.DARK_BLUE + "§f"),
    ENTRY_13(13, ChatColor.GOLD + "§f"),
    ENTRY_14(14, ChatColor.GREEN + "§f");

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
